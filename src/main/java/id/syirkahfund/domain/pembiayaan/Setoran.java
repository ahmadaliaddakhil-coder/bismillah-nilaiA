package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

/**
 * Setoran bulanan nasabah: pokok + bagi hasil bank (+ ta'zir yang masuk Dana Sosial, VR-37).
 */
public class Setoran {

    private final String id;
    private final LocalDate tanggal;
    private final YearMonth periode;
    private final Money pokok;
    private final Money bagiHasil;
    private final Money tazir;
    private final String nomorReferensi;

    public Setoran(LocalDate tanggal, YearMonth periode, Money pokok, Money bagiHasil, Money tazir,
                   String nomorReferensi) {
        this.id = UUID.randomUUID().toString();
        this.tanggal = Objects.requireNonNull(tanggal, "tanggal");
        this.periode = Objects.requireNonNull(periode, "periode");
        this.pokok = Objects.requireNonNull(pokok, "pokok");
        this.bagiHasil = Objects.requireNonNull(bagiHasil, "bagiHasil");
        this.tazir = Objects.requireNonNull(tazir, "tazir");
        this.nomorReferensi = nomorReferensi;
        if (pokok.isNegatif() || bagiHasil.isNegatif() || tazir.isNegatif()) {
            throw new IllegalArgumentException("Komponen setoran tidak boleh negatif.");
        }
    }

    /** pokok + bagi hasil + ta'zir. */
    public Money total() {
        return pokok.tambah(bagiHasil).tambah(tazir);
    }

    public String getId() {
        return id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public YearMonth getPeriode() {
        return periode;
    }

    public Money getPokok() {
        return pokok;
    }

    public Money getBagiHasil() {
        return bagiHasil;
    }

    public Money getTazir() {
        return tazir;
    }

    public String getNomorReferensi() {
        return nomorReferensi;
    }
}
