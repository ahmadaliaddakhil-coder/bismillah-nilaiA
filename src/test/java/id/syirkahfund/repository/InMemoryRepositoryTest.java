package id.syirkahfund.repository;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPenggunaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryRepositoryTest {

    @Test
    void simpanCariByIdDanSemua() {
        PenggunaRepository repo = new InMemoryPenggunaRepository();
        Nasabah siti = DataUji.siti();
        Pengguna ao = DataUji.ao();
        repo.simpan(siti);
        repo.simpan(ao);

        assertSame(siti, repo.cariById(siti.getId()).orElseThrow());
        assertTrue(repo.cariById("tidak-ada").isEmpty());
        assertEquals(List.of(siti, ao), repo.semua());
        assertThrows(UnsupportedOperationException.class, () -> repo.semua().clear());
    }

    @Test
    void simpanUlangMenimpaTanpaDuplikat() {
        PenggunaRepository repo = new InMemoryPenggunaRepository();
        Nasabah siti = DataUji.siti();
        repo.simpan(siti);
        repo.simpan(siti);
        assertEquals(1, repo.semua().size());
    }

    @Test
    void cariByUsernameTidakPekaHurufBesar() {
        PenggunaRepository repo = new InMemoryPenggunaRepository();
        repo.simpan(DataUji.siti());
        assertTrue(repo.cariByUsername("SITI").isPresent());
        assertTrue(repo.cariByUsername("budi").isEmpty());
    }

    @Test
    void cariPengajuanByStatusDanNasabah() {
        PengajuanRepository repo = new InMemoryPengajuanRepository();
        Nasabah siti = DataUji.siti();
        Nasabah lain = DataUji.siti();
        Pengajuan a = DataUji.pengajuanSiti(siti, DataUji.usahaSiti());
        Pengajuan b = DataUji.pengajuanSiti(lain, DataUji.usahaSiti());
        repo.simpan(a);
        repo.simpan(b);

        assertEquals(2, repo.cariByStatus(StatusPengajuan.DRAFT).size());
        assertTrue(repo.cariByStatus(StatusPengajuan.DIAJUKAN).isEmpty());
        assertEquals(List.of(a), repo.cariByNasabah(siti));
    }
}
