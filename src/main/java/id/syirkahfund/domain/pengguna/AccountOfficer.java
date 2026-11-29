package id.syirkahfund.domain.pengguna;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Account Officer bank: memverifikasi dan menganalisis pengajuan (merangkap analis), tidak boleh memutuskan.
 */
public class AccountOfficer extends Pengguna {

    private static final Set<Aksi> AKSI = EnumSet.of(Aksi.VERIFIKASI, Aksi.ANALISIS, Aksi.INPUT_LAPORAN, Aksi.BAYAR);

    private final String nip;

    public AccountOfficer(String username, String passwordHash, String nama, String nip) {
        super(username, passwordHash, nama);
        this.nip = Objects.requireNonNull(nip, "nip");
    }

    @Override
    public Peran getPeran() {
        return Peran.ACCOUNT_OFFICER;
    }

    /** VERIFIKASI, ANALISIS, INPUT_LAPORAN, BAYAR (atas nama nasabah); tidak pernah PUTUSKAN (maker-checker). */
    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        return AKSI.contains(aksi);
    }

    public String getNip() {
        return nip;
    }
}
