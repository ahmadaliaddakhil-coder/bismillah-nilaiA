package id.syirkahfund.service;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.HubunganPemilik;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;
import id.syirkahfund.repository.PenggunaRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Data seed demo (TOLERAN-47), dimuat sekali dari Main sebelum layar login. Hanya merakit objek domain lalu
 * menyimpannya ke repository; tidak berisi aturan bisnis.
 * <ul>
 *   <li>Kasus 1 Dapur Bu Siti (AGENTS.md bagian 10): nasabah + usaha + draft pengajuan, NPWP kosong
 *       (ajukan → ERROR VR-27). Salah ketik tanggal lahir (VR-09) didemokan lewat
 *       {@link #sitiSalahKetikTanggalLahir()} di Form 1.</li>
 *   <li>Kasus 2 Pak Joko: usaha MINUMAN_KERAS + draft lengkap (ajukan → DITOLAK otomatis VR-32).</li>
 *   <li>Kasus 3 Pak Hendra: plafon Rp300 jt sudah DIANALISIS (komite butuh 2 anggota + Kepala Cabang, VR-41).</li>
 *   <li>Kasus 4 Bu Ani: pembiayaan cair 50 hari lalu tanpa setoran (pemantauan → BERMASALAH, AC-12).</li>
 * </ul>
 * Setelah {@link #muat}, Main sebaiknya memanggil {@code PemantauanService.perbaruiKolektibilitas()}.
 */
public final class DataDemo {

    /** Username dan password demo per akun (juga ditulis di README). */
    public static final Map<String, String> AKUN = Map.of(
            "siti", "siti123",
            "joko", "joko123",
            "hendra", "hendra123",
            "ani", "ani123",
            "rina", "ao123",
            "budi", "komite123",
            "dewi", "komite123",
            "kacab", "kacab123",
            "admin", "admin123");

    /**
     * Umur pembiayaan Bu Ani saat aplikasi dibuka: hanya jatuh tempo pertama yang lewat (±20 hari, Kol 2), jatuh
     * tempo kedua belum tiba, sehingga satu setoran memulihkan status ke AKTIF (naskah demo 4.2).
     */
    private static final Duration UMUR_PEMBIAYAAN_ANI = Duration.ofDays(50);

    private final PenggunaRepository penggunaRepo;
    private final PengajuanRepository pengajuanRepo;
    private final PembiayaanRepository pembiayaanRepo;
    private final Clock clock;

    public DataDemo(PenggunaRepository penggunaRepo, PengajuanRepository pengajuanRepo,
                    PembiayaanRepository pembiayaanRepo, Clock clock) {
        this.penggunaRepo = Objects.requireNonNull(penggunaRepo, "penggunaRepo");
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Memuat semua akun dan keempat kasus demo. */
    public void muat() {
        AccountOfficer rina = simpan(new AccountOfficer("rina", hash("rina"), "Rina Kusuma", "AO-001"));
        AnggotaKomite budi = simpan(new AnggotaKomite("budi", hash("budi"), "Budi Hartono", "KM-001",
                JabatanKomite.ANGGOTA_KOMITE));
        simpan(new AnggotaKomite("dewi", hash("dewi"), "Dewi Lestari", "KM-002", JabatanKomite.ANGGOTA_KOMITE));
        simpan(new AnggotaKomite("kacab", hash("kacab"), "H. Ahmad Fauzi", "KC-001", JabatanKomite.KEPALA_CABANG));
        simpan(new Admin("admin", hash("admin"), "Admin Cabang"));

        muatBuSiti();
        muatPakJoko();
        muatPakHendra(rina);
        muatBuAni(rina, budi);
    }

    /**
     * Data Form 1 Bu Siti dengan salah ketik tanggal lahir 15-03-1985 (NIK menyiratkan 14-03-1985) untuk demo
     * VR-09; tidak disimpan.
     */
    public static Nasabah sitiSalahKetikTanggalLahir() {
        return nasabahSiti(LocalDate.of(1985, 3, 15));
    }

    // ===== Kasus 1: Dapur Bu Siti =====

    private void muatBuSiti() {
        Nasabah siti = simpan(nasabahSiti(LocalDate.of(1985, 3, 14)));
        Usaha dapur = new Usaha("Dapur Bu Siti (warung makan Sunda)", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN,
                null, LocalDate.of(2024, 5, 1), StatusTempatUsaha.SEWA, LocalDate.of(2029, 12, 31), 4,
                rp(45_000_000), rp(27_000_000), rp(8_000_000));
        siti.tambahUsaha(dapur);
        Jaminan bpkb = new Jaminan(JenisJaminan.BPKB_MOBIL, "BPKB-D1234SA", "Siti Aminah", HubunganPemilik.SENDIRI,
                rp(90_000_000), LocalDate.of(2026, 10, 15));
        pengajuanRepo.simpan(new Pengajuan(siti, dapur, JenisAkad.MUSYARAKAH, rp(60_000_000), 24,
                TujuanPenggunaan.PERALATAN_USAHA,
                List.of(new RincianPenggunaanDana("Peralatan dapur", rp(35_000_000)),
                        new RincianPenggunaanDana("Renovasi tempat usaha", rp(25_000_000))),
                rp(20_000_000), "Tabungan pribadi", rp(45_000_000), List.of(bpkb), clock));
    }

    private static Nasabah nasabahSiti(LocalDate tanggalLahir) {
        return new Nasabah("siti", hash("siti"), new Nik("3273015403850002"), "Siti Aminah", "Bandung",
                tanggalLahir, JenisKelamin.PEREMPUAN, StatusPerkawinan.MENIKAH, 2,
                "Jl. Cihampelas No. 12, Bandung", "Jl. Cihampelas No. 12, Bandung",
                new NomorTelepon("081234567890"), "siti.aminah@contoh.id", null);
    }

    // ===== Kasus 2: usaha minuman keras =====

    private void muatPakJoko() {
        Nasabah joko = simpan(new Nasabah("joko", hash("joko"), new Nik("3273011208800003"), "Joko Susilo",
                "Bandung", LocalDate.of(1980, 8, 12), JenisKelamin.LAKI_LAKI, StatusPerkawinan.MENIKAH, 3,
                "Jl. Braga No. 7, Bandung", "Jl. Braga No. 7, Bandung", new NomorTelepon("081298765432"),
                null, "12.345.678.9-012.001"));
        Usaha bar = new Usaha("Bar Malam Braga", KategoriUsaha.MINUMAN_KERAS, BentukUsaha.PERORANGAN, null,
                LocalDate.of(2019, 3, 1), StatusTempatUsaha.MILIK_SENDIRI, null, 6,
                rp(60_000_000), rp(30_000_000), rp(10_000_000));
        joko.tambahUsaha(bar);
        Jaminan shm = new Jaminan(JenisJaminan.SHM, "SHM-0457-BRG", "Joko Susilo", HubunganPemilik.SENDIRI,
                rp(150_000_000), LocalDate.of(2026, 9, 1));
        pengajuanRepo.simpan(new Pengajuan(joko, bar, JenisAkad.MUSYARAKAH, rp(80_000_000), 24,
                TujuanPenggunaan.STOK_BARANG, List.of(new RincianPenggunaanDana("Stok barang", rp(80_000_000))),
                rp(30_000_000), "Tabungan pribadi", rp(60_000_000), List.of(shm), clock));
    }

    // ===== Kasus 3: plafon Rp300 jt → Kepala Cabang =====

    private void muatPakHendra(AccountOfficer rina) {
        Nasabah hendra = simpan(new Nasabah("hendra", hash("hendra"), new Nik("3273010502780004"),
                "Hendra Gunawan", "Bandung", LocalDate.of(1978, 2, 5), JenisKelamin.LAKI_LAKI,
                StatusPerkawinan.MENIKAH, 2, "Jl. Dago No. 88, Bandung", "Jl. Dago No. 88, Bandung",
                new NomorTelepon("081311112222"), "hendra@contoh.id", "12.345.678.9-012.002"));
        Usaha katering = new Usaha("Katering Hendra", KategoriUsaha.KULINER, BentukUsaha.CV, "1234567890123",
                LocalDate.of(2018, 1, 1), StatusTempatUsaha.MILIK_SENDIRI, null, 15,
                rp(120_000_000), rp(60_000_000), rp(20_000_000));
        hendra.tambahUsaha(katering);
        Jaminan shm = new Jaminan(JenisJaminan.SHM, "SHM-1188-DGO", "Hendra Gunawan", HubunganPemilik.SENDIRI,
                rp(400_000_000), LocalDate.of(2026, 9, 1));
        Pengajuan p = new Pengajuan(hendra, katering, JenisAkad.MUSYARAKAH, rp(300_000_000), 36,
                TujuanPenggunaan.PERALATAN_USAHA,
                List.of(new RincianPenggunaanDana("Dapur produksi dan kendaraan", rp(300_000_000))),
                rp(80_000_000), "Laba ditahan", rp(120_000_000), List.of(shm), clock);
        bawaSampaiDianalisis(p, hendra, rina, rp(40_000_000), rp(300_000_000), "3");
        pengajuanRepo.simpan(p);
    }

    // ===== Kasus 4: pembiayaan aktif dengan tunggakan =====

    private void muatBuAni(AccountOfficer rina, AnggotaKomite budi) {
        Clock dulu = Clock.offset(clock, UMUR_PEMBIAYAAN_ANI.negated());
        Nasabah ani = simpan(new Nasabah("ani", hash("ani"), new Nik("3273016706900005"), "Ani Rahmawati",
                "Bandung", LocalDate.of(1990, 6, 27), JenisKelamin.PEREMPUAN, StatusPerkawinan.MENIKAH, 1,
                "Jl. Riau No. 3, Bandung", "Jl. Riau No. 3, Bandung", new NomorTelepon("085722223333"), null,
                null));
        Usaha toko = new Usaha("Toko Kelontong Ani", KategoriUsaha.PERDAGANGAN, BentukUsaha.PERORANGAN, null,
                LocalDate.of(2021, 4, 1), StatusTempatUsaha.MILIK_KELUARGA, null, 2,
                rp(25_000_000), rp(17_000_000), rp(3_000_000));
        ani.tambahUsaha(toko);
        Jaminan motor = new Jaminan(JenisJaminan.BPKB_MOTOR, "BPKB-D5678AN", "Ani Rahmawati",
                HubunganPemilik.SENDIRI, rp(40_000_000), LocalDate.of(2026, 8, 1));
        Pengajuan p = new Pengajuan(ani, toko, JenisAkad.MUDHARABAH, rp(20_000_000), 12,
                TujuanPenggunaan.STOK_BARANG, List.of(new RincianPenggunaanDana("Stok barang", rp(20_000_000))),
                Money.NOL, null, rp(25_000_000), List.of(motor), dulu);
        bawaSampaiDianalisis(p, ani, rina, rp(5_000_000), rp(20_000_000), "5");
        p.tambahKeputusan(new KeputusanKomite(budi, LocalDateTime.now(dulu), HasilKeputusan.SETUJU, null, null, null,
                "Usaha berjalan 5 tahun, rasio angsuran rendah."), MatriksWewenang.standar());
        Akad akad = Akad.dariPengajuan(p);
        akad.tandaTanganNasabah(LocalDate.now(dulu));
        akad.tandaTanganBank(LocalDate.now(dulu));
        pengajuanRepo.simpan(p);
        Pembiayaan pembiayaan = new PembiayaanFactory(dulu).buatDari(akad);
        pembiayaanRepo.simpan(pembiayaan);
    }

    // ===== helper =====

    /** Ajukan → verifikasi → analisis (tanpa pelanggaran) → DIANALISIS, atas nama pengguna masing-masing. */
    private static void bawaSampaiDianalisis(Pengajuan p, Nasabah nasabah, AccountOfficer ao, Money laba,
                                             Money plafon, String persenBank) {
        p.ajukan(nasabah);
        p.catatVerifikasi(new HasilVerifikasi(ao, p.getTanggalPengajuan(),
                "Kunjungan lapangan: usaha berjalan normal dan dokumen sesuai aslinya.", true));
        HasilAnalisis analisis = new HasilAnalisis(ao, laba,
                new Skor5C(4, 4, 4, 4, 4, Map.of("character", "Riwayat usaha baik")), plafon,
                Nisbah.bankPersen(persenBank), JenisMetodeBagiHasil.REVENUE_SHARING);
        analisis.catatHasilValidasi(HasilValidasi.lulus());
        p.catatAnalisis(analisis);
    }

    private <T extends Pengguna> T simpan(T pengguna) {
        penggunaRepo.simpan(pengguna);
        return pengguna;
    }

    private static String hash(String username) {
        return Pengguna.hashPassword(AKUN.get(username));
    }

    private static Money rp(long rupiah) {
        return Money.of(rupiah);
    }
}
