package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;

/**
 * Revenue sharing (default): dasar bagi hasil = pendapatan pada laporan usaha.
 * Dikerjakan di TOLERAN-19.
 */
public class RevenueSharing implements MetodeBagiHasil {

    @Override
    public Money hitungDasar(LaporanUsaha laporan) {
        throw new UnsupportedOperationException("TODO TOLERAN-19");
    }

    @Override
    public String getNama() {
        return "Revenue Sharing";
    }
}
