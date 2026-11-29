package id.syirkahfund.domain.common;

import id.syirkahfund.domain.pengguna.JenisKelamin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NikTest {

    @Test
    void nikBuSitiMenghasilkan14Maret1985DanPerempuan() {
        Nik nik = new Nik("3273015403850002");
        assertEquals(LocalDate.of(1985, 3, 14), nik.tanggalLahirTersirat());
        assertEquals(JenisKelamin.PEREMPUAN, nik.jenisKelaminTersirat());
        assertEquals("327301", nik.kodeWilayah());
    }

    @Test
    void nikLakiLakiTanpaTambahan40() {
        Nik nik = new Nik("3273011403850002");
        assertEquals(LocalDate.of(1985, 3, 14), nik.tanggalLahirTersirat());
        assertEquals(JenisKelamin.LAKI_LAKI, nik.jenisKelaminTersirat());
    }

    @ParameterizedTest
    @CsvSource({
            "3273013101850001, LAKI_LAKI, 1985-01-31",  // hari 31: batas atas laki-laki
            "3273014101850001, PEREMPUAN, 1985-01-01",  // hari 41: batas bawah perempuan
            "3273017101850001, PEREMPUAN, 1985-01-31"   // hari 71: batas atas perempuan
    })
    void batasHariUntukJenisKelamin(String nilai, JenisKelamin jk, LocalDate tgl) {
        Nik nik = new Nik(nilai);
        assertEquals(jk, nik.jenisKelaminTersirat());
        assertEquals(tgl, nik.tanggalLahirTersirat());
    }

    @ParameterizedTest
    @CsvSource({
            "3273011403300002, 2030",
            "3273011403310002, 1931",
            "3273011403000002, 2000",
            "3273011403990002, 1999"
    })
    void abadTahunLahirDariDuaDigit(String nilai, int tahun) {
        assertEquals(tahun, new Nik(nilai).tanggalLahirTersirat().getYear());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "327301540385000",    // 15 digit
            "32730154038500021",  // 17 digit
            "32730154038500A2",   // huruf
            "0000005403850002",   // kode wilayah 000000
            "3273013202850002",   // 32 Februari
            "3273010013850002",   // bulan 13 dan hari 00
            "3273017203850002",   // 72 − 40 = 32
            "3273014001850001",   // hari 40: bukan tanggal laki-laki maupun perempuan
            ""
    })
    void nikTidakValidTidakBisaDibuat(String nilai) {
        assertThrows(ValidasiGagalException.class, () -> new Nik(nilai));
    }

    @Test
    void equalsBerdasarkanNilai() {
        assertEquals(new Nik("3273015403850002"), new Nik(" 3273015403850002 "));
        assertEquals(new Nik("3273015403850002").hashCode(), new Nik("3273015403850002").hashCode());
        assertEquals("3273015403850002", new Nik("3273015403850002").toString());
    }
}
