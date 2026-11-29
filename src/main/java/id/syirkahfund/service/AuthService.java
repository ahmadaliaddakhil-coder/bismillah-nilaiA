package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.PenggunaRepository;

import java.util.Objects;

/**
 * Login/logout dan pemeriksaan hak akses pengguna aktif (VR-38) untuk semua service lain.
 * Satu instance dibuat di Main dan dibagi ke semua service.
 */
public class AuthService {

    private final PenggunaRepository penggunaRepo;
    private Pengguna penggunaAktif;

    public AuthService(PenggunaRepository penggunaRepo) {
        this.penggunaRepo = Objects.requireNonNull(penggunaRepo, "penggunaRepo");
    }

    /** @throws AksesDitolakException jika username tidak ada atau password salah (pesan sama, demi keamanan) */
    public Pengguna login(String username, String password) {
        Pengguna p = penggunaRepo.cariByUsername(username == null ? "" : username.trim())
                .filter(u -> u.cekPassword(password))
                .orElseThrow(() -> new AksesDitolakException("Username atau password salah."));
        penggunaAktif = p;
        return p;
    }

    public void logout() {
        penggunaAktif = null;
    }

    /** null jika belum login. */
    public Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    /** @throws AksesDitolakException bila belum login atau pengguna aktif tidak boleh melakukan aksi */
    public void wajibBoleh(Aksi aksi) {
        Pengguna p = wajibLogin();
        if (!p.bolehMelakukan(aksi)) {
            throw new AksesDitolakException("Peran " + p.getPeran() + " tidak boleh melakukan aksi " + aksi + ".");
        }
    }

    /**
     * Pengguna aktif sebagai tipe peran tertentu, mis. {@code penggunaAktifSebagai(Nasabah.class)}.
     *
     * @throws AksesDitolakException bila belum login atau perannya lain
     */
    public <T extends Pengguna> T penggunaAktifSebagai(Class<T> tipe) {
        Pengguna p = wajibLogin();
        if (!tipe.isInstance(p)) {
            throw new AksesDitolakException("Aksi ini khusus " + tipe.getSimpleName() + "; Anda login sebagai "
                    + p.getPeran() + ".");
        }
        return tipe.cast(p);
    }

    private Pengguna wajibLogin() {
        if (penggunaAktif == null) {
            throw new AksesDitolakException("Silakan login terlebih dahulu.");
        }
        return penggunaAktif;
    }
}
