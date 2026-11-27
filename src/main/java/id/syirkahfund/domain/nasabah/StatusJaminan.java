package id.syirkahfund.domain.nasabah;

/**
 * Status pengikatan jaminan; eksekusi hanya setelah komite memutuskan nasabah lalai (VR-36).
 * Dikerjakan di TOLERAN-25.
 */
public enum StatusJaminan {
    DIIKAT,
    DILEPAS,
    DIEKSEKUSI
}
