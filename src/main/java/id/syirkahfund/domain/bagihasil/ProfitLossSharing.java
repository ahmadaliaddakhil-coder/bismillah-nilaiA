package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;

/**
 * Profit-loss sharing: dasar bagi hasil = laba (pendapatan − HPP − biaya operasional), minimal 0.
 * Bulan rugi menghasilkan bagi hasil 0; kerugiannya diproses lewat {@code Pembiayaan.tanggungKerugian}.
 */
public class ProfitLossSharing implements MetodeBagiHasil {

    @Override
    public Money hitungDasar(LaporanUsaha laporan) {
        Money laba = laporan.laba();
        return laba.isNegatif() ? Money.NOL : laba;
    }

    @Override
    public String getNama() {
        return "Profit-Loss Sharing";
    }
}
