package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-01 (L1, ERROR): NIK 16 digit angka dan kode wilayah bukan 000000.
 * <p>
 * Aturan contoh untuk pola kelas VR. Logika format berada di {@link Nik#periksaFormat(String)} sehingga
 * konstruktor {@code Nik} dan aturan ini memakai pemeriksaan yang sama.
 */
public class VR01FormatNik extends AturanDasar<Nasabah> {

    public VR01FormatNik() {
        super("VR-01", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah nasabah, KonteksValidasi konteks) {
        return Nik.periksaFormat(nasabah.getNik().getNilai())
                .map(pesan -> gagal(TingkatKeparahan.ERROR, "nik", pesan))
                .orElseGet(this::lulus);
    }
}
