package id.syirkahfund.domain.validasi;

/**
 * Enam level validasi bertingkat, dijalankan berurutan L1 → L6.
 * Dikerjakan di TOLERAN-22.
 */
public enum LevelValidasi {
    L1_FORMAT,
    L2_KONSISTENSI,
    L3_KELAYAKAN,
    L4_SYARIAH,
    L5_OTORISASI,
    L6_PEMANTAUAN
}
