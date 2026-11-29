package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.util.Objects;

/**
 * Subjek validasi pencatatan kerugian (VR-36): rugi pada pembiayaan dan apakah nasabah diputuskan lalai.
 *
 * @param pembiayaan   pembiayaan yang merugi
 * @param rugi         nilai rugi periode itu
 * @param nasabahLalai true hanya jika komite memutuskan nasabah lalai/melanggar akad
 */
public record KasusKerugian(Pembiayaan pembiayaan, Money rugi, boolean nasabahLalai) {
    public KasusKerugian {
        Objects.requireNonNull(pembiayaan, "pembiayaan");
        Objects.requireNonNull(rugi, "rugi");
    }
}
