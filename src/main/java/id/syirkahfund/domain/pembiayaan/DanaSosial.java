package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.util.ArrayList;
import java.util.List;

/**
 * Penampung dana ta'zir (denda nasabah mampu-menunda); bukan pendapatan bank (VR-37).
 */
public class DanaSosial {

    private Money saldo;
    private final List<String> riwayat = new ArrayList<>();

    public DanaSosial() {
        this.saldo = Money.NOL;
    }

    /** Menambah saldo dari ta'zir; sumber dicatat untuk transparansi penyaluran. */
    public void terima(Money jumlah, String sumber) {
        if (jumlah.isNegatif()) {
            throw new IllegalArgumentException("Dana sosial tidak boleh menerima nominal negatif.");
        }
        saldo = saldo.tambah(jumlah);
        riwayat.add(sumber + ": " + jumlah.format());
    }

    public List<String> getRiwayat() {
        return java.util.List.copyOf(riwayat);
    }

    public Money getSaldo() {
        return saldo;
    }
}
