package id.syirkahfund.domain.validasi;

import java.util.List;
import java.util.Objects;

/**
 * Kerangka bersama kelas aturan VR: menyimpan kode dan level serta helper pembuat Pelanggaran.
 * Turunan berada di package {@code domain.validasi.aturan}, angka batas selalu dibaca dari KebijakanProduk.
 * Dikerjakan di TOLERAN-22.
 *
 * @param <T> tipe objek yang diperiksa
 */
public abstract class AturanDasar<T> implements AturanValidasi<T> {

    protected final String kode;
    protected final LevelValidasi level;

    protected AturanDasar(String kode, LevelValidasi level) {
        this.kode = Objects.requireNonNull(kode, "kode");
        this.level = Objects.requireNonNull(level, "level");
    }

    @Override
    public String getKode() {
        return kode;
    }

    @Override
    public LevelValidasi getLevel() {
        return level;
    }

    @Override
    public abstract List<Pelanggaran> periksa(T objek, KonteksValidasi konteks);

    protected Pelanggaran langgar(TingkatKeparahan keparahan, String field, String pesan) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }
}
