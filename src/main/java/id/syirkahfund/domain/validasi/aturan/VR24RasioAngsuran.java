package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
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
 * VR-24 (L3, WARNING/ERROR): rasio angsuran (angsuran pokok + estimasi bagi hasil bank) ÷ laba terverifikasi
 * ≤ 40% lulus; ≤ 50% WARNING; &gt; 50% ERROR. Lulus jika belum ada analisis.
 */
public class VR24RasioAngsuran extends AturanDasar<Pengajuan> {

    public VR24RasioAngsuran() {
        super("VR-24", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        HasilAnalisis a = objek.getAnalisis();
        if (a == null) {
            return lulus();
        }
        Money laba = a.getLabaBersihTerverifikasi();
        if (laba.isNol() || laba.isNegatif()) {
            return gagal(TingkatKeparahan.ERROR, "labaTerverifikasi", "Laba terverifikasi " + laba.format()
                    + " harus lebih dari Rp0 untuk menghitung rasio angsuran.");
        }
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        BigDecimal rasio = a.rasioAngsuran(objek);
        if (rasio.compareTo(k.getRasioAngsuranNormal()) <= 0) {
            return lulus();
        }
        String teks = "Rasio angsuran " + persen(rasio) + " (" + a.estimasiAngsuranBulanan(objek).format() + " / "
                + laba.format() + ")";
        if (rasio.compareTo(k.getRasioAngsuranMaks()) <= 0) {
            return gagal(TingkatKeparahan.WARNING, "rasioAngsuran", teks + " di atas batas normal " + persen(k.getRasioAngsuranNormal())
                    + "; wajib justifikasi AO.");
        }
        return gagal(TingkatKeparahan.ERROR, "rasioAngsuran", teks + " di atas batas maksimal " + persen(k.getRasioAngsuranMaks()) + ".");
    }
}
