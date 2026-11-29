package id.syirkahfund.domain.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value object uang dalam rupiah utuh (BigDecimal scale 0, RoundingMode.HALF_UP); immutable.
 * <p>
 * Nilai negatif boleh ada sebagai hasil hitung (mis. selisih atau rugi); aturan "uang ≥ 0"
 * untuk input diperiksa oleh VR-07 di pipeline validasi, bukan di sini.
 */
public final class Money implements Comparable<Money> {

    private static final RoundingMode PEMBULATAN = RoundingMode.HALF_UP;
    private static final int SKALA_RASIO = 4;

    /** Nol rupiah. */
    public static final Money NOL = new Money(BigDecimal.ZERO);

    private final BigDecimal nilai;

    private Money(BigDecimal nilai) {
        this.nilai = Objects.requireNonNull(nilai, "nilai").setScale(0, PEMBULATAN);
    }

    public static Money of(long rupiah) {
        return new Money(BigDecimal.valueOf(rupiah));
    }

    /** Nilai pecahan dibulatkan HALF_UP ke rupiah utuh. */
    public static Money of(BigDecimal nilai) {
        return new Money(nilai);
    }

    public Money tambah(Money lain) {
        return new Money(nilai.add(Objects.requireNonNull(lain, "lain").nilai));
    }

    public Money kurang(Money lain) {
        return new Money(nilai.subtract(Objects.requireNonNull(lain, "lain").nilai));
    }

    /** Mengalikan dengan faktor; hasil dibulatkan HALF_UP ke rupiah. */
    public Money kali(BigDecimal faktor) {
        return new Money(nilai.multiply(Objects.requireNonNull(faktor, "faktor")));
    }

    /**
     * Pecahan scale 4 (HALF_UP) terhadap pembagi, mis. 3.850.000 / 9.500.000 = 0.4053.
     *
     * @throws IllegalArgumentException jika pembagi nol
     */
    public BigDecimal rasioTerhadap(Money pembagi) {
        Objects.requireNonNull(pembagi, "pembagi");
        if (pembagi.isNol()) {
            throw new IllegalArgumentException("Pembagi rasio tidak boleh Rp0.");
        }
        return nilai.divide(pembagi.nilai, SKALA_RASIO, PEMBULATAN);
    }

    public boolean isNegatif() {
        return nilai.signum() < 0;
    }

    public boolean isNol() {
        return nilai.signum() == 0;
    }

    public BigDecimal getNilai() {
        return nilai;
    }

    /** Format tampilan dengan titik pemisah ribuan, mis. "Rp1.500.000" atau "-Rp250.000". */
    public String format() {
        String angka = nilai.abs().toPlainString();
        StringBuilder sb = new StringBuilder();
        int panjang = angka.length();
        for (int i = 0; i < panjang; i++) {
            if (i > 0 && (panjang - i) % 3 == 0) {
                sb.append('.');
            }
            sb.append(angka.charAt(i));
        }
        return (isNegatif() ? "-Rp" : "Rp") + sb;
    }

    @Override
    public int compareTo(Money lain) {
        return nilai.compareTo(lain.nilai);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Money lain && nilai.compareTo(lain.nilai) == 0;
    }

    @Override
    public int hashCode() {
        return nilai.hashCode();
    }

    @Override
    public String toString() {
        return format();
    }
}
