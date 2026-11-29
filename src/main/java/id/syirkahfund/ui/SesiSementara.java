package id.syirkahfund.ui;

import id.syirkahfund.domain.pengguna.Pengguna;


/**
 * Penyimpan sesi UI (pengguna aktif) dan record baris ringkasan tabel. Login memakai {@code AuthService}
 * asli dengan akun dari {@code DataDemo}.
 */
public final class SesiSementara {

    private static Pengguna penggunaAktif;

    private SesiSementara() {
    }

    public static void setPenggunaAktif(Pengguna pengguna) {
        penggunaAktif = pengguna;
    }

    public static Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    public static void logout() {
        penggunaAktif = null;
    }

    /** Baris ringkas untuk tabel dan kartu Bento dashboard serta antrean AO/Komite. */
    public record BarisRingkasanPembiayaan(
            String kode,
            String namaNasabahUsaha,
            String jenisAkad,
            String plafonFormatted,
            String tenor,
            String status,
            String infoNisbah,
            String porsiModalAtauSisaPokok,
            String rincianModal,
            String infoBagiHasilAtauJatuhTempo,
            String jadwalLaporan,
            String catatan
    ) {
    }
}
