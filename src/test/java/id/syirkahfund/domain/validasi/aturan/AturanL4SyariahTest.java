package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pembiayaan.KasusKerugian;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pembiayaan.SetoranPembiayaan;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.YearMonth;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-35 (VR-32, VR-33) dan TOLERAN-36 (VR-34 s.d. VR-37). */
class AturanL4SyariahTest {

    private final KonteksValidasi k = DataUji.konteks(null);

    private static String hasil(List<Pelanggaran> p) {
        return p.isEmpty() ? "LULUS" : p.get(0).getKeparahan().name();
    }

    @ParameterizedTest
    @EnumSource(value = KategoriUsaha.class, names = {"MINUMAN_KERAS", "PERJUDIAN", "PRODUK_BABI", "RENTENIR"})
    void vr32UsahaTidakHalalError(KategoriUsaha kategori) {
        assertEquals("ERROR", hasil(new VR32UsahaHalal().periksa(DataUji.usaha(kategori), k)));
    }

    @Test
    void vr32KulinerLulus() {
        assertTrue(new VR32UsahaHalal().periksa(DataUji.usahaSiti(), k).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"PERALATAN_USAHA, LULUS", "STOK_BARANG, LULUS", "KONSUMTIF, ERROR", "PELUNASAN_UTANG, ERROR"})
    void vr33TujuanProduktif(TujuanPenggunaan tujuan, String harapan) {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), rp(60_000_000), tujuan);
        assertEquals(harapan, hasil(new VR33TujuanProduktif().periksa(p, k)));
    }

    @Test
    void vr34NisbahSahLulus() {
        Pengajuan p = DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()),
                DataUji.analisisSiti(DataUji.ao()));
        assertTrue(new VR34NisbahPersen().periksa(p, k).isEmpty());
    }

    private static Pengajuan denganNisbah(String persenBank, JenisMetodeBagiHasil metode) {
        return DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()),
                DataUji.analisis(rp(9_500_000), rp(60_000_000), persenBank, metode, DataUji.skorSiti()));
    }

    @ParameterizedTest
    @CsvSource({
            "1.99, REVENUE_SHARING, ESKALASI",
            "2, REVENUE_SHARING, LULUS",
            "20, REVENUE_SHARING, LULUS",
            "20.01, REVENUE_SHARING, ESKALASI",
            "19.99, PROFIT_LOSS_SHARING, ESKALASI",
            "20, PROFIT_LOSS_SHARING, LULUS",
            "60, PROFIT_LOSS_SHARING, LULUS",
            "60.01, PROFIT_LOSS_SHARING, ESKALASI"
    })
    void vr35RentangNisbahDiKeduaSisi(String persen, JenisMetodeBagiHasil metode, String harapan) {
        assertEquals(harapan, hasil(new VR35RentangNisbah().periksa(denganNisbah(persen, metode), k)));
    }

    @Test
    void vr35NisbahRs25PersenEskalasiDanMatriksMintaKepalaCabang() {
        Pengajuan p = denganNisbah("25", JenisMetodeBagiHasil.REVENUE_SHARING);
        List<Pelanggaran> hasil = new VR35RentangNisbah().periksa(p, k);
        assertEquals("ESKALASI", hasil(hasil));
        assertTrue(hasil.get(0).getPesan().contains("25%") && hasil.get(0).getPesan().contains("2%–20%"),
                hasil.get(0).getPesan());

        p.getAnalisis().catatHasilValidasi(new HasilValidasi(hasil));
        assertTrue(p.tingkatWewenang(MatriksWewenang.standar()).isPerluKepalaCabang());
    }

    private static Pembiayaan pembiayaan() {
        return new PembiayaanFactory(DataUji.JAM).buatDari(DataUji.akadSah(JenisAkad.MUDHARABAH, rp(60_000_000),
                Money.NOL, Nisbah.bankPersen("10"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
    }

    @Test
    void vr36KerugianKeNasabahHanyaOlehKomite() {
        KasusKerugian lalai = new KasusKerugian(pembiayaan(), rp(10_000_000), true);
        assertEquals("ERROR", hasil(new VR36KerugianKeNasabah().periksa(lalai, DataUji.konteks(DataUji.ao()))));
        assertTrue(new VR36KerugianKeNasabah().periksa(lalai, DataUji.konteks(DataUji.komite("budi"))).isEmpty());
        KasusKerugian tidakLalai = new KasusKerugian(pembiayaan(), rp(10_000_000), false);
        assertTrue(new VR36KerugianKeNasabah().periksa(tidakLalai, DataUji.konteks(DataUji.ao())).isEmpty());
    }

    @Test
    void vr37TazirHanyaUntukNasabahMampuMenunda() {
        Pembiayaan p = pembiayaan();
        Setoran denganTazir = new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000), rp(0),
                rp(50_000), "R1");
        assertEquals("ERROR", hasil(new VR37Tazir().periksa(new SetoranPembiayaan(p, denganTazir), k)));
        Setoran tanpaTazir = new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000), rp(0), rp(0), "R2");
        assertTrue(new VR37Tazir().periksa(new SetoranPembiayaan(p, tanpaTazir), k).isEmpty());

        p.tandaiMampuMenunda(DataUji.ao());
        assertTrue(new VR37Tazir().periksa(new SetoranPembiayaan(p, denganTazir), k).isEmpty());
    }
}
