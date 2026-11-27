package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.common.Money;

import java.util.Objects;

/**
 * Satu baris rincian penggunaan dana; jumlah seluruh rincian harus sama dengan plafon (VR-12).
 * Dikerjakan di TOLERAN-29.
 */
public class RincianPenggunaanDana {

    private final String uraian;
    private final Money nominal;

    public RincianPenggunaanDana(String uraian, Money nominal) {
        this.uraian = Objects.requireNonNull(uraian, "uraian");
        this.nominal = Objects.requireNonNull(nominal, "nominal");
    }

    public String getUraian() {
        return uraian;
    }

    public Money getNominal() {
        return nominal;
    }
}
