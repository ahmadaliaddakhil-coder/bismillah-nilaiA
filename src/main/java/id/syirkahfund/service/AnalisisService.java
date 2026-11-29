package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Pekerjaan AO: antrean, verifikasi, analisis kelayakan, justifikasi WARNING, dan kirim ke komite.
 * <p>
 * Alur Form 5: {@link #pratinjauAnalisis} menyimpan analisis di pengajuan (status tetap DIVERIFIKASI) dan
 * menjalankan pipeline; AO memanggil {@link #beriJustifikasi} untuk tiap WARNING; {@link #kirimKeKomite}
 * memindahkan ke DIANALISIS jika tidak ada ERROR dan semua WARNING sudah dijustifikasi (VR-42).
 */
public class AnalisisService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public AnalisisService(PengajuanRepository pengajuanRepo, AuthService auth, KatalogAturan katalog,
                           KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Pengajuan DIAJUKAN (menunggu verifikasi) dan DIVERIFIKASI (menunggu analisis). */
    public List<Pengajuan> antreanAo() {
        auth.wajibBoleh(Aksi.VERIFIKASI);
        return Stream.concat(pengajuanRepo.cariByStatus(StatusPengajuan.DIAJUKAN).stream(),
                pengajuanRepo.cariByStatus(StatusPengajuan.DIVERIFIKASI).stream()).toList();
    }

    /** Data lengkap → DIVERIFIKASI; tidak lengkap → kembali ke DRAFT. Verifikator harus AO yang login. */
    public void verifikasi(String id, HasilVerifikasi h) {
        Objects.requireNonNull(h, "h");
        auth.wajibBoleh(Aksi.VERIFIKASI);
        pastikanDiriSendiri(h.getVerifikator());
        Pengajuan p = cari(id);
        p.catatVerifikasi(h);
        pengajuanRepo.simpan(p);
    }

    public void kembalikanKeDraft(String id, String catatan) {
        auth.wajibBoleh(Aksi.VERIFIKASI);
        Pengajuan p = cari(id);
        p.kembalikanKeDraft(auth.penggunaAktifSebagai(AccountOfficer.class), catatan);
        pengajuanRepo.simpan(p);
    }

    /**
     * Menyimpan analisis (status tetap DIVERIFIKASI), menjalankan pipeline analisis, dan mencatat hasilnya di
     * analisis. Justifikasi dari pratinjau sebelumnya dipertahankan untuk WARNING dengan kode dan pesan yang sama.
     */
    public HasilValidasi pratinjauAnalisis(String id, HasilAnalisis h) {
        Objects.requireNonNull(h, "h");
        auth.wajibBoleh(Aksi.ANALISIS);
        pastikanDiriSendiri(h.getAnalis());
        Pengajuan p = cari(id);
        HasilAnalisis lama = p.getAnalisis();
        p.simpanAnalisis(h);
        HasilValidasi hasil = katalog.untukAnalisis().jalankan(p, konteksFactory.buat());
        if (lama != null && lama.getHasilValidasi() != null) {
            salinJustifikasi(lama.getHasilValidasi(), hasil);
        }
        h.catatHasilValidasi(hasil);
        pengajuanRepo.simpan(p);
        return hasil;
    }

    /**
     * Justifikasi AO untuk WARNING dengan kode aturan tertentu pada pratinjau terakhir.
     *
     * @throws id.syirkahfund.domain.common.ValidasiGagalException (VR-42) jika teks &lt; 20 karakter
     */
    public void beriJustifikasi(String id, String kodeAturan, String teks) {
        auth.wajibBoleh(Aksi.ANALISIS);
        AccountOfficer ao = auth.penggunaAktifSebagai(AccountOfficer.class);
        Pengajuan p = cari(id);
        HasilAnalisis a = p.getAnalisis();
        if (a == null || a.getHasilValidasi() == null) {
            throw new IllegalStateException("Jalankan pratinjau analisis sebelum memberi justifikasi.");
        }
        Pelanggaran pelanggaran = a.getHasilValidasi().semua().stream()
                .filter(v -> v.getKodeAturan().equals(kodeAturan) && v.getKeparahan() == TingkatKeparahan.WARNING)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Tidak ada WARNING " + kodeAturan
                        + " pada analisis ini."));
        pelanggaran.beriJustifikasi(teks, ao);
        pengajuanRepo.simpan(p);
    }

    /** Ditolak (ERROR VR-42) jika masih ada WARNING tanpa justifikasi; ERROR analisis juga menghentikan. */
    public HasilValidasi kirimKeKomite(String id) {
        auth.wajibBoleh(Aksi.ANALISIS);
        Pengajuan p = cari(id);
        HasilAnalisis a = p.getAnalisis();
        if (a != null && a.getHasilValidasi() != null && a.getHasilValidasi().adaError()) {
            return a.getHasilValidasi();
        }
        HasilValidasi syarat = katalog.untukKirimKomite().jalankan(p, konteksFactory.buat());
        if (syarat.adaError()) {
            return a != null && a.getHasilValidasi() != null ? a.getHasilValidasi().gabung(syarat) : syarat;
        }
        p.catatAnalisis(a);
        pengajuanRepo.simpan(p);
        return a.getHasilValidasi();
    }

    private static void salinJustifikasi(HasilValidasi lama, HasilValidasi baru) {
        for (Pelanggaran v : baru.semua()) {
            if (v.getKeparahan() != TingkatKeparahan.WARNING) {
                continue;
            }
            lama.semua().stream()
                    .filter(o -> o.getJustifikasi() != null && o.getKodeAturan().equals(v.getKodeAturan())
                            && o.getPesan().equals(v.getPesan()))
                    .findFirst()
                    .ifPresent(o -> v.beriJustifikasi(o.getJustifikasi(), o.getDijustifikasiOleh()));
        }
    }

    private void pastikanDiriSendiri(AccountOfficer ao) {
        if (!auth.penggunaAktifSebagai(AccountOfficer.class).getId().equals(ao.getId())) {
            throw new AksesDitolakException("AO hanya boleh mencatat verifikasi/analisis atas namanya sendiri.");
        }
    }

    private Pengajuan cari(String id) {
        return pengajuanRepo.cariById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan " + id + " tidak ditemukan."));
    }
}
