package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.SetoranPembiayaan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-37 (L4, ERROR): ta'zir hanya untuk nasabah yang ditandai mampu tetapi menunda; dananya masuk Dana Sosial,
 * bukan pendapatan bank.
 */
public class VR37Tazir extends AturanDasar<SetoranPembiayaan> {

    public VR37Tazir() {
        super("VR-37", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(SetoranPembiayaan objek, KonteksValidasi konteks) {
        Money tazir = objek.setoran().getTazir();
        if (tazir.isNol() || objek.pembiayaan().isMampuMenunda()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "tazir", "Ta'zir " + tazir.format() + " hanya boleh dikenakan pada nasabah yang ditandai "
                + "mampu tetapi menunda.");
    }
}
