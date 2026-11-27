package id.syirkahfund.domain.pengajuan;

import java.util.Map;
import java.util.Objects;

/**
 * Penilaian 5C (character, capacity, capital, collateral, condition), masing-masing 1–5 (VR-30).
 * Dikerjakan di TOLERAN-30.
 */
public class Skor5C {

    private final int character;
    private final int capacity;
    private final int capital;
    private final int collateral;
    private final int condition;
    private final Map<String, String> alasan;

    public Skor5C(int character, int capacity, int capital, int collateral, int condition,
                  Map<String, String> alasan) {
        this.character = character;
        this.capacity = capacity;
        this.capital = capital;
        this.collateral = collateral;
        this.condition = condition;
        this.alasan = Map.copyOf(Objects.requireNonNull(alasan, "alasan"));
    }

    public int total() {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    public boolean adaNilaiSatu() {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    public Rekomendasi rekomendasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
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
