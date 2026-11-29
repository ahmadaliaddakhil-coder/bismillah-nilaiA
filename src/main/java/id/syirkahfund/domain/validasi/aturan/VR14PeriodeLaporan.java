package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * VR-14 (L2, ERROR): periode laporan = bulan setelah laporan terakhir (laporan pertama = bulan akad sah)
 * dan tidak di masa depan.
 */
public class VR14PeriodeLaporan extends AturanDasar<LaporanPembiayaan> {

    public VR14PeriodeLaporan() {
        super("VR-14", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(LaporanPembiayaan objek, KonteksValidasi konteks) {
        YearMonth periode = objek.laporan().getPeriode();
        YearMonth bulanIni = YearMonth.from(konteks.tanggal());
        List<Pelanggaran> hasil = new ArrayList<>();
        if (periode.isAfter(bulanIni)) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "periode", "Periode laporan " + periode + " tidak boleh di masa depan (bulan ini "
                    + bulanIni + ")."));
        }
        Pembiayaan p = objek.pembiayaan();
        YearMonth seharusnya = p.periodeLaporanTerakhir()
                .map(terakhir -> terakhir.plusMonths(1))
                .orElse(YearMonth.from(p.getAkad().getTanggalTtd()));
        if (!periode.equals(seharusnya)) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "periode", "Periode laporan " + periode + " tidak berurutan; laporan berikutnya harus "
                    + "periode " + seharusnya + "."));
        }
        return hasil;
    }
}
