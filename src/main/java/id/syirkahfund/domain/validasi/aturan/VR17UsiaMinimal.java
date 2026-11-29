package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-17 (L3, ERROR): usia nasabah ≥ 21 tahun, atau ≥ 18 tahun jika menikah (angka dari KebijakanProduk).
 */
public class VR17UsiaMinimal extends AturanDasar<Nasabah> {

    public VR17UsiaMinimal() {
        super("VR-17", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        KebijakanProduk k = KebijakanProduk.umum();
        int usia = objek.usiaPada(konteks.tanggal());
        int batas = objek.isMenikah() ? k.getUsiaMinimalMenikah() : k.getUsiaMinimal();
        if (usia >= batas) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "tanggalLahir", "Usia " + usia + " tahun di bawah batas minimal " + batas + " tahun"
                + (objek.isMenikah() ? " untuk nasabah menikah." : " untuk nasabah belum menikah."));
    }
}
