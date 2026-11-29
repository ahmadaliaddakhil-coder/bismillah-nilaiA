package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.ArrayList;
import java.util.List;

/**
 * VR-15 (L2, ERROR): nilai pasar jaminan &gt; Rp0 dan tanggal penilaian tidak di masa depan.
 */
public class VR15NilaiJaminan extends AturanDasar<Jaminan> {

    public VR15NilaiJaminan() {
        super("VR-15", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Jaminan objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        if (objek.getNilaiPasar().isNol() || objek.getNilaiPasar().isNegatif()) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "nilaiPasar", "Nilai pasar jaminan " + objek.getNomorDokumen() + " "
                    + objek.getNilaiPasar().format() + " harus lebih dari Rp0."));
        }
        if (objek.getTanggalPenilaian().isAfter(konteks.tanggal())) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "tanggalPenilaian", "Tanggal penilaian jaminan " + objek.getTanggalPenilaian()
                    + " tidak boleh setelah hari ini (" + konteks.tanggal() + ")."));
        }
        return hasil;
    }
}
