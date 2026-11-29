package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-05 (L1, ERROR): NPWP (jika diisi) 15 atau 16 digit; titik, tanda hubung, dan spasi diabaikan.
 */
public class VR05FormatNpwp extends AturanDasar<Nasabah> {

    public VR05FormatNpwp() {
        super("VR-05", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        String npwp = objek.getNpwp();
        if (npwp == null || npwp.isBlank()) {
            return lulus();
        }
        String digit = npwp.replaceAll("[.\\-\\s]", "");
        if (digit.matches("\\d{15}|\\d{16}")) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "npwp", "NPWP \"" + npwp + "\" harus 15 atau 16 digit angka (saat ini " + digit.length()
                + " karakter).");
    }
}
