package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * VR-44 (L6, WARNING): pendapatan turun lebih dari 50% dibanding rata-rata (maksimal) 3 laporan terakhir.
 * Lulus jika belum ada laporan sebelumnya.
 */
public class VR44PenurunanPendapatan extends AturanDasar<LaporanPembiayaan> {

    public VR44PenurunanPendapatan() {
        super("VR-44", LevelValidasi.L6_PEMANTAUAN);
    }

    @Override
    public List<Pelanggaran> periksa(LaporanPembiayaan objek, KonteksValidasi konteks) {
        KebijakanProduk k = KebijakanProduk.umum();
        List<LaporanUsaha> lama = objek.pembiayaan().getDaftarLaporan();
        if (lama.isEmpty()) {
            return lulus();
        }
        List<LaporanUsaha> acuan = lama.subList(Math.max(0, lama.size() - k.getBulanRataRataPendapatan()), lama.size());
        Money total = acuan.stream().map(LaporanUsaha::getPendapatan).reduce(Money.NOL, Money::tambah);
        Money rataRata = Money.of(total.getNilai().divide(BigDecimal.valueOf(acuan.size()), 0, RoundingMode.HALF_UP));
        Money batas = rataRata.kali(BigDecimal.ONE.subtract(k.getBatasPenurunanPendapatan()));
        Money pendapatan = objek.laporan().getPendapatan();
        if (pendapatan.compareTo(batas) >= 0) {
            return lulus();
        }
        return gagal(TingkatKeparahan.WARNING, "pendapatan", "Pendapatan " + pendapatan.format() + " turun lebih dari "
                + persen(k.getBatasPenurunanPendapatan()) + " dari rata-rata " + acuan.size() + " bulan "
                + rataRata.format() + ".");
    }
}
