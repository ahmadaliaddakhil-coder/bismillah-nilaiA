package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pengguna.AccountOfficer;

import java.util.List;
import java.util.Objects;

/**
 * Satu pelanggaran aturan VR. WARNING dapat diselesaikan dengan justifikasi AO ≥ 20 karakter;
 * ESKALASI diselesaikan oleh MatriksWewenang (butuh Kepala Cabang); ERROR tidak pernah selesai.
 */
public final class Pelanggaran {

    /** Panjang minimal teks justifikasi WARNING (VR-42). */
    public static final int MIN_JUSTIFIKASI = 20;

    private final String kodeAturan;
    private final LevelValidasi level;
    private final TingkatKeparahan keparahan;
    private final String field;
    private final String pesan;
    private String justifikasi;
    private AccountOfficer dijustifikasiOleh;

    public Pelanggaran(String kodeAturan, LevelValidasi level, TingkatKeparahan keparahan, String field,
                       String pesan) {
        this.kodeAturan = Objects.requireNonNull(kodeAturan, "kodeAturan");
        this.level = Objects.requireNonNull(level, "level");
        this.keparahan = Objects.requireNonNull(keparahan, "keparahan");
        this.field = field;
        this.pesan = Objects.requireNonNull(pesan, "pesan");
    }

    /**
     * Justifikasi AO untuk WARNING. Teks di-trim dan wajib ≥ 20 karakter.
     *
     * @throws ValidasiGagalException (VR-42) jika pelanggaran bukan WARNING atau teks terlalu pendek
     */
    public void beriJustifikasi(String teks, AccountOfficer oleh) {
        Objects.requireNonNull(oleh, "oleh");
        if (keparahan != TingkatKeparahan.WARNING) {
            throw gagal("Hanya WARNING yang bisa dijustifikasi; " + kodeAturan + " berkeparahan " + keparahan + ".");
        }
        String bersih = teks == null ? "" : teks.trim();
        if (bersih.length() < MIN_JUSTIFIKASI) {
            throw gagal("Justifikasi " + kodeAturan + " " + bersih.length() + " karakter; minimal "
                    + MIN_JUSTIFIKASI + " karakter.");
        }
        this.justifikasi = bersih;
        this.dijustifikasiOleh = oleh;
    }

    /** ERROR: false; WARNING: ada justifikasi; ESKALASI: true (diurus MatriksWewenang). */
    public boolean isTerselesaikan() {
        return switch (keparahan) {
            case ERROR -> false;
            case WARNING -> justifikasi != null;
            case ESKALASI -> true;
        };
    }

    private ValidasiGagalException gagal(String pesan) {
        return new ValidasiGagalException(new HasilValidasi(List.of(new Pelanggaran(
                "VR-42", LevelValidasi.L5_OTORISASI, TingkatKeparahan.ERROR, "justifikasi", pesan))));
    }

    public String getKodeAturan() {
        return kodeAturan;
    }

    public LevelValidasi getLevel() {
        return level;
    }

    public TingkatKeparahan getKeparahan() {
        return keparahan;
    }

    public String getField() {
        return field;
    }

    public String getPesan() {
        return pesan;
    }

    public String getJustifikasi() {
        return justifikasi;
    }

    public AccountOfficer getDijustifikasiOleh() {
        return dijustifikasiOleh;
    }

    @Override
    public String toString() {
        return "[" + kodeAturan + " " + keparahan + "] " + pesan;
    }
}
