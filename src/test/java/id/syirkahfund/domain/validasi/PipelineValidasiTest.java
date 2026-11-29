package id.syirkahfund.domain.validasi;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.ValidasiGagalException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PipelineValidasiTest {

    /** Aturan palsu untuk menguji pipeline tanpa bergantung pada aturan VR nyata. */
    private static final class AturanTetap extends AturanDasar<String> {
        private final TingkatKeparahan keparahan;

        AturanTetap(String kode, LevelValidasi level, TingkatKeparahan keparahan) {
            super(kode, level);
            this.keparahan = keparahan;
        }

        @Override
        public List<Pelanggaran> periksa(String objek, KonteksValidasi konteks) {
            return keparahan == null ? lulus() : gagal(keparahan, "field", "Pelanggaran " + kode);
        }
    }

    private final KonteksValidasi konteks = DataUji.konteks(null);

    @Test
    void errorDiL1MenghentikanPipelineSehinggaL3TidakDilaporkan() {
        PipelineValidasi<String> pipeline = new PipelineValidasi<String>()
                .tambah(new AturanTetap("VR-24", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING))
                .tambah(new AturanTetap("VR-01", LevelValidasi.L1_FORMAT, TingkatKeparahan.ERROR))
                .tambah(new AturanTetap("VR-02", LevelValidasi.L1_FORMAT, TingkatKeparahan.ERROR));

        HasilValidasi hasil = pipeline.jalankan("x", konteks);

        assertEquals(List.of("VR-01", "VR-02"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
        assertTrue(hasil.perLevel(LevelValidasi.L3_KELAYAKAN).isEmpty());
    }

    @Test
    void warningTidakMenghentikanPipeline() {
        PipelineValidasi<String> pipeline = new PipelineValidasi<String>()
                .tambah(new AturanTetap("VR-19", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING))
                .tambah(new AturanTetap("VR-32", LevelValidasi.L4_SYARIAH, TingkatKeparahan.ERROR))
                .tambah(new AturanTetap("VR-41", LevelValidasi.L5_OTORISASI, TingkatKeparahan.ESKALASI));

        HasilValidasi hasil = pipeline.jalankan("x", konteks);

        assertEquals(List.of("VR-19", "VR-32"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
        assertTrue(hasil.adaError());
    }

    @Test
    void semuaLulusMenghasilkanHasilKosong() {
        HasilValidasi hasil = new PipelineValidasi<String>()
                .tambah(new AturanTetap("VR-01", LevelValidasi.L1_FORMAT, null))
                .jalankan("x", konteks);
        assertTrue(hasil.semua().isEmpty());
        assertFalse(hasil.adaError());
    }

    @Test
    void warningTanpaJustifikasiTerdeteksiDanHilangSetelahDijustifikasi() {
        Pelanggaran warning = new Pelanggaran("VR-24", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING,
                "rasio", "Rasio angsuran 40,53% di atas batas normal 40%; wajib justifikasi AO.");
        HasilValidasi hasil = new HasilValidasi(List.of(warning));
        assertTrue(hasil.adaWarningTanpaJustifikasi());
        assertFalse(warning.isTerselesaikan());

        warning.beriJustifikasi("Omzet stabil 2 tahun, ada kontrak katering kantor.", DataUji.ao());

        assertFalse(hasil.adaWarningTanpaJustifikasi());
        assertTrue(warning.isTerselesaikan());
    }

    @Test
    void justifikasiKurangDari20KarakterDitolak() {
        Pelanggaran warning = new Pelanggaran("VR-25", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING,
                "coverage", "Coverage 90%");
        // 19 karakter
        assertThrows(ValidasiGagalException.class, () -> warning.beriJustifikasi("1234567890123456789", DataUji.ao()));
        assertNull(warning.getJustifikasi());
        // tepat 20 karakter
        warning.beriJustifikasi("12345678901234567890", DataUji.ao());
        assertTrue(warning.isTerselesaikan());
    }

    @Test
    void errorTidakBisaDijustifikasiDanEskalasiDianggapSelesai() {
        Pelanggaran error = new Pelanggaran("VR-27", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.ERROR, "npwp", "x");
        assertThrows(ValidasiGagalException.class,
                () -> error.beriJustifikasi("Justifikasi panjang sekali untuk error", DataUji.ao()));
        assertFalse(error.isTerselesaikan());

        Pelanggaran eskalasi = new Pelanggaran("VR-35", LevelValidasi.L4_SYARIAH, TingkatKeparahan.ESKALASI,
                "nisbah", "x");
        assertTrue(eskalasi.isTerselesaikan());
        assertTrue(new HasilValidasi(List.of(eskalasi)).adaEskalasi());
    }

    @Test
    void gabungMenyatukanPelanggaranTanpaMengubahAsal() {
        HasilValidasi a = new HasilValidasi(List.of(
                new Pelanggaran("VR-01", LevelValidasi.L1_FORMAT, TingkatKeparahan.ERROR, "nik", "x")));
        HasilValidasi b = new HasilValidasi(List.of(
                new Pelanggaran("VR-43", LevelValidasi.L6_PEMANTAUAN, TingkatKeparahan.WARNING, "periode", "y")));
        HasilValidasi c = a.gabung(b);
        assertEquals(2, c.semua().size());
        assertEquals(1, a.semua().size());
        assertEquals(1, c.perLevel(LevelValidasi.L6_PEMANTAUAN).size());
        assertTrue(c.cari("VR-43").isPresent());
    }
}
