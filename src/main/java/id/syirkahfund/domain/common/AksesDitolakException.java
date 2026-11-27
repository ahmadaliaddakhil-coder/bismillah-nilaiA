package id.syirkahfund.domain.common;

/**
 * Peran pengguna tidak boleh melakukan aksi ini.
 * Dikerjakan di TOLERAN-17.
 */
public class AksesDitolakException extends DomainException {

    public AksesDitolakException(String pesan) {
        super(pesan);
    }
}
