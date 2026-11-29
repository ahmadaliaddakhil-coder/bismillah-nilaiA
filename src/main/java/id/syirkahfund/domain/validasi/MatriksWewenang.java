package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.Money;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Matriks wewenang komite: menentukan tingkat persetujuan yang dibutuhkan dari plafon dan ada/tidaknya eskalasi.
 * Tingkat diurutkan dari plafon terkecil; tingkat dengan plafonMaks null berarti tanpa batas atas.
 */
public class MatriksWewenang {

    private final List<TingkatWewenang> daftarTingkat;

    public MatriksWewenang(List<TingkatWewenang> daftarTingkat) {
        List<TingkatWewenang> urut = new ArrayList<>(Objects.requireNonNull(daftarTingkat, "daftarTingkat"));
        if (urut.isEmpty()) {
            throw new IllegalArgumentException("Matriks wewenang minimal satu tingkat.");
        }
        urut.sort(Comparator.comparing(TingkatWewenang::getPlafonMaks,
                Comparator.nullsLast(Comparator.naturalOrder())));
        this.daftarTingkat = urut;
    }

    /** Matriks bawaan AGENTS.md bagian 8: ≤ Rp100 jt 1 anggota; ≤ Rp250 jt 2 anggota; > Rp250 jt 2 + Kepala Cabang. */
    public static MatriksWewenang standar() {
        return new MatriksWewenang(List.of(
                new TingkatWewenang(Money.of(100_000_000), 1, false),
                new TingkatWewenang(Money.of(250_000_000), 2, false),
                new TingkatWewenang(null, 2, true)));
    }

    /** ≤ Rp100 jt: 1 anggota; ≤ Rp250 jt: 2 anggota; > Rp250 jt: 2 + Kepala Cabang; eskalasi: + Kepala Cabang. */
    public TingkatWewenang tingkatUntuk(Money plafon, boolean adaEskalasi) {
        Objects.requireNonNull(plafon, "plafon");
        TingkatWewenang tingkat = daftarTingkat.stream()
                .filter(t -> t.getPlafonMaks() == null || plafon.compareTo(t.getPlafonMaks()) <= 0)
                .findFirst()
                .orElse(daftarTingkat.get(daftarTingkat.size() - 1));
        if (adaEskalasi && !tingkat.isPerluKepalaCabang()) {
            return new TingkatWewenang(tingkat.getPlafonMaks(), tingkat.getJumlahAnggota(), true);
        }
        return tingkat;
    }

    public List<TingkatWewenang> getDaftarTingkat() {
        return List.copyOf(daftarTingkat);
    }
}
