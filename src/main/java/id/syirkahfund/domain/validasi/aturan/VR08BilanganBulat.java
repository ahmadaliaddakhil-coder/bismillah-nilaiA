package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * VR-08 (L1, ERROR): tenor, jumlah tanggungan, dan jumlah karyawan berupa bilangan bulat ≥ minimal.
 * Generik seperti VR-07: {@code new VR08BilanganBulat<Pengajuan>().minimal("tenor", Pengajuan::getTenorBulan, 1)}.
 *
 * @param <T> objek yang memiliki field bilangan
 */
public class VR08BilanganBulat<T> extends AturanDasar<T> {

    private record Field<T>(String nama, ToIntFunction<T> ambil, int min) {
    }

    private final List<Field<T>> daftar = new ArrayList<>();

    public VR08BilanganBulat() {
        super("VR-08", LevelValidasi.L1_FORMAT);
    }

    public VR08BilanganBulat<T> minimal(String nama, ToIntFunction<T> ambil, int min) {
        daftar.add(new Field<>(nama, ambil, min));
        return this;
    }

    @Override
    public List<Pelanggaran> periksa(T objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        for (Field<T> f : daftar) {
            int nilai = f.ambil().applyAsInt(objek);
            if (nilai < f.min()) {
                hasil.add(langgar(TingkatKeparahan.ERROR, f.nama(), "Nilai " + f.nama() + " " + nilai + " harus bilangan bulat ≥ " + f.min() + "."));
            }
        }
        return hasil;
    }
}
