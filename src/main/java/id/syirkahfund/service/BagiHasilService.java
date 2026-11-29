package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pembiayaan.HasilBagi;
import id.syirkahfund.domain.pembiayaan.KasusKerugian;
import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Laporan usaha bulanan → bagi hasil dari realisasi, serta pencatatan kerugian sesuai jenis akad.
 */
public class BagiHasilService {

    private final PembiayaanRepository pembiayaanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;
    private final Map<String, HasilValidasi> validasiLaporanTerakhir = new HashMap<>();

    public BagiHasilService(PembiayaanRepository pembiayaanRepo, AuthService auth, KatalogAturan katalog,
                            KonteksFactory konteksFactory, Clock clock) {
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Nasabah pemilik atau AO mengirim laporan; jika lulus validasi, bagi hasil dihitung dari realisasi dan dicatat.
     * WARNING (VR-43/VR-44) tidak menghentikan proses dan bisa dibaca lewat {@link #validasiLaporanTerakhir}.
     *
     * @throws ValidasiGagalException jika ada ERROR (laporan tidak tersimpan, bagi hasil tidak dihitung)
     */
    public HasilBagi kirimLaporan(String idPembiayaan, LaporanUsaha l) {
        Objects.requireNonNull(l, "l");
        auth.wajibBoleh(Aksi.INPUT_LAPORAN);
        Pembiayaan p = cariBerjalan(idPembiayaan);
        HasilValidasi hasil = katalog.untukLaporan().jalankan(new LaporanPembiayaan(p, l), konteksFactory.buat());
        if (hasil.adaError()) {
            throw new ValidasiGagalException(hasil);
        }
        HasilBagi bagi = p.hitungBagiHasil(l);
        validasiLaporanTerakhir.put(idPembiayaan, hasil);
        pembiayaanRepo.simpan(p);
        return bagi;
    }

    /** Hasil validasi laporan terakhir yang diterima (berisi WARNING pemantauan, jika ada). */
    public Optional<HasilValidasi> validasiLaporanTerakhir(String idPembiayaan) {
        return Optional.ofNullable(validasiLaporanTerakhir.get(idPembiayaan));
    }

    /**
     * Pembagian kerugian sesuai jenis akad (mudharabah: bank kecuali lalai; musyarakah: porsi modal).
     * AO mencatat rugi; beban ke nasabah (lalai = true) hanya sah bila dicatat anggota komite (VR-36).
     *
     * @throws ValidasiGagalException jika ada ERROR
     */
    public PembagianKerugian catatKerugian(String idPembiayaan, Money rugi, boolean lalai) {
        Pengguna aktif = auth.getPenggunaAktif();
        if (aktif == null || !(aktif.bolehMelakukan(Aksi.ANALISIS) || aktif.bolehMelakukan(Aksi.PUTUSKAN))) {
            throw new AksesDitolakException("Kerugian dicatat oleh AO atau diputuskan oleh komite.");
        }
        Pembiayaan p = cariBerjalan(idPembiayaan);
        HasilValidasi hasil = katalog.untukKerugian().jalankan(new KasusKerugian(p, rugi, lalai), konteksFactory.buat());
        if (hasil.adaError()) {
            throw new ValidasiGagalException(hasil);
        }
        return p.tanggungKerugian(rugi, lalai);
    }

    private Pembiayaan cariBerjalan(String id) {
        Pembiayaan p = pembiayaanRepo.cariById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pembiayaan " + id + " tidak ditemukan."));
        if (p.getStatus() != StatusPembiayaan.AKTIF && p.getStatus() != StatusPembiayaan.BERMASALAH) {
            throw new TransisiStatusTidakSahException("Pembiayaan berstatus " + p.getStatus() + " sudah ditutup.");
        }
        Pengguna aktif = auth.getPenggunaAktif();
        if (aktif instanceof Nasabah n && !n.getId().equals(p.getAkad().getPengajuan().getNasabah().getId())) {
            throw new AksesDitolakException("Nasabah hanya boleh mengakses pembiayaan miliknya sendiri.");
        }
        return p;
    }
}
