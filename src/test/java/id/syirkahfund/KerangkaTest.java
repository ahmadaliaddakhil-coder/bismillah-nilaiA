package id.syirkahfund;

import id.syirkahfund.domain.nasabah.JenisJaminan;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Memastikan nilai kontrak bersama (enum) sesuai AGENTS.md. Tidak menguji method TODO. */
class KerangkaTest {

    @Test
    void semuaDelapanStatusPengajuanTersedia() {
        List<String> nama = Arrays.stream(StatusPengajuan.values()).map(Enum::name).toList();
        assertEquals(List.of("DRAFT", "DIAJUKAN", "DIVERIFIKASI", "DIANALISIS", "DISETUJUI",
                "AKAD_DITANDATANGANI", "DITOLAK", "DIBATALKAN"), nama);
    }

    @Test
    void minumanKerasTidakHalalDanKulinerHalal() {
        assertFalse(KategoriUsaha.MINUMAN_KERAS.isHalal());
        assertTrue(KategoriUsaha.KULINER.isHalal());
    }

    @Test
    void faktorLikuidasiBpkbMobilEnamPuluhPersen() {
        assertEquals(0, new BigDecimal("0.60").compareTo(JenisJaminan.BPKB_MOBIL.getFaktorLikuidasi()));
    }

    @Test
    void tujuanKonsumtifTidakProduktif() {
        assertFalse(TujuanPenggunaan.KONSUMTIF.isProduktif());
    }
}
