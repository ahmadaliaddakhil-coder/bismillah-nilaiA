package id.syirkahfund.domain.common;

import id.syirkahfund.domain.pengguna.JenisKelamin;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Value object Nomor Induk Kependudukan 16 digit beserta informasi yang tersirat di dalamnya.
 * Dikerjakan di TOLERAN-18.
 */
public final class Nik {

    private final String nilai;

    public Nik(String nilai) {
        // TODO TOLERAN-18: validasi bentuk dasar di konstruktor value object.
        this.nilai = Objects.requireNonNull(nilai, "nilai");
    }

    public String kodeWilayah() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public LocalDate tanggalLahirTersirat() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public JenisKelamin jenisKelaminTersirat() {
        throw new UnsupportedOperationException("TODO TOLERAN-18");
    }

    public String getNilai() {
        return nilai;
    }

    // TODO TOLERAN-18: override equals, hashCode, dan toString (value object dibandingkan berdasarkan nilai).
}
