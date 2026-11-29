package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-12 (L2, ERROR): jumlah rincian penggunaan dana sama dengan plafon yang diminta.
 */
public class VR12TotalRincianDana extends AturanDasar<Pengajuan> {

    public VR12TotalRincianDana() {
        super("VR-12", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        Money total = objek.totalRincianDana();
        if (total.equals(objek.getPlafonDiminta())) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "rincianDana", "Total rincian penggunaan dana " + total.format() + " harus sama dengan plafon "
                + objek.getPlafonDiminta().format() + " (selisih " + objek.getPlafonDiminta().kurang(total).format() + ").");
    }
}
