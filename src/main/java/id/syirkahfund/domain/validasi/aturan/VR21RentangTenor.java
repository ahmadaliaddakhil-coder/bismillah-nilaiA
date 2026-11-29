package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-21 (L3, ERROR): tenor dalam rentang produk (mudharabah 6–24 bulan, musyarakah 6–36 bulan).
 */
public class VR21RentangTenor extends AturanDasar<Pengajuan> {

    public VR21RentangTenor() {
        super("VR-21", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        int tenor = objek.getTenorBulan();
        if (tenor >= k.getTenorMin() && tenor <= k.getTenorMaks()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "tenorBulan", "Tenor " + tenor + " bulan di luar rentang " + objek.getJenisAkad() + " "
                + k.getTenorMin() + "–" + k.getTenorMaks() + " bulan.");
    }
}
