package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-33 (L4, ERROR): tujuan penggunaan dana produktif (bukan konsumtif / pelunasan utang berbunga).
 * Jika gagal, pengajuan DITOLAK otomatis.
 */
public class VR33TujuanProduktif extends AturanDasar<Pengajuan> {

    public VR33TujuanProduktif() {
        super("VR-33", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        if (objek.getTujuan().isProduktif()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "tujuan", "Tujuan " + objek.getTujuan()
                + " tidak produktif; pembiayaan modal usaha hanya untuk kegiatan usaha.");
    }
}
