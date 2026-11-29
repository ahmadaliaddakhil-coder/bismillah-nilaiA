package id.syirkahfund.domain.pengguna;

import java.util.EnumSet;
import java.util.Set;

/**
 * Admin bank: mencairkan dana dan menutup pembiayaan.
 */
public class Admin extends Pengguna {

    private static final Set<Aksi> AKSI = EnumSet.of(Aksi.CAIRKAN, Aksi.TUTUP);

    public Admin(String username, String passwordHash, String nama) {
        super(username, passwordHash, nama);
    }

    @Override
    public Peran getPeran() {
        return Peran.ADMIN;
    }

    /** CAIRKAN, TUTUP. */
    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        return AKSI.contains(aksi);
    }
}
