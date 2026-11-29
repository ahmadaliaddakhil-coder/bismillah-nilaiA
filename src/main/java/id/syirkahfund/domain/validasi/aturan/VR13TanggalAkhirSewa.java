package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.LocalDate;
import java.util.List;

/**
 * VR-13 (L2, ERROR): jika tempat usaha SEWA, tanggal akhir sewa wajib diisi dan setelah hari ini.
 */
public class VR13TanggalAkhirSewa extends AturanDasar<Usaha> {

    public VR13TanggalAkhirSewa() {
        super("VR-13", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        if (objek.getStatusTempat() != StatusTempatUsaha.SEWA) {
            return lulus();
        }
        LocalDate akhir = objek.getTanggalAkhirSewa();
        if (akhir == null) {
            return gagal(TingkatKeparahan.ERROR, "tanggalAkhirSewa", "Tempat usaha sewa: tanggal akhir sewa wajib diisi.");
        }
        if (!akhir.isAfter(konteks.tanggal())) {
            return gagal(TingkatKeparahan.ERROR, "tanggalAkhirSewa", "Tanggal akhir sewa " + akhir + " harus setelah hari ini ("
                    + konteks.tanggal() + ").");
        }
        return lulus();
    }
}
