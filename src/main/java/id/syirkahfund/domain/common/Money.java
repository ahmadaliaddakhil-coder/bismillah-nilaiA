package id.syirkahfund.domain.common;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object uang dalam rupiah utuh (BigDecimal scale 0, RoundingMode.HALF_UP); immutable.
 * Dikerjakan di TOLERAN-18.
 */
public final class Money implements Comparable<Money> {

    /** Nol rupiah. */
    public static final Money NOL = new Money(BigDecimal.ZERO);

    private final BigDecimal nilai;

    private Money(BigDecimal nilai) {
        // TODO TOLERAN-18: normalisasi ke scale 0 dengan RoundingMode.HALF_UP.
        this.nilai = Objects.requireNonNull(nilai, "nilai");
    }

    public static Money of(long rupiah) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public static Money of(BigDecimal nilai) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public Money tambah(Money lain) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public Money kurang(Money lain) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    /** Mengalikan dengan faktor; hasil dibulatkan ke rupiah. */
    public Money kali(BigDecimal faktor) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    /** Pecahan scale 4 terhadap pembagi, mis. 0.4053. */
    public BigDecimal rasioTerhadap(Money pembagi) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public boolean isNegatif() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public boolean isNol() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public BigDecimal getNilai() {
        return nilai;
    }

    /** Format tampilan, mis. "Rp1.500.000". */
    public String format() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    @Override
    public int compareTo(Money lain) {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    // TODO TOLERAN-18: override equals, hashCode, dan toString (value object dibandingkan berdasarkan nilai).
}
