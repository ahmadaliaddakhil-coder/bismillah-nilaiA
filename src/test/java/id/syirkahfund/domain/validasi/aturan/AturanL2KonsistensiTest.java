package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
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
import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-32: VR-09 s.d. VR-16. */
class AturanL2KonsistensiTest {

    private final KonteksValidasi k = DataUji.konteks(null);

    private static Nasabah siti(LocalDate lahir, JenisKelamin jk) {
        return new Nasabah("siti", DataUji.hash("x"), new Nik("3273015403850002"), "Siti Aminah", "Bandung", lahir,
                jk, StatusPerkawinan.MENIKAH, 2, "A", "A", new NomorTelepon("081234567890"), null, null);
    }

    @Test
    void vr09NikCocokLulus() {
        assertTrue(new VR09KonsistensiNik().periksa(siti(LocalDate.of(1985, 3, 14), JenisKelamin.PEREMPUAN), k).isEmpty());
    }

    @Test
    void vr09JenisKelaminLakiLakiError() {
        var hasil = new VR09KonsistensiNik().periksa(siti(LocalDate.of(1985, 3, 14), JenisKelamin.LAKI_LAKI), k);
        assertEquals(1, hasil.size());
        assertEquals("jenisKelamin", hasil.get(0).getField());
    }

    @Test
    void vr09TanggalLahir15MaretError() {
        var hasil = new VR09KonsistensiNik().periksa(siti(LocalDate.of(1985, 3, 15), JenisKelamin.PEREMPUAN), k);
        assertEquals("tanggalLahir", hasil.get(0).getField());
        assertTrue(hasil.get(0).getPesan().contains("14-03-1985"), hasil.get(0).getPesan());
    }

    private static Usaha usahaMulai(LocalDate mulai) {
        return new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null, mulai,
                StatusTempatUsaha.MILIK_SENDIRI, null, 0, rp(1), rp(0), rp(0));
    }

    @ParameterizedTest
    @CsvSource({"2026-11-27, true", "2026-11-28, false", "2002-03-14, true", "2002-03-13, false"})
    void vr10TanggalMulaiUsaha(LocalDate mulai, boolean lulus) {
        // Siti lahir 14-03-1985 → berusia 17 pada 14-03-2002
        KonteksValidasi olehSiti = DataUji.konteks(DataUji.siti());
        assertEquals(lulus, new VR10TanggalMulaiUsaha().periksa(usahaMulai(mulai), olehSiti).isEmpty());
    }

    @Test
    void vr11MudharabahModalNasabahHarusNol() {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUDHARABAH, rp(60_000_000),
                24, rp(1), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(1, new VR11ModalNasabah().periksa(p, k).size());
        Pengajuan nol = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUDHARABAH, rp(60_000_000),
                24, Money.NOL, TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertTrue(new VR11ModalNasabah().periksa(nol, k).isEmpty());
    }

    @Test
    void vr11MusyarakahModalNolDanTanpaSumberError() {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(60_000_000),
                24, Money.NOL, TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(2, new VR11ModalNasabah().periksa(p, k).size());
        assertTrue(new VR11ModalNasabah().periksa(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()), k).isEmpty());
    }

    @Test
    void vr12RincianKurangSeRupiahError() {
        Pengajuan p = new Pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(60_000_000), 24,
                TujuanPenggunaan.PERALATAN_USAHA,
                List.of(new id.syirkahfund.domain.pengajuan.RincianPenggunaanDana("Peralatan", rp(59_999_999))),
                rp(20_000_000), "Tabungan", rp(45_000_000), List.of(), DataUji.JAM);
        var hasil = new VR12TotalRincianDana().periksa(p, k);
        assertEquals(1, hasil.size());
        assertTrue(hasil.get(0).getPesan().contains("Rp59.999.999"));
        assertTrue(new VR12TotalRincianDana().periksa(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()), k).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(value = {"2029-12-31, true", "2026-11-28, true", "2026-11-27, false", "NULL, false"}, nullValues = "NULL")
    void vr13AkhirSewaWajibDanSetelahHariIni(LocalDate akhir, boolean lulus) {
        Usaha u = new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null, LocalDate.of(2024, 5, 1),
                StatusTempatUsaha.SEWA, akhir, 0, rp(1), rp(0), rp(0));
        assertEquals(lulus, new VR13TanggalAkhirSewa().periksa(u, k).isEmpty());
    }

    private static LaporanUsaha laporan(YearMonth periode) {
        return new LaporanUsaha(periode, rp(45_000_000), rp(27_000_000), rp(8_000_000), "B", DataUji.HARI_INI,
                DataUji.siti());
    }

    @Test
    void vr14LaporanTerakhirJanuariLaporanBaruMaretError() {
        Pembiayaan p = new PembiayaanFactory(DataUji.JAM).buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH,
                rp(60_000_000), rp(20_000_000), Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        p.hitungBagiHasil(laporan(YearMonth.of(2027, 1)));
        KonteksValidasi maret = new KonteksValidasi(LocalDate.of(2027, 4, 5), null, MatriksWewenang.standar(),
                new InMemoryPengajuanRepository(), new InMemoryPembiayaanRepository());

        var hasil = new VR14PeriodeLaporan().periksa(new LaporanPembiayaan(p, laporan(YearMonth.of(2027, 3))), maret);
        assertEquals(1, hasil.size());
        assertTrue(hasil.get(0).getPesan().contains("2027-02"));
        assertTrue(new VR14PeriodeLaporan().periksa(new LaporanPembiayaan(p, laporan(YearMonth.of(2027, 2))), maret)
                .isEmpty());
    }

    @Test
    void vr14LaporanPertamaBulanAkadDanTidakBolehMasaDepan() {
        Pembiayaan p = new PembiayaanFactory(DataUji.JAM).buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH,
                rp(60_000_000), rp(20_000_000), Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        assertTrue(new VR14PeriodeLaporan().periksa(new LaporanPembiayaan(p, laporan(YearMonth.of(2026, 11))), k)
                .isEmpty());
        assertEquals(2, new VR14PeriodeLaporan().periksa(new LaporanPembiayaan(p, laporan(YearMonth.of(2026, 12))), k)
                .size());
    }

    @Test
    void vr15NilaiPasarDanTanggalPenilaian() {
        Jaminan nol = new Jaminan(JenisJaminan.SHM, "SHM-1", "Siti", HubunganPemilik.SENDIRI, Money.NOL,
                LocalDate.of(2026, 11, 28));
        assertEquals(2, new VR15NilaiJaminan().periksa(nol, k).size());
        assertTrue(new VR15NilaiJaminan().periksa(DataUji.jaminanSiti(), k).isEmpty());
    }

    @Test
    void vr16DokumenJaminanDiikatPengajuanLainError() {
        InMemoryPengajuanRepository repo = new InMemoryPengajuanRepository();
        repo.simpan(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti())); // BPKB-D1234XY
        KonteksValidasi konteks = new KonteksValidasi(DataUji.HARI_INI, null, MatriksWewenang.standar(), repo,
                new InMemoryPembiayaanRepository());
        Jaminan sama = new Jaminan(JenisJaminan.BPKB_MOBIL, "bpkb-d1234xy", "Siti", HubunganPemilik.SENDIRI,
                rp(90_000_000), LocalDate.of(2026, 10, 15));
        assertEquals(1, new VR16JaminanTidakGanda().periksa(sama, konteks).size());

        Jaminan lain = new Jaminan(JenisJaminan.BPKB_MOBIL, "BPKB-LAIN", "Siti", HubunganPemilik.SENDIRI,
                rp(90_000_000), LocalDate.of(2026, 10, 15));
        assertTrue(new VR16JaminanTidakGanda().periksa(lain, konteks).isEmpty());
    }

    @Test
    void vr16JaminanMilikPengajuanSendiriTidakDihitungGanda() {
        InMemoryPengajuanRepository repo = new InMemoryPengajuanRepository();
        Pengajuan p = DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti());
        repo.simpan(p);
        KonteksValidasi konteks = new KonteksValidasi(DataUji.HARI_INI, null, MatriksWewenang.standar(), repo,
                new InMemoryPembiayaanRepository());
        assertTrue(new VR16JaminanTidakGanda().periksa(p.getDaftarJaminan().get(0), konteks).isEmpty());
    }
}
