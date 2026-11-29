package id.syirkahfund.domain.pembiayaan;

/**
 * Kolektibilitas berdasarkan hari tunggakan setoran tertua; Kol ≥ 2 menjadikan pembiayaan BERMASALAH (VR-45).
 */
public enum Kolektibilitas {
    LANCAR(1),
    DALAM_PERHATIAN_KHUSUS(2),
    KURANG_LANCAR(3),
    DIRAGUKAN(4),
    MACET(5);

    private final int kode;

    Kolektibilitas(int kode) {
        this.kode = kode;
    }

    public int getKode() {
        return kode;
    }

    /** 0 → Kol 1; 1–90 → Kol 2; 91–120 → Kol 3; 121–180 → Kol 4; > 180 → Kol 5. */
    public static Kolektibilitas dariHariTunggakan(int hari) {
        if (hari < 0) {
            throw new IllegalArgumentException("Hari tunggakan tidak boleh negatif: " + hari);
        }
        if (hari == 0) {
            return LANCAR;
        }
        if (hari <= 90) {
            return DALAM_PERHATIAN_KHUSUS;
        }
        if (hari <= 120) {
            return KURANG_LANCAR;
        }
        return hari <= 180 ? DIRAGUKAN : MACET;
    }

    /** Kol ≥ 2 menjadikan pembiayaan BERMASALAH (VR-45). */
    public boolean isBermasalah() {
        return kode >= DALAM_PERHATIAN_KHUSUS.kode;
    }
}
