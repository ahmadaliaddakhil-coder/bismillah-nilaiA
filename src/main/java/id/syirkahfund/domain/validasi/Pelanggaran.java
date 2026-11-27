package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.pengguna.AccountOfficer;

import java.util.Objects;

/**
 * Satu pelanggaran aturan VR. WARNING dapat diselesaikan dengan justifikasi AO ≥ 20 karakter.
 * Dikerjakan di TOLERAN-22.
 */
public final class Pelanggaran {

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

    /** Hanya untuk WARNING, teks ≥ 20 karakter. */
    public void beriJustifikasi(String teks, AccountOfficer oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    /** ERROR: false; WARNING: ada justifikasi; ESKALASI: true (diurus MatriksWewenang). */
    public boolean isTerselesaikan() {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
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
}
