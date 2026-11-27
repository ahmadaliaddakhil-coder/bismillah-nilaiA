package id.syirkahfund.service.dto;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;

import java.util.List;

/**
 * Input form pengajuan (Form 3–4) yang dioper UI ke PengajuanService.simpanDraft.
 * Dikerjakan di TOLERAN-39.
 */
public record FormPengajuan(String idUsaha, JenisAkad jenisAkad, Money plafon, int tenorBulan,
                            TujuanPenggunaan tujuan, List<RincianPenggunaanDana> rincianDana, Money modalNasabah,
                            String sumberModalNasabah, Money proyeksiPendapatan, List<Jaminan> daftarJaminan) {
}
