package id.syirkahfund.domain.pengguna;

import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.nasabah.Usaha;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Nasabah pemohon pembiayaan beserta data KTP dan daftar usahanya.
 */
public class Nasabah extends Pengguna {

    private static final Set<Aksi> AKSI = EnumSet.of(Aksi.AJUKAN, Aksi.TANDA_TANGAN, Aksi.INPUT_LAPORAN, Aksi.BAYAR);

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
    private String npwp;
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

    /** Melengkapi/memperbarui NPWP (mis. setelah pengajuan ditolak VR-27); format diperiksa VR-05 di service. */
    public void perbaruiNpwp(String npwpBaru) {
        this.npwp = npwpBaru == null || npwpBaru.isBlank() ? null : npwpBaru.trim();
    }

    public void tambahUsaha(Usaha usaha) {
        Objects.requireNonNull(usaha, "usaha");
        if (cariUsaha(usaha.getId()).isPresent()) {
            return;
        }
        daftarUsaha.add(usaha);
    }

    /** Usaha milik nasabah ini berdasarkan id. */
    public Optional<Usaha> cariUsaha(String idUsaha) {
        return daftarUsaha.stream().filter(u -> u.getId().equals(idUsaha)).findFirst();
    }

    /** Usia dalam tahun penuh pada tanggal tertentu (Period.between). */
    public int usiaPada(LocalDate tanggal) {
        return Period.between(tanggalLahir, Objects.requireNonNull(tanggal, "tanggal")).getYears();
    }

    public boolean isMenikah() {
        return statusPerkawinan == StatusPerkawinan.MENIKAH;
    }

    @Override
    public Peran getPeran() {
        return Peran.NASABAH;
    }

    /** AJUKAN, TANDA_TANGAN, INPUT_LAPORAN, BAYAR. */
    @Override
    public boolean bolehMelakukan(Aksi aksi) {
        return AKSI.contains(aksi);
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
