package id.syirkahfund.domain.validasi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Adapter: menjalankan aturan untuk setiap elemen daftar, mis. aturan Jaminan (VR-15, VR-16, VR-31) untuk setiap
 * jaminan di Pengajuan. Kode dan level mengikuti aturan asli.
 *
 * @param <T> objek pipeline
 * @param <U> tipe elemen yang diperiksa aturan asli
 */
public final class AturanPerElemen<T, U> implements AturanValidasi<T> {

    private final AturanValidasi<U> aturan;
    private final Function<T, List<U>> daftar;

    private AturanPerElemen(AturanValidasi<U> aturan, Function<T, List<U>> daftar) {
        this.aturan = Objects.requireNonNull(aturan, "aturan");
        this.daftar = Objects.requireNonNull(daftar, "daftar");
    }

    public static <T, U> AturanPerElemen<T, U> dari(AturanValidasi<U> aturan, Function<T, List<U>> daftar) {
        return new AturanPerElemen<>(aturan, daftar);
    }

    @Override
    public String getKode() {
        return aturan.getKode();
    }

    @Override
    public LevelValidasi getLevel() {
        return aturan.getLevel();
    }

    @Override
    public List<Pelanggaran> periksa(T objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        for (U elemen : daftar.apply(objek)) {
            hasil.addAll(aturan.periksa(elemen, konteks));
        }
        return hasil;
    }
}
