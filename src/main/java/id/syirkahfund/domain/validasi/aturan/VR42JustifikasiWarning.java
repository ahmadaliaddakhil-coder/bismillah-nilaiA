package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-42 (L5, ERROR): sebelum dikirim ke komite, analisis sudah dipratinjau dan setiap WARNING-nya punya
 * justifikasi AO ≥ 20 karakter.
 */
public class VR42JustifikasiWarning extends AturanDasar<Pengajuan> {

    public VR42JustifikasiWarning() {
        super("VR-42", LevelValidasi.L5_OTORISASI);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        HasilAnalisis a = objek.getAnalisis();
        if (a == null || a.getHasilValidasi() == null) {
            return gagal(TingkatKeparahan.ERROR, "analisis", "Analisis belum dipratinjau; jalankan pratinjau analisis lebih dulu.");
        }
        List<String> belum = a.getHasilValidasi().semua().stream()
                .filter(p -> p.getKeparahan() == TingkatKeparahan.WARNING && !p.isTerselesaikan())
                .map(Pelanggaran::getKodeAturan)
                .toList();
        if (belum.isEmpty()) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "justifikasi", "WARNING " + String.join(", ", belum) + " belum dijustifikasi AO (minimal "
                + Pelanggaran.MIN_JUSTIFIKASI + " karakter).");
    }
}
