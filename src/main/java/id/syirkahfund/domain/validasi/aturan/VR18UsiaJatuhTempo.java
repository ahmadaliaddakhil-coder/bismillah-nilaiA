package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KebijakanProduk;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.LocalDate;
import java.util.List;

/**
 * VR-18 (L3, ERROR): usia nasabah saat jatuh tempo (tanggal pengajuan + tenor) ≤ 60 tahun.
 */
public class VR18UsiaJatuhTempo extends AturanDasar<Pengajuan> {

    public VR18UsiaJatuhTempo() {
        super("VR-18", LevelValidasi.L3_KELAYAKAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
        LocalDate jatuhTempo = objek.tanggalJatuhTempo(objek.getTanggalPengajuan());
        int usia = objek.getNasabah().usiaPada(jatuhTempo);
        if (usia <= k.getUsiaMaksJatuhTempo()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "tenorBulan", "Usia nasabah saat jatuh tempo " + jatuhTempo + " adalah " + usia
                + " tahun, melebihi batas " + k.getUsiaMaksJatuhTempo() + " tahun.");
    }
}
