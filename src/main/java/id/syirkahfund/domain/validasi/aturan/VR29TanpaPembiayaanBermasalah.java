package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-29 (L3, ERROR): nasabah tidak sedang memiliki pembiayaan lain berstatus BERMASALAH atau MACET.
 */
public class VR29TanpaPembiayaanBermasalah extends AturanDasar<Nasabah> {

    public VR29TanpaPembiayaanBermasalah() {
        super("VR-29", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        long jumlah = konteks.pembiayaanRepo().cariByNasabah(objek).stream()
                .filter(p -> p.getStatus() == StatusPembiayaan.BERMASALAH || p.getStatus() == StatusPembiayaan.MACET)
                .count();
        if (jumlah == 0) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "nasabah", "Nasabah memiliki " + jumlah + " pembiayaan berstatus BERMASALAH/MACET.");
    }
}
