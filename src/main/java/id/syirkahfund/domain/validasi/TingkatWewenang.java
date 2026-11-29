package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Satu baris matriks wewenang: batas plafon, jumlah anggota komite, dan apakah perlu Kepala Cabang.
 * <p>
 * Jika perlu Kepala Cabang, ia dihitung <b>di atas</b> jumlah anggota: "2 anggota + Kepala Cabang" berarti
 * 3 persetujuan berbeda, salah satunya berjabatan KEPALA_CABANG. Tanpa syarat Kepala Cabang, persetujuan
 * Kepala Cabang dihitung sebagai anggota biasa.
 */
public final class TingkatWewenang {

    private final Money plafonMaks;
    private final int jumlahAnggota;
    private final boolean perluKepalaCabang;

    /** @param plafonMaks null berarti tanpa batas atas (> Rp250 jt) */
    public TingkatWewenang(Money plafonMaks, int jumlahAnggota, boolean perluKepalaCabang) {
        if (jumlahAnggota < 1) {
            throw new IllegalArgumentException("Jumlah anggota komite minimal 1.");
        }
        this.plafonMaks = plafonMaks;
        this.jumlahAnggota = jumlahAnggota;
        this.perluKepalaCabang = perluKepalaCabang;
    }

    /** Total persetujuan berbeda yang dibutuhkan (anggota + Kepala Cabang bila perlu). */
    public int persetujuanDibutuhkan() {
        return jumlahAnggota + (perluKepalaCabang ? 1 : 0);
    }

    /** Apakah kumpulan keputusan SETUJU memenuhi jumlah dan jabatan pemutus tingkat ini. */
    public boolean terpenuhi(List<KeputusanKomite> keputusan) {
        List<AnggotaKomite> penyetuju = Objects.requireNonNull(keputusan, "keputusan").stream()
                .filter(k -> k.getHasil() == HasilKeputusan.SETUJU)
                .map(KeputusanKomite::getPemutus)
                .filter(distinctById())
                .toList();
        boolean adaKepalaCabang = penyetuju.stream().anyMatch(a -> a.getJabatan() == JabatanKomite.KEPALA_CABANG);
        return penyetuju.size() >= persetujuanDibutuhkan() && (!perluKepalaCabang || adaKepalaCabang);
    }

    private static Predicate<AnggotaKomite> distinctById() {
        Set<String> sudah = new HashSet<>();
        return a -> sudah.add(a.getId());
    }

    public Money getPlafonMaks() {
        return plafonMaks;
    }

    public int getJumlahAnggota() {
        return jumlahAnggota;
    }

    public boolean isPerluKepalaCabang() {
        return perluKepalaCabang;
    }

    /** Mis. "1 anggota komite" atau "2 anggota komite + Kepala Cabang". */
    @Override
    public String toString() {
        return jumlahAnggota + " anggota komite" + (perluKepalaCabang ? " + Kepala Cabang" : "");
    }
}
