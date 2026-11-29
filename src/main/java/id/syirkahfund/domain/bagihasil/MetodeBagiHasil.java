package id.syirkahfund.domain.bagihasil;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;

/**
 * Strategi (Strategy pattern) penentuan dasar bagi hasil dari realisasi laporan usaha (bukan proyeksi, bukan
 * bunga). Kelas Pembiayaan memakai strategi ini tanpa perlu tahu metode mana yang dipilih.
 */
public interface MetodeBagiHasil {

    /** Dasar yang dikalikan nisbah: pendapatan (revenue sharing) atau laba minimal 0 (profit-loss sharing). */
    Money hitungDasar(LaporanUsaha laporan);

    String getNama();
}
