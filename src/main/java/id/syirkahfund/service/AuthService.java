package id.syirkahfund.service;

import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.PenggunaRepository;

import java.util.Objects;

/**
 * Login/logout dan pemeriksaan hak akses pengguna aktif (VR-38) untuk semua service lain.
 * Dikerjakan di TOLERAN-39.
 */
public class AuthService {

    private final PenggunaRepository penggunaRepo;
    private Pengguna penggunaAktif;

    public AuthService(PenggunaRepository penggunaRepo) {
        this.penggunaRepo = Objects.requireNonNull(penggunaRepo, "penggunaRepo");
    }

    public Pengguna login(String username, String password) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    public void logout() {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    public Pengguna getPenggunaAktif() {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    /** @throws id.syirkahfund.domain.common.AksesDitolakException bila pengguna aktif tidak boleh melakukan aksi */
    public void wajibBoleh(Aksi aksi) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }
}
