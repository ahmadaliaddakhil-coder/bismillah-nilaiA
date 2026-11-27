package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pembiayaan.JenisAkad;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Akad pembiayaan dari pengajuan yang DISETUJUI; sah setelah ditandatangani nasabah dan bank.
 * Dikerjakan di TOLERAN-30.
 */
public class Akad {

    private final String nomor;
    private final Pengajuan pengajuan;
    private final JenisAkad jenisAkad;
    private final Money plafon;
    private final Money modalNasabah;
    private final Nisbah nisbah;
    private final JenisMetodeBagiHasil metode;
    private final int tenorBulan;
    private boolean ttdNasabah;
    private boolean ttdBank;
    private LocalDate tanggalTtd;

    public Akad(String nomor, Pengajuan pengajuan, JenisAkad jenisAkad, Money plafon, Money modalNasabah,
                Nisbah nisbah, JenisMetodeBagiHasil metode, int tenorBulan) {
        this.nomor = Objects.requireNonNull(nomor, "nomor");
        this.pengajuan = Objects.requireNonNull(pengajuan, "pengajuan");
        this.jenisAkad = Objects.requireNonNull(jenisAkad, "jenisAkad");
        this.plafon = Objects.requireNonNull(plafon, "plafon");
        this.modalNasabah = Objects.requireNonNull(modalNasabah, "modalNasabah");
        this.nisbah = Objects.requireNonNull(nisbah, "nisbah");
        this.metode = Objects.requireNonNull(metode, "metode");
        this.tenorBulan = tenorBulan;
    }

    /** Membuat akad dari keputusan komite final pada pengajuan berstatus DISETUJUI. */
    public static Akad dariPengajuan(Pengajuan p) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    /** @param tanggal tanggal tanda tangan (dari Clock di service; domain tidak membaca jam sistem) */
    public void tandaTanganNasabah(LocalDate tanggal) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    /** @param tanggal tanggal tanda tangan (dari Clock di service; domain tidak membaca jam sistem) */
    public void tandaTanganBank(LocalDate tanggal) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    public boolean isSah() {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    public String getNomor() {
        return nomor;
    }

    public Pengajuan getPengajuan() {
        return pengajuan;
    }

    public JenisAkad getJenisAkad() {
        return jenisAkad;
    }

    public Money getPlafon() {
        return plafon;
    }

    public Money getModalNasabah() {
        return modalNasabah;
    }

    public Nisbah getNisbah() {
        return nisbah;
    }

    public JenisMetodeBagiHasil getMetode() {
        return metode;
    }

    public int getTenorBulan() {
        return tenorBulan;
    }

    public boolean isTtdNasabah() {
        return ttdNasabah;
    }

    public boolean isTtdBank() {
        return ttdBank;
    }

    public LocalDate getTanggalTtd() {
        return tanggalTtd;
    }
}
