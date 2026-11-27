package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.LocalDate;

/**
 * Data pendukung yang dibaca aturan saat validasi: tanggal (domain tidak membaca jam sistem), pengguna, matriks, repository.
 * Dikerjakan di TOLERAN-17.
 */
public record KonteksValidasi(LocalDate tanggal, Pengguna pengguna, MatriksWewenang matriks,
                              PengajuanRepository pengajuanRepo, PembiayaanRepository pembiayaanRepo) {

    public KebijakanProduk kebijakan(JenisAkad akad) {
        return KebijakanProduk.untuk(akad);
    }
}
