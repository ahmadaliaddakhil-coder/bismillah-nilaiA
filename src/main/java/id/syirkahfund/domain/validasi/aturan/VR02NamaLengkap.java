package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-02 (L1, ERROR): nama sesuai KTP 3–100 karakter, hanya huruf, spasi, titik, dan apostrof.
 */
public class VR02NamaLengkap extends AturanDasar<Nasabah> {

    private static final int PANJANG_MIN = 3;
    private static final int PANJANG_MAKS = 100;

    public VR02NamaLengkap() {
        super("VR-02", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        String nama = objek.getNamaSesuaiKtp() == null ? "" : objek.getNamaSesuaiKtp().trim();
        if (nama.length() < PANJANG_MIN || nama.length() > PANJANG_MAKS) {
            return gagal(TingkatKeparahan.ERROR, "nama", "Nama " + nama.length() + " karakter; harus " + PANJANG_MIN + "–" + PANJANG_MAKS
                    + " karakter.");
        }
        if (!nama.matches("[\\p{L} .']+")) {
            return gagal(TingkatKeparahan.ERROR, "nama", "Nama \"" + nama + "\" hanya boleh berisi huruf, spasi, titik, dan apostrof.");
        }
        return lulus();
    }
}
