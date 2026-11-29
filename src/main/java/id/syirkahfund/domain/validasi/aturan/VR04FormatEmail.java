package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-04 (L1, ERROR): email (jika diisi) berformat nama@domain.
 */
public class VR04FormatEmail extends AturanDasar<Nasabah> {

    public VR04FormatEmail() {
        super("VR-04", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        String email = objek.getEmail();
        if (email == null || email.isBlank() || email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "email", "Email \"" + email + "\" harus berformat nama@domain, mis. siti@contoh.id.");
    }
}
