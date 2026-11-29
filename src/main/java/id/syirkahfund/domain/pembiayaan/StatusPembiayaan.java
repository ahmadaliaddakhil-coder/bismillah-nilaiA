package id.syirkahfund.domain.pembiayaan;

/**
 * Status pembiayaan setelah pencairan (AKTIF, BERMASALAH, LUNAS, MACET); berubah hanya lewat method transisi.
 * <pre>
 * AKTIF      → BERMASALAH, LUNAS
 * BERMASALAH → AKTIF (tunggakan lunas), MACET (Kol 5 + keputusan komite), LUNAS (pelunasan penuh)
 * LUNAS, MACET: status akhir
 * </pre>
 */
public enum StatusPembiayaan {
    AKTIF,
    BERMASALAH,
    LUNAS,
    MACET;

    public boolean bisaPindahKe(StatusPembiayaan tujuan) {
        return switch (this) {
            case AKTIF -> tujuan == BERMASALAH || tujuan == LUNAS;
            case BERMASALAH -> tujuan == AKTIF || tujuan == MACET || tujuan == LUNAS;
            case LUNAS, MACET -> false;
        };
    }
}
