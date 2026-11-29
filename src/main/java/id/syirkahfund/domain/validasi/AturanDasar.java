package id.syirkahfund.domain.validasi;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Kerangka bersama kelas aturan VR: menyimpan kode dan level serta helper pembuat Pelanggaran.
 * <p>
 * <b>Cara menulis aturan baru</b> (lihat {@code VR01FormatNik} sebagai pola):
 * <ol>
 *   <li>Buat kelas {@code VRxxNamaAturan} di {@code domain.validasi.aturan} yang {@code extends AturanDasar<T>}.</li>
 *   <li>Konstruktor tanpa parameter memanggil {@code super("VR-xx", LevelValidasi.Lx_...)}.</li>
 *   <li>{@link #periksa} mengembalikan {@link #lulus()} atau {@link #gagal}; angka batas dibaca dari
 *       {@code konteks.kebijakan(jenisAkad)}, tidak ditulis langsung.</li>
 *   <li>Pesan dalam Bahasa Indonesia, menyebut nilai aktual dan batasnya.</li>
 *   <li>Daftarkan di {@link KatalogAturan}.</li>
 * </ol>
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

    /** Membuat Pelanggaran dengan kode dan level aturan ini. */
    protected Pelanggaran langgar(TingkatKeparahan keparahan, String field, String pesan) {
        return new Pelanggaran(kode, level, keparahan, field, pesan);
    }

    /** Lulus (list kosong). */
    protected List<Pelanggaran> lulus() {
        return List.of();
    }

    /** Satu pelanggaran sebagai list, untuk {@code return} singkat di {@link #periksa}. */
    protected List<Pelanggaran> gagal(TingkatKeparahan keparahan, String field, String pesan) {
        return List.of(langgar(keparahan, field, pesan));
    }

    /** Pecahan 0.4053 → "40,53%"; dipakai di pesan pelanggaran. */
    protected static String persen(BigDecimal pecahan) {
        return pecahan.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString().replace('.', ',')
                + "%";
    }
}
