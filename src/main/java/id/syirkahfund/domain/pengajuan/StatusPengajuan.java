package id.syirkahfund.domain.pengajuan;

/**
 * Status siklus pengajuan (state machine AGENTS.md bagian 5); perubahan hanya lewat method transisi Pengajuan.
 * Dikerjakan di TOLERAN-29.
 */
public enum StatusPengajuan {
    DRAFT,
    DIAJUKAN,
    DIVERIFIKASI,
    DIANALISIS,
    DISETUJUI,
    AKAD_DITANDATANGANI,
    DITOLAK,
    DIBATALKAN;

    public boolean bisaPindahKe(StatusPengajuan tujuan) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    /** DITOLAK, DIBATALKAN, AKAD_DITANDATANGANI. */
    public boolean isAkhir() {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }
}
