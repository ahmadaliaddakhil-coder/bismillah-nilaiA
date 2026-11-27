package id.syirkahfund.domain.pembiayaan;

/**
 * Kolektibilitas berdasarkan hari tunggakan setoran tertua; Kol ≥ 2 menjadikan pembiayaan BERMASALAH (VR-45).
 * Dikerjakan di TOLERAN-50.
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
        throw new UnsupportedOperationException("TODO TOLERAN-50");
    }
}
