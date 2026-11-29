package id.syirkahfund.domain.pembiayaan;

import java.util.Objects;

/**
 * Subjek validasi setoran (VR-37): setoran yang dibayar beserta pembiayaan tujuannya.
 *
 * @param pembiayaan pembiayaan yang dibayar
 * @param setoran    setoran nasabah
 */
public record SetoranPembiayaan(Pembiayaan pembiayaan, Setoran setoran) {
    public SetoranPembiayaan {
        Objects.requireNonNull(pembiayaan, "pembiayaan");
        Objects.requireNonNull(setoran, "setoran");
    }
}
