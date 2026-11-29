package id.syirkahfund.domain.validasi;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-38: perakitan pipeline per form. */
class KatalogAturanTest {

    private final KatalogAturan katalog = new KatalogAturan();

    private static Set<String> kode(PipelineValidasi<?> p) {
        return new TreeSet<>(p.daftarKode());
    }

    @Test
    void setiapVr01Sampai45TerdaftarDiMinimalSatuPipeline() {
        Set<String> semua = new TreeSet<>();
        Stream.of(katalog.untukNasabah(), katalog.untukUsaha(), katalog.untukPengajuan(), katalog.untukAnalisis(),
                        katalog.untukKirimKomite(), katalog.untukKeputusan(), katalog.untukWewenang(), katalog.untukAkad(),
                        katalog.untukLaporan(), katalog.untukKerugian(), katalog.untukSetoran(),
                        katalog.untukPemantauan())
                .forEach(p -> semua.addAll(p.daftarKode()));
        List<String> diharapkan = IntStream.rangeClosed(1, 45).mapToObj(i -> String.format("VR-%02d", i)).toList();
        assertEquals(new TreeSet<>(diharapkan), semua);
    }

    @Test
    void pipelineNasabahDanUsaha() {
        assertEquals(Set.of("VR-01", "VR-02", "VR-03", "VR-04", "VR-05", "VR-08", "VR-09", "VR-17", "VR-29"),
                kode(katalog.untukNasabah()));
        assertEquals(Set.of("VR-06", "VR-07", "VR-08", "VR-10", "VR-13", "VR-19", "VR-22"),
                kode(katalog.untukUsaha()));
    }

    @Test
    void pipelinePengajuanBerisiScreeningSyariah() {
        Set<String> k = kode(katalog.untukPengajuan());
        assertTrue(k.containsAll(Set.of("VR-07", "VR-11", "VR-12", "VR-15", "VR-16", "VR-18", "VR-20", "VR-21",
                "VR-23", "VR-26", "VR-27", "VR-28", "VR-31", "VR-32", "VR-33", "VR-38", "VR-39")), k.toString());
        assertFalse(k.contains("VR-24"));
    }

    @Test
    void pipelineAnalisisKomiteDanLaporan() {
        assertTrue(kode(katalog.untukAnalisis()).containsAll(Set.of("VR-24", "VR-25", "VR-30", "VR-35")));
        assertEquals(Set.of("VR-38", "VR-39", "VR-42"), kode(katalog.untukKirimKomite()));
        assertTrue(kode(katalog.untukKeputusan()).contains("VR-40"));
        assertEquals(Set.of("VR-41"), kode(katalog.untukWewenang()));
        assertEquals(Set.of("VR-07", "VR-14", "VR-38", "VR-43", "VR-44"), kode(katalog.untukLaporan()));
        assertEquals(Set.of("VR-45"), kode(katalog.untukPemantauan()));
    }

    @Test
    void pengajuanBuSitiTanpaNpwpErrorVr27DanBerhentiDiL3() {
        Nasabah siti = DataUji.siti();
        Pengajuan p = DataUji.pengajuanSiti(siti, DataUji.usahaSiti());
        HasilValidasi hasil = katalog.untukPengajuan().jalankan(p, DataUji.konteks(siti));

        assertTrue(hasil.adaError());
        assertEquals(List.of("VR-27"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
    }

    @Test
    void pengajuanBuSitiDenganNpwpLulus() {
        Nasabah siti = DataUji.siti(LocalDate.of(1985, 3, 14), "123456789012345");
        HasilValidasi hasil = katalog.untukPengajuan().jalankan(DataUji.pengajuanSiti(siti, DataUji.usahaSiti()),
                DataUji.konteks(siti));
        assertTrue(hasil.semua().isEmpty(), hasil.toString());
    }

    @Test
    void usahaMinumanKerasErrorDiL4() {
        Nasabah siti = DataUji.siti(LocalDate.of(1985, 3, 14), "123456789012345");
        Pengajuan p = DataUji.pengajuanSiti(siti, DataUji.usaha(KategoriUsaha.MINUMAN_KERAS));
        HasilValidasi hasil = katalog.untukPengajuan().jalankan(p, DataUji.konteks(siti));
        assertEquals(List.of("VR-32"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
        assertEquals(1, hasil.perLevel(LevelValidasi.L4_SYARIAH).size());
    }

    @Test
    void analisisBuSitiDuaWarning() {
        Nasabah siti = DataUji.siti(LocalDate.of(1985, 3, 14), "123456789012345");
        var ao = DataUji.ao();
        Pengajuan p = DataUji.denganAnalisis(DataUji.pengajuanSiti(siti, DataUji.usahaSiti()),
                DataUji.analisisSiti(ao));
        HasilValidasi hasil = katalog.untukAnalisis().jalankan(p, DataUji.konteks(ao));
        assertEquals(List.of("VR-24", "VR-25"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
        assertTrue(hasil.adaWarningTanpaJustifikasi());
        assertFalse(hasil.adaError());
    }

    @Test
    void nasabahBuSitiTanggalLahirSalahErrorVr09() {
        Nasabah salah = DataUji.siti(LocalDate.of(1985, 3, 15), null);
        HasilValidasi hasil = katalog.untukNasabah().jalankan(salah, DataUji.konteks(null));
        assertEquals(List.of("VR-09"), hasil.semua().stream().map(Pelanggaran::getKodeAturan).toList());
    }
}
