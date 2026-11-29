package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pembiayaan.Kolektibilitas;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-45 (L6, WARNING + ubah status): kolektibilitas dari hari tunggakan setoran tertua; Kol ≥ 2 berarti
 * BERMASALAH. Perubahan status dilakukan PemantauanService berdasarkan pelanggaran ini.
 */
public class VR45Kolektibilitas extends AturanDasar<Pembiayaan> {

    public VR45Kolektibilitas() {
        super("VR-45", LevelValidasi.L6_PEMANTAUAN);
    }

    @Override
    public List<Pelanggaran> periksa(Pembiayaan objek, KonteksValidasi konteks) {
        int hari = objek.hariTunggakan(konteks.tanggal());
        Kolektibilitas kol = Kolektibilitas.dariHariTunggakan(hari);
        if (!kol.isBermasalah()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.WARNING, "kolektibilitas", "Pembiayaan " + objek.getAkad().getNomor() + ": tunggakan " + hari
                + " hari → Kol " + kol.getKode() + " (" + kol + "); status BERMASALAH.");
    }
}
