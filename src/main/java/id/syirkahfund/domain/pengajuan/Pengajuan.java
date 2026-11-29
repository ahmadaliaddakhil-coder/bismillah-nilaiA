package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.nasabah.Jaminan;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.TingkatWewenang;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Pengajuan pembiayaan modal usaha dari DRAFT sampai AKAD_DITANDATANGANI; status hanya berubah lewat method transisi
 * yang memeriksa {@link StatusPengajuan#bisaPindahKe} dan mencatat {@link RiwayatStatus}.
 * <p>
 * Waktu riwayat diambil dari {@link Clock} yang dioper service saat membuat pengajuan (domain tidak membaca jam
 * sistem secara langsung).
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
    private final Clock clock;
    private final LocalDate tanggalPengajuan;
    private StatusPengajuan status;
    private HasilVerifikasi verifikasi;
    private HasilAnalisis analisis;
    private final List<KeputusanKomite> daftarKeputusan = new ArrayList<>();
    private HasilValidasi hasilValidasiTerakhir;
    private final List<RiwayatStatus<StatusPengajuan>> riwayat = new ArrayList<>();

    /** Pengajuan baru berstatus DRAFT. sumberModalNasabah boleh null untuk mudharabah. */
    public Pengajuan(Nasabah nasabah, Usaha usaha, JenisAkad jenisAkad, Money plafonDiminta, int tenorBulan,
                     TujuanPenggunaan tujuan, List<RincianPenggunaanDana> rincianDana, Money modalNasabah,
                     String sumberModalNasabah, Money proyeksiPendapatan, List<Jaminan> daftarJaminan,
                     Clock clock) {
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
        this.clock = Objects.requireNonNull(clock, "clock");
        this.tanggalPengajuan = LocalDate.now(clock);
        this.status = StatusPengajuan.DRAFT;
        riwayat.add(new RiwayatStatus<>(null, StatusPengajuan.DRAFT, nasabah, LocalDateTime.now(clock),
                "Draft dibuat"));
    }

    /** Nasabah pemilik mengajukan draft; validasi L1–L4 dijalankan service sebelum memanggil method ini. */
    public void ajukan(Nasabah oleh) {
        pastikanPemilik(oleh);
        ubahStatus(StatusPengajuan.DIAJUKAN, oleh, "Diajukan nasabah");
    }

    /** AO mengembalikan pengajuan DIAJUKAN ke DRAFT karena data tidak lengkap. */
    public void kembalikanKeDraft(AccountOfficer oleh, String catatan) {
        Objects.requireNonNull(oleh, "oleh");
        if (catatan == null || catatan.isBlank()) {
            throw new IllegalArgumentException("Catatan pengembalian ke draft wajib diisi.");
        }
        ubahStatus(StatusPengajuan.DRAFT, oleh, catatan.trim());
    }

    /**
     * Mencatat hasil verifikasi AO. Data lengkap → DIVERIFIKASI; tidak lengkap → kembali ke DRAFT dengan catatan
     * kunjungan.
     */
    public void catatVerifikasi(HasilVerifikasi hasil) {
        Objects.requireNonNull(hasil, "hasil");
        if (hasil.isDataLengkap()) {
            ubahStatus(StatusPengajuan.DIVERIFIKASI, hasil.getVerifikator(), "Verifikasi lengkap");
        } else {
            ubahStatus(StatusPengajuan.DRAFT, hasil.getVerifikator(),
                    "Data tidak lengkap: " + Objects.requireNonNullElse(hasil.getCatatanKunjungan(), "-"));
        }
        this.verifikasi = hasil;
    }

    /**
     * Menyimpan analisis AO yang masih dikerjakan (status tetap DIVERIFIKASI), supaya pipeline analisis dan
     * justifikasi WARNING bekerja pada objek yang sama sebelum dikirim ke komite.
     */
    public void simpanAnalisis(HasilAnalisis hasil) {
        Objects.requireNonNull(hasil, "hasil");
        if (status != StatusPengajuan.DIVERIFIKASI) {
            throw new TransisiStatusTidakSahException("Analisis hanya untuk pengajuan DIVERIFIKASI, bukan "
                    + status + ".");
        }
        this.analisis = hasil;
    }

    /**
     * Mencatat analisis AO dan memindahkan ke DIANALISIS (antrean komite). Analisis harus sudah divalidasi
     * tanpa ERROR dan semua WARNING sudah dijustifikasi (VR-42).
     *
     * @throws ValidasiGagalException jika hasil validasi analisis masih berisi ERROR / WARNING tanpa justifikasi
     */
    public void catatAnalisis(HasilAnalisis hasil) {
        Objects.requireNonNull(hasil, "hasil");
        HasilValidasi v = hasil.getHasilValidasi();
        if (v == null) {
            throw new IllegalStateException("Analisis harus divalidasi lebih dulu (pratinjau analisis).");
        }
        if (v.adaError() || v.adaWarningTanpaJustifikasi()) {
            throw new ValidasiGagalException(v);
        }
        ubahStatus(StatusPengajuan.DIANALISIS, hasil.getAnalis(), "Analisis dikirim ke komite");
        this.analisis = hasil;
    }

    /**
     * Satu TOLAK langsung DITOLAK; DISETUJUI jika matriks wewenang terpenuhi; REVISI kembali ke DRAFT
     * (keputusan, verifikasi, dan analisis sebelumnya dihapus agar siklus diulang dari awal).
     *
     * @throws AksesDitolakException jika pemutus yang sama memutuskan dua kali
     */
    public void tambahKeputusan(KeputusanKomite k, MatriksWewenang matriks) {
        Objects.requireNonNull(k, "k");
        Objects.requireNonNull(matriks, "matriks");
        if (status != StatusPengajuan.DIANALISIS) {
            throw new TransisiStatusTidakSahException("Keputusan komite hanya untuk pengajuan berstatus DIANALISIS, "
                    + "bukan " + status + ".");
        }
        boolean sudahMemutuskan = daftarKeputusan.stream()
                .anyMatch(lama -> lama.getPemutus().getId().equals(k.getPemutus().getId()));
        if (sudahMemutuskan) {
            throw new AksesDitolakException(k.getPemutus().getNama() + " sudah memberikan keputusan.");
        }
        daftarKeputusan.add(k);
        switch (k.getHasil()) {
            case TOLAK -> ubahStatus(StatusPengajuan.DITOLAK, k.getPemutus(), "Ditolak: " + k.getAlasan());
            case REVISI -> {
                ubahStatus(StatusPengajuan.DRAFT, k.getPemutus(), "Revisi: " + k.getAlasan());
                daftarKeputusan.clear();
                verifikasi = null;
                analisis = null;
            }
            case SETUJU -> {
                if (tingkatWewenang(matriks).terpenuhi(daftarKeputusan)) {
                    ubahStatus(StatusPengajuan.DISETUJUI, k.getPemutus(), "Disetujui komite");
                }
            }
        }
    }

    /** Tingkat wewenang yang berlaku: plafon tertinggi yang diusulkan/diputuskan dan ada/tidaknya ESKALASI. */
    public TingkatWewenang tingkatWewenang(MatriksWewenang matriks) {
        return matriks.tingkatUntuk(plafonUntukWewenang(), adaEskalasi());
    }

    /** Maksimum dari plafon diminta, usulan AO, dan plafon final keputusan SETUJU. */
    public Money plafonUntukWewenang() {
        Stream<Money> kandidat = Stream.concat(
                Stream.of(plafonDiminta, analisis == null ? null : analisis.getPlafonUsulan()),
                daftarKeputusan.stream().map(KeputusanKomite::getPlafonFinal));
        return kandidat.filter(Objects::nonNull).max(Money::compareTo).orElse(plafonDiminta);
    }

    /** true jika validasi pengajuan atau analisis berisi ESKALASI (butuh Kepala Cabang). */
    public boolean adaEskalasi() {
        return (hasilValidasiTerakhir != null && hasilValidasiTerakhir.adaEskalasi())
                || (analisis != null && analisis.getHasilValidasi() != null
                && analisis.getHasilValidasi().adaEskalasi());
    }

    /** Keputusan SETUJU terakhir (sumber plafon/nisbah/metode final untuk akad). */
    public Optional<KeputusanKomite> keputusanFinal() {
        for (int i = daftarKeputusan.size() - 1; i >= 0; i--) {
            if (daftarKeputusan.get(i).getHasil() == HasilKeputusan.SETUJU) {
                return Optional.of(daftarKeputusan.get(i));
            }
        }
        return Optional.empty();
    }

    /** Σ nilai likuidasi seluruh jaminan (dasar coverage, VR-25). */
    public Money totalNilaiLikuidasi() {
        return daftarJaminan.stream().map(Jaminan::nilaiLikuidasi).reduce(Money.NOL, Money::tambah);
    }

    /** Σ nominal rincian penggunaan dana (VR-12). */
    public Money totalRincianDana() {
        return rincianDana.stream().map(RincianPenggunaanDana::getNominal).reduce(Money.NOL, Money::tambah);
    }

    /** tanggal mulai + tenor bulan. */
    public LocalDate tanggalJatuhTempo(LocalDate mulai) {
        return mulai.plusMonths(tenorBulan);
    }

    /** Dipanggil Akad setelah nasabah dan bank sama-sama menandatangani. */
    public void tandaiAkadDitandatangani() {
        ubahStatus(StatusPengajuan.AKAD_DITANDATANGANI, null, "Akad ditandatangani nasabah dan bank");
    }

    /** Penolakan otomatis oleh sistem karena screening syariah gagal (VR-32/VR-33); alasan tercatat di riwayat. */
    public void tolakOtomatis(String alasan) {
        ubahStatus(StatusPengajuan.DITOLAK, null, "Ditolak otomatis: " + Objects.requireNonNull(alasan, "alasan"));
    }

    /** Nasabah pemilik membatalkan pengajuan DRAFT/DIAJUKAN. */
    public void batalkan(Nasabah oleh) {
        pastikanPemilik(oleh);
        ubahStatus(StatusPengajuan.DIBATALKAN, oleh, "Dibatalkan nasabah");
    }

    /** Menyimpan hasil validasi terbaru (dipanggil service setelah pipeline dijalankan). */
    public void catatHasilValidasi(HasilValidasi hasil) {
        this.hasilValidasiTerakhir = Objects.requireNonNull(hasil, "hasil");
    }

    private void pastikanPemilik(Nasabah oleh) {
        if (oleh == null || !oleh.getId().equals(nasabah.getId())) {
            throw new AksesDitolakException("Hanya nasabah pemilik yang boleh mengubah pengajuan ini.");
        }
    }

    /** Cek bisaPindahKe, lempar TransisiStatusTidakSahException bila tidak sah, catat RiwayatStatus. */
    private void ubahStatus(StatusPengajuan baru, Pengguna oleh, String catatan) {
        if (!status.bisaPindahKe(baru)) {
            throw new TransisiStatusTidakSahException("Pengajuan berstatus " + status + " tidak bisa pindah ke "
                    + baru + ".");
        }
        riwayat.add(new RiwayatStatus<>(status, baru, oleh, LocalDateTime.now(clock), catatan));
        status = baru;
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

    /** Tanggal draft dibuat (dasar jatuh tempo untuk VR-18). */
    public LocalDate getTanggalPengajuan() {
        return tanggalPengajuan;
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
