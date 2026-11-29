package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * VR-16 (L2, ERROR): nomor dokumen jaminan tidak sedang diikat di pengajuan lain yang masih berjalan
 * (bukan DITOLAK/DIBATALKAN) atau di pembiayaan yang belum ditutup.
 */
public class VR16JaminanTidakGanda extends AturanDasar<Jaminan> {

    private static String normalisasi(String nomor) {
        return nomor.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
    }

    public VR16JaminanTidakGanda() {
        super("VR-16", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Jaminan objek, KonteksValidasi konteks) {
        String nomor = normalisasi(objek.getNomorDokumen());
        Stream<Pengajuan> pengajuanBerjalan = Stream.concat(
                konteks.pengajuanRepo().semua().stream()
                        .filter(p -> p.getStatus() != StatusPengajuan.DITOLAK && p.getStatus() != StatusPengajuan.DIBATALKAN
                                && p.getStatus() != StatusPengajuan.AKAD_DITANDATANGANI),
                konteks.pembiayaanRepo().cariAktif().stream().map(b -> b.getAkad().getPengajuan()));
        boolean ganda = pengajuanBerjalan
                .flatMap(p -> p.getDaftarJaminan().stream())
                .anyMatch(lain -> !lain.getId().equals(objek.getId()) && lain.isDiikat()
                        && normalisasi(lain.getNomorDokumen()).equals(nomor));
        if (!ganda) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "nomorDokumen", "Dokumen jaminan " + objek.getNomorDokumen()
                + " sedang diikat di pengajuan atau pembiayaan lain.");
    }
}
