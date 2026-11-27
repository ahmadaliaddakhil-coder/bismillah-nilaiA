package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.time.YearMonth;
import java.util.Objects;

/**
 * Hasil pembagian keuntungan satu periode antara bank dan nasabah.
 * Dikerjakan di TOLERAN-21.
 */
public class HasilBagi {

    private final YearMonth periode;
    private final Money dasar;
    private final Money bagianBank;
    private final Money bagianNasabah;
    private final String metode;

    public HasilBagi(YearMonth periode, Money dasar, Money bagianBank, Money bagianNasabah, String metode) {
        this.periode = Objects.requireNonNull(periode, "periode");
        this.dasar = Objects.requireNonNull(dasar, "dasar");
        this.bagianBank = Objects.requireNonNull(bagianBank, "bagianBank");
        this.bagianNasabah = Objects.requireNonNull(bagianNasabah, "bagianNasabah");
        this.metode = Objects.requireNonNull(metode, "metode");
    }

    public YearMonth getPeriode() {
        return periode;
    }

    public Money getDasar() {
        return dasar;
    }

    public Money getBagianBank() {
        return bagianBank;
    }

    public Money getBagianNasabah() {
        return bagianNasabah;
    }

    public String getMetode() {
        return metode;
    }
}
