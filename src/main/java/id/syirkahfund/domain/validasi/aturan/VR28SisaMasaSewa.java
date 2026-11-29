package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-28 (L3, WARNING): jika tempat usaha sewa, sisa masa sewa ≥ tenor.
 */
public class VR28SisaMasaSewa extends AturanDasar<Pengajuan> {

    public VR28SisaMasaSewa() {
        super("VR-28", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        if (objek.getUsaha().getStatusTempat() != StatusTempatUsaha.SEWA) {
            return lulus();
        }
        int sisa = objek.getUsaha().sisaSewaBulan(konteks.tanggal());
        if (sisa >= objek.getTenorBulan()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.WARNING, "tanggalAkhirSewa", "Sisa masa sewa " + sisa + " bulan lebih pendek dari tenor "
                + objek.getTenorBulan() + " bulan; wajib justifikasi AO.");
    }
}
