package id.syirkahfund.domain.validasi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Menjalankan kumpulan aturan per level L1 → L6 dan berhenti setelah level pertama yang berisi ERROR.
 * <p>
 * Urutan pendaftaran tidak penting: aturan dikelompokkan menurut {@link AturanValidasi#getLevel()}; di dalam
 * satu level, aturan dijalankan sesuai urutan {@link #tambah}. Semua aturan dalam level yang sama tetap dijalankan
 * agar pengguna melihat seluruh kesalahan level itu sekaligus.
 * <pre>{@code
 * PipelineValidasi<Nasabah> p = new PipelineValidasi<Nasabah>()
 *         .tambah(new VR01FormatNik())
 *         .tambah(new VR17UsiaMinimal());
 * HasilValidasi hasil = p.jalankan(nasabah, konteks);
 * }</pre>
 *
 * @param <T> tipe objek yang divalidasi
 */
public final class PipelineValidasi<T> {

    private final List<AturanValidasi<T>> daftarAturan = new ArrayList<>();

    public PipelineValidasi<T> tambah(AturanValidasi<T> aturan) {
        daftarAturan.add(Objects.requireNonNull(aturan, "aturan"));
        return this;
    }

    public HasilValidasi jalankan(T objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        for (LevelValidasi level : LevelValidasi.values()) {
            List<Pelanggaran> levelIni = new ArrayList<>();
            for (AturanValidasi<T> aturan : daftarAturan) {
                if (aturan.getLevel() == level) {
                    levelIni.addAll(aturan.periksa(objek, konteks));
                }
            }
            hasil.addAll(levelIni);
            if (levelIni.stream().anyMatch(p -> p.getKeparahan() == TingkatKeparahan.ERROR)) {
                break;
            }
        }
        return new HasilValidasi(hasil);
    }

    /** Kode aturan yang terdaftar, sesuai urutan pendaftaran (untuk test katalog). */
    public List<String> daftarKode() {
        return daftarAturan.stream().map(AturanValidasi::getKode).toList();
    }
}
