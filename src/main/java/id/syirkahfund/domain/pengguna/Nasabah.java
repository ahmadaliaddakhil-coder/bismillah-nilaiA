package id.syirkahfund.domain.pengguna;

import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.Usaha;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Nasabah pemohon pembiayaan beserta data KTP dan daftar usahanya.
 * Dikerjakan di TOLERAN-24.
 */
public class Nasabah extends Pengguna {

    private final Nik nik;
    private final String namaSesuaiKtp;
    private final String tempatLahir;
    private final LocalDate tanggalLahir;
    private final JenisKelamin jenisKelamin;
    private final StatusPerkawinan statusPerkawinan;
    private final int jumlahTanggungan;
    private final String alamatKtp;
    private final String alamatDomisili;
    private final NomorTelepon telepon;
    private final String email;
    private final String npwp;
    private final List<Usaha> daftarUsaha = new ArrayList<>();

    /**
     * @param email boleh null (opsional, VR-04)
     * @param npwp  boleh null (opsional, wajib jika plafon > Rp50 jt, VR-27)
     */
    public Nasabah(String username, String passwordHash, Nik nik, String namaSesuaiKtp, String tempatLahir,
                   LocalDate tanggalLahir, JenisKelamin jenisKelamin, StatusPerkawinan statusPerkawinan,
                   int jumlahTanggungan, String alamatKtp, String alamatDomisili, NomorTelepon telepon,
                   String email, String npwp) {
        super(username, passwordHash, namaSesuaiKtp);
        this.nik = Objects.requireNonNull(nik, "nik");
        this.namaSesuaiKtp = namaSesuaiKtp;
        this.tempatLahir = tempatLahir;
        this.tanggalLahir = Objects.requireNonNull(tanggalLahir, "tanggalLahir");
        this.jenisKelamin = Objects.requireNonNull(jenisKelamin, "jenisKelamin");
        this.statusPerkawinan = Objects.requireNonNull(statusPerkawinan, "statusPerkawinan");
        this.jumlahTanggungan = jumlahTanggungan;
        this.alamatKtp = alamatKtp;
        this.alamatDomisili = alamatDomisili;
        this.telepon = Objects.requireNonNull(telepon, "telepon");
        this.email = email;
        this.npwp = npwp;
    }

    public void tambahUsaha(Usaha usaha) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }

    /** Usia dalam tahun penuh pada tanggal tertentu (Period.between). */
    public int usiaPada(LocalDate tanggal) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }

    @Override
    public Peran getPeran() {
        return Peran.NASABAH;
    }

    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
    }

    public Nik getNik() {
        return nik;
    }

    public String getNamaSesuaiKtp() {
        return namaSesuaiKtp;
    }

    public String getTempatLahir() {
        return tempatLahir;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public JenisKelamin getJenisKelamin() {
        return jenisKelamin;
    }

    public StatusPerkawinan getStatusPerkawinan() {
        return statusPerkawinan;
    }

    public int getJumlahTanggungan() {
        return jumlahTanggungan;
    }

    public String getAlamatKtp() {
        return alamatKtp;
    }

    public String getAlamatDomisili() {
        return alamatDomisili;
    }

    public NomorTelepon getTelepon() {
        return telepon;
    }

    public String getEmail() {
        return email;
    }

    public String getNpwp() {
        return npwp;
    }

    public List<Usaha> getDaftarUsaha() {
        return Collections.unmodifiableList(daftarUsaha);
    }
}
