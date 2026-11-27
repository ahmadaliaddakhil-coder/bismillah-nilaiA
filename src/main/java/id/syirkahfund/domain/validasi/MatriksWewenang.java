package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.Money;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Matriks wewenang komite: menentukan tingkat persetujuan yang dibutuhkan dari plafon dan ada/tidaknya eskalasi.
 * Dikerjakan di TOLERAN-23.
 */
public class MatriksWewenang {

    private final List<TingkatWewenang> daftarTingkat;

    public MatriksWewenang(List<TingkatWewenang> daftarTingkat) {
        this.daftarTingkat = new ArrayList<>(Objects.requireNonNull(daftarTingkat, "daftarTingkat"));
    }

    /** Matriks bawaan AGENTS.md bagian 8: ≤ Rp100 jt 1 anggota; ≤ Rp250 jt 2 anggota; > Rp250 jt 2 + Kepala Cabang. */
    public static MatriksWewenang standar() {
        throw new UnsupportedOperationException("TODO TOLERAN-23");
    }

    /** ≤ Rp100 jt: 1 anggota; ≤ Rp250 jt: 2 anggota; > Rp250 jt: 2 + Kepala Cabang; eskalasi: + Kepala Cabang. */
    public TingkatWewenang tingkatUntuk(Money plafon, boolean adaEskalasi) {
        throw new UnsupportedOperationException("TODO TOLERAN-23");
    }

    public List<TingkatWewenang> getDaftarTingkat() {
        return List.copyOf(daftarTingkat);
    }
}
