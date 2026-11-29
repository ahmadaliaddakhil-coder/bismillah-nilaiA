package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.pembiayaan.JenisAkad;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * Akad pembiayaan dari pengajuan yang DISETUJUI; sah setelah ditandatangani nasabah dan bank.
 * Saat keduanya sudah menandatangani, pengajuan otomatis berstatus AKAD_DITANDATANGANI.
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

    /**
     * Membuat akad dari keputusan komite final pada pengajuan berstatus DISETUJUI. Plafon/nisbah/metode diambil
     * dari keputusan SETUJU terakhir; bila komite tidak mengisinya, dipakai usulan analisis AO.
     *
     * @throws TransisiStatusTidakSahException jika pengajuan belum DISETUJUI
     */
    public static Akad dariPengajuan(Pengajuan p) {
        Objects.requireNonNull(p, "p");
        if (p.getStatus() != StatusPengajuan.DISETUJUI) {
            throw new TransisiStatusTidakSahException("Akad hanya dibuat dari pengajuan DISETUJUI, bukan "
                    + p.getStatus() + ".");
        }
        HasilAnalisis analisis = p.getAnalisis();
        KeputusanKomite k = p.keputusanFinal().orElseThrow();
        Money plafon = k.getPlafonFinal() != null ? k.getPlafonFinal() : analisis.getPlafonUsulan();
        Nisbah nisbah = k.getNisbahFinal() != null ? k.getNisbahFinal() : analisis.getNisbahUsulan();
        JenisMetodeBagiHasil metode = k.getMetode() != null ? k.getMetode() : analisis.getMetodeUsulan();
        String nomor = "AKD-" + p.getId().substring(0, 8).toUpperCase(Locale.ROOT);
        return new Akad(nomor, p, p.getJenisAkad(), plafon, p.getModalNasabah(), nisbah, metode, p.getTenorBulan());
    }

    /** @param tanggal tanggal tanda tangan (dari Clock di service; domain tidak membaca jam sistem) */
    public void tandaTanganNasabah(LocalDate tanggal) {
        if (ttdNasabah) {
            throw new TransisiStatusTidakSahException("Nasabah sudah menandatangani akad " + nomor + ".");
        }
        ttdNasabah = true;
        setelahTandaTangan(tanggal);
    }

    /** @param tanggal tanggal tanda tangan (dari Clock di service; domain tidak membaca jam sistem) */
    public void tandaTanganBank(LocalDate tanggal) {
        if (ttdBank) {
            throw new TransisiStatusTidakSahException("Bank sudah menandatangani akad " + nomor + ".");
        }
        ttdBank = true;
        setelahTandaTangan(tanggal);
    }

    private void setelahTandaTangan(LocalDate tanggal) {
        Objects.requireNonNull(tanggal, "tanggal");
        if (isSah()) {
            tanggalTtd = tanggal;
            pengajuan.tandaiAkadDitandatangani();
        }
    }

    /** Sah jika nasabah dan bank sudah menandatangani. */
    public boolean isSah() {
        return ttdNasabah && ttdBank;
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

    /** Tanggal akad sah (tanda tangan kedua); null sebelum sah. */
    public LocalDate getTanggalTtd() {
        return tanggalTtd;
    }
}
