package id.syirkahfund.domain.pembiayaan;

/**
 * Status pembiayaan setelah pencairan (AKTIF, BERMASALAH, LUNAS, MACET); berubah hanya lewat method transisi.
 * Dikerjakan di TOLERAN-20.
 */
public enum StatusPembiayaan {
    AKTIF,
    BERMASALAH,
    LUNAS,
    MACET;

    public boolean bisaPindahKe(StatusPembiayaan tujuan) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }
}
