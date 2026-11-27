package id.syirkahfund.domain.bagihasil;

/**
 * Pilihan metode bagi hasil yang disimpan di analisis/akad; membuat strategi MetodeBagiHasil yang sesuai.
 * Dikerjakan di TOLERAN-19.
 */
public enum JenisMetodeBagiHasil {
    REVENUE_SHARING,
    PROFIT_LOSS_SHARING;

    public MetodeBagiHasil buatStrategi() {
        throw new UnsupportedOperationException("TODO TOLERAN-19");
    }
}
