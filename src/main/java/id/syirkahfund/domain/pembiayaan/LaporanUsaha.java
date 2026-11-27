package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pengguna.Pengguna;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

/**
 * Laporan realisasi usaha bulanan; dasar perhitungan bagi hasil (bukan proyeksi).
 * Dikerjakan di TOLERAN-21.
 */
public class LaporanUsaha {

    private final YearMonth periode;
    private final Money pendapatan;
    private final Money hpp;
    private final Money biayaOperasional;
    private final String nomorBukti;
    private final LocalDate tanggalKirim;
    private final Pengguna dilaporkanOleh;

    public LaporanUsaha(YearMonth periode, Money pendapatan, Money hpp, Money biayaOperasional, String nomorBukti,
                        LocalDate tanggalKirim, Pengguna dilaporkanOleh) {
        this.periode = Objects.requireNonNull(periode, "periode");
        this.pendapatan = Objects.requireNonNull(pendapatan, "pendapatan");
        this.hpp = Objects.requireNonNull(hpp, "hpp");
        this.biayaOperasional = Objects.requireNonNull(biayaOperasional, "biayaOperasional");
        this.nomorBukti = nomorBukti;
        this.tanggalKirim = Objects.requireNonNull(tanggalKirim, "tanggalKirim");
        this.dilaporkanOleh = Objects.requireNonNull(dilaporkanOleh, "dilaporkanOleh");
    }

    /** pendapatan − HPP − biaya operasional (boleh negatif). */
    public Money laba() {
        throw new UnsupportedOperationException("TODO TOLERAN-21");
    }

    public boolean isRugi() {
        throw new UnsupportedOperationException("TODO TOLERAN-21");
    }

    public YearMonth getPeriode() {
        return periode;
    }

    public Money getPendapatan() {
        return pendapatan;
    }

    public Money getHpp() {
        return hpp;
    }

    public Money getBiayaOperasional() {
        return biayaOperasional;
    }

    public String getNomorBukti() {
        return nomorBukti;
    }

    public LocalDate getTanggalKirim() {
        return tanggalKirim;
    }

    public Pengguna getDilaporkanOleh() {
        return dilaporkanOleh;
    }
}
