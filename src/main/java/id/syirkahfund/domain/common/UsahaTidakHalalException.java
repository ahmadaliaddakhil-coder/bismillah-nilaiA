package id.syirkahfund.domain.common;

/**
 * Kategori usaha tidak halal sehingga tidak dapat dibiayai.
 * Dikerjakan di TOLERAN-17.
 */
public class UsahaTidakHalalException extends DomainException {

    public UsahaTidakHalalException(String pesan) {
        super(pesan);
    }
}
