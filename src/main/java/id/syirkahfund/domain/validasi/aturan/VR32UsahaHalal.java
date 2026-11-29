package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-32 (L4, ERROR): kategori usaha halal. Jika gagal saat pengajuan, pengajuan DITOLAK otomatis.
 */
public class VR32UsahaHalal extends AturanDasar<Usaha> {

    public VR32UsahaHalal() {
        super("VR-32", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        if (objek.isHalal()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "kategori", "Kategori usaha " + objek.getKategori()
                + " tidak halal sehingga tidak dapat dibiayai dengan akad syariah.");
    }
}
