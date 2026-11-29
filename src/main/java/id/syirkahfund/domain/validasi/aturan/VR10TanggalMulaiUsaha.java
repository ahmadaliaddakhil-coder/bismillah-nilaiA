package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * VR-10 (L2, ERROR): tanggal mulai usaha tidak di masa depan dan tidak sebelum nasabah berusia 17 tahun.
 * Usia dicek jika pengguna di konteks adalah nasabah pemilik (Form 2 dan pengajuan diisi nasabah sendiri).
 */
public class VR10TanggalMulaiUsaha extends AturanDasar<Usaha> {

    public VR10TanggalMulaiUsaha() {
        super("VR-10", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        LocalDate mulai = objek.getTanggalMulai();
        if (mulai.isAfter(konteks.tanggal())) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "tanggalMulai", "Tanggal mulai usaha " + mulai + " tidak boleh setelah hari ini ("
                    + konteks.tanggal() + ")."));
        }
        if (konteks.pengguna() instanceof Nasabah nasabah) {
            int usiaMin = KebijakanProduk.umum().getUsiaMinimalMulaiUsaha();
            LocalDate batas = nasabah.getTanggalLahir().plusYears(usiaMin);
            if (mulai.isBefore(batas)) {
                hasil.add(langgar(TingkatKeparahan.ERROR, "tanggalMulai", "Tanggal mulai usaha " + mulai + " sebelum nasabah berusia "
                        + usiaMin + " tahun (" + batas + ")."));
            }
        }
        return hasil;
    }
}
