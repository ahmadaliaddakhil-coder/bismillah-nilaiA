package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * VR-07 (L1, ERROR): nominal uang ≥ 0 dalam rupiah utuh; nominal wajib harus > 0.
 * <p>
 * Rupiah utuh dijamin oleh {@link Money}. Aturan ini generik: field yang diperiksa didaftarkan lewat
 * {@link #wajibPositif} dan {@link #tidakNegatif}, mis.
 * {@code new VR07NominalUang<Pengajuan>().wajibPositif("plafon", Pengajuan::getPlafonDiminta)}.
 *
 * @param <T> objek yang memiliki field uang
 */
public class VR07NominalUang<T> extends AturanDasar<T> {

    private record Field<T>(String nama, Function<T, Money> ambil, boolean wajib) {
    }

    private final List<Field<T>> daftar = new ArrayList<>();

    public VR07NominalUang() {
        super("VR-07", LevelValidasi.L1_FORMAT);
    }

    /** Field wajib diisi dan &gt; Rp0. */
    public VR07NominalUang<T> wajibPositif(String nama, Function<T, Money> ambil) {
        daftar.add(new Field<>(nama, ambil, true));
        return this;
    }

    /** Field boleh Rp0 (atau kosong) tetapi tidak negatif. */
    public VR07NominalUang<T> tidakNegatif(String nama, Function<T, Money> ambil) {
        daftar.add(new Field<>(nama, ambil, false));
        return this;
    }

    @Override
    public List<Pelanggaran> periksa(T objek, KonteksValidasi konteks) {
        List<Pelanggaran> hasil = new ArrayList<>();
        for (Field<T> f : daftar) {
            Money nilai = f.ambil().apply(objek);
            if (nilai == null) {
                if (f.wajib()) {
                    hasil.add(langgar(TingkatKeparahan.ERROR, f.nama(), "Nominal " + f.nama() + " wajib diisi."));
                }
            } else if (nilai.isNegatif()) {
                hasil.add(langgar(TingkatKeparahan.ERROR, f.nama(), "Nominal " + f.nama() + " " + nilai.format() + " tidak boleh negatif."));
            } else if (f.wajib() && nilai.isNol()) {
                hasil.add(langgar(TingkatKeparahan.ERROR, f.nama(), "Nominal " + f.nama() + " wajib lebih dari Rp0."));
            }
        }
        return hasil;
    }
}
