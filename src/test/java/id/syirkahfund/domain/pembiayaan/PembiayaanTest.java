package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.common.NisbahTidakValidException;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.pengajuan.Akad;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** AC-01 s.d. AC-07 (TOLERAN-20) dan factory/jadwal (TOLERAN-21). */
class PembiayaanTest {

    private final PembiayaanFactory factory = new PembiayaanFactory(DataUji.JAM);

    private Pembiayaan mudharabah(String persenBank, JenisMetodeBagiHasil metode) {
        return factory.buatDari(DataUji.akadSah(JenisAkad.MUDHARABAH, rp(60_000_000), Money.NOL,
                Nisbah.bankPersen(persenBank), metode, 24));
    }

    private PembiayaanMusyarakah musyarakah60Banding40() {
        return (PembiayaanMusyarakah) factory.buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH, rp(60_000_000),
                rp(40_000_000), Nisbah.bankPersen("30"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
    }

    private static LaporanUsaha laporan(long pendapatan, long hpp, long biaya) {
        return new LaporanUsaha(YearMonth.of(2026, 12), rp(pendapatan), rp(hpp), rp(biaya), "BKT-1",
                LocalDate.of(2027, 1, 5), DataUji.siti());
    }

    @Test
    void ac01Nisbah60Banding30Ditolak() {
        assertThrows(NisbahTidakValidException.class,
                () -> new Nisbah(new BigDecimal("0.60"), new BigDecimal("0.30")));
    }

    @Test
    void ac02Modal60Dan40JutaMenghasilkanPorsi60Banding40() {
        PembiayaanMusyarakah m = musyarakah60Banding40();
        assertEquals(new BigDecimal("0.6000"), m.porsiModalBank());
        assertEquals(new BigDecimal("0.4000"), m.porsiModalNasabah());
    }

    @Test
    void ac03MudharabahRevenueSharing10Banding90() {
        HasilBagi h = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING).hitungBagiHasil(laporan(15_000_000, 0, 0));
        assertEquals(rp(1_500_000), h.getBagianBank());
        assertEquals(rp(13_500_000), h.getBagianNasabah());
        assertEquals("Revenue Sharing", h.getMetode());
    }

    @Test
    void ac04MudharabahProfitLossSharing40Banding60() {
        HasilBagi h = mudharabah("40", JenisMetodeBagiHasil.PROFIT_LOSS_SHARING)
                .hitungBagiHasil(laporan(15_000_000, 7_000_000, 3_000_000));
        assertEquals(rp(5_000_000), h.getDasar());
        assertEquals(rp(2_000_000), h.getBagianBank());
        assertEquals(rp(3_000_000), h.getBagianNasabah());
    }

    @Test
    void ac05MudharabahRugiTidakLalaiDitanggungBank() {
        PembagianKerugian k = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING)
                .tanggungKerugian(rp(10_000_000), false);
        assertEquals(rp(10_000_000), k.getTanggunganBank());
        assertEquals(Money.NOL, k.getTanggunganNasabah());
    }

    @Test
    void ac06MudharabahRugiLalaiDitanggungNasabah() {
        PembagianKerugian k = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING)
                .tanggungKerugian(rp(10_000_000), true);
        assertEquals(Money.NOL, k.getTanggunganBank());
        assertEquals(rp(10_000_000), k.getTanggunganNasabah());
        assertTrue(k.isNasabahLalai());
    }

    @Test
    void ac07Musyarakah60Banding40Rugi10Juta() {
        PembagianKerugian k = musyarakah60Banding40().tanggungKerugian(rp(10_000_000), false);
        assertEquals(rp(6_000_000), k.getTanggunganBank());
        assertEquals(rp(4_000_000), k.getTanggunganNasabah());
    }

    @Test
    void rugiHarusPositif() {
        assertThrows(IllegalArgumentException.class, () -> musyarakah60Banding40().tanggungKerugian(Money.NOL, false));
    }

    @Test
    void bagiHasilBulanPertamaBuSiti() {
        Pembiayaan p = factory.buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH, rp(60_000_000), rp(20_000_000),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        HasilBagi h = p.hitungBagiHasil(laporan(45_000_000, 27_000_000, 8_000_000));
        assertEquals(rp(1_350_000), h.getBagianBank());
        assertEquals(rp(2_500_000), p.angsuranPokokBulanan());
        assertEquals(rp(1_350_000), p.bagiHasilTerutang());
        assertEquals(YearMonth.of(2026, 12), p.periodeLaporanTerakhir().orElseThrow());
    }

    /** TOLERAN-58: utang bagi hasil per periode hanya berkurang sebesar bagi hasil yang benar-benar disetor. */
    @ParameterizedTest
    @CsvSource({
            "0,       1350000",
            "1000000, 350000",
            "1349999, 1",
            "1350000, 0"
    })
    void bagiHasilTerutangBerkurangSesuaiNominalSetoran(long dibayar, long sisa) {
        Pembiayaan p = factory.buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH, rp(60_000_000), rp(20_000_000),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        p.hitungBagiHasil(laporan(45_000_000, 27_000_000, 8_000_000));
        p.terimaSetoran(new Setoran(LocalDate.of(2027, 1, 5), YearMonth.of(2026, 12), rp(2_500_000), rp(dibayar),
                Money.NOL, "TRF-1"));

        assertEquals(rp(sisa), p.bagiHasilTerutang(YearMonth.of(2026, 12)));
        assertEquals(rp(sisa), p.bagiHasilTerutang());
        assertEquals(sisa == 0, p.periodeBagiHasilTertunggak().isEmpty());
    }

    @Test
    void bagiHasilTerutangPeriodeTanpaLaporanAdalahNol() {
        Pembiayaan p = factory.buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH, rp(60_000_000), rp(20_000_000),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        assertEquals(Money.NOL, p.bagiHasilTerutang(YearMonth.of(2026, 12)));
        assertTrue(p.periodeBagiHasilTertunggak().isEmpty());
    }

    @Test
    void factoryMemilihTurunanSesuaiAkad() {
        assertInstanceOf(PembiayaanMudharabah.class, mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING));
        assertInstanceOf(PembiayaanMusyarakah.class, musyarakah60Banding40());
        assertEquals(JenisAkad.MUSYARAKAH, musyarakah60Banding40().getJenisAkad());
    }

    @Test
    void factoryMenolakAkadBelumSah() {
        Akad belumSah = new Akad("AKD-X", DataUji.pengajuanDisetujui(), JenisAkad.MUDHARABAH, rp(10_000_000),
                Money.NOL, Nisbah.bankPersen("5"), JenisMetodeBagiHasil.REVENUE_SHARING, 6);
        assertThrows(TransisiStatusTidakSahException.class, () -> factory.buatDari(belumSah));
    }

    @Test
    void jadwalSebanyakTenorDenganSisaPembulatanDiSetoranTerakhir() {
        Pembiayaan p = factory.buatDari(DataUji.akadSah(JenisAkad.MUDHARABAH, rp(10_000_000), Money.NOL,
                Nisbah.bankPersen("5"), JenisMetodeBagiHasil.REVENUE_SHARING, 7));
        assertEquals(7, p.getJadwal().size());
        assertEquals(rp(1_428_571), p.angsuranPokokBulanan());
        assertEquals(rp(1_428_571), p.getJadwal().get(0).getPokok());
        assertEquals(rp(1_428_574), p.getJadwal().get(6).getPokok());
        assertEquals(rp(10_000_000), p.getJadwal().stream().map(JadwalSetoran::getPokok).reduce(Money.NOL, Money::tambah));
        assertEquals(LocalDate.of(2026, 12, 27), p.getJadwal().get(0).getJatuhTempo());
    }

    @Test
    void ac11SetoranTerakhirMembuatLunas() {
        Pembiayaan p = factory.buatDari(DataUji.akadSah(JenisAkad.MUDHARABAH, rp(10_000_000), Money.NOL,
                Nisbah.bankPersen("5"), JenisMetodeBagiHasil.REVENUE_SHARING, 6));
        for (JadwalSetoran j : p.getJadwal()) {
            assertEquals(StatusPembiayaan.AKTIF, p.getStatus());
            p.terimaSetoran(new Setoran(j.getJatuhTempo(), YearMonth.from(j.getJatuhTempo()), j.getPokok(),
                    Money.NOL, Money.NOL, "REF-" + j.getKe()));
        }
        assertEquals(Money.NOL, p.getSisaPokok());
        assertEquals(StatusPembiayaan.LUNAS, p.getStatus());
        assertTrue(p.getJadwal().stream().allMatch(JadwalSetoran::isLunas));
        assertThrows(TransisiStatusTidakSahException.class, () -> p.terimaSetoran(
                new Setoran(DataUji.HARI_INI, YearMonth.of(2027, 6), rp(1), Money.NOL, Money.NOL, "X")));
    }

    @Test
    void setoranMelebihiSisaPokokDitolak() {
        Pembiayaan p = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING);
        assertThrows(IllegalArgumentException.class, () -> p.terimaSetoran(new Setoran(DataUji.HARI_INI,
                YearMonth.of(2026, 12), rp(60_000_001), Money.NOL, Money.NOL, "X")));
        assertEquals(rp(60_000_000), p.getSisaPokok());
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-27, 0, LANCAR",
            "2026-12-28, 1, DALAM_PERHATIAN_KHUSUS",
            "2027-03-27, 90, DALAM_PERHATIAN_KHUSUS",
            "2027-03-28, 91, KURANG_LANCAR",
            "2027-04-26, 120, KURANG_LANCAR",
            "2027-04-27, 121, DIRAGUKAN",
            "2027-06-25, 180, DIRAGUKAN",
            "2027-06-26, 181, MACET"
    })
    void hariTunggakanDanKolektibilitasDiBatas(LocalDate per, int hari, Kolektibilitas kol) {
        Pembiayaan p = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING); // jatuh tempo pertama 2026-12-27
        assertEquals(hari, p.hariTunggakan(per));
        assertEquals(kol, p.kolektibilitas(per));
    }

    @Test
    void ac10TransisiStatusTidakSah() {
        Pembiayaan p = mudharabah("10", JenisMetodeBagiHasil.REVENUE_SHARING);
        assertThrows(TransisiStatusTidakSahException.class, p::pulihkan);
        assertThrows(TransisiStatusTidakSahException.class, () -> p.tutupMacet(DataUji.admin()));
        p.tandaiBermasalah();
        assertEquals(StatusPembiayaan.BERMASALAH, p.getStatus());
        p.tutupMacet(DataUji.admin());
        assertEquals(StatusPembiayaan.MACET, p.getStatus());
        assertThrows(TransisiStatusTidakSahException.class, p::pulihkan);
        assertEquals(3, p.getRiwayat().size()); // dicairkan, BERMASALAH, MACET
    }

    @Test
    void setoranTotalDanKomponenNegatifDitolak() {
        assertEquals(rp(3_850_000), new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 12), rp(2_500_000),
                rp(1_350_000), Money.NOL, "R").total());
        assertThrows(IllegalArgumentException.class, () -> new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 12),
                rp(-1), Money.NOL, Money.NOL, "R"));
    }

    @Test
    void pembagianKerugianHarusBerjumlahSamaDenganTotal() {
        assertThrows(IllegalArgumentException.class, () -> new PembagianKerugian(rp(10), rp(6), rp(3), false));
    }

    @Test
    void danaSosialMenampungTazir() {
        DanaSosial d = new DanaSosial();
        d.terima(rp(50_000), "Ta'zir AKD-1");
        assertEquals(rp(50_000), d.getSaldo());
        assertEquals(1, d.getRiwayat().size());
    }
}
