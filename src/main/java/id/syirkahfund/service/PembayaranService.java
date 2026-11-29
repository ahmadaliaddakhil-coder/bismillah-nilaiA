package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pembiayaan.DanaSosial;
import id.syirkahfund.domain.pembiayaan.JadwalSetoran;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pembiayaan.SetoranPembiayaan;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Tagihan bulanan (angsuran pokok + bagian bank dari bagi hasil realisasi) dan penerimaan setoran;
 * ta'zir dialihkan ke Dana Sosial, bukan pendapatan bank (VR-37).
 */
public class PembayaranService {

    private final PembiayaanRepository pembiayaanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final DanaSosial danaSosial;
    private final Clock clock;

    public PembayaranService(PembiayaanRepository pembiayaanRepo, AuthService auth, KatalogAturan katalog,
                             KonteksFactory konteksFactory, DanaSosial danaSosial, Clock clock) {
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.danaSosial = Objects.requireNonNull(danaSosial, "danaSosial");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Angsuran pokok jadwal berikutnya + bagian bank dari laporan yang belum dibayar. Ta'zir tidak termasuk:
     * nominalnya diisi AO pada setoran dan hanya sah untuk nasabah mampu-menunda (VR-37).
     */
    public Money tagihanBerikutnya(String idPembiayaan) {
        auth.wajibBoleh(Aksi.BAYAR);
        Pembiayaan p = cari(idPembiayaan);
        Money pokok = p.jadwalBerikutnya().map(JadwalSetoran::getPokok).orElse(Money.NOL);
        return pokok.tambah(p.bagiHasilTerutang());
    }

    /**
     * Menerima setoran: sisa pokok berkurang, LUNAS saat pokok 0 (AC-11), BERMASALAH kembali AKTIF bila
     * tunggakan sudah tertutup (AC-12), ta'zir masuk Dana Sosial. Bagi hasil disetor per periode laporan;
     * yang kurang tetap terutang.
     *
     * @throws ValidasiGagalException jika ada ERROR (mis. ta'zir tanpa tanda mampu-menunda, pokok melebihi sisa,
     *                                bagi hasil melebihi utang bagi hasil periode itu)
     */
    public void bayar(String idPembiayaan, Setoran s) {
        Objects.requireNonNull(s, "s");
        auth.wajibBoleh(Aksi.BAYAR);
        Pembiayaan p = cari(idPembiayaan);
        HasilValidasi hasil = katalog.untukSetoran().jalankan(new SetoranPembiayaan(p, s), konteksFactory.buat());
        if (s.getPokok().compareTo(p.getSisaPokok()) > 0) {
            hasil = hasil.gabung(new HasilValidasi(List.of(new Pelanggaran("VR-07", LevelValidasi.L1_FORMAT,
                    TingkatKeparahan.ERROR, "pokok", "Setoran pokok " + s.getPokok().format()
                    + " melebihi sisa pokok " + p.getSisaPokok().format() + "."))));
        }
        Money bagiHasilTerutang = p.bagiHasilTerutang(s.getPeriode());
        if (s.getBagiHasil().compareTo(bagiHasilTerutang) > 0) {
            hasil = hasil.gabung(new HasilValidasi(List.of(new Pelanggaran("VR-07", LevelValidasi.L1_FORMAT,
                    TingkatKeparahan.ERROR, "bagiHasil", "Setoran bagi hasil " + s.getBagiHasil().format()
                    + " melebihi bagi hasil terutang periode " + s.getPeriode() + " sebesar "
                    + bagiHasilTerutang.format() + "."))));
        }
        if (hasil.adaError()) {
            throw new ValidasiGagalException(hasil);
        }
        p.terimaSetoran(s);
        if (!s.getTazir().isNol()) {
            danaSosial.terima(s.getTazir(), "Ta'zir " + p.getAkad().getNomor() + " " + s.getPeriode());
        }
        if (p.getStatus() == StatusPembiayaan.BERMASALAH && p.hariTunggakan(LocalDate.now(clock)) == 0) {
            p.pulihkan();
        }
        pembiayaanRepo.simpan(p);
    }

    /** Pembiayaan milik nasabah yang login (untuk Form 8). */
    public List<Pembiayaan> milikSaya() {
        auth.wajibBoleh(Aksi.BAYAR);
        return pembiayaanRepo.cariByNasabah(auth.penggunaAktifSebagai(Nasabah.class));
    }

    private Pembiayaan cari(String id) {
        Pembiayaan p = pembiayaanRepo.cariById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pembiayaan " + id + " tidak ditemukan."));
        Pengguna aktif = auth.getPenggunaAktif();
        if (aktif instanceof Nasabah n && !n.getId().equals(p.getAkad().getPengajuan().getNasabah().getId())) {
            throw new AksesDitolakException("Nasabah hanya boleh mengakses pembiayaan miliknya sendiri.");
        }
        return p;
    }
}
