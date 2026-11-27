package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.RiwayatStatus;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.Pengguna;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Pembiayaan aktif hasil pencairan akad. Bagi hasil dihitung dengan template method
 * {@link #hitungBagiHasil(LaporanUsaha)} (dasar dari realisasi → nisbah → HasilBagi); cara menanggung
 * kerugian ditentukan turunan sesuai jenis akad.
 * Dikerjakan di TOLERAN-20.
 */
public abstract class Pembiayaan {

    protected final String id;
    protected final Akad akad;
    protected final Money modalBank;
    protected Money sisaPokok;
    protected final Nisbah nisbah;
    protected final MetodeBagiHasil metode;
    protected StatusPembiayaan status;
    protected final List<JadwalSetoran> jadwal = new ArrayList<>();
    protected final List<HasilBagi> daftarBagiHasil = new ArrayList<>();
    protected final List<Setoran> daftarSetoran = new ArrayList<>();
    protected final List<RiwayatStatus<StatusPembiayaan>> riwayat = new ArrayList<>();

    /** Pembiayaan baru berstatus AKTIF dengan sisa pokok = modal bank. */
    protected Pembiayaan(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode) {
        this.id = UUID.randomUUID().toString();
        this.akad = Objects.requireNonNull(akad, "akad");
        this.modalBank = Objects.requireNonNull(modalBank, "modalBank");
        this.sisaPokok = modalBank;
        this.nisbah = Objects.requireNonNull(nisbah, "nisbah");
        this.metode = Objects.requireNonNull(metode, "metode");
        this.status = StatusPembiayaan.AKTIF;
    }

    /** Template method: dasar (dari metode) → nisbah → HasilBagi. Bagi hasil dari realisasi, bukan proyeksi. */
    public final HasilBagi hitungBagiHasil(LaporanUsaha laporan) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    /**
     * Pembagian kerugian sesuai prinsip syariah jenis akad: mudharabah ditanggung bank kecuali nasabah lalai;
     * musyarakah dibagi sesuai porsi modal.
     */
    public abstract PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai);

    public abstract JenisAkad getJenisAkad();

    /** Kurangi sisaPokok; jika menjadi 0 → LUNAS. */
    public void terimaSetoran(Setoran setoran) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    /** plafon / tenor; sisa pembulatan di setoran terakhir. */
    public Money angsuranPokokBulanan() {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public void tandaiBermasalah() {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public void pulihkan() {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public int hariTunggakan(LocalDate per) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public Kolektibilitas kolektibilitas(LocalDate per) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    /** Menandai nasabah mampu tetapi menunda, satu-satunya kondisi ta'zir boleh dikenakan (VR-37). */
    public void tandaiMampuMenunda(AccountOfficer oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public void tutupMacet(Admin oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    /** Cek bisaPindahKe, lempar TransisiStatusTidakSahException bila tidak sah, catat RiwayatStatus. */
    protected void ubahStatus(StatusPembiayaan baru, Pengguna oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public String getId() {
        return id;
    }

    public Akad getAkad() {
        return akad;
    }

    public Money getModalBank() {
        return modalBank;
    }

    public Money getSisaPokok() {
        return sisaPokok;
    }

    public Nisbah getNisbah() {
        return nisbah;
    }

    public MetodeBagiHasil getMetode() {
        return metode;
    }

    public StatusPembiayaan getStatus() {
        return status;
    }

    public List<JadwalSetoran> getJadwal() {
        return Collections.unmodifiableList(jadwal);
    }

    public List<HasilBagi> getDaftarBagiHasil() {
        return Collections.unmodifiableList(daftarBagiHasil);
    }

    public List<Setoran> getDaftarSetoran() {
        return Collections.unmodifiableList(daftarSetoran);
    }

    public List<RiwayatStatus<StatusPembiayaan>> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }
}
