package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;

/**
 * Profit-loss sharing: dasar bagi hasil = laba (pendapatan − HPP − biaya operasional), minimal 0.
 * Dikerjakan di TOLERAN-19.
 */
public class ProfitLossSharing implements MetodeBagiHasil {

    @Override
    public Money hitungDasar(LaporanUsaha laporan) {
        throw new UnsupportedOperationException("TODO TOLERAN-19");
    }

    @Override
    public String getNama() {
        return "Profit-Loss Sharing";
    }
}
