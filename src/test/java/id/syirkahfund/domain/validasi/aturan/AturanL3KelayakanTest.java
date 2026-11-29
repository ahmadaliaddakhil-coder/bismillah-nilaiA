package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.nasabah.HubunganPemilik;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.Skor5C;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-33: VR-17 s.d. VR-21, VR-27 s.d. VR-31. Nilai "LULUS" berarti tidak ada pelanggaran. */
class AturanL3KelayakanTest {

    private final KonteksValidasi k = DataUji.konteks(null);

    private static String hasil(List<Pelanggaran> p) {
        return p.isEmpty() ? "LULUS" : p.get(0).getKeparahan().name();
    }

    private static Pengajuan pengajuan(JenisAkad akad, long plafon, int tenor) {
        return DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), akad, rp(plafon), tenor,
                akad == JenisAkad.MUDHARABAH ? Money.NOL : rp(20_000_000), TujuanPenggunaan.PERALATAN_USAHA,
                List.of());
    }

    @ParameterizedTest
    @CsvSource({
            "20, BELUM_MENIKAH, ERROR",
            "21, BELUM_MENIKAH, LULUS",
            "20, MENIKAH, LULUS",
            "18, MENIKAH, LULUS",
            "17, MENIKAH, ERROR"
    })
    void vr17UsiaMinimal(int usia, StatusPerkawinan status, String harapan) {
        Nasabah n = DataUji.nasabahLahir(DataUji.HARI_INI.minusYears(usia), status);
        assertEquals(harapan, hasil(new VR17UsiaMinimal().periksa(n, k)));
    }

    @ParameterizedTest
    @CsvSource({"35, 24, LULUS", "36, 24, LULUS", "37, 24, ERROR", "36, 36, ERROR"})
    void vr18UsiaSaatJatuhTempoMaks60(int usiaSekarang, int tenor, String harapan) {
        // usia sekarang = usiaSekarang + 22 → 57/58/59/58; saat jatuh tempo → 59/60/61/61
        Nasabah n = DataUji.nasabahLahir(DataUji.HARI_INI.minusYears(usiaSekarang + 22L), StatusPerkawinan.MENIKAH);
        Pengajuan p = DataUji.pengajuan(n, DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(60_000_000), tenor,
                rp(20_000_000), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(harapan, hasil(new VR18UsiaJatuhTempo().periksa(p, k)));
    }

    @ParameterizedTest
    @CsvSource({"24, LULUS", "23, WARNING", "12, WARNING", "11, ERROR"})
    void vr19LamaUsaha(int bulan, String harapan) {
        assertEquals(harapan, hasil(new VR19LamaUsaha().periksa(DataUji.usahaBerumur(bulan), k)));
    }

    @ParameterizedTest
    @CsvSource({
            "MUDHARABAH, 4999999, ERROR",
            "MUDHARABAH, 5000000, LULUS",
            "MUDHARABAH, 250000000, LULUS",
            "MUDHARABAH, 250000001, ERROR",
            "MUSYARAKAH, 9999999, ERROR",
            "MUSYARAKAH, 500000000, LULUS",
            "MUSYARAKAH, 500000001, ERROR"
    })
    void vr20RentangPlafon(JenisAkad akad, long plafon, String harapan) {
        assertEquals(harapan, hasil(new VR20RentangPlafon().periksa(pengajuan(akad, plafon, 12), k)));
    }

    @ParameterizedTest
    @CsvSource({
            "MUDHARABAH, 5, ERROR", "MUDHARABAH, 6, LULUS", "MUDHARABAH, 24, LULUS", "MUDHARABAH, 25, ERROR",
            "MUSYARAKAH, 36, LULUS", "MUSYARAKAH, 37, ERROR"
    })
    void vr21RentangTenor(JenisAkad akad, int tenor, String harapan) {
        assertEquals(harapan, hasil(new VR21RentangTenor().periksa(pengajuan(akad, 60_000_000, tenor), k)));
    }

    @Test
    void vr27BuSitiTanpaNpwpError() {
        Pengajuan p = DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti());
        List<Pelanggaran> hasil = new VR27NpwpWajib().periksa(p, k);
        assertEquals(1, hasil.size());
        assertTrue(hasil.get(0).getPesan().contains("Rp50.000.000"));
    }

    @ParameterizedTest
    @CsvSource(value = {"50000000, NULL, LULUS", "50000001, NULL, ERROR", "50000001, 123456789012345, LULUS"},
            nullValues = "NULL")
    void vr27BatasNpwp(long plafon, String npwp, String harapan) {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(LocalDate.of(1985, 3, 14), npwp), DataUji.usahaSiti(),
                JenisAkad.MUSYARAKAH, rp(plafon), 24, rp(20_000_000), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(harapan, hasil(new VR27NpwpWajib().periksa(p, k)));
    }

    @ParameterizedTest
    @CsvSource({"37, LULUS", "38, WARNING"})
    void vr28SisaSewaDibandingTenor(int tenor, String harapan) {
        // sisa sewa Bu Siti per 27-11-2026 = 37 bulan
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(60_000_000),
                tenor, rp(20_000_000), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(harapan, hasil(new VR28SisaMasaSewa().periksa(p, k)));
    }

    @Test
    void vr29PembiayaanBermasalahError() {
        Pembiayaan lama = new PembiayaanFactory(DataUji.JAM).buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH,
                rp(60_000_000), rp(20_000_000), Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
        Nasabah pemilik = lama.getAkad().getPengajuan().getNasabah();
        InMemoryPembiayaanRepository repo = new InMemoryPembiayaanRepository();
        repo.simpan(lama);
        KonteksValidasi konteks = new KonteksValidasi(DataUji.HARI_INI, null, MatriksWewenang.standar(),
                new InMemoryPengajuanRepository(), repo);

        assertTrue(new VR29TanpaPembiayaanBermasalah().periksa(pemilik, konteks).isEmpty());
        lama.tandaiBermasalah();
        assertEquals(1, new VR29TanpaPembiayaanBermasalah().periksa(pemilik, konteks).size());
    }

    @ParameterizedTest
    @CsvSource({
            "4,4,4,3,3, LULUS",
            "4,4,3,3,3, WARNING",
            "3,3,3,3,2, ERROR",
            "1,5,5,5,4, ERROR"
    })
    void vr30Skor5C(int a, int b, int c, int d, int e, String harapan) {
        Pengajuan p = DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()),
                DataUji.analisis(rp(9_500_000), rp(60_000_000), "3", JenisMetodeBagiHasil.REVENUE_SHARING,
                        new Skor5C(a, b, c, d, e, Map.of())));
        assertEquals(harapan, hasil(new VR30Skor5C().periksa(p, k)));
    }

    @ParameterizedTest
    @CsvSource({"2025-11-27, LULUS", "2025-11-26, WARNING"})
    void vr31PenilaianJaminanMaks12Bulan(LocalDate dinilai, String harapan) {
        Jaminan j = new Jaminan(JenisJaminan.SHM, "SHM-1", "Siti", HubunganPemilik.SENDIRI, rp(100_000_000), dinilai);
        assertEquals(harapan, hasil(new VR31MasaPenilaianJaminan().periksa(j, k)));
    }

    @Test
    void pesanWarningMenyebutNilaiAktualDanBatas() {
        Pelanggaran p = new VR19LamaUsaha().periksa(DataUji.usahaBerumur(23), k).get(0);
        assertEquals(TingkatKeparahan.WARNING, p.getKeparahan());
        assertTrue(p.getPesan().contains("23 bulan") && p.getPesan().contains("24 bulan"), p.getPesan());
    }
}
