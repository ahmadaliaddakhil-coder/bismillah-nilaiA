package id.syirkahfund.domain.common;

/**
 * Akar semua exception aturan bisnis domain; UI menangkapnya lalu menampilkan Alert.
 * Dikerjakan di TOLERAN-17.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String pesan) {
        super(pesan);
    }
}
