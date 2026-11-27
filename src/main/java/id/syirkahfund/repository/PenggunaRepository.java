package id.syirkahfund.repository;

import id.syirkahfund.domain.pengguna.Pengguna;

import java.util.Optional;

/**
 * Penyimpanan semua jenis pengguna (nasabah, AO, komite, admin).
 * Dikerjakan di TOLERAN-26.
 */
public interface PenggunaRepository extends Repository<Pengguna, String> {

    Optional<Pengguna> cariByUsername(String username);
}
