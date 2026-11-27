package id.syirkahfund.domain.nasabah;

/**
 * Kategori usaha beserta status kehalalannya; usaha tidak halal ditolak otomatis (VR-32).
 * Dikerjakan di TOLERAN-25.
 */
public enum KategoriUsaha {
    PERDAGANGAN(true),
    KULINER(true),
    JASA(true),
    PRODUKSI(true),
    PERTANIAN(true),
    MINUMAN_KERAS(false),
    PERJUDIAN(false),
    PRODUK_BABI(false),
    RENTENIR(false);

    private final boolean halal;

    KategoriUsaha(boolean halal) {
        this.halal = halal;
    }

    public boolean isHalal() {
        return halal;
    }
}
