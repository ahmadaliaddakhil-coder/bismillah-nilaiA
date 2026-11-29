package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-37: VR-38 s.d. VR-42. */
class AturanL5OtorisasiTest {

    private final MatriksWewenang matriks = MatriksWewenang.standar();

    @Test
    void vr38PeranBolehAksi() {
        VR38PeranBolehAksi<Object> putuskan = new VR38PeranBolehAksi<>(Aksi.PUTUSKAN);
        assertEquals(1, putuskan.periksa("x", DataUji.konteks(DataUji.ao())).size());
        assertTrue(putuskan.periksa("x", DataUji.konteks(DataUji.komite("budi"))).isEmpty());
        assertEquals(1, putuskan.periksa("x", DataUji.konteks(null)).size());
    }

    @Test
    void vr39TransisiStatus() {
        Pengajuan p = DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti());
        KonteksValidasi k = DataUji.konteks(null);
        assertTrue(new VR39TransisiStatusSah(StatusPengajuan.DIAJUKAN).periksa(p, k).isEmpty());
        assertEquals(1, new VR39TransisiStatusSah(StatusPengajuan.DISETUJUI).periksa(p, k).size());
    }

    /** Pengajuan DIANALISIS dengan plafon tertentu, dianalisis oleh {@code ao}. */
    private static Pengajuan dianalisis(long plafon, AccountOfficer ao) {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), rp(plafon),
                TujuanPenggunaan.PERALATAN_USAHA);
        HasilAnalisis a = new HasilAnalisis(ao, rp(100_000_000), DataUji.skorSiti(), rp(plafon),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING);
        DataUji.denganAnalisis(p, a);
        a.catatHasilValidasi(HasilValidasi.lulus());
        p.catatAnalisis(a);
        return p;
    }

    @Test
    void ac09AoYangMenganalisisTidakBolehMemutuskan() {
        AccountOfficer ao = DataUji.ao();
        Pengajuan p = dianalisis(60_000_000, ao);
        List<Pelanggaran> olehAo = new VR40PemutusBukanAnalis().periksa(p, DataUji.konteks(ao));
        assertEquals(1, olehAo.size());

        // akun komite dengan username yang sama dengan AO tetap ditolak
        AnggotaKomite samaUsername = new AnggotaKomite(ao.getUsername(), DataUji.hash("x"), "Rina", "KM-9",
                JabatanKomite.ANGGOTA_KOMITE);
        assertEquals(1, new VR40PemutusBukanAnalis().periksa(p, DataUji.konteks(samaUsername)).size());
        assertTrue(new VR40PemutusBukanAnalis().periksa(p, DataUji.konteks(DataUji.komite("budi"))).isEmpty());
    }

    private static KeputusanKomite setuju(AnggotaKomite a) {
        return new KeputusanKomite(a, DataUji.HARI_INI.atTime(10, 0), HasilKeputusan.SETUJU, null, null, null,
                "Disetujui sesuai analisis AO yang lengkap.");
    }

    @ParameterizedTest
    @CsvSource({
            "100000000, DISETUJUI",
            "100000001, DIANALISIS",
            "250000000, DIANALISIS",
            "250000001, DIANALISIS"
    })
    void vr41SatuPersetujuan(long plafon, StatusPengajuan harapan) {
        Pengajuan p = dianalisis(plafon, DataUji.ao());
        p.tambahKeputusan(setuju(DataUji.komite("budi")), matriks);
        assertEquals(harapan, p.getStatus());
        boolean eskalasi = !new VR41JumlahPemutus().periksa(p, DataUji.konteks(null)).isEmpty();
        assertEquals(harapan == StatusPengajuan.DIANALISIS, eskalasi);
    }

    @ParameterizedTest
    @CsvSource({"250000000, DISETUJUI", "250000001, DIANALISIS"})
    void vr41DuaPersetujuanDiBatas250Juta(long plafon, StatusPengajuan harapan) {
        Pengajuan p = dianalisis(plafon, DataUji.ao());
        p.tambahKeputusan(setuju(DataUji.komite("budi")), matriks);
        p.tambahKeputusan(setuju(DataUji.komite("dewi")), matriks);
        assertEquals(harapan, p.getStatus());
    }

    @Test
    void vr41PesanMenyebutKepalaCabang() {
        Pengajuan p = dianalisis(300_000_000, DataUji.ao());
        p.tambahKeputusan(setuju(DataUji.komite("budi")), matriks);
        Pelanggaran e = new VR41JumlahPemutus().periksa(p, DataUji.konteks(null)).get(0);
        assertEquals(TingkatKeparahan.ESKALASI, e.getKeparahan());
        assertTrue(e.getPesan().contains("masih butuh 2 persetujuan lagi, termasuk Kepala Cabang"), e.getPesan());
    }

    @Test
    void vr42WarningTanpaJustifikasiError() {
        AccountOfficer ao = DataUji.ao();
        HasilAnalisis a = DataUji.analisisSiti(ao);
        Pengajuan p = DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()), a);
        KonteksValidasi k = DataUji.konteks(ao);
        assertEquals(1, new VR42JustifikasiWarning().periksa(p, k).size()); // belum dipratinjau

        Pelanggaran w = new Pelanggaran("VR-24", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING, "rasio", "x");
        a.catatHasilValidasi(new HasilValidasi(List.of(w)));
        Pelanggaran e = new VR42JustifikasiWarning().periksa(p, k).get(0);
        assertTrue(e.getPesan().contains("VR-24"));

        w.beriJustifikasi("Ada kontrak katering kantor tetap.", ao);
        assertTrue(new VR42JustifikasiWarning().periksa(p, k).isEmpty());
    }
}
