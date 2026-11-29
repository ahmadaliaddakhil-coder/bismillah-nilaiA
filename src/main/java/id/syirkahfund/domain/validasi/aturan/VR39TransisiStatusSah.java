package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;
import java.util.Objects;

/**
 * VR-39 (L5, ERROR): status pengajuan saat ini boleh pindah ke status tujuan aksi
 * (tabel {@link StatusPengajuan#bisaPindahKe}).
 */
public class VR39TransisiStatusSah extends AturanDasar<Pengajuan> {

    private final StatusPengajuan tujuan;

    public VR39TransisiStatusSah(StatusPengajuan tujuan) {
        super("VR-39", LevelValidasi.L5_OTORISASI);
        this.tujuan = Objects.requireNonNull(tujuan, "tujuan");
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        if (objek.getStatus().bisaPindahKe(tujuan)) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "status", "Pengajuan berstatus " + objek.getStatus() + " tidak bisa pindah ke " + tujuan + ".");
    }
}
