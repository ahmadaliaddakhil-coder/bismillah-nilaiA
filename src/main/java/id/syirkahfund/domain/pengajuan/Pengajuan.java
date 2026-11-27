package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Pengajuan pembiayaan modal usaha dari DRAFT sampai AKAD_DITANDATANGANI; status hanya berubah lewat method transisi.
 * Dikerjakan di TOLERAN-29.
 */
public class Pengajuan {

    private final String id;
    private final Nasabah nasabah;
    private final Usaha usaha;
    private final JenisAkad jenisAkad;
    private final Money plafonDiminta;
    private final int tenorBulan;
    private final TujuanPenggunaan tujuan;
    private final List<RincianPenggunaanDana> rincianDana;
    private final Money modalNasabah;
    private final String sumberModalNasabah;
    private final Money proyeksiPendapatan;
    private final List<Jaminan> daftarJaminan;
    private StatusPengajuan status;
    private HasilVerifikasi verifikasi;
    private HasilAnalisis analisis;
    private final List<KeputusanKomite> daftarKeputusan = new ArrayList<>();
    private HasilValidasi hasilValidasiTerakhir;
    private final List<RiwayatStatus<StatusPengajuan>> riwayat = new ArrayList<>();

    /** Pengajuan baru berstatus DRAFT. sumberModalNasabah boleh null untuk mudharabah. */
    public Pengajuan(Nasabah nasabah, Usaha usaha, JenisAkad jenisAkad, Money plafonDiminta, int tenorBulan,
                     TujuanPenggunaan tujuan, List<RincianPenggunaanDana> rincianDana, Money modalNasabah,
                     String sumberModalNasabah, Money proyeksiPendapatan, List<Jaminan> daftarJaminan) {
        this.id = UUID.randomUUID().toString();
        this.nasabah = Objects.requireNonNull(nasabah, "nasabah");
        this.usaha = Objects.requireNonNull(usaha, "usaha");
        this.jenisAkad = Objects.requireNonNull(jenisAkad, "jenisAkad");
        this.plafonDiminta = Objects.requireNonNull(plafonDiminta, "plafonDiminta");
        this.tenorBulan = tenorBulan;
        this.tujuan = Objects.requireNonNull(tujuan, "tujuan");
        this.rincianDana = new ArrayList<>(Objects.requireNonNull(rincianDana, "rincianDana"));
        this.modalNasabah = Objects.requireNonNull(modalNasabah, "modalNasabah");
        this.sumberModalNasabah = sumberModalNasabah;
        this.proyeksiPendapatan = Objects.requireNonNull(proyeksiPendapatan, "proyeksiPendapatan");
        this.daftarJaminan = new ArrayList<>(Objects.requireNonNull(daftarJaminan, "daftarJaminan"));
        this.status = StatusPengajuan.DRAFT;
    }

    public void ajukan(Nasabah oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public void kembalikanKeDraft(AccountOfficer oleh, String catatan) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public void catatVerifikasi(HasilVerifikasi hasil) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public void catatAnalisis(HasilAnalisis hasil) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    /** Satu TOLAK langsung DITOLAK; DISETUJUI jika matriks wewenang terpenuhi; REVISI kembali ke DRAFT. */
    public void tambahKeputusan(KeputusanKomite k, MatriksWewenang matriks) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public Money totalNilaiLikuidasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    /** tanggal mulai + tenor bulan. */
    public LocalDate tanggalJatuhTempo(LocalDate mulai) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public void tandaiAkadDitandatangani() {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public void batalkan(Nasabah oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    /** Menyimpan hasil validasi terbaru (dipanggil service setelah pipeline dijalankan). */
    public void catatHasilValidasi(HasilValidasi hasil) {
        this.hasilValidasiTerakhir = Objects.requireNonNull(hasil, "hasil");
    }

    /** Cek bisaPindahKe, lempar TransisiStatusTidakSahException bila tidak sah, catat RiwayatStatus. */
    private void ubahStatus(StatusPengajuan baru, Pengguna oleh, String catatan) {
        throw new UnsupportedOperationException("TODO TOLERAN-29");
    }

    public String getId() {
        return id;
    }

    public Nasabah getNasabah() {
        return nasabah;
    }

    public Usaha getUsaha() {
        return usaha;
    }

    public JenisAkad getJenisAkad() {
        return jenisAkad;
    }

    public Money getPlafonDiminta() {
        return plafonDiminta;
    }

    public int getTenorBulan() {
        return tenorBulan;
    }

    public TujuanPenggunaan getTujuan() {
        return tujuan;
    }

    public List<RincianPenggunaanDana> getRincianDana() {
        return Collections.unmodifiableList(rincianDana);
    }

    public Money getModalNasabah() {
        return modalNasabah;
    }

    public String getSumberModalNasabah() {
        return sumberModalNasabah;
    }

    public Money getProyeksiPendapatan() {
        return proyeksiPendapatan;
    }

    public List<Jaminan> getDaftarJaminan() {
        return Collections.unmodifiableList(daftarJaminan);
    }

    public StatusPengajuan getStatus() {
        return status;
    }

    public HasilVerifikasi getVerifikasi() {
        return verifikasi;
    }

    public HasilAnalisis getAnalisis() {
        return analisis;
    }

    public List<KeputusanKomite> getDaftarKeputusan() {
        return Collections.unmodifiableList(daftarKeputusan);
    }

    public HasilValidasi getHasilValidasiTerakhir() {
        return hasilValidasiTerakhir;
    }

    public List<RiwayatStatus<StatusPengajuan>> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }
}
