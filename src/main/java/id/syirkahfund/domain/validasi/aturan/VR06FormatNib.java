package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-06 (L1, ERROR): NIB (jika diisi) 13 digit angka.
 */
public class VR06FormatNib extends AturanDasar<Usaha> {

    public VR06FormatNib() {
        super("VR-06", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Usaha objek, KonteksValidasi konteks) {
        String nib = objek.getNib();
        if (nib == null || nib.isBlank() || nib.trim().matches("\\d{13}")) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "nib", "NIB \"" + nib + "\" harus 13 digit angka (saat ini " + nib.trim().length() + " karakter).");
    }
}
