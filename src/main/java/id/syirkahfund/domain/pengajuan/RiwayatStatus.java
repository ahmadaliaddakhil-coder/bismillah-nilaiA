package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.pengguna.Pengguna;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Catatan satu perpindahan status (generik, dipakai Pengajuan dan Pembiayaan) untuk jejak audit.
 * Dikerjakan di TOLERAN-29.
 *
 * @param <S> tipe enum status
 */
public class RiwayatStatus<S> {

    private final S dari;
    private final S ke;
    private final Pengguna oleh;
    private final LocalDateTime waktu;
    private final String catatan;

    /** @param dari boleh null untuk status awal; catatan boleh null */
    public RiwayatStatus(S dari, S ke, Pengguna oleh, LocalDateTime waktu, String catatan) {
        this.dari = dari;
        this.ke = Objects.requireNonNull(ke, "ke");
        this.oleh = oleh;
        this.waktu = Objects.requireNonNull(waktu, "waktu");
        this.catatan = catatan;
    }

    public S getDari() {
        return dari;
    }

    public S getKe() {
        return ke;
    }

    public Pengguna getOleh() {
        return oleh;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getCatatan() {
        return catatan;
    }
}
