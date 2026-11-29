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
 * VR-26 (L3, ERROR): musyarakah → porsi modal nasabah (modal nasabah ÷ (modal nasabah + plafon)) ≥ 20%.
 */
public class VR26PorsiModalNasabah extends AturanDasar<Pengajuan> {

    public VR26PorsiModalNasabah() {
        super("VR-26", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        if (k.getPorsiModalNasabahMin().signum() == 0) {
            return lulus();
        }
        Money modal = objek.getModalNasabah();
        BigDecimal porsi = modal.rasioTerhadap(modal.tambah(objek.getPlafonDiminta()));
        if (porsi.compareTo(k.getPorsiModalNasabahMin()) >= 0) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "modalNasabah", "Porsi modal nasabah " + persen(porsi) + " di bawah minimal "
                + persen(k.getPorsiModalNasabahMin()) + " untuk musyarakah.");
    }
}
