package id.syirkahfund.domain.pengguna;

import java.util.Objects;

/**
 * Account Officer bank: memverifikasi dan menganalisis pengajuan (merangkap analis), tidak boleh memutuskan.
 * Dikerjakan di TOLERAN-24.
 */
public class AccountOfficer extends Pengguna {

    private final String nip;

    public AccountOfficer(String username, String passwordHash, String nama, String nip) {
        super(username, passwordHash, nama);
        this.nip = Objects.requireNonNull(nip, "nip");
    }

    @Override
    public Peran getPeran() {
        return Peran.ACCOUNT_OFFICER;
    }

    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }

    public String getNip() {
        return nip;
    }
}
