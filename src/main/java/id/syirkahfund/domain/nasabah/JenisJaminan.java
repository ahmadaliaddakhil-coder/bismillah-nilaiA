package id.syirkahfund.domain.nasabah;

import java.math.BigDecimal;

/**
 * Jenis jaminan beserta faktor likuidasi untuk menghitung nilai likuidasi (coverage, VR-25).
 * Dikerjakan di TOLERAN-25.
 */
public enum JenisJaminan {
    SHM(new BigDecimal("0.75")),
    SHGB(new BigDecimal("0.70")),
    BPKB_MOBIL(new BigDecimal("0.60")),
    BPKB_MOTOR(new BigDecimal("0.50")),
    DEPOSITO_SYARIAH(new BigDecimal("0.90")),
    LAINNYA(new BigDecimal("0.40"));

    private final BigDecimal faktorLikuidasi;

    JenisJaminan(BigDecimal faktorLikuidasi) {
        this.faktorLikuidasi = faktorLikuidasi;
    }

    public BigDecimal getFaktorLikuidasi() {
        return faktorLikuidasi;
    }
}
