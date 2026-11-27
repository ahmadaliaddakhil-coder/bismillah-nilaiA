package id.syirkahfund.domain.pengguna;

/**
 * Admin bank: mencairkan dana dan menutup pembiayaan.
 * Dikerjakan di TOLERAN-24.
 */
public class Admin extends Pengguna {

    public Admin(String username, String passwordHash, String nama) {
        super(username, passwordHash, nama);
    }

    @Override
    public Peran getPeran() {
        return Peran.ADMIN;
    }

    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }
}
