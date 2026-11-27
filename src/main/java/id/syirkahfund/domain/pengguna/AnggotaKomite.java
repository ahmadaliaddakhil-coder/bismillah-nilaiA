package id.syirkahfund.domain.pengguna;

import java.util.Objects;

/**
 * Anggota komite pembiayaan yang memutuskan pengajuan sesuai matriks wewenang.
 * Dikerjakan di TOLERAN-24.
 */
public class AnggotaKomite extends Pengguna {

    private final String nip;
    private final JabatanKomite jabatan;

    public AnggotaKomite(String username, String passwordHash, String nama, String nip, JabatanKomite jabatan) {
        super(username, passwordHash, nama);
        this.nip = Objects.requireNonNull(nip, "nip");
        this.jabatan = Objects.requireNonNull(jabatan, "jabatan");
    }

    @Override
    public Peran getPeran() {
        return Peran.KOMITE;
    }

    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }

    public String getNip() {
        return nip;
    }

    public JabatanKomite getJabatan() {
        return jabatan;
    }
}
