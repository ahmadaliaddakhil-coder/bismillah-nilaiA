package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.YearMonth;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetodeBagiHasilTest {

    private static LaporanUsaha laporan(long pendapatan, long hpp, long biaya) {
        return new LaporanUsaha(YearMonth.of(2026, 12), rp(pendapatan), rp(hpp), rp(biaya), "BKT-01",
                DataUji.HARI_INI, DataUji.siti());
    }

    @Test
    void revenueSharingMemakaiPendapatan() {
        assertEquals(rp(45_000_000), new RevenueSharing().hitungDasar(laporan(45_000_000, 27_000_000, 8_000_000)));
    }

    @Test
    void revenueSharingTetapMemakaiPendapatanSaatRugi() {
        assertEquals(rp(10_000_000), new RevenueSharing().hitungDasar(laporan(10_000_000, 9_000_000, 3_000_000)));
    }

    @ParameterizedTest
    @CsvSource({
            "45000000, 27000000, 8000000, 10000000",
            "10000000, 6000000, 4000000, 0",        // laba tepat 0
            "10000000, 9000000, 3000000, 0",        // rugi 2 jt → dasar 0
            "10000000, 6000000, 3999999, 1"
    })
    void profitLossSharingMemakaiLabaMinimalNol(long pendapatan, long hpp, long biaya, long dasar) {
        assertEquals(rp(dasar), new ProfitLossSharing().hitungDasar(laporan(pendapatan, hpp, biaya)));
    }

    @Test
    void labaDanIsRugiLaporan() {
        LaporanUsaha rugi = laporan(10_000_000, 9_000_000, 3_000_000);
        assertEquals(rp(-2_000_000), rugi.laba());
        assertTrue(rugi.isRugi());
        assertFalse(laporan(1, 0, 0).isRugi());
        assertFalse(laporan(0, 0, 0).isRugi());
    }

    @Test
    void enumMembuatStrategiYangSesuai() {
        assertInstanceOf(RevenueSharing.class, JenisMetodeBagiHasil.REVENUE_SHARING.buatStrategi());
        assertInstanceOf(ProfitLossSharing.class, JenisMetodeBagiHasil.PROFIT_LOSS_SHARING.buatStrategi());
        assertEquals("Revenue Sharing", JenisMetodeBagiHasil.REVENUE_SHARING.buatStrategi().getNama());
        assertEquals(Money.NOL, JenisMetodeBagiHasil.PROFIT_LOSS_SHARING.buatStrategi()
                .hitungDasar(laporan(0, 5, 5)));
    }
}
