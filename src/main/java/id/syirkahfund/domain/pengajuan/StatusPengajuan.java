package id.syirkahfund.domain.pengajuan;

/**
 * Status siklus pengajuan (state machine AGENTS.md bagian 5); perubahan hanya lewat method transisi Pengajuan.
 * <pre>
 * DRAFT        → DIAJUKAN, DIBATALKAN
 * DIAJUKAN     → DIVERIFIKASI, DRAFT (data tidak lengkap), DITOLAK (screening syariah), DIBATALKAN
 * DIVERIFIKASI → DIANALISIS
 * DIANALISIS   → DISETUJUI, DITOLAK, DRAFT (revisi)
 * DISETUJUI    → AKAD_DITANDATANGANI
 * </pre>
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
        return switch (this) {
            case DRAFT -> tujuan == DIAJUKAN || tujuan == DIBATALKAN;
            case DIAJUKAN -> tujuan == DIVERIFIKASI || tujuan == DRAFT || tujuan == DITOLAK || tujuan == DIBATALKAN;
            case DIVERIFIKASI -> tujuan == DIANALISIS;
            case DIANALISIS -> tujuan == DISETUJUI || tujuan == DITOLAK || tujuan == DRAFT;
            case DISETUJUI -> tujuan == AKAD_DITANDATANGANI;
            case AKAD_DITANDATANGANI, DITOLAK, DIBATALKAN -> false;
        };
    }

    /** DITOLAK, DIBATALKAN, AKAD_DITANDATANGANI. */
    public boolean isAkhir() {
        return this == DITOLAK || this == DIBATALKAN || this == AKAD_DITANDATANGANI;
    }
}
