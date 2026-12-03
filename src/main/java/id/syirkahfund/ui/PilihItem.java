package id.syirkahfund.ui;

/**
 * Controller layar yang bisa langsung memilih satu item (pengajuan/pembiayaan) saat dibuka dari beranda.
 */
public interface PilihItem {

    /** Memilih item dengan id pengajuan atau id pembiayaan; diabaikan jika tidak ada di daftar. */
    void pilih(String id);
}
