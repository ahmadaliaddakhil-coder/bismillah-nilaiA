package id.syirkahfund.repository;

import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pengguna.Nasabah;

import java.util.List;

/**
 * Penyimpanan pembiayaan yang sudah dicairkan.
 * Dikerjakan di TOLERAN-26.
 */
public interface PembiayaanRepository extends Repository<Pembiayaan, String> {

    List<Pembiayaan> cariByNasabah(Nasabah n);

    /** Pembiayaan yang belum ditutup (AKTIF atau BERMASALAH). */
    List<Pembiayaan> cariAktif();
}
