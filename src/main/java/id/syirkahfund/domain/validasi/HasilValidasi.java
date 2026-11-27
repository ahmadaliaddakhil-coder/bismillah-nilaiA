package id.syirkahfund.domain.validasi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Kumpulan pelanggaran hasil satu kali validasi; dipakai service untuk memutuskan lanjut/berhenti dan ditampilkan UI.
 * Dikerjakan di TOLERAN-22.
 */
public final class HasilValidasi {

    private final List<Pelanggaran> daftarPelanggaran;

    public HasilValidasi(List<Pelanggaran> daftarPelanggaran) {
        this.daftarPelanggaran = new ArrayList<>(Objects.requireNonNull(daftarPelanggaran, "daftarPelanggaran"));
    }

    public boolean adaError() {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    public boolean adaWarningTanpaJustifikasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    public boolean adaEskalasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    public List<Pelanggaran> semua() {
        return List.copyOf(daftarPelanggaran);
    }

    public List<Pelanggaran> perLevel(LevelValidasi level) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }

    public HasilValidasi gabung(HasilValidasi lain) {
        throw new UnsupportedOperationException("TODO TOLERAN-22");
    }
}
