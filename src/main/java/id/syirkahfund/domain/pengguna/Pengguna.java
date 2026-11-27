package id.syirkahfund.domain.pengguna;

import java.util.Objects;
import java.util.UUID;

/**
 * Kelas dasar semua pengguna aplikasi; setiap turunan menentukan perannya dan aksi yang boleh dilakukan.
 * Dikerjakan di TOLERAN-24.
 */
public abstract class Pengguna {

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

    public boolean cekPassword(String password) {
        throw new UnsupportedOperationException("TODO TOLERAN-24");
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
}
