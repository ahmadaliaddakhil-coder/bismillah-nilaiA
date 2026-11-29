package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-31: VR-01 s.d. VR-08. */
class AturanL1FormatTest {

    private final KonteksValidasi k = DataUji.konteks(null);

    private static Nasabah nasabah(String nama, String email, String npwp) {
        return new Nasabah("u", DataUji.hash("x"), new Nik("3273015403850002"), nama, "Bandung",
                LocalDate.of(1985, 3, 14), JenisKelamin.PEREMPUAN, StatusPerkawinan.MENIKAH, 2, "A", "A",
                new NomorTelepon("081234567890"), email, npwp);
    }

    private static Usaha usaha(String nib) {
        return new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, nib, LocalDate.of(2020, 1, 1),
                StatusTempatUsaha.MILIK_SENDIRI, null, 0, rp(1), rp(0), rp(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"327301540385000", "32730154038500A2", "0000005403850002"})
    void vr01NikTidakSahError(String nik) {
        assertTrue(Nik.periksaFormat(nik).isPresent());
    }

    @Test
    void vr01NikSahLulus() {
        assertTrue(Nik.periksaFormat("3273015403850002").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            "Siti Aminah, true",
            "Abd. Rahman, true",
            "Ma'ruf, true",
            "Ani, true",
            "An, false",
            "Siti 2, false",
            "Siti_Aminah, false"
    })
    void vr02Nama(String nama, boolean lulus) {
        assertEquals(lulus, new VR02NamaLengkap().periksa(nasabah(nama, null, null), k).isEmpty());
    }

    @Test
    void vr02NamaLebihDari100KarakterError() {
        assertEquals(1, new VR02NamaLengkap().periksa(nasabah("A".repeat(101), null, null), k).size());
        assertTrue(new VR02NamaLengkap().periksa(nasabah("A".repeat(100), null, null), k).isEmpty());
    }

    @Test
    void vr03TeleponSahLulus() {
        assertTrue(new VR03FormatTelepon().periksa(DataUji.siti(), k).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "NULL, true",
            "siti@contoh.id, true",
            "siti@contoh, false",
            "siti.contoh.id, false"
    }, nullValues = "NULL")
    void vr04Email(String email, boolean lulus) {
        assertEquals(lulus, new VR04FormatEmail().periksa(nasabah("Siti", email, null), k).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "NULL, true",
            "12.345.678.9-012.345, true",
            "1234567890123456, true",
            "12345678901234, false",
            "12345678901234567, false"
    }, nullValues = "NULL")
    void vr05Npwp15Atau16Digit(String npwp, boolean lulus) {
        assertEquals(lulus, new VR05FormatNpwp().periksa(nasabah("Siti", null, npwp), k).isEmpty());
    }

    @ParameterizedTest
    @CsvSource(value = {"NULL, true", "1234567890123, true", "123456789012, false", "12345678901234, false"},
            nullValues = "NULL")
    void vr06Nib13Digit(String nib, boolean lulus) {
        assertEquals(lulus, new VR06FormatNib().periksa(usaha(nib), k).isEmpty());
    }

    @Test
    void vr07NominalWajibPositifDanTidakNegatif() {
        VR07NominalUang<Usaha> aturan = new VR07NominalUang<Usaha>()
                .wajibPositif("pendapatan", Usaha::getPendapatanRataRata)
                .tidakNegatif("hpp", Usaha::getHppRataRata);
        Usaha nol = new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null, LocalDate.of(2020, 1, 1),
                StatusTempatUsaha.MILIK_SENDIRI, null, 0, rp(0), rp(-1), rp(0));
        List<Pelanggaran> hasil = aturan.periksa(nol, k);
        assertEquals(List.of("pendapatan", "hpp"), hasil.stream().map(Pelanggaran::getField).toList());
        assertTrue(aturan.periksa(usaha(null), k).isEmpty());
    }

    @Test
    void vr08BilanganBulatMinimal() {
        VR08BilanganBulat<Usaha> aturan = new VR08BilanganBulat<Usaha>()
                .minimal("jumlahKaryawan", Usaha::getJumlahKaryawan, 0);
        assertTrue(aturan.periksa(usaha(null), k).isEmpty());
        Usaha minus = new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null, LocalDate.of(2020, 1, 1),
                StatusTempatUsaha.MILIK_SENDIRI, null, -1, rp(1), rp(0), rp(0));
        assertEquals("VR-08", aturan.periksa(minus, k).get(0).getKodeAturan());
    }
}
