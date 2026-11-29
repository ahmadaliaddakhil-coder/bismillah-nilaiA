package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Pembuatan dan penandatanganan akad, lalu pencairan dana menjadi Pembiayaan lewat PembiayaanFactory.
 * Akad disimpan di memori service (satu akad per pengajuan). Tanda tangan bank diwakili Admin.
 */
public class AkadService {

    private final PengajuanRepository pengajuanRepo;
    private final PembiayaanRepository pembiayaanRepo;
    private final PembiayaanFactory factory;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;
    private final Map<String, Akad> akadPerNomor = new LinkedHashMap<>();

    public AkadService(PengajuanRepository pengajuanRepo, PembiayaanRepository pembiayaanRepo,
                       PembiayaanFactory factory, AuthService auth, KatalogAturan katalog,
                       KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.factory = Objects.requireNonNull(factory, "factory");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Membuat akad dari pengajuan DISETUJUI (dipanggil nasabah pemilik atau admin). Memanggil ulang untuk
     * pengajuan yang sama mengembalikan akad yang sudah ada.
     *
     * @throws ValidasiGagalException jika ada ERROR (pengajuan belum DISETUJUI, nisbah tidak sah)
     */
    public Akad buatAkad(String idPengajuan) {
        Pengguna aktif = pastikanPihakAkad();
        Pengajuan p = pengajuanRepo.cariById(idPengajuan)
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan " + idPengajuan + " tidak ditemukan."));
        if (aktif instanceof Nasabah n && !n.getId().equals(p.getNasabah().getId())) {
            throw new AksesDitolakException("Nasabah hanya boleh membuka akad miliknya sendiri.");
        }
        Optional<Akad> ada = akadUntuk(idPengajuan);
        if (ada.isPresent()) {
            return ada.get();
        }
        HasilValidasi hasil = katalog.untukAkad().jalankan(p, konteksFactory.buat());
        if (hasil.adaError()) {
            throw new ValidasiGagalException(hasil);
        }
        Akad akad = Akad.dariPengajuan(p);
        akadPerNomor.put(akad.getNomor(), akad);
        return akad;
    }

    /** Nasabah pemilik → tanda tangan nasabah; Admin → tanda tangan bank. Tanggal dari Clock. */
    public void tandaTangan(String nomorAkad, Pengguna oleh) {
        Objects.requireNonNull(oleh, "oleh");
        Pengguna aktif = pastikanPihakAkad();
        if (!aktif.getId().equals(oleh.getId())) {
            throw new AksesDitolakException("Tanda tangan harus oleh pengguna yang login.");
        }
        Akad akad = cariAkad(nomorAkad);
        LocalDate hariIni = LocalDate.now(clock);
        if (oleh instanceof Nasabah n) {
            auth.wajibBoleh(Aksi.TANDA_TANGAN);
            if (!n.getId().equals(akad.getPengajuan().getNasabah().getId())) {
                throw new AksesDitolakException("Nasabah hanya boleh menandatangani akad miliknya sendiri.");
            }
            akad.tandaTanganNasabah(hariIni);
        } else {
            auth.wajibBoleh(Aksi.CAIRKAN);
            akad.tandaTanganBank(hariIni);
        }
        pengajuanRepo.simpan(akad.getPengajuan());
    }

    /**
     * Admin mencairkan akad yang sah menjadi Pembiayaan AKTIF (turunan sesuai jenis akad) dan menyimpannya.
     *
     * @throws ValidasiGagalException jika akad belum sah atau sudah pernah dicairkan
     */
    public Pembiayaan cairkan(String nomorAkad) {
        auth.wajibBoleh(Aksi.CAIRKAN);
        Akad akad = cariAkad(nomorAkad);
        if (!akad.isSah()) {
            throw gagal("Akad " + nomorAkad + " belum ditandatangani "
                    + (akad.isTtdNasabah() ? "bank" : akad.isTtdBank() ? "nasabah" : "nasabah dan bank") + ".");
        }
        boolean sudahCair = pembiayaanRepo.semua().stream()
                .anyMatch(b -> b.getAkad().getNomor().equals(nomorAkad));
        if (sudahCair) {
            throw gagal("Akad " + nomorAkad + " sudah dicairkan.");
        }
        Pembiayaan pembiayaan = factory.buatDari(akad);
        pembiayaanRepo.simpan(pembiayaan);
        return pembiayaan;
    }

    /** Akad untuk pengajuan tertentu, jika sudah dibuat. */
    public Optional<Akad> akadUntuk(String idPengajuan) {
        return akadPerNomor.values().stream().filter(a -> a.getPengajuan().getId().equals(idPengajuan)).findFirst();
    }

    /**
     * Pengajuan DISETUJUI atau AKAD_DITANDATANGANI yang belum dicairkan (layar Akad dan Pencairan).
     * Nasabah hanya melihat miliknya sendiri; admin melihat semua.
     */
    public List<Pengajuan> pengajuanSiapAkad() {
        Pengguna aktif = pastikanPihakAkad();
        return pengajuanRepo.semua().stream()
                .filter(p -> p.getStatus() == StatusPengajuan.DISETUJUI
                        || p.getStatus() == StatusPengajuan.AKAD_DITANDATANGANI)
                .filter(p -> !(aktif instanceof Nasabah n) || n.getId().equals(p.getNasabah().getId()))
                .filter(p -> pembiayaanRepo.semua().stream()
                        .noneMatch(b -> b.getAkad().getPengajuan().getId().equals(p.getId())))
                .toList();
    }

    /**
     * Pembiayaan yang boleh dilihat pengguna aktif (Form 7–8, pemantauan): nasabah → miliknya sendiri;
     * AO, komite, dan admin → semua pembiayaan.
     */
    public List<Pembiayaan> daftarPembiayaan() {
        Pengguna aktif = auth.getPenggunaAktif();
        if (aktif == null) {
            throw new AksesDitolakException("Silakan login terlebih dahulu.");
        }
        if (aktif instanceof Nasabah n) {
            return pembiayaanRepo.cariByNasabah(n);
        }
        return pembiayaanRepo.semua();
    }

    /** Akad yang menunggu tanda tangan atau pencairan. */
    public List<Akad> daftarAkad() {
        return List.copyOf(akadPerNomor.values());
    }

    private Pengguna pastikanPihakAkad() {
        Pengguna aktif = auth.getPenggunaAktif();
        if (!(aktif instanceof Nasabah) && !(aktif instanceof Admin)) {
            throw new AksesDitolakException("Akad hanya diproses oleh nasabah pemilik atau admin bank.");
        }
        return aktif;
    }

    private Akad cariAkad(String nomor) {
        Akad akad = akadPerNomor.get(nomor);
        if (akad == null) {
            throw new IllegalArgumentException("Akad " + nomor + " tidak ditemukan.");
        }
        return akad;
    }

    private static ValidasiGagalException gagal(String pesan) {
        return new ValidasiGagalException(new HasilValidasi(List.of(new Pelanggaran("VR-39",
                LevelValidasi.L5_OTORISASI, TingkatKeparahan.ERROR, "akad", pesan))));
    }
}
