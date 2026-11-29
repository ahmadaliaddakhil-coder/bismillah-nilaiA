package id.syirkahfund.domain.common;

import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Value object nomor HP Indonesia: diawali 08 atau +628, 10–13 digit dalam bentuk lokal (08…).
 * <p>
 * Disimpan dalam bentuk lokal tanpa spasi/tanda hubung, sehingga "+62 812-3456-7890" sama dengan
 * "081234567890".
 */
public final class NomorTelepon {

    private static final int DIGIT_MIN = 10;
    private static final int DIGIT_MAKS = 13;

    private final String nilai;

    /**
     * @throws ValidasiGagalException berisi pelanggaran VR-03 jika tidak diawali 08/+628 atau jumlah digit
     *                                di luar 10–13
     */
    public NomorTelepon(String nilai) {
        Objects.requireNonNull(nilai, "nilai");
        periksaFormat(nilai).ifPresent(pesan -> {
            throw new ValidasiGagalException(new HasilValidasi(List.of(new Pelanggaran(
                    "VR-03", LevelValidasi.L1_FORMAT, TingkatKeparahan.ERROR, "telepon", pesan))));
        });
        this.nilai = keLokal(nilai);
    }

    /**
     * Pemeriksaan format VR-03 tanpa membuat objek.
     *
     * @return pesan kesalahan, atau kosong jika format sah
     */
    public static Optional<String> periksaFormat(String nilai) {
        String lokal = keLokal(nilai == null ? "" : nilai);
        if (!lokal.matches("08\\d{" + (DIGIT_MIN - 2) + "," + (DIGIT_MAKS - 2) + "}")) {
            return Optional.of("Nomor HP \"" + nilai + "\" harus diawali 08 atau +628 dan berisi " + DIGIT_MIN
                    + "–" + DIGIT_MAKS + " digit.");
        }
        return Optional.empty();
    }

    private static String keLokal(String nilai) {
        String bersih = nilai.trim().replaceAll("[\\s-]", "");
        return bersih.startsWith("+628") ? "0" + bersih.substring(3) : bersih;
    }

    /** Bentuk +628xxxxxxxx. */
    public String formatInternasional() {
        return "+62" + nilai.substring(1);
    }

    /** Bentuk lokal 08xxxxxxxx. */
    public String getNilai() {
        return nilai;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof NomorTelepon lain && nilai.equals(lain.nilai);
    }

    @Override
    public int hashCode() {
        return nilai.hashCode();
    }

    @Override
    public String toString() {
        return nilai;
    }
}
