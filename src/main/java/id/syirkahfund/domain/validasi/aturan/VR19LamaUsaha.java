package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-19 (L3, WARNING/ERROR): lama usaha ≥ 24 bulan lulus; 12–23 bulan WARNING; &lt; 12 bulan ERROR.
 */
public class VR19LamaUsaha extends AturanDasar<Usaha> {

    public VR19LamaUsaha() {
        super("VR-19", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        KebijakanProduk k = KebijakanProduk.umum();
        int bulan = objek.lamaUsahaBulan(konteks.tanggal());
        if (bulan >= k.getLamaUsahaNormal()) {
            return lulus();
        }
        if (bulan >= k.getLamaUsahaMinimal()) {
            return gagal(TingkatKeparahan.WARNING, "tanggalMulai", "Lama usaha " + bulan + " bulan di bawah normal " + k.getLamaUsahaNormal()
                    + " bulan; wajib justifikasi AO.");
        }
        return gagal(TingkatKeparahan.ERROR, "tanggalMulai", "Lama usaha " + bulan + " bulan di bawah minimal " + k.getLamaUsahaMinimal()
                + " bulan.");
    }
}
