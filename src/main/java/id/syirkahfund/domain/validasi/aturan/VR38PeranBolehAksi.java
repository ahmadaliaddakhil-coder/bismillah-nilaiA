package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;
import java.util.Objects;

/**
 * VR-38 (L5, ERROR): peran pengguna di konteks boleh melakukan aksi (polymorphism Pengguna.bolehMelakukan).
 * Generik: aksi ditentukan saat didaftarkan, mis. {@code new VR38PeranBolehAksi<Pengajuan>(Aksi.AJUKAN)}.
 *
 * @param <T> objek apa pun; yang diperiksa hanya pengguna di konteks
 */
public class VR38PeranBolehAksi<T> extends AturanDasar<T> {

    private final Aksi aksi;

    public VR38PeranBolehAksi(Aksi aksi) {
        super("VR-38", LevelValidasi.L5_OTORISASI);
        this.aksi = Objects.requireNonNull(aksi, "aksi");
    }

    public Aksi getAksi() {
        return aksi;
    }

    @Override
    public List<Pelanggaran> periksa(T objek, KonteksValidasi konteks) {
        Pengguna p = konteks.pengguna();
        if (p == null) {
            return gagal(TingkatKeparahan.ERROR, "pengguna", "Aksi " + aksi + " membutuhkan pengguna yang login.");
        }
        if (p.bolehMelakukan(aksi)) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "pengguna", "Peran " + p.getPeran() + " (" + p.getNama() + ") tidak boleh melakukan aksi "
                + aksi + ".");
    }
}
