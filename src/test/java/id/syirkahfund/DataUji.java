package id.syirkahfund;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** Data uji bersama: Clock tetap 27-11-2026 dan kasus "Dapur Bu Siti" (AGENTS.md bagian 10). */
public final class DataUji {

    public static final LocalDate HARI_INI = LocalDate.of(2026, 11, 27);
    public static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");
    public static final Clock JAM = Clock.fixed(HARI_INI.atStartOfDay(ZONA).toInstant(), ZONA);

    private DataUji() {
    }

    public static Money rp(long rupiah) {
        return Money.of(rupiah);
    }

    public static String hash(String password) {
        return "hash:" + password; // diganti Pengguna.hashPassword di TOLERAN-24
    }

    /** Siti Aminah, NPWP kosong (untuk demo VR-27). */
    public static Nasabah siti() {
        return siti(LocalDate.of(1985, 3, 14), null);
    }

    public static Nasabah siti(LocalDate tanggalLahir, String npwp) {
        return new Nasabah("siti", hash("siti123"), new Nik("3273015403850002"), "Siti Aminah", "Bandung",
                tanggalLahir, JenisKelamin.PEREMPUAN, StatusPerkawinan.MENIKAH, 2,
                "Jl. Cihampelas No. 12, Bandung", "Jl. Cihampelas No. 12, Bandung",
                new NomorTelepon("081234567890"), "siti.aminah@contoh.id", npwp);
    }

    public static AccountOfficer ao() {
        return new AccountOfficer("rina", hash("ao123"), "Rina Kusuma", "AO-001");
    }

    public static AnggotaKomite komite(String username) {
        return new AnggotaKomite(username, hash("komite123"), "Komite " + username, "KM-" + username,
                JabatanKomite.ANGGOTA_KOMITE);
    }

    public static AnggotaKomite kepalaCabang() {
        return new AnggotaKomite("kacab", hash("kacab123"), "Bapak Kepala Cabang", "KC-001",
                JabatanKomite.KEPALA_CABANG);
    }

    public static Admin admin() {
        return new Admin("admin", hash("admin123"), "Admin Cabang");
    }

    public static KonteksValidasi konteks(Pengguna pengguna) {
        return new KonteksValidasi(HARI_INI, pengguna, MatriksWewenang.standar(),
                new InMemoryPengajuanRepository(), new InMemoryPembiayaanRepository());
    }
}
