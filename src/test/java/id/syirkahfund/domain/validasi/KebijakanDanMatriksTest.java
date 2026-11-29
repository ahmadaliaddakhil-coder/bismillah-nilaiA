package id.syirkahfund.domain.validasi;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KebijakanDanMatriksTest {

    private static BigDecimal p(String s) {
        return new BigDecimal(s);
    }

    @Test
    void parameterMudharabahSesuaiTabel() {
        KebijakanProduk k = KebijakanProduk.untuk(JenisAkad.MUDHARABAH);
        assertEquals(rp(5_000_000), k.getPlafonMin());
        assertEquals(rp(250_000_000), k.getPlafonMaks());
        assertEquals(6, k.getTenorMin());
        assertEquals(24, k.getTenorMaks());
        assertEquals(21, k.getUsiaMinimal());
        assertEquals(18, k.getUsiaMinimalMenikah());
        assertEquals(60, k.getUsiaMaksJatuhTempo());
        assertEquals(24, k.getLamaUsahaNormal());
        assertEquals(12, k.getLamaUsahaMinimal());
        assertEquals(p("0.4000"), k.getRasioAngsuranNormal());
        assertEquals(p("0.5000"), k.getRasioAngsuranMaks());
        assertEquals(p("1.0000"), k.getCoverageNormal());
        assertEquals(p("0.8000"), k.getCoverageMinimal());
        assertEquals(p("3.0000"), k.getKelipatanPlafonNormal());
        assertEquals(p("5.0000"), k.getKelipatanPlafonMaks());
        assertEquals(p("0.0000"), k.getPorsiModalNasabahMin());
        assertEquals(new KebijakanProduk.Rentang(p("0.0200"), p("0.2000")), k.getRentangNisbahRs());
        assertEquals(new KebijakanProduk.Rentang(p("0.2000"), p("0.6000")), k.getRentangNisbahPls());
        assertEquals(rp(50_000_000), k.getBatasWajibNpwp());
        assertEquals(12, k.getMasaBerlakuPenilaianBulan());
    }

    @Test
    void parameterMusyarakahYangBerbedaDariMudharabah() {
        KebijakanProduk k = KebijakanProduk.untuk(JenisAkad.MUSYARAKAH);
        assertEquals(rp(10_000_000), k.getPlafonMin());
        assertEquals(rp(500_000_000), k.getPlafonMaks());
        assertEquals(36, k.getTenorMaks());
        assertEquals(p("0.2000"), k.getPorsiModalNasabahMin());
        assertEquals(k.getRentangNisbahPls(), k.rentangNisbah(JenisMetodeBagiHasil.PROFIT_LOSS_SHARING));
        assertEquals(k.getRentangNisbahRs(), k.rentangNisbah(JenisMetodeBagiHasil.REVENUE_SHARING));
    }

    @Test
    void rentangMemuatKeduaUjung() {
        KebijakanProduk.Rentang r = KebijakanProduk.untuk(JenisAkad.MUDHARABAH).getRentangNisbahRs();
        assertTrue(r.memuat(p("0.02")));
        assertTrue(r.memuat(p("0.2")));
        assertFalse(r.memuat(p("0.0199")));
        assertFalse(r.memuat(p("0.2001")));
    }

    @ParameterizedTest
    @CsvSource({
            "100000000, false, 1, false",
            "100000001, false, 2, false",
            "250000000, false, 2, false",
            "250000001, false, 2, true",
            "60000000,  true,  1, true"
    })
    void tingkatWewenangDiKeduaSisiBatas(long plafon, boolean eskalasi, int anggota, boolean kepalaCabang) {
        TingkatWewenang t = MatriksWewenang.standar().tingkatUntuk(rp(plafon), eskalasi);
        assertEquals(anggota, t.getJumlahAnggota());
        assertEquals(kepalaCabang, t.isPerluKepalaCabang());
    }

    private static KeputusanKomite setuju(AnggotaKomite a) {
        return new KeputusanKomite(a, LocalDateTime.of(2026, 11, 27, 10, 0), HasilKeputusan.SETUJU,
                null, null, null, "Usaha stabil dan analisis AO lengkap.");
    }

    @Test
    void rp100JutaCukupSatuPersetujuanRp100JutaLebihSatuButuhDua() {
        MatriksWewenang m = MatriksWewenang.standar();
        List<KeputusanKomite> satu = List.of(setuju(DataUji.komite("budi")));
        assertTrue(m.tingkatUntuk(rp(100_000_000), false).terpenuhi(satu));
        assertFalse(m.tingkatUntuk(rp(100_000_001), false).terpenuhi(satu));
        assertTrue(m.tingkatUntuk(rp(100_000_001), false)
                .terpenuhi(List.of(setuju(DataUji.komite("budi")), setuju(DataUji.komite("dewi")))));
    }

    @Test
    void pemutusYangSamaTidakDihitungDuaKali() {
        AnggotaKomite budi = DataUji.komite("budi");
        assertFalse(MatriksWewenang.standar().tingkatUntuk(rp(200_000_000), false)
                .terpenuhi(List.of(setuju(budi), setuju(budi))));
    }

    @Test
    void diAtas250JutaButuhDuaAnggotaDanKepalaCabang() {
        TingkatWewenang t = MatriksWewenang.standar().tingkatUntuk(rp(300_000_000), false);
        assertEquals(3, t.persetujuanDibutuhkan());
        assertFalse(t.terpenuhi(List.of(setuju(DataUji.komite("budi")), setuju(DataUji.komite("dewi")),
                setuju(DataUji.komite("eko")))));
        assertTrue(t.terpenuhi(List.of(setuju(DataUji.komite("budi")), setuju(DataUji.komite("dewi")),
                setuju(DataUji.kepalaCabang()))));
    }

    @Test
    void keputusanTolakTidakDihitungSebagaiPersetujuan() {
        KeputusanKomite tolak = new KeputusanKomite(DataUji.komite("budi"), LocalDateTime.of(2026, 11, 27, 10, 0),
                HasilKeputusan.TOLAK, null, null, null, "Tidak layak");
        assertFalse(MatriksWewenang.standar().tingkatUntuk(rp(50_000_000), false).terpenuhi(List.of(tolak)));
    }
}
