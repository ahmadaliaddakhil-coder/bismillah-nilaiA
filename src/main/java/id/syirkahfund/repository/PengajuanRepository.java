package id.syirkahfund.repository;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;

import java.util.List;

/**
 * Penyimpanan pengajuan pembiayaan.
 * Dikerjakan di TOLERAN-26.
 */
public interface PengajuanRepository extends Repository<Pengajuan, String> {

    List<Pengajuan> cariByStatus(StatusPengajuan s);

    List<Pengajuan> cariByNasabah(Nasabah n);
}
