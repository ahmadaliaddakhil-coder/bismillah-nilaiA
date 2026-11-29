package id.syirkahfund.domain.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NisbahTest {

    @Test
    void bankPersenTigaMenghasilkanTigaBanding97() {
        Nisbah n = Nisbah.bankPersen("3");
        assertEquals(new BigDecimal("0.0300"), n.getBagianBank());
        assertEquals(new BigDecimal("0.9700"), n.getBagianNasabah());
    }

    @Test
    void bankPersenMenerimaKomaDesimal() {
        Nisbah n = Nisbah.bankPersen("2,5");
        assertEquals(new BigDecimal("0.0250"), n.getBagianBank());
        assertEquals(new BigDecimal("0.9750"), n.getBagianNasabah());
    }

    @ParameterizedTest
    @CsvSource({
            "0.1000, 0.9000",
            "0.4, 0.6",
            "0, 1",
            "1, 0",
            "0.0001, 0.9999"
    })
    void totalTepatSeratusPersenDiterima(String bank, String nasabah) {
        Nisbah n = new Nisbah(new BigDecimal(bank), new BigDecimal(nasabah));
        assertEquals(4, n.getBagianBank().scale());
        assertEquals(0, BigDecimal.ONE.compareTo(n.getBagianBank().add(n.getBagianNasabah())));
    }

    @ParameterizedTest
    @CsvSource({
            "0.1000, 0.8999",   // total 99,99%
            "0.1000, 0.9001",   // total 100,01%
            "0.5, 0.6",
            "-0.1, 1.1",
            "1.1, -0.1",
            "0.00005, 0.99995"  // lebih dari 4 desimal
    })
    void nisbahTidakValidDitolak(String bank, String nasabah) {
        assertThrows(NisbahTidakValidException.class,
                () -> new Nisbah(new BigDecimal(bank), new BigDecimal(nasabah)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "", "101", "-1"})
    void bankPersenTidakValidDitolak(String teks) {
        assertThrows(NisbahTidakValidException.class, () -> Nisbah.bankPersen(teks));
    }

    @Test
    void mudharabahRevenueSharing10Banding90() {
        Nisbah n = Nisbah.bankPersen("10");
        Money pendapatan = Money.of(15_000_000);
        assertEquals(Money.of(1_500_000), n.untukBank(pendapatan));
        assertEquals(Money.of(13_500_000), n.untukNasabah(pendapatan));
    }

    @Test
    void mudharabahProfitLossSharing40Banding60() {
        Nisbah n = Nisbah.bankPersen("40");
        Money laba = Money.of(5_000_000);
        assertEquals(Money.of(2_000_000), n.untukBank(laba));
        assertEquals(Money.of(3_000_000), n.untukNasabah(laba));
    }

    @Test
    void bagianNasabahAdalahSisaSehinggaTidakAdaSelisihPembulatan() {
        // 33.333 × 50% = 16.666,5 → bank 16.667, nasabah 16.666; total tetap 33.333
        Nisbah n = Nisbah.bankPersen("50");
        Money dasar = Money.of(33_333);
        assertEquals(Money.of(16_667), n.untukBank(dasar));
        assertEquals(Money.of(16_666), n.untukNasabah(dasar));
        assertEquals(dasar, n.untukBank(dasar).tambah(n.untukNasabah(dasar)));
    }

    @Test
    void equalsDanToStringBerdasarkanNilai() {
        Nisbah a = Nisbah.bankPersen("3");
        Nisbah b = new Nisbah(new BigDecimal("0.03"), new BigDecimal("0.97"));
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("3:97", a.toString());
        assertEquals("2,5:97,5", Nisbah.bankPersen("2.5").toString());
    }
}
