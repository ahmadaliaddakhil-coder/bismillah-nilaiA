package id.syirkahfund.domain.pengajuan;

import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Penilaian 5C (character, capacity, capital, collateral, condition), masing-masing 1–5 (VR-30).
 * Total ≥ 18 tanpa nilai 1 → LAYAK; 15–17 → LAYAK_DENGAN_CATATAN; &lt; 15 atau ada nilai 1 → TIDAK_LAYAK.
 */
public class Skor5C {

    public static final int NILAI_MIN = 1;
    public static final int NILAI_MAKS = 5;
    /** Total minimal untuk LAYAK (VR-30). */
    public static final int TOTAL_LAYAK = 18;
    /** Total minimal untuk LAYAK_DENGAN_CATATAN (VR-30). */
    public static final int TOTAL_DENGAN_CATATAN = 15;

    private final int character;
    private final int capacity;
    private final int capital;
    private final int collateral;
    private final int condition;
    private final Map<String, String> alasan;

    /**
     * @param alasan alasan per aspek, kunci "character", "capacity", "capital", "collateral", "condition"
     * @throws IllegalArgumentException jika ada nilai di luar 1–5
     */
    public Skor5C(int character, int capacity, int capital, int collateral, int condition,
                  Map<String, String> alasan) {
        this.character = periksa("character", character);
        this.capacity = periksa("capacity", capacity);
        this.capital = periksa("capital", capital);
        this.collateral = periksa("collateral", collateral);
        this.condition = periksa("condition", condition);
        this.alasan = Map.copyOf(Objects.requireNonNull(alasan, "alasan"));
    }

    private static int periksa(String aspek, int nilai) {
        if (nilai < NILAI_MIN || nilai > NILAI_MAKS) {
            throw new IllegalArgumentException("Skor " + aspek + " " + nilai + " harus " + NILAI_MIN + "–"
                    + NILAI_MAKS + ".");
        }
        return nilai;
    }

    private IntStream semua() {
        return IntStream.of(character, capacity, capital, collateral, condition);
    }

    public int total() {
        return semua().sum();
    }

    public boolean adaNilaiSatu() {
        return semua().anyMatch(n -> n == NILAI_MIN);
    }

    public Rekomendasi rekomendasi() {
        if (adaNilaiSatu() || total() < TOTAL_DENGAN_CATATAN) {
            return Rekomendasi.TIDAK_LAYAK;
        }
        return total() >= TOTAL_LAYAK ? Rekomendasi.LAYAK : Rekomendasi.LAYAK_DENGAN_CATATAN;
    }

    public int getCharacter() {
        return character;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getCapital() {
        return capital;
    }

    public int getCollateral() {
        return collateral;
    }

    public int getCondition() {
        return condition;
    }

    public Map<String, String> getAlasan() {
        return alasan;
    }
}
