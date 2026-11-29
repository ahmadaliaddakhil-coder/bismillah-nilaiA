package id.syirkahfund.service;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.HubunganPemilik;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.HasilBagi;
import id.syirkahfund.domain.pembiayaan.JadwalSetoran;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanMusyarakah;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import id.syirkahfund.service.dto.FormPengajuan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TOLERAN-40/41/50: skenario "Dapur Bu Siti" lewat service saja (tanpa UI), dari pengajuan sampai setoran,
 * plus kasus eskalasi Kepala Cabang, ta'zir, kerugian, dan kolektibilitas.
 */
class SkenarioBuSitiTest {

    private Aplikasi app;
    private Nasabah siti;
    private AccountOfficer ao;
    private AnggotaKomite budi;
    private Admin admin;

    @BeforeEach
    void siapkan() {
        app = new Aplikasi();
        siti = DataUji.siti(LocalDate.of(1985, 3, 14), "12.345.678.9-012.345");
        ao = DataUji.ao();
        budi = DataUji.komite("budi");
        admin = DataUji.admin();
        app.penggunaRepo.simpan(ao);
        app.penggunaRepo.simpan(budi);
        app.penggunaRepo.simpan(admin);
        assertFalse(app.nasabah.simpanNasabah(siti).adaError());
    }

    private static List<String> kode(HasilValidasi h) {
        return h.semua().stream().map(Pelanggaran::getKodeAturan).toList();
    }

    private Pengajuan ajukan(Usaha usaha, Money plafon, int tenor, Money modal, List<RincianPenggunaanDana> rincian,
                             List<Jaminan> jaminan) {
        app.loginSebagai(siti, "siti123");
        app.nasabah.simpanUsaha(siti.getId(), usaha);
        Pengajuan p = app.pengajuan.simpanDraft(new FormPengajuan(usaha.getId(), JenisAkad.MUSYARAKAH, plafon, tenor,
                TujuanPenggunaan.PERALATAN_USAHA, rincian, modal, "Tabungan pribadi", usaha.getPendapatanRataRata(),
                jaminan));
        HasilValidasi hasil = app.pengajuan.ajukan(p.getId());
        assertFalse(hasil.adaError(), hasil.toString());
        return p;
    }

    private Pengajuan ajukanBuSiti() {
        return ajukan(DataUji.usahaSiti(), rp(60_000_000), 24, rp(20_000_000),
                List.of(new RincianPenggunaanDana("Peralatan dapur", rp(35_000_000)),
                        new RincianPenggunaanDana("Renovasi", rp(25_000_000))),
                List.of(DataUji.jaminanSiti()));
    }

    /** AO: verifikasi, pratinjau (2 WARNING), justifikasi, kirim ke komite. */
    private void analisisBuSiti(Pengajuan p) {
        app.loginSebagai(ao, "ao123");
        assertTrue(app.analisis.antreanAo().contains(p));
        app.analisis.verifikasi(p.getId(), new HasilVerifikasi(ao, DataUji.HARI_INI,
                "Warung ramai saat jam makan siang, peralatan lama perlu diganti.", true));
        assertEquals(StatusPengajuan.DIVERIFIKASI, p.getStatus());

        HasilValidasi pratinjau = app.analisis.pratinjauAnalisis(p.getId(), DataUji.analisisSiti(ao));
        assertEquals(List.of("VR-24", "VR-25"), kode(pratinjau));

        HasilValidasi gagal = app.analisis.kirimKeKomite(p.getId());
        assertTrue(kode(gagal).contains("VR-42"));
        assertEquals(StatusPengajuan.DIVERIFIKASI, p.getStatus());

        app.analisis.beriJustifikasi(p.getId(), "VR-24", "Ada kontrak katering kantor Rp5 jt/bulan mulai Desember.");
        app.analisis.beriJustifikasi(p.getId(), "VR-25", "Nasabah menambah jaminan tabungan dalam 3 bulan.");
        HasilValidasi kirim = app.analisis.kirimKeKomite(p.getId());
        assertFalse(kirim.adaError());
        assertEquals(StatusPengajuan.DIANALISIS, p.getStatus());
    }

    private KeputusanKomite setuju(AnggotaKomite a) {
        return new KeputusanKomite(a, DataUji.HARI_INI.atTime(10, 0), HasilKeputusan.SETUJU, null, null, null,
                "Usaha stabil, warning sudah dijustifikasi AO dengan wajar.");
    }

    /** Sampai dana cair; mengembalikan pembiayaan AKTIF. */
    private Pembiayaan cairkanBuSiti() {
        Pengajuan p = ajukanBuSiti();
        analisisBuSiti(p);

        app.loginSebagai(budi, "komite123");
        assertEquals(1, app.keputusan.persetujuanKurang(p.getId()).getJumlahAnggota());
        assertFalse(app.keputusan.putuskan(p.getId(), setuju(budi)).adaError());
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
        assertNull(app.keputusan.persetujuanKurang(p.getId()));

        app.loginSebagai(siti, "siti123");
        Akad akad = app.akad.buatAkad(p.getId());
        app.akad.tandaTangan(akad.getNomor(), siti);

        app.loginSebagai(admin, "admin123");
        assertThrows(ValidasiGagalException.class, () -> app.akad.cairkan(akad.getNomor())); // bank belum TTD
        app.akad.tandaTangan(akad.getNomor(), admin);
        assertEquals(StatusPengajuan.AKAD_DITANDATANGANI, p.getStatus());
        Pembiayaan pembiayaan = app.akad.cairkan(akad.getNomor());
        assertThrows(ValidasiGagalException.class, () -> app.akad.cairkan(akad.getNomor()));
        return pembiayaan;
    }

    private static LaporanUsaha laporan(YearMonth periode, long pendapatan, Nasabah oleh, LocalDate kirim) {
        return new LaporanUsaha(periode, rp(pendapatan), rp(27_000_000), rp(8_000_000), "NOTA-" + periode, kirim, oleh);
    }

    @Test
    void buSitiDariDiajukanSampaiAktifLaluBulanPertama() {
        Pembiayaan p = cairkanBuSiti();
        assertInstanceOf(PembiayaanMusyarakah.class, p);
        assertEquals(StatusPembiayaan.AKTIF, p.getStatus());
        assertEquals(rp(60_000_000), p.getSisaPokok());
        assertEquals(24, p.getJadwal().size());

        app.loginSebagai(siti, "siti123");
        HasilBagi bagi = app.bagiHasil.kirimLaporan(p.getId(),
                laporan(YearMonth.of(2026, 11), 45_000_000, siti, DataUji.HARI_INI));
        assertEquals(rp(1_350_000), bagi.getBagianBank());
        assertEquals(rp(43_650_000), bagi.getBagianNasabah());
        assertEquals(rp(3_850_000), app.pembayaran.tagihanBerikutnya(p.getId()));

        app.pembayaran.bayar(p.getId(), new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000),
                rp(1_350_000), Money.NOL, "TRF-001"));
        assertEquals(rp(57_500_000), p.getSisaPokok());
        assertEquals(rp(2_500_000), app.pembayaran.tagihanBerikutnya(p.getId()));
    }

    /** TOLERAN-58: bayar pokok dengan bagi hasil Rp0 tidak menghapus bagian bank Rp1.350.000. */
    @Test
    void bagiHasilNolTidakMenghapusUtangBagiHasil() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        app.bagiHasil.kirimLaporan(p.getId(), laporan(YearMonth.of(2026, 11), 45_000_000, siti, DataUji.HARI_INI));

        app.pembayaran.bayar(p.getId(), new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000),
                Money.NOL, Money.NOL, "TRF-001"));

        assertEquals(rp(57_500_000), p.getSisaPokok());
        assertEquals(rp(1_350_000), p.bagiHasilTerutang());
        assertEquals(rp(3_850_000), app.pembayaran.tagihanBerikutnya(p.getId()));
    }

    /** TOLERAN-58: bagi hasil melebihi utang periode → ERROR, setoran tidak dicatat. */
    @Test
    void bagiHasilMelebihiUtangPeriodeDitolak() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        app.bagiHasil.kirimLaporan(p.getId(), laporan(YearMonth.of(2026, 11), 45_000_000, siti, DataUji.HARI_INI));

        ValidasiGagalException e = assertThrows(ValidasiGagalException.class, () -> app.pembayaran.bayar(p.getId(),
                new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000), rp(1_350_001), Money.NOL,
                        "TRF-LEBIH")));

        assertEquals(List.of("bagiHasil"), e.getHasil().semua().stream().map(Pelanggaran::getField).toList());
        assertEquals(rp(60_000_000), p.getSisaPokok());
        assertTrue(p.getDaftarSetoran().isEmpty());
        assertEquals(rp(1_350_000), p.bagiHasilTerutang());
    }

    @Test
    void ac11SetoranTerakhirLewatServiceMembuatLunas() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        for (JadwalSetoran j : p.getJadwal()) {
            app.pembayaran.bayar(p.getId(), new Setoran(j.getJatuhTempo(), YearMonth.from(j.getJatuhTempo()),
                    j.getPokok(), Money.NOL, Money.NOL, "TRF-" + j.getKe()));
        }
        assertEquals(StatusPembiayaan.LUNAS, p.getStatus());
        assertTrue(app.pembiayaanRepo.cariAktif().isEmpty());
    }

    @Test
    void laporanDenganErrorTidakMenghasilkanBagiHasil() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        ValidasiGagalException e = assertThrows(ValidasiGagalException.class, () -> app.bagiHasil.kirimLaporan(
                p.getId(), laporan(YearMonth.of(2027, 1), 45_000_000, siti, DataUji.HARI_INI)));
        assertTrue(kode(e.getHasil()).contains("VR-14"));
        assertTrue(p.getDaftarBagiHasil().isEmpty());
    }

    @Test
    void ac09AoTidakBisaMemutuskan() {
        Pengajuan p = ajukanBuSiti();
        analisisBuSiti(p);
        assertThrows(AksesDitolakException.class, () -> app.keputusan.putuskan(p.getId(), setuju(budi)));
        assertEquals(StatusPengajuan.DIANALISIS, p.getStatus());
    }

    @Test
    void plafon300JutaButuhKepalaCabang() {
        Usaha besar = new Usaha("Katering Bu Siti", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null,
                LocalDate.of(2020, 1, 1), StatusTempatUsaha.MILIK_SENDIRI, null, 15,
                rp(120_000_000), rp(60_000_000), rp(20_000_000));
        Jaminan shm = new Jaminan(JenisJaminan.SHM, "SHM-123", "Siti Aminah", HubunganPemilik.SENDIRI,
                rp(400_000_000), LocalDate.of(2026, 9, 1));
        Pengajuan p = ajukan(besar, rp(300_000_000), 36, rp(80_000_000),
                List.of(new RincianPenggunaanDana("Dapur produksi", rp(300_000_000))), List.of(shm));

        app.loginSebagai(ao, "ao123");
        app.analisis.verifikasi(p.getId(), new HasilVerifikasi(ao, DataUji.HARI_INI, "Dapur produksi aktif.", true));
        HasilValidasi pratinjau = app.analisis.pratinjauAnalisis(p.getId(), new HasilAnalisis(ao, rp(40_000_000),
                DataUji.skorSiti(), rp(300_000_000), Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING));
        assertTrue(pratinjau.semua().isEmpty(), pratinjau.toString());
        assertFalse(app.analisis.kirimKeKomite(p.getId()).adaError());

        AnggotaKomite dewi = DataUji.komite("dewi");
        AnggotaKomite kacab = DataUji.kepalaCabang();
        app.loginSebagai(budi, "komite123");
        HasilValidasi h1 = app.keputusan.putuskan(p.getId(), setuju(budi));
        assertEquals(List.of("VR-41"), kode(h1));
        assertEquals(TingkatKeparahan.ESKALASI, h1.semua().get(0).getKeparahan());
        assertTrue(h1.semua().get(0).getPesan().contains("Kepala Cabang"));
        assertTrue(app.keputusan.antreanKomite().isEmpty()); // budi sudah memutuskan

        app.loginSebagai(dewi, "komite123");
        app.keputusan.putuskan(p.getId(), setuju(dewi));
        assertEquals(StatusPengajuan.DIANALISIS, p.getStatus());

        app.loginSebagai(kacab, "kacab123");
        assertTrue(app.keputusan.putuskan(p.getId(), setuju(kacab)).semua().isEmpty());
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
    }

    @Test
    void ac12LewatJatuhTempoBermasalahSetelahDibayarAktif() {
        Pembiayaan p = cairkanBuSiti(); // jatuh tempo pertama 27-12-2026
        app.jam.setel(LocalDate.of(2026, 12, 28));
        app.pemantauan.perbaruiKolektibilitas();
        assertEquals(StatusPembiayaan.BERMASALAH, p.getStatus());
        assertEquals(List.of("VR-45"), app.pemantauan.daftarPeringatan().stream()
                .map(Pelanggaran::getKodeAturan).toList());

        app.loginSebagai(siti, "siti123");
        JadwalSetoran pertama = p.getJadwal().get(0);
        app.pembayaran.bayar(p.getId(), new Setoran(LocalDate.of(2026, 12, 28), YearMonth.of(2026, 12),
                pertama.getPokok(), Money.NOL, Money.NOL, "TRF-TELAT"));
        assertEquals(StatusPembiayaan.AKTIF, p.getStatus());
        app.pemantauan.perbaruiKolektibilitas();
        assertEquals(StatusPembiayaan.AKTIF, p.getStatus());
        assertTrue(app.pemantauan.daftarPeringatan().isEmpty());
    }

    @Test
    void tazirHanyaUntukNasabahMampuMenundaDanMasukDanaSosial() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        Setoran denganTazir = new Setoran(DataUji.HARI_INI, YearMonth.of(2026, 11), rp(2_500_000), Money.NOL,
                rp(100_000), "TRF-T");
        ValidasiGagalException e = assertThrows(ValidasiGagalException.class,
                () -> app.pembayaran.bayar(p.getId(), denganTazir));
        assertTrue(kode(e.getHasil()).contains("VR-37"));
        assertEquals(rp(60_000_000), p.getSisaPokok());

        p.tandaiMampuMenunda(ao);
        app.pembayaran.bayar(p.getId(), denganTazir);
        assertEquals(rp(100_000), app.danaSosial.getSaldo());
        assertEquals(rp(57_500_000), p.getSisaPokok());
    }

    @Test
    void kerugianMusyarakahSesuaiPorsiModalDanBebanLalaiHanyaOlehKomite() {
        Pembiayaan p = cairkanBuSiti(); // modal bank 60 jt, nasabah 20 jt → 75% : 25%
        app.loginSebagai(ao, "ao123");
        PembagianKerugian k = app.bagiHasil.catatKerugian(p.getId(), rp(10_000_000), false);
        assertEquals(rp(7_500_000), k.getTanggunganBank());
        assertEquals(rp(2_500_000), k.getTanggunganNasabah());
        ValidasiGagalException e = assertThrows(ValidasiGagalException.class,
                () -> app.bagiHasil.catatKerugian(p.getId(), rp(10_000_000), true));
        assertTrue(kode(e.getHasil()).contains("VR-36"));

        app.loginSebagai(budi, "komite123");
        assertTrue(app.bagiHasil.catatKerugian(p.getId(), rp(10_000_000), true).isNasabahLalai());
    }

    @Test
    void setoranMelebihiSisaPokokDitolak() {
        Pembiayaan p = cairkanBuSiti();
        app.loginSebagai(siti, "siti123");
        assertThrows(ValidasiGagalException.class, () -> app.pembayaran.bayar(p.getId(), new Setoran(DataUji.HARI_INI,
                YearMonth.of(2026, 11), rp(60_000_001), Money.NOL, Money.NOL, "X")));
    }
}
