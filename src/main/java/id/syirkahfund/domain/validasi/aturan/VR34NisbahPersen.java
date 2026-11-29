package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * VR-34 (L4, ERROR): nisbah usulan AO dan nisbah final komite berupa persen dengan total bank + nasabah = 100%.
 * Konstruktor {@link Nisbah} sudah menolak nisbah tidak sah; aturan ini menjaga data yang sampai ke akad.
 */
public class VR34NisbahPersen extends AturanDasar<Pengajuan> {

    private void periksaTotal(Nisbah nisbah, String field, List<Pelanggaran> hasil) {
        if (nisbah == null) {
            return;
        }
        BigDecimal total = nisbah.getBagianBank().add(nisbah.getBagianNasabah());
        if (total.compareTo(BigDecimal.ONE) != 0) {
            hasil.add(langgar(TingkatKeparahan.ERROR, field, "Total nisbah " + persen(total) + " harus 100%."));
        }
    }

    public VR34NisbahPersen() {
        super("VR-34", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        if (objek.getAnalisis() != null) {
            periksaTotal(objek.getAnalisis().getNisbahUsulan(), "nisbahUsulan", hasil);
        }
        objek.keputusanFinal().map(k -> k.getNisbahFinal())
                .ifPresent(n -> periksaTotal(n, "nisbahFinal", hasil));
        return hasil;
    }
}
