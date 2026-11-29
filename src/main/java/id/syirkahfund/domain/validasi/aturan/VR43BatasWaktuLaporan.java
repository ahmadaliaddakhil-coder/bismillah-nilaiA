package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.LocalDate;
import java.util.List;

/**
 * VR-43 (L6, WARNING): laporan usaha dikirim paling lambat tanggal 10 bulan berikutnya.
 */
public class VR43BatasWaktuLaporan extends AturanDasar<LaporanPembiayaan> {

    public VR43BatasWaktuLaporan() {
        super("VR-43", LevelValidasi.L6_PEMANTAUAN);
    }

    @Override
    public List<Pelanggaran> periksa(LaporanPembiayaan objek, KonteksValidasi konteks) {
        int tgl = KebijakanProduk.umum().getTanggalBatasLaporan();
        LocalDate batas = objek.laporan().getPeriode().plusMonths(1).atDay(tgl);
        LocalDate kirim = objek.laporan().getTanggalKirim();
        if (!kirim.isAfter(batas)) {
            return lulus();
        }
        return gagal(TingkatKeparahan.WARNING, "tanggalKirim", "Laporan periode " + objek.laporan().getPeriode() + " dikirim " + kirim
                + ", melewati batas " + batas + ".");
    }
}
