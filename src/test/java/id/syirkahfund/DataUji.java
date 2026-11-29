package id.syirkahfund;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.HubunganPemilik;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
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
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

/** Data uji bersama: Clock tetap 27-11-2026 dan kasus "Dapur Bu Siti" (AGENTS.md bagian 10). */
public final class DataUji {

    public static final LocalDate HARI_INI = LocalDate.of(2026, 11, 27);
    public static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");
    public static final Clock JAM = Clock.fixed(HARI_INI.atStartOfDay(ZONA).toInstant(), ZONA);

    private DataUji() {
    }

    public static Money rp(long rupiah) {
        return Money.of(rupiah);
    }

    public static String hash(String password) {
        return Pengguna.hashPassword(password);
    }

    /** Siti Aminah, NPWP kosong (untuk demo VR-27). */
    public static Nasabah siti() {
        return siti(LocalDate.of(1985, 3, 14), null);
    }

    public static Nasabah siti(LocalDate tanggalLahir, String npwp) {
        return new Nasabah("siti", hash("siti123"), new Nik("3273015403850002"), "Siti Aminah", "Bandung",
                tanggalLahir, JenisKelamin.PEREMPUAN, StatusPerkawinan.MENIKAH, 2,
                "Jl. Cihampelas No. 12, Bandung", "Jl. Cihampelas No. 12, Bandung",
                new NomorTelepon("081234567890"), "siti.aminah@contoh.id", npwp);
    }

    /** Warung makan Sunda: pendapatan 45 jt, HPP 27 jt, biaya 8 jt → laba 10 jt; sewa s.d. 2029-12-31. */
    public static Usaha usahaSiti() {
        return usaha(KategoriUsaha.KULINER);
    }

    public static Usaha usaha(KategoriUsaha kategori) {
        return new Usaha("Dapur Bu Siti", kategori, BentukUsaha.PERORANGAN, null, LocalDate.of(2024, 5, 1),
                StatusTempatUsaha.SEWA, LocalDate.of(2029, 12, 31), 4,
                rp(45_000_000), rp(27_000_000), rp(8_000_000));
    }

    /** BPKB mobil nilai pasar 90 jt (likuidasi 54 jt), dinilai 2026-10-15. */
    public static Jaminan jaminanSiti() {
        return new Jaminan(JenisJaminan.BPKB_MOBIL, "BPKB-D1234XY", "Siti Aminah", HubunganPemilik.SENDIRI,
                rp(90_000_000), LocalDate.of(2026, 10, 15));
    }

    /** Musyarakah 60 jt, tenor 24, modal sendiri 20 jt, peralatan 35 jt + renovasi 25 jt. */
    public static Pengajuan pengajuanSiti(Nasabah nasabah, Usaha usaha) {
        return pengajuan(nasabah, usaha, rp(60_000_000), TujuanPenggunaan.PERALATAN_USAHA);
    }

    public static Pengajuan pengajuan(Nasabah nasabah, Usaha usaha, Money plafon, TujuanPenggunaan tujuan) {
        Money renovasi = rp(25_000_000);
        return new Pengajuan(nasabah, usaha, JenisAkad.MUSYARAKAH, plafon, 24, tujuan,
                List.of(new RincianPenggunaanDana("Peralatan dapur", plafon.kurang(renovasi)),
                        new RincianPenggunaanDana("Renovasi", renovasi)),
                rp(20_000_000), "Tabungan pribadi", rp(45_000_000), List.of(jaminanSiti()), JAM);
    }

    /** Skor 4/4/4/3/4 = 19. */
    public static Skor5C skorSiti() {
        return new Skor5C(4, 4, 4, 3, 4, Map.of("collateral", "BPKB mobil, coverage 90%"));
    }

    /** Laba terverifikasi 9,5 jt, plafon 60 jt, revenue sharing, nisbah bank 3%. */
    public static HasilAnalisis analisisSiti(AccountOfficer ao) {
        return new HasilAnalisis(ao, rp(9_500_000), skorSiti(), rp(60_000_000), Nisbah.bankPersen("3"),
                JenisMetodeBagiHasil.REVENUE_SHARING);
    }

    public static HasilVerifikasi verifikasiLengkap(AccountOfficer ao) {
        return new HasilVerifikasi(ao, HARI_INI, "Kunjungan ke warung: ramai, stok dan peralatan sesuai.", true);
    }

    /** Pengajuan Bu Siti yang sudah melewati verifikasi, analisis (tanpa pelanggaran), dan satu persetujuan. */
    public static Pengajuan pengajuanDisetujui() {
        Nasabah siti = siti();
        AccountOfficer ao = ao();
        Pengajuan p = pengajuanSiti(siti, usahaSiti());
        p.ajukan(siti);
        p.catatVerifikasi(verifikasiLengkap(ao));
        HasilAnalisis a = analisisSiti(ao);
        a.catatHasilValidasi(HasilValidasi.lulus());
        p.catatAnalisis(a);
        p.tambahKeputusan(new KeputusanKomite(komite("budi"), HARI_INI.atTime(10, 0), HasilKeputusan.SETUJU,
                null, null, null, "Disetujui sesuai usulan AO."), MatriksWewenang.standar());
        return p;
    }

    /** Akad sah (sudah ditandatangani kedua pihak pada HARI_INI) dengan parameter bebas. */
    public static Akad akadSah(JenisAkad jenis, Money plafon, Money modalNasabah, Nisbah nisbah,
                               JenisMetodeBagiHasil metode, int tenor) {
        Akad akad = new Akad("AKD-UJI", pengajuanDisetujui(), jenis, plafon, modalNasabah, nisbah, metode, tenor);
        akad.tandaTanganNasabah(HARI_INI);
        akad.tandaTanganBank(HARI_INI);
        return akad;
    }

    /** Pengajuan bebas parameter; rincian dana satu baris = plafon. */
    public static Pengajuan pengajuan(Nasabah nasabah, Usaha usaha, JenisAkad akad, Money plafon, int tenor,
                                      Money modalNasabah, TujuanPenggunaan tujuan, List<Jaminan> jaminan) {
        return new Pengajuan(nasabah, usaha, akad, plafon, tenor, tujuan,
                List.of(new RincianPenggunaanDana("Modal kerja", plafon)), modalNasabah,
                modalNasabah.isNol() ? null : "Tabungan", rp(45_000_000), jaminan, JAM);
    }

    /** Membawa pengajuan ke DIVERIFIKASI lalu menyimpan analisis (tanpa kirim ke komite). */
    public static Pengajuan denganAnalisis(Pengajuan p, HasilAnalisis a) {
        p.ajukan(p.getNasabah());
        p.catatVerifikasi(verifikasiLengkap(a.getAnalis()));
        p.simpanAnalisis(a);
        return p;
    }

    public static HasilAnalisis analisis(Money laba, Money plafon, String persenBank, JenisMetodeBagiHasil metode,
                                         Skor5C skor) {
        return new HasilAnalisis(ao(), laba, skor, plafon, Nisbah.bankPersen(persenBank), metode);
    }

    /** Usaha kuliner milik sendiri yang dimulai {@code bulan} bulan sebelum HARI_INI. */
    public static Usaha usahaBerumur(int bulan) {
        return new Usaha("Usaha Uji", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null,
                HARI_INI.minusMonths(bulan), StatusTempatUsaha.MILIK_SENDIRI, null, 1,
                rp(45_000_000), rp(27_000_000), rp(8_000_000));
    }

    /** Nasabah dengan tanggal lahir dan status perkawinan tertentu (NIK tidak dicocokkan). */
    public static Nasabah nasabahLahir(LocalDate lahir, StatusPerkawinan status) {
        return new Nasabah("n" + lahir, hash("x"), new Nik("3273015403850002"), "Nasabah Uji", "Bandung", lahir,
                JenisKelamin.PEREMPUAN, status, 0, "Alamat", "Alamat", new NomorTelepon("081234567890"), null,
                "123456789012345");
    }

    public static AccountOfficer ao() {
        return new AccountOfficer("rina", hash("ao123"), "Rina Kusuma", "AO-001");
    }

    public static AnggotaKomite komite(String username) {
        return new AnggotaKomite(username, hash("komite123"), "Komite " + username, "KM-" + username,
                JabatanKomite.ANGGOTA_KOMITE);
    }

    public static AnggotaKomite kepalaCabang() {
        return new AnggotaKomite("kacab", hash("kacab123"), "Bapak Kepala Cabang", "KC-001",
                JabatanKomite.KEPALA_CABANG);
    }

    public static Admin admin() {
        return new Admin("admin", hash("admin123"), "Admin Cabang");
    }

    public static KonteksValidasi konteks(Pengguna pengguna) {
        return new KonteksValidasi(HARI_INI, pengguna, MatriksWewenang.standar(),
                new InMemoryPengajuanRepository(), new InMemoryPembiayaanRepository());
    }
}
