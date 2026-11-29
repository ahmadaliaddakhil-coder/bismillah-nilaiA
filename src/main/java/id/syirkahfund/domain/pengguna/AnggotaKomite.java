package id.syirkahfund.domain.pengguna;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Anggota komite pembiayaan yang memutuskan pengajuan sesuai matriks wewenang.
 */
public class AnggotaKomite extends Pengguna {

    private static final Set<Aksi> AKSI = EnumSet.of(Aksi.PUTUSKAN);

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

    /** Hanya PUTUSKAN, untuk kedua jabatan. */
    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        return AKSI.contains(aksi);
    }

    public String getNip() {
        return nip;
    }

    public JabatanKomite getJabatan() {
        return jabatan;
    }
}
