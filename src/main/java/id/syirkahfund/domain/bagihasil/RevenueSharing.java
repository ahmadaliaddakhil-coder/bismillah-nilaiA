package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;

/**
 * Revenue sharing (default): dasar bagi hasil = pendapatan pada laporan usaha (realisasi, bukan proyeksi).
 */
public class RevenueSharing implements MetodeBagiHasil {

    @Override
    public Money hitungDasar(LaporanUsaha laporan) {
        return laporan.getPendapatan();
    }

    @Override
    public String getNama() {
        return "Revenue Sharing";
    }
}
