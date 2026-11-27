package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.pengguna.AccountOfficer;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Hasil verifikasi dokumen dan kunjungan usaha oleh AO.
 * Dikerjakan di TOLERAN-30.
 */
public class HasilVerifikasi {

    private final AccountOfficer verifikator;
    private final LocalDate tanggalKunjungan;
    private final String catatanKunjungan;
    private final boolean dataLengkap;

    public HasilVerifikasi(AccountOfficer verifikator, LocalDate tanggalKunjungan, String catatanKunjungan,
                           boolean dataLengkap) {
        this.verifikator = Objects.requireNonNull(verifikator, "verifikator");
        this.tanggalKunjungan = Objects.requireNonNull(tanggalKunjungan, "tanggalKunjungan");
        this.catatanKunjungan = catatanKunjungan;
        this.dataLengkap = dataLengkap;
    }

    public AccountOfficer getVerifikator() {
        return verifikator;
    }

    public LocalDate getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    public String getCatatanKunjungan() {
        return catatanKunjungan;
    }

    public boolean isDataLengkap() {
        return dataLengkap;
    }
}
