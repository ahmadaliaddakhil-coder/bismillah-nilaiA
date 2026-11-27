package id.syirkahfund.domain.common;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object nisbah bagi hasil sebagai pecahan (0.0300 = 3%); bagian bank + nasabah = 1.0000. Bukan bunga.
 * Dikerjakan di TOLERAN-18.
 */
public final class Nisbah {

    private final BigDecimal bagianBank;
    private final BigDecimal bagianNasabah;

    /**
     * @throws NisbahTidakValidException jika total bagian != 1.0000
     */
    public Nisbah(BigDecimal bagianBank, BigDecimal bagianNasabah) {
        // TODO TOLERAN-18: validasi total = 1.0000 dan normalisasi scale 4.
        this.bagianBank = Objects.requireNonNull(bagianBank, "bagianBank");
        this.bagianNasabah = Objects.requireNonNull(bagianNasabah, "bagianNasabah");
    }

    /** "3" menghasilkan 0.0300 : 0.9700. */
    public static Nisbah bankPersen(String persenBank) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public Money untukBank(Money dasar) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    /** = dasar − untukBank(dasar), supaya tidak ada selisih pembulatan. */
    public Money untukNasabah(Money dasar) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public BigDecimal getBagianBank() {
        return bagianBank;
    }

    public BigDecimal getBagianNasabah() {
        return bagianNasabah;
    }

    // TODO TOLERAN-18: override equals, hashCode, dan toString (value object dibandingkan berdasarkan nilai).
}
