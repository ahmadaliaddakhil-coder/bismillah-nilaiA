package id.syirkahfund.domain.validasi;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Adapter: menjalankan aturan untuk objek U pada objek T lewat fungsi pemetaan, mis. aturan Usaha (VR-32)
 * dijalankan di pipeline Pengajuan dengan {@code Pengajuan::getUsaha}. Kode dan level mengikuti aturan asli.
 *
 * @param <T> objek pipeline
 * @param <U> objek yang diperiksa aturan asli
 */
public final class AturanTerpetakan<T, U> implements AturanValidasi<T> {

    private final AturanValidasi<U> aturan;
    private final Function<T, U> pemetaan;

    private AturanTerpetakan(AturanValidasi<U> aturan, Function<T, U> pemetaan) {
        this.aturan = Objects.requireNonNull(aturan, "aturan");
        this.pemetaan = Objects.requireNonNull(pemetaan, "pemetaan");
    }

    public static <T, U> AturanTerpetakan<T, U> dari(AturanValidasi<U> aturan, Function<T, U> pemetaan) {
        return new AturanTerpetakan<>(aturan, pemetaan);
    }

    @Override
    public String getKode() {
        return aturan.getKode();
    }

    @Override
    public LevelValidasi getLevel() {
        return aturan.getLevel();
    }

    /** Objek hasil pemetaan null dianggap lulus (tidak ada yang diperiksa). */
    @Override
    public List<Pelanggaran> periksa(T objek, KonteksValidasi konteks) {
        U bagian = pemetaan.apply(objek);
        return bagian == null ? List.of() : aturan.periksa(bagian, konteks);
    }
}
