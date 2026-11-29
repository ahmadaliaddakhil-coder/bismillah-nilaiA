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
 * VR-27 (L3, ERROR): NPWP wajib jika plafon &gt; Rp50.000.000.
 */
public class VR27NpwpWajib extends AturanDasar<Pengajuan> {

    public VR27NpwpWajib() {
        super("VR-27", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        String npwp = objek.getNasabah().getNpwp();
        if (objek.getPlafonDiminta().compareTo(k.getBatasWajibNpwp()) <= 0 || (npwp != null && !npwp.isBlank())) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "npwp", "NPWP wajib untuk plafon " + objek.getPlafonDiminta().format() + " (di atas "
                + k.getBatasWajibNpwp().format() + ").");
    }
}
