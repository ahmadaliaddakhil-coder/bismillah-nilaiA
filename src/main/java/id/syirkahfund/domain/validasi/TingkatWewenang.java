package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;

import java.util.List;

/**
 * Satu baris matriks wewenang: batas plafon, jumlah anggota komite, dan apakah perlu Kepala Cabang.
 * Dikerjakan di TOLERAN-23.
 */
public class TingkatWewenang {

    private final Money plafonMaks;
    private final int jumlahAnggota;
    private final boolean perluKepalaCabang;

    /** @param plafonMaks null berarti tanpa batas atas (> Rp250 jt) */
    public TingkatWewenang(Money plafonMaks, int jumlahAnggota, boolean perluKepalaCabang) {
        this.plafonMaks = plafonMaks;
        this.jumlahAnggota = jumlahAnggota;
        this.perluKepalaCabang = perluKepalaCabang;
    }

    /** Apakah kumpulan keputusan SETUJU memenuhi jumlah dan jabatan pemutus tingkat ini. */
    public boolean terpenuhi(List<KeputusanKomite> keputusan) {
        throw new UnsupportedOperationException("TODO TOLERAN-23");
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
}
