package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

/**
 * Penampung dana ta'zir (denda nasabah mampu-menunda); bukan pendapatan bank (VR-37). Opsional.
 * Dikerjakan di TOLERAN-55.
 */
public class DanaSosial {

    private Money saldo;

    public DanaSosial() {
        this.saldo = Money.NOL;
    }

    public void terima(Money jumlah, String sumber) {
        throw new UnsupportedOperationException("TODO TOLERAN-55");
    }

    public Money getSaldo() {
        return saldo;
    }
}
