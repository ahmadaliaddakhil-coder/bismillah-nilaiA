package id.syirkahfund.domain.validasi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Kumpulan pelanggaran hasil satu kali validasi; dipakai service untuk memutuskan lanjut/berhenti dan ditampilkan UI.
 * Daftar dapat dibaca tetapi tidak dapat diubah; objek Pelanggaran di dalamnya tetap bisa diberi justifikasi.
 */
public final class HasilValidasi {

    private final List<Pelanggaran> daftarPelanggaran;

    public HasilValidasi(List<Pelanggaran> daftarPelanggaran) {
        this.daftarPelanggaran = new ArrayList<>(Objects.requireNonNull(daftarPelanggaran, "daftarPelanggaran"));
    }

    /** Hasil tanpa pelanggaran (lulus). */
    public static HasilValidasi lulus() {
        return new HasilValidasi(List.of());
    }

    public boolean adaError() {
        return ada(TingkatKeparahan.ERROR);
    }

    /** true jika ada WARNING yang belum diberi justifikasi AO (syarat VR-42). */
    public boolean adaWarningTanpaJustifikasi() {
        return daftarPelanggaran.stream()
                .anyMatch(p -> p.getKeparahan() == TingkatKeparahan.WARNING && !p.isTerselesaikan());
    }

    public boolean adaEskalasi() {
        return ada(TingkatKeparahan.ESKALASI);
    }

    public List<Pelanggaran> semua() {
        return List.copyOf(daftarPelanggaran);
    }

    public List<Pelanggaran> perLevel(LevelValidasi level) {
        return daftarPelanggaran.stream().filter(p -> p.getLevel() == level).toList();
    }

    /** Pelanggaran pertama dengan kode aturan tertentu, mis. "VR-24". */
    public Optional<Pelanggaran> cari(String kodeAturan) {
        return daftarPelanggaran.stream().filter(p -> p.getKodeAturan().equals(kodeAturan)).findFirst();
    }

    /** Hasil baru berisi pelanggaran kedua hasil (objek ini tidak berubah). */
    public HasilValidasi gabung(HasilValidasi lain) {
        List<Pelanggaran> semua = new ArrayList<>(daftarPelanggaran);
        semua.addAll(Objects.requireNonNull(lain, "lain").daftarPelanggaran);
        return new HasilValidasi(semua);
    }

    private boolean ada(TingkatKeparahan keparahan) {
        return daftarPelanggaran.stream().anyMatch(p -> p.getKeparahan() == keparahan);
    }

    @Override
    public String toString() {
        return daftarPelanggaran.isEmpty() ? "Lulus validasi" : daftarPelanggaran.toString();
    }
}
