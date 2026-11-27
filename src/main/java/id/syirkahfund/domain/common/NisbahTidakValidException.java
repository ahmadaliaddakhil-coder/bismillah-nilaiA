package id.syirkahfund.domain.common;

/**
 * Nisbah tidak valid (total bagian bank + nasabah harus 100%).
 * Dikerjakan di TOLERAN-17.
 */
public class NisbahTidakValidException extends DomainException {

    public NisbahTidakValidException(String pesan) {
        super(pesan);
    }
}
