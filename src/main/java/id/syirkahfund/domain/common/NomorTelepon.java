package id.syirkahfund.domain.common;

import java.util.Objects;

/**
 * Value object nomor HP Indonesia (diawali 08 atau +628).
 * Dikerjakan di TOLERAN-18.
 */
public final class NomorTelepon {

    private final String nilai;

    public NomorTelepon(String nilai) {
        // TODO TOLERAN-18: validasi bentuk dasar di konstruktor value object.
        this.nilai = Objects.requireNonNull(nilai, "nilai");
    }

    /** Bentuk +628xxxxxxxx. */
    public String formatInternasional() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public String getNilai() {
        return nilai;
    }

    // TODO TOLERAN-18: override equals, hashCode, dan toString (value object dibandingkan berdasarkan nilai).
}
