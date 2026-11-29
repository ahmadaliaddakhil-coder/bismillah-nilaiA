package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-31 (L3, WARNING): penilaian jaminan tidak lebih lama dari 12 bulan.
 */
public class VR31MasaPenilaianJaminan extends AturanDasar<Jaminan> {

    public VR31MasaPenilaianJaminan() {
        super("VR-31", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Jaminan objek, KonteksValidasi konteks) {
        int batas = KebijakanProduk.umum().getMasaBerlakuPenilaianBulan();
        if (!objek.isPenilaianKedaluwarsa(konteks.tanggal(), batas)) {
            return lulus();
        }
        return gagal(TingkatKeparahan.WARNING, "tanggalPenilaian", "Penilaian jaminan " + objek.getNomorDokumen() + " tanggal "
                + objek.getTanggalPenilaian() + " lebih dari " + batas + " bulan; wajib justifikasi AO.");
    }
}
