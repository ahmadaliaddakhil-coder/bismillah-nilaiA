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
 * VR-25 (L3, WARNING/ERROR): coverage jaminan (Σ nilai likuidasi ÷ plafon usulan) ≥ 100% lulus; ≥ 80% WARNING;
 * &lt; 80% ERROR. Lulus jika belum ada analisis.
 */
public class VR25CoverageJaminan extends AturanDasar<Pengajuan> {

    public VR25CoverageJaminan() {
        super("VR-25", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        HasilAnalisis a = objek.getAnalisis();
        if (a == null) {
            return lulus();
        }
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        BigDecimal coverage = a.coverageJaminan(objek);
        if (coverage.compareTo(k.getCoverageNormal()) >= 0) {
            return lulus();
        }
        String teks = "Coverage jaminan " + persen(coverage) + " (" + objek.totalNilaiLikuidasi().format() + " / "
                + a.getPlafonUsulan().format() + ")";
        if (coverage.compareTo(k.getCoverageMinimal()) >= 0) {
            return gagal(TingkatKeparahan.WARNING, "coverage", teks + " di bawah normal " + persen(k.getCoverageNormal())
                    + "; wajib justifikasi AO.");
        }
        return gagal(TingkatKeparahan.ERROR, "coverage", teks + " di bawah minimal " + persen(k.getCoverageMinimal()) + ".");
    }
}
