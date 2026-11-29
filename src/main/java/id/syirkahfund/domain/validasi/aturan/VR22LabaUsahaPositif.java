package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-22 (L3, ERROR): laba bersih rata-rata usaha (pendapatan − HPP − biaya operasional) &gt; Rp0.
 */
public class VR22LabaUsahaPositif extends AturanDasar<Usaha> {

    public VR22LabaUsahaPositif() {
        super("VR-22", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        Money laba = objek.labaBersihRataRata();
        if (!laba.isNegatif() && !laba.isNol()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "labaBersih", "Laba bersih rata-rata usaha " + laba.format() + " harus lebih dari Rp0.");
    }
}
