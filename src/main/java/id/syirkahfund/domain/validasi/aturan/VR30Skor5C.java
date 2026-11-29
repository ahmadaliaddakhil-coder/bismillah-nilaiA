package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-30 (L3, WARNING/ERROR): total skor 5C ≥ 18 lulus; 15–17 WARNING; &lt; 15 atau ada nilai 1 ERROR.
 * Batas berada di {@link Skor5C}. Lulus jika belum ada analisis.
 */
public class VR30Skor5C extends AturanDasar<Pengajuan> {

    public VR30Skor5C() {
        super("VR-30", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        if (objek.getAnalisis() == null) {
            return lulus();
        }
        Skor5C skor = objek.getAnalisis().getSkor();
        return switch (skor.rekomendasi()) {
            case LAYAK -> lulus();
            case LAYAK_DENGAN_CATATAN -> gagal(TingkatKeparahan.WARNING, "skor5C", "Skor 5C " + skor.total() + "/25 di bawah normal "
                    + Skor5C.TOTAL_LAYAK + "; wajib justifikasi AO.");
            case TIDAK_LAYAK -> gagal(TingkatKeparahan.ERROR, "skor5C", skor.adaNilaiSatu()
                    ? "Skor 5C berisi nilai 1 (total " + skor.total() + "/25); tidak layak dibiayai."
                    : "Skor 5C " + skor.total() + "/25 di bawah minimal " + Skor5C.TOTAL_DENGAN_CATATAN + ".");
        };
    }
}
