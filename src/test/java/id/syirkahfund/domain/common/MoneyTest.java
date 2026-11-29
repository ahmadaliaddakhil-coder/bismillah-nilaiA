package id.syirkahfund.domain.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MoneyTest {

    @ParameterizedTest
    @CsvSource({
            "1000.49, 1000",
            "1000.50, 1001",
            "1000.51, 1001",
            "-1000.49, -1000",
            "-1000.50, -1001"
    })
    void ofBigDecimalDibulatkanHalfUpKeRupiahUtuh(String masukan, long harapan) {
        Money m = Money.of(new BigDecimal(masukan));
        assertEquals(0, m.getNilai().scale());
        assertEquals(BigDecimal.valueOf(harapan), m.getNilai());
    }

    @Test
    void tambahDanKurang() {
        assertEquals(Money.of(3_850_000), Money.of(2_500_000).tambah(Money.of(1_350_000)));
        assertEquals(Money.of(-500), Money.of(1_000).kurang(Money.of(1_500)));
    }

    @Test
    void kaliMembulatkanHasilKeRupiah() {
        // 45.000.000 × 3% = 1.350.000 (data Bu Siti)
        assertEquals(Money.of(1_350_000), Money.of(45_000_000).kali(new BigDecimal("0.0300")));
        // 33.333 × 0.5 = 16.666,5 → 16.667
        assertEquals(Money.of(16_667), Money.of(33_333).kali(new BigDecimal("0.5")));
        // 33.333 × 0.4999 = 16.663,1667 → 16.663
        assertEquals(Money.of(16_663), Money.of(33_333).kali(new BigDecimal("0.4999")));
    }

    @Test
    void rasioTerhadapScale4HalfUp() {
        // (2.500.000 + 1.350.000) / 9.500.000 = 0.405263… → 0.4053
        BigDecimal rasio = Money.of(3_850_000).rasioTerhadap(Money.of(9_500_000));
        assertEquals(new BigDecimal("0.4053"), rasio);
        assertEquals(new BigDecimal("0.9000"), Money.of(54_000_000).rasioTerhadap(Money.of(60_000_000)));
    }

    @Test
    void rasioTerhadapNolDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Money.of(1).rasioTerhadap(Money.NOL));
    }

    @Test
    void isNegatifDanIsNol() {
        assertTrue(Money.NOL.isNol());
        assertFalse(Money.NOL.isNegatif());
        assertTrue(Money.of(-1).isNegatif());
        assertFalse(Money.of(1).isNol());
        assertTrue(Money.of(new BigDecimal("0.4")).isNol());
    }

    @ParameterizedTest
    @CsvSource({
            "0, Rp0",
            "999, Rp999",
            "1000, Rp1.000",
            "1500000, Rp1.500.000",
            "250000000, Rp250.000.000",
            "-250000, -Rp250.000"
    })
    void formatDenganTitikPemisahRibuan(long rupiah, String harapan) {
        assertEquals(harapan, Money.of(rupiah).format());
    }

    @Test
    void equalsHashCodeCompareToBerdasarkanNilai() {
        Money a = Money.of(new BigDecimal("1500000.00"));
        Money b = Money.of(1_500_000);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, Money.of(1_500_001));
        assertTrue(Money.of(1).compareTo(Money.of(2)) < 0);
        assertEquals("Rp1.500.000", b.toString());
    }
}
