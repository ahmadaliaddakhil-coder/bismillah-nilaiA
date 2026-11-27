package id.syirkahfund.domain.pengajuan;

/**
 * Tujuan penggunaan dana; hanya tujuan produktif yang boleh dibiayai (VR-33).
 * Dikerjakan di TOLERAN-29.
 */
public enum TujuanPenggunaan {
    STOK_BARANG(true),
    BAHAN_BAKU(true),
    PERALATAN_USAHA(true),
    RENOVASI_TEMPAT_USAHA(true),
    MODAL_PROYEK(true),
    KONSUMTIF(false),
    PELUNASAN_UTANG(false);

    private final boolean produktif;

    TujuanPenggunaan(boolean produktif) {
        this.produktif = produktif;
    }

    public boolean isProduktif() {
        return produktif;
    }
}
