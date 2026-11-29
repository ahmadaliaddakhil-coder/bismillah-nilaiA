package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-40 (L5, ERROR, AC-09): pemutus (pengguna di konteks) adalah anggota komite dan bukan AO yang menganalisis
 * (maker-checker).
 */
public class VR40PemutusBukanAnalis extends AturanDasar<Pengajuan> {

    public VR40PemutusBukanAnalis() {
        super("VR-40", LevelValidasi.L5_OTORISASI);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        Pengguna pemutus = konteks.pengguna();
        if (!(pemutus instanceof AnggotaKomite)) {
            return gagal(TingkatKeparahan.ERROR, "pemutus", "Keputusan hanya boleh diberikan anggota komite"
                    + (pemutus == null ? "." : "; " + pemutus.getNama() + " berperan " + pemutus.getPeran() + "."));
        }
        HasilAnalisis a = objek.getAnalisis();
        if (a != null && (a.getAnalis().getId().equals(pemutus.getId())
                || a.getAnalis().getUsername().equalsIgnoreCase(pemutus.getUsername()))) {
            return gagal(TingkatKeparahan.ERROR, "pemutus", pemutus.getNama() + " adalah AO yang menganalisis; pemutus harus orang lain.");
        }
        return lulus();
    }
}
