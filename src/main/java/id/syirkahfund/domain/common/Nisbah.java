package id.syirkahfund.domain.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Value object nisbah bagi hasil sebagai pecahan (0.0300 = 3%); bagian bank + nasabah = 1.0000.
 * <p>
 * Nisbah adalah porsi dari <b>hasil usaha</b> (pendapatan atau laba), bukan bunga atas pokok,
 * dan tidak pernah berupa nominal tetap (VR-34).
 */
public final class Nisbah {

    private static final int SKALA = 4;
    private static final BigDecimal SATU = BigDecimal.ONE.setScale(SKALA);
    private static final BigDecimal SERATUS = BigDecimal.valueOf(100);

    private final BigDecimal bagianBank;
    private final BigDecimal bagianNasabah;

    /**
     * @throws NisbahTidakValidException jika salah satu bagian di luar 0–1, lebih dari 4 desimal,
     *                                   atau total bagian != 1.0000
     */
    public Nisbah(BigDecimal bagianBank, BigDecimal bagianNasabah) {
        this.bagianBank = normalisasi(Objects.requireNonNull(bagianBank, "bagianBank"), "bank");
        this.bagianNasabah = normalisasi(Objects.requireNonNull(bagianNasabah, "bagianNasabah"), "nasabah");
        BigDecimal total = this.bagianBank.add(this.bagianNasabah);
        if (total.compareTo(SATU) != 0) {
            throw new NisbahTidakValidException("Total nisbah " + persen(total)
                    + " (bank " + persen(this.bagianBank) + " + nasabah " + persen(this.bagianNasabah)
                    + ") harus tepat 100%.");
        }
    }

    /**
     * Membuat nisbah dari persen bagian bank; bagian nasabah = 100% − bank.
     * "3" menghasilkan 0.0300 : 0.9700. Koma desimal ("2,5") juga diterima.
     *
     * @throws NisbahTidakValidException jika teks bukan angka atau di luar 0–100
     */
    public static Nisbah bankPersen(String persenBank) {
        Objects.requireNonNull(persenBank, "persenBank");
        BigDecimal persen;
        try {
            persen = new BigDecimal(persenBank.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new NisbahTidakValidException("Nisbah bank \"" + persenBank + "\" bukan angka persen.");
        }
        BigDecimal bank = persen.divide(SERATUS);
        return new Nisbah(bank, BigDecimal.ONE.subtract(bank));
    }

    /** Bagian bank dari dasar bagi hasil, dibulatkan ke rupiah. */
    public Money untukBank(Money dasar) {
        return Objects.requireNonNull(dasar, "dasar").kali(bagianBank);
    }

    /** = dasar − untukBank(dasar), supaya tidak ada selisih pembulatan. */
    public Money untukNasabah(Money dasar) {
        return dasar.kurang(untukBank(dasar));
    }

    public BigDecimal getBagianBank() {
        return bagianBank;
    }

    public BigDecimal getBagianNasabah() {
        return bagianNasabah;
    }

    private static BigDecimal normalisasi(BigDecimal bagian, String pihak) {
        if (bagian.signum() < 0 || bagian.compareTo(BigDecimal.ONE) > 0) {
            throw new NisbahTidakValidException("Nisbah " + pihak + " " + persen(bagian)
                    + " harus di antara 0% dan 100%.");
        }
        try {
            return bagian.setScale(SKALA, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new NisbahTidakValidException("Nisbah " + pihak + " " + bagian.toPlainString()
                    + " melebihi 4 angka desimal (maksimal 0,01%).");
        }
    }

    private static String persen(BigDecimal pecahan) {
        return pecahan.multiply(SERATUS).stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Nisbah lain
                && bagianBank.equals(lain.bagianBank)
                && bagianNasabah.equals(lain.bagianNasabah);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bagianBank, bagianNasabah);
    }

    /** Mis. "3:97" atau "2,5:97,5" (bank:nasabah dalam persen). */
    @Override
    public String toString() {
        return persen(bagianBank).replace("%", "") + ":" + persen(bagianNasabah).replace("%", "");
    }
}
