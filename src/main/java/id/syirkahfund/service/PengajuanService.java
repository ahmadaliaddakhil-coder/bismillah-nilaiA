package id.syirkahfund.service;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.repository.PengajuanRepository;
import id.syirkahfund.service.dto.FormPengajuan;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Alur pengajuan oleh nasabah: simpan draft, ajukan (validasi L1–L4, screening syariah), batalkan.
 */
public class PengajuanService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public PengajuanService(PengajuanRepository pengajuanRepo, AuthService auth, KatalogAturan katalog,
                            KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Usaha dicari dari {@code getDaftarUsaha()} nasabah yang sedang login berdasarkan {@code form.idUsaha()};
     * jika tidak ditemukan → IllegalArgumentException (usaha bukan milik nasabah ini).
     */
    public Pengajuan simpanDraft(FormPengajuan form) {
        Objects.requireNonNull(form, "form");
        auth.wajibBoleh(Aksi.AJUKAN);
        Nasabah nasabah = auth.penggunaAktifSebagai(Nasabah.class);
        Usaha usaha = nasabah.cariUsaha(form.idUsaha())
                .orElseThrow(() -> new IllegalArgumentException("Usaha " + form.idUsaha()
                        + " bukan milik nasabah " + nasabah.getNama() + "."));
        Pengajuan p = new Pengajuan(nasabah, usaha, form.jenisAkad(), form.plafon(), form.tenorBulan(), form.tujuan(),
                form.rincianDana(), form.modalNasabah(), form.sumberModalNasabah(), form.proyeksiPendapatan(),
                form.daftarJaminan(), clock);
        pengajuanRepo.simpan(p);
        return p;
    }

    /**
     * ERROR di L1–L3 atau L5 → tetap DRAFT dan tidak ada yang berubah; gagal VR-32/VR-33 (L4) → DIAJUKAN lalu
     * DITOLAK otomatis dengan alasan di riwayat; tanpa ERROR → DIAJUKAN (WARNING ditampilkan, dijustifikasi AO
     * saat analisis).
     */
    public HasilValidasi ajukan(String idPengajuan) {
        auth.wajibBoleh(Aksi.AJUKAN);
        Nasabah nasabah = auth.penggunaAktifSebagai(Nasabah.class);
        Pengajuan p = cariMilik(idPengajuan, nasabah);
        HasilValidasi hasil = katalog.untukPengajuan().jalankan(p, konteksFactory.buat());
        List<Pelanggaran> errors = hasil.semua().stream()
                .filter(v -> v.getKeparahan() == TingkatKeparahan.ERROR).toList();
        boolean screeningGagal = !errors.isEmpty()
                && errors.stream().allMatch(v -> v.getLevel() == LevelValidasi.L4_SYARIAH);
        if (!errors.isEmpty() && !screeningGagal) {
            return hasil;
        }
        p.catatHasilValidasi(hasil);
        p.ajukan(nasabah);
        if (screeningGagal) {
            p.tolakOtomatis(errors.stream().map(v -> v.getKodeAturan() + " " + v.getPesan())
                    .collect(Collectors.joining("; ")));
        }
        pengajuanRepo.simpan(p);
        return hasil;
    }

    public void batalkan(String idPengajuan) {
        auth.wajibBoleh(Aksi.AJUKAN);
        Nasabah nasabah = auth.penggunaAktifSebagai(Nasabah.class);
        Pengajuan p = cariMilik(idPengajuan, nasabah);
        p.batalkan(nasabah);
        pengajuanRepo.simpan(p);
    }

    /** Pengajuan milik nasabah yang sedang login saja. */
    public List<Pengajuan> milikSaya() {
        auth.wajibBoleh(Aksi.AJUKAN);
        return pengajuanRepo.cariByNasabah(auth.penggunaAktifSebagai(Nasabah.class));
    }

    private Pengajuan cariMilik(String id, Nasabah nasabah) {
        return pengajuanRepo.cariById(id)
                .filter(p -> p.getNasabah().getId().equals(nasabah.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan " + id + " tidak ditemukan."));
    }
}
