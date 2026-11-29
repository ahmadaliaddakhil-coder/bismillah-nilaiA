package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pola test aturan: kasus lulus, kasus gagal di kedua sisi batas, dan isi pelanggaran. */
class VR01FormatNikTest {

    private final VR01FormatNik aturan = new VR01FormatNik();

    @Test
    void kodeDanLevel() {
        assertEquals("VR-01", aturan.getKode());
        assertEquals(LevelValidasi.L1_FORMAT, aturan.getLevel());
    }

    @Test
    void nikBuSitiLulus() {
        assertTrue(aturan.periksa(DataUji.siti(), DataUji.konteks(null)).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"327301540385000", "32730154038500021", "0000005403850002"})
    void nikTidakSahMenghasilkanPelanggaranVr01(String nilai) {
        assertTrue(Nik.periksaFormat(nilai).isPresent());
        ValidasiGagalException e = assertThrows(ValidasiGagalException.class, () -> new Nik(nilai));
        Pelanggaran p = e.getHasil().semua().get(0);
        assertEquals("VR-01", p.getKodeAturan());
        assertEquals("nik", p.getField());
    }

    @Test
    void pesanMenyebutPanjangAktual() {
        String pesan = Nik.periksaFormat("327301540385000").orElseThrow();
        assertTrue(pesan.contains("16 digit") && pesan.contains("15"), pesan);
    }
}
