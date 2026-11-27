package id.syirkahfund.domain.validasi;

import java.util.List;

/**
 * Satu aturan validasi (VR-xx) untuk objek bertipe T. Daftar pelanggaran kosong berarti lulus.
 * Dikerjakan di TOLERAN-22.
 *
 * @param <T> tipe objek yang diperiksa
 */
public interface AturanValidasi<T> {

    /** Kode aturan, mis. "VR-24". */
    String getKode();

    /** Level L1_FORMAT .. L6_PEMANTAUAN. */
    LevelValidasi getLevel();

    /** @return list kosong = lulus */
    List<Pelanggaran> periksa(T objek, KonteksValidasi konteks);
}
