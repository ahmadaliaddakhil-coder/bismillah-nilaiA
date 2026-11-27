package id.syirkahfund.domain.common;

/**
 * Perpindahan status tidak sah menurut state machine.
 * Dikerjakan di TOLERAN-17.
 */
public class TransisiStatusTidakSahException extends DomainException {

    public TransisiStatusTidakSahException(String pesan) {
        super(pesan);
    }
}
