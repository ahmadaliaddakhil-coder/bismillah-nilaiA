package id.syirkahfund.domain.nasabah;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsahaJaminanTest {

    @Test
    void labaBersihBuSiti10Juta() {
        assertEquals(rp(10_000_000), DataUji.usahaSiti().labaBersihRataRata());
    }

    @Test
    void usahaMulaiMei2024Per27Nov2026Berumur30Bulan() {
        assertEquals(30, DataUji.usahaSiti().lamaUsahaBulan(DataUji.HARI_INI));
    }

    @Test
    void sisaSewaDalamBulanPenuh() {
        // 27-11-2026 s.d. 31-12-2029 = 3 tahun 1 bulan
        assertEquals(37, DataUji.usahaSiti().sisaSewaBulan(DataUji.HARI_INI));
    }

    @Test
    void sisaSewaUntukMilikSendiriTidakTerbatas() {
        Usaha milik = new Usaha("Toko", KategoriUsaha.PERDAGANGAN, BentukUsaha.PERORANGAN, null,
                LocalDate.of(2020, 1, 1), StatusTempatUsaha.MILIK_SENDIRI, null, 1, rp(1), rp(0), rp(0));
        assertEquals(Integer.MAX_VALUE, milik.sisaSewaBulan(DataUji.HARI_INI));
    }

    @Test
    void halalMengikutiKategori() {
        assertTrue(DataUji.usahaSiti().isHalal());
        assertFalse(DataUji.usaha(KategoriUsaha.MINUMAN_KERAS).isHalal());
    }

    @Test
    void bpkbMobil90JutaNilaiLikuidasi54Juta() {
        assertEquals(rp(54_000_000), DataUji.jaminanSiti().nilaiLikuidasi());
    }

    @ParameterizedTest
    @CsvSource({
            "2027-10-15, false",  // tepat 12 bulan
            "2027-10-16, true",   // 12 bulan + 1 hari
            "2026-11-27, false"
    })
    void penilaianKedaluwarsaSetelah12Bulan(LocalDate per, boolean kedaluwarsa) {
        assertEquals(kedaluwarsa, DataUji.jaminanSiti().isPenilaianKedaluwarsa(per, 12));
    }

    @Test
    void jaminanHanyaDieksekusiJikaNasabahLalai() {
        Jaminan j = DataUji.jaminanSiti();
        PembagianKerugian tidakLalai = new PembagianKerugian(rp(10), rp(10), rp(0), false);
        ValidasiGagalException e = assertThrows(ValidasiGagalException.class, () -> j.eksekusi(tidakLalai));
        assertEquals("VR-36", e.getHasil().semua().get(0).getKodeAturan());
        assertEquals(StatusJaminan.DIIKAT, j.getStatus());

        j.eksekusi(new PembagianKerugian(rp(10), rp(0), rp(10), true));
        assertEquals(StatusJaminan.DIEKSEKUSI, j.getStatus());
    }

    @Test
    void jaminanYangSudahDilepasTidakBisaDilepasLagi() {
        Jaminan j = DataUji.jaminanSiti();
        j.lepas();
        assertEquals(StatusJaminan.DILEPAS, j.getStatus());
        assertFalse(j.isDiikat());
        assertThrows(TransisiStatusTidakSahException.class, j::lepas);
    }
}
