package id.syirkahfund.domain.bagihasil;

/**
 * Pilihan metode bagi hasil yang disimpan di analisis/akad; membuat strategi MetodeBagiHasil yang sesuai.
 */
public enum JenisMetodeBagiHasil {
    REVENUE_SHARING,
    PROFIT_LOSS_SHARING;

    public MetodeBagiHasil buatStrategi() {
        return switch (this) {
            case REVENUE_SHARING -> new RevenueSharing();
            case PROFIT_LOSS_SHARING -> new ProfitLossSharing();
        };
    }
}
