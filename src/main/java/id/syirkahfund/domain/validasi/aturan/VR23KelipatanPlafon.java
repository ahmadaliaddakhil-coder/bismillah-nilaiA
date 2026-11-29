package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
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
 * VR-23 (L3, WARNING/ERROR): plafon ÷ pendapatan bulanan ≤ 3× lulus; ≤ 5× WARNING; &gt; 5× ERROR.
 */
public class VR23KelipatanPlafon extends AturanDasar<Pengajuan> {

    private static String kali(BigDecimal nilai) {
        return nilai.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    public VR23KelipatanPlafon() {
        super("VR-23", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        Money pendapatan = objek.getUsaha().getPendapatanRataRata();
        if (pendapatan.isNol() || pendapatan.isNegatif()) {
            return gagal(TingkatKeparahan.ERROR, "pendapatan", "Pendapatan bulanan usaha " + pendapatan.format()
                    + " harus lebih dari Rp0 untuk menilai plafon.");
        }
        BigDecimal kali = objek.getPlafonDiminta().rasioTerhadap(pendapatan);
        if (kali.compareTo(k.getKelipatanPlafonNormal()) <= 0) {
            return lulus();
        }
        String teks = "Plafon " + kali(kali) + "× pendapatan bulanan";
        if (kali.compareTo(k.getKelipatanPlafonMaks()) <= 0) {
            return gagal(TingkatKeparahan.WARNING, "plafon", teks + " di atas normal " + kali(k.getKelipatanPlafonNormal())
                    + "×; wajib justifikasi AO.");
        }
        return gagal(TingkatKeparahan.ERROR, "plafon", teks + " di atas batas maksimal " + kali(k.getKelipatanPlafonMaks()) + "×.");
    }
}
