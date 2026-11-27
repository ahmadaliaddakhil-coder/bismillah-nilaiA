package id.syirkahfund.domain.validasi;

import java.util.ArrayList;
import java.util.List;

/**
 * Menjalankan kumpulan aturan per level L1 → L6 dan berhenti setelah level pertama yang berisi ERROR.
 * Dikerjakan di TOLERAN-22.
 *
 * @param <T> tipe objek yang divalidasi
 */
public final class PipelineValidasi<T> {

    private final List<AturanValidasi<T>> daftarAturan = new ArrayList<>();

    public PipelineValidasi<T> tambah(AturanValidasi<T> aturan) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    public HasilValidasi jalankan(T objek, KonteksValidasi konteks) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }
}
