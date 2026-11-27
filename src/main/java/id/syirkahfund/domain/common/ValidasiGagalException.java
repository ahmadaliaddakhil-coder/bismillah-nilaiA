package id.syirkahfund.domain.common;

import id.syirkahfund.domain.validasi.HasilValidasi;

import java.util.Objects;

/**
 * Dilempar service penghasil objek bila validasi berisi ERROR; membawa HasilValidasi untuk ditampilkan UI.
 * Dikerjakan di TOLERAN-17.
 */
public class ValidasiGagalException extends DomainException {

    private final HasilValidasi hasil;

    public ValidasiGagalException(HasilValidasi hasil) {
        super("Validasi gagal: terdapat pelanggaran ERROR.");
        this.hasil = Objects.requireNonNull(hasil, "hasil");
    }

    public HasilValidasi getHasil() {
        return hasil;
    }
}
