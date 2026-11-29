package id.syirkahfund.domain.pengguna;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

/**
 * Kelas dasar semua pengguna aplikasi; setiap turunan menentukan perannya dan aksi yang boleh dilakukan.
 * Hak akses ditentukan lewat polymorphism ({@link #bolehMelakukan(Aksi)}), bukan rantai {@code if (peran == ...)}.
 */
public abstract class Pengguna {

    /** Panjang minimal kata sandi untuk akun yang baru didaftarkan. */
    public static final int MIN_PANJANG_PASSWORD = 6;

    protected final String id;
    protected final String username;
    protected final String passwordHash;
    protected final String nama;

    protected Pengguna(String username, String passwordHash, String nama) {
        this.id = UUID.randomUUID().toString();
        this.username = Objects.requireNonNull(username, "username");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
        this.nama = Objects.requireNonNull(nama, "nama");
    }

    /** SHA-256 heksadesimal; dipakai saat membuat pengguna dan saat login. */
    public static String hashPassword(String password) {
        Objects.requireNonNull(password, "password");
        try {
            byte[] hasil = MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    /**
     * Hash kata sandi untuk akun baru (Form 1 pendaftaran); menolak kata sandi yang terlalu pendek.
     * Akun yang sudah ada dan login tidak terpengaruh.
     *
     * @throws IllegalArgumentException jika kata sandi kosong atau kurang dari {@link #MIN_PANJANG_PASSWORD} karakter
     */
    public static String hashPasswordBaru(String password) {
        int panjang = password == null ? 0 : password.length();
        if (panjang < MIN_PANJANG_PASSWORD) {
            throw new IllegalArgumentException("Kata sandi " + panjang + " karakter terlalu pendek; minimal "
                    + MIN_PANJANG_PASSWORD + " karakter.");
        }
        return hashPassword(password);
    }

    public boolean cekPassword(String password) {
        return password != null && MessageDigest.isEqual(
                passwordHash.getBytes(StandardCharsets.UTF_8),
                hashPassword(password).getBytes(StandardCharsets.UTF_8));
    }

    public abstract Peran getPeran();

    /** Hak akses per peran (dasar aturan VR-38). */
    public abstract boolean bolehMelakukan(Aksi aksi);

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String toString() {
        return nama + " (" + getPeran() + ")";
    }
}
