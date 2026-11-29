package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * VR-09 (L2, ERROR): tanggal lahir dan jenis kelamin yang diisi cocok dengan yang tersirat di NIK (digit 7–12).
 */
public class VR09KonsistensiNik extends AturanDasar<Nasabah> {

    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public VR09KonsistensiNik() {
        super("VR-09", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        Nik nik = objek.getNik();
        if (!nik.tanggalLahirTersirat().equals(objek.getTanggalLahir())) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "tanggalLahir", "Tanggal lahir " + objek.getTanggalLahir().format(TGL)
                    + " tidak cocok dengan NIK (" + nik.tanggalLahirTersirat().format(TGL) + ")."));
        }
        if (nik.jenisKelaminTersirat() != objek.getJenisKelamin()) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "jenisKelamin", "Jenis kelamin " + objek.getJenisKelamin()
                    + " tidak cocok dengan NIK (" + nik.jenisKelaminTersirat() + ")."));
        }
        return hasil;
    }
}
