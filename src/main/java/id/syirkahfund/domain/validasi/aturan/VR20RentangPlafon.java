package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-20 (L3, ERROR): plafon dalam rentang produk (mudharabah Rp5 jt–Rp250 jt, musyarakah Rp10 jt–Rp500 jt).
 */
public class VR20RentangPlafon extends AturanDasar<Pengajuan> {

    public VR20RentangPlafon() {
        super("VR-20", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        Money plafon = objek.getPlafonDiminta();
        if (plafon.compareTo(k.getPlafonMin()) >= 0 && plafon.compareTo(k.getPlafonMaks()) <= 0) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "plafon", "Plafon " + plafon.format() + " di luar rentang " + objek.getJenisAkad() + " "
                + k.getPlafonMin().format() + "–" + k.getPlafonMaks().format() + ".");
    }
}
