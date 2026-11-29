package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.math.BigDecimal;
import java.util.List;

/**
 * VR-35 (L4, ESKALASI): nisbah bank usulan AO dalam rentang kebijakan (RS 2–20%, PLS 20–60%);
 * di luar rentang butuh persetujuan Kepala Cabang. Lulus jika belum ada analisis.
 */
public class VR35RentangNisbah extends AturanDasar<Pengajuan> {

    public VR35RentangNisbah() {
        super("VR-35", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        HasilAnalisis a = objek.getAnalisis();
        if (a == null) {
            return lulus();
        }
        KebijakanProduk.Rentang r = konteks.kebijakan(objek.getJenisAkad()).rentangNisbah(a.getMetodeUsulan());
        BigDecimal bank = a.getNisbahUsulan().getBagianBank();
        if (r.memuat(bank)) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ESKALASI, "nisbahUsulan", "Nisbah bank " + persen(bank) + " di luar rentang " + a.getMetodeUsulan()
                + " " + persen(r.min()) + "–" + persen(r.maks()) + "; butuh persetujuan Kepala Cabang.");
    }
}
