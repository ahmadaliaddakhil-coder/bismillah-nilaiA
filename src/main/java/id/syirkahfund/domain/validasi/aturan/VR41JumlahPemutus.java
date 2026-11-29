package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.domain.validasi.TingkatWewenang;

import java.util.List;

/**
 * VR-41 (L5, ESKALASI): jumlah dan jabatan pemutus SETUJU memenuhi matriks wewenang (dibaca dari
 * {@code konteks.matriks()}); jika belum, pesan menyebut persetujuan yang masih dibutuhkan.
 */
public class VR41JumlahPemutus extends AturanDasar<Pengajuan> {

    public VR41JumlahPemutus() {
        super("VR-41", LevelValidasi.L5_OTORISASI);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        TingkatWewenang t = objek.tingkatWewenang(konteks.matriks());
        List<KeputusanKomite> keputusan = objek.getDaftarKeputusan();
        if (t.terpenuhi(keputusan)) {
            return lulus();
        }
        List<AnggotaKomite> setuju = keputusan.stream()
                .filter(k -> k.getHasil() == HasilKeputusan.SETUJU).map(KeputusanKomite::getPemutus).toList();
        boolean adaKepalaCabang = setuju.stream().anyMatch(a -> a.getJabatan() == JabatanKomite.KEPALA_CABANG);
        int kurang = Math.max(0, t.persetujuanDibutuhkan() - setuju.size());
        String butuh = kurang + " persetujuan lagi" + (t.isPerluKepalaCabang() && !adaKepalaCabang
                ? ", termasuk Kepala Cabang" : "");
        return gagal(TingkatKeparahan.ESKALASI, "keputusan", "Plafon " + objek.plafonUntukWewenang().format() + " butuh " + t
                + " (" + setuju.size() + " dari " + t.persetujuanDibutuhkan() + " persetujuan); masih butuh " + butuh + ".");
    }
}
