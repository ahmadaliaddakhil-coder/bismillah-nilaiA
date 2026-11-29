package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.RiwayatStatus;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Admin;
import id.syirkahfund.domain.pengguna.Pengguna;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Pembiayaan aktif hasil pencairan akad. Bagi hasil dihitung dengan template method
 * {@link #hitungBagiHasil(LaporanUsaha)} (dasar dari realisasi → nisbah → HasilBagi); cara menanggung
 * kerugian ditentukan turunan sesuai jenis akad (polymorphism).
 * <p>
 * Tidak ada bunga: kewajiban bulanan = angsuran pokok + bagian bank dari hasil usaha nyata.
 * Jadwal setoran dibentuk saat pencairan: jatuh tempo ke-i = tanggal akad sah + i bulan.
 * Waktu riwayat status dibaca dari {@link Clock} yang dioper PembiayaanFactory.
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
    protected final List<LaporanUsaha> daftarLaporan = new ArrayList<>();
    protected final List<RiwayatStatus<StatusPembiayaan>> riwayat = new ArrayList<>();
    protected final Clock clock;
    private boolean mampuMenunda;

    /**
     * Pembiayaan baru berstatus AKTIF dengan sisa pokok = modal bank dan jadwal setoran sebanyak tenor.
     *
     * @throws TransisiStatusTidakSahException jika akad belum sah (belum ditandatangani kedua pihak)
     */
    protected Pembiayaan(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode, Clock clock) {
        this.id = UUID.randomUUID().toString();
        this.akad = Objects.requireNonNull(akad, "akad");
        this.modalBank = Objects.requireNonNull(modalBank, "modalBank");
        this.sisaPokok = modalBank;
        this.nisbah = Objects.requireNonNull(nisbah, "nisbah");
        this.metode = Objects.requireNonNull(metode, "metode");
        this.clock = Objects.requireNonNull(clock, "clock");
        if (!akad.isSah()) {
            throw new TransisiStatusTidakSahException("Akad " + akad.getNomor()
                    + " belum ditandatangani nasabah dan bank; dana tidak bisa dicairkan.");
        }
        this.status = StatusPembiayaan.AKTIF;
        buatJadwal();
        riwayat.add(new RiwayatStatus<>(null, StatusPembiayaan.AKTIF, null, LocalDateTime.now(clock),
                "Dana dicairkan"));
    }

    private void buatJadwal() {
        int tenor = akad.getTenorBulan();
        Money pokok = angsuranPokokBulanan();
        Money sisaPembulatan = modalBank.kurang(pokok.kali(BigDecimal.valueOf(tenor - 1L)));
        for (int ke = 1; ke <= tenor; ke++) {
            jadwal.add(new JadwalSetoran(ke, akad.getTanggalTtd().plusMonths(ke), ke == tenor ? sisaPembulatan : pokok));
        }
    }

    /**
     * Template method: dasar (dari strategi metode) → nisbah → HasilBagi, lalu dicatat.
     * Bagi hasil dihitung dari realisasi laporan usaha, bukan proyeksi.
     */
    public final HasilBagi hitungBagiHasil(LaporanUsaha laporan) {
        Objects.requireNonNull(laporan, "laporan");
        Money dasar = metode.hitungDasar(laporan);
        HasilBagi hasil = new HasilBagi(laporan.getPeriode(), dasar, nisbah.untukBank(dasar),
                nisbah.untukNasabah(dasar), metode.getNama());
        daftarLaporan.add(laporan);
        daftarBagiHasil.add(hasil);
        return hasil;
    }

    /**
     * Pembagian kerugian sesuai prinsip syariah jenis akad: mudharabah ditanggung bank kecuali nasabah lalai;
     * musyarakah dibagi sesuai porsi modal.
     */
    public abstract PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai);

    public abstract JenisAkad getJenisAkad();

    /** Validasi bersama untuk {@link #tanggungKerugian}: rugi harus lebih dari Rp0. */
    protected static void pastikanRugiPositif(Money rugi) {
        Objects.requireNonNull(rugi, "rugi");
        if (rugi.isNegatif() || rugi.isNol()) {
            throw new IllegalArgumentException("Nilai rugi harus lebih dari Rp0, bukan " + rugi.format() + ".");
        }
    }

    /**
     * Kurangi sisaPokok dan tandai baris jadwal yang tertutup; jika sisa pokok menjadi 0 → LUNAS.
     *
     * @throws TransisiStatusTidakSahException jika pembiayaan sudah LUNAS/MACET
     * @throws IllegalArgumentException        jika pokok setoran melebihi sisa pokok
     */
    public void terimaSetoran(Setoran setoran) {
        Objects.requireNonNull(setoran, "setoran");
        if (status == StatusPembiayaan.LUNAS || status == StatusPembiayaan.MACET) {
            throw new TransisiStatusTidakSahException("Pembiayaan berstatus " + status + " tidak menerima setoran.");
        }
        if (setoran.getPokok().compareTo(sisaPokok) > 0) {
            throw new IllegalArgumentException("Setoran pokok " + setoran.getPokok().format()
                    + " melebihi sisa pokok " + sisaPokok.format() + ".");
        }
        sisaPokok = sisaPokok.kurang(setoran.getPokok());
        daftarSetoran.add(setoran);
        perbaruiJadwalLunas();
        if (sisaPokok.isNol()) {
            ubahStatus(StatusPembiayaan.LUNAS, null);
        }
    }

    private void perbaruiJadwalLunas() {
        Money terbayar = modalBank.kurang(sisaPokok);
        Money kumulatif = Money.NOL;
        for (JadwalSetoran j : jadwal) {
            kumulatif = kumulatif.tambah(j.getPokok());
            if (kumulatif.compareTo(terbayar) <= 0) {
                j.tandaiLunas();
            }
        }
    }

    /** plafon / tenor dibulatkan ke bawah; sisa pembulatan di setoran terakhir. */
    public Money angsuranPokokBulanan() {
        return Money.of(modalBank.getNilai().divide(BigDecimal.valueOf(akad.getTenorBulan()), 0, RoundingMode.DOWN));
    }

    /** Baris jadwal tertua yang belum lunas. */
    public Optional<JadwalSetoran> jadwalBerikutnya() {
        return jadwal.stream().filter(j -> !j.isLunas()).findFirst();
    }

    /**
     * Total bagi hasil bank yang belum dibayar: Σ {@link #bagiHasilTerutang(YearMonth)} untuk setiap periode laporan.
     * Bagian bank dihitung dari realisasi laporan usaha, jadi utangnya baru lunas bila nominalnya benar-benar disetor.
     */
    public Money bagiHasilTerutang() {
        return daftarBagiHasil.stream()
                .map(HasilBagi::getPeriode)
                .distinct()
                .map(this::bagiHasilTerutang)
                .reduce(Money.NOL, Money::tambah);
    }

    /**
     * Sisa bagi hasil bank untuk satu periode: bagian bank periode itu − Σ bagi hasil setoran periode itu
     * (minimal Rp0). Setoran sebagian menyisakan utang; setoran Rp0 tidak menghapusnya.
     */
    public Money bagiHasilTerutang(YearMonth periode) {
        Objects.requireNonNull(periode, "periode");
        Money bagianBank = daftarBagiHasil.stream()
                .filter(h -> h.getPeriode().equals(periode))
                .map(HasilBagi::getBagianBank)
                .reduce(Money.NOL, Money::tambah);
        Money dibayar = daftarSetoran.stream()
                .filter(st -> st.getPeriode().equals(periode))
                .map(Setoran::getBagiHasil)
                .reduce(Money.NOL, Money::tambah);
        Money sisa = bagianBank.kurang(dibayar);
        return sisa.isNegatif() ? Money.NOL : sisa;
    }

    /** Periode tertua yang bagi hasilnya masih terutang (untuk mengisi Form 8). */
    public Optional<YearMonth> periodeBagiHasilTertunggak() {
        return daftarBagiHasil.stream()
                .map(HasilBagi::getPeriode)
                .distinct()
                .sorted()
                .filter(periode -> !bagiHasilTerutang(periode).isNol())
                .findFirst();
    }

    /** Periode laporan terakhir yang sudah dihitung bagi hasilnya (VR-14). */
    public Optional<YearMonth> periodeLaporanTerakhir() {
        return daftarBagiHasil.stream().map(HasilBagi::getPeriode).max(YearMonth::compareTo);
    }

    public void tandaiBermasalah() {
        ubahStatus(StatusPembiayaan.BERMASALAH, null);
    }

    public void pulihkan() {
        ubahStatus(StatusPembiayaan.AKTIF, null);
    }

    /** Hari sejak jatuh tempo jadwal tertua yang belum lunas; 0 jika belum ada yang lewat jatuh tempo. */
    public int hariTunggakan(LocalDate per) {
        return jadwalBerikutnya()
                .filter(j -> j.getJatuhTempo().isBefore(per))
                .map(j -> (int) ChronoUnit.DAYS.between(j.getJatuhTempo(), per))
                .orElse(0);
    }

    public Kolektibilitas kolektibilitas(LocalDate per) {
        return Kolektibilitas.dariHariTunggakan(hariTunggakan(per));
    }

    /** Menandai nasabah mampu tetapi menunda, satu-satunya kondisi ta'zir boleh dikenakan (VR-37). */
    public void tandaiMampuMenunda(AccountOfficer oleh) {
        Objects.requireNonNull(oleh, "oleh");
        this.mampuMenunda = true;
    }

    public boolean isMampuMenunda() {
        return mampuMenunda;
    }

    /** BERMASALAH → MACET oleh admin setelah keputusan komite (syarat Kol 5 diperiksa service). */
    public void tutupMacet(Admin oleh) {
        ubahStatus(StatusPembiayaan.MACET, Objects.requireNonNull(oleh, "oleh"));
    }

    /** Cek bisaPindahKe, lempar TransisiStatusTidakSahException bila tidak sah, catat RiwayatStatus. */
    protected void ubahStatus(StatusPembiayaan baru, Pengguna oleh) {
        if (!status.bisaPindahKe(baru)) {
            throw new TransisiStatusTidakSahException("Pembiayaan berstatus " + status + " tidak bisa pindah ke "
                    + baru + ".");
        }
        riwayat.add(new RiwayatStatus<>(status, baru, oleh, LocalDateTime.now(clock), null));
        status = baru;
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

    /** Laporan usaha yang sudah diproses, urut sesuai pengiriman (dasar VR-14, VR-44). */
    public List<LaporanUsaha> getDaftarLaporan() {
        return Collections.unmodifiableList(daftarLaporan);
    }

    public List<RiwayatStatus<StatusPembiayaan>> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }
}
