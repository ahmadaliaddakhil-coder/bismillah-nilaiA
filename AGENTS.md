# SyirkahFund — Konteks Proyek untuk AI Asisten Coding

> **Cara pakai file ini**
> - Simpan di root repo sebagai `AGENTS.md` dan salin juga sebagai `CLAUDE.md` (Claude Code, Codex, dan Cursor membacanya otomatis), atau
> - Paste seluruh isi file ini di awal setiap sesi chat AI, lalu paste deskripsi issue Linear yang sedang dikerjakan (template prompt ada di bagian 13).
> - Dokumen sumber (product definition, class diagram, katalog validasi): https://claude.ai/artifact/XUSEcPnx2eFBVD4p8W9NK8
> - Backlog: https://linear.app/aliaddh/project/syirkahfund-sistem-pembiayaan-syariah-tugas-oop-3426cf6b25b8

---

## 1. Produk dalam satu paragraf

SyirkahFund adalah aplikasi desktop **Java 17 + JavaFX** (tugas kuliah OOP, kelompok 3 orang) yang mensimulasikan bank syariah memproses **pembiayaan modal usaha** dengan akad **mudharabah** dan **musyarakah**: nasabah mengajukan, Account Officer (AO) memverifikasi dan menganalisis, komite memutuskan, akad ditandatangani, dana dicairkan, lalu setiap bulan nasabah melapor hasil usaha dan membayar setoran pokok + bagi hasil sampai lunas. Nilai utama tugas ini: **desain OOP yang bersih** (inheritance, polymorphism, abstraction, encapsulation, design pattern) dan **validasi bertingkat 6 level** yang meniru kasus nyata bank. Sprint: **Sabtu 28 – Senin 30 November 2026**.

## 2. Tim dan kepemilikan kode

| Peran | Nama | Package yang dimiliki |
|---|---|---|
| A | Ahmad Ali Addakhil | `domain.common`, `domain.bagihasil`, `domain.pembiayaan`, kerangka `domain.validasi`, aturan keuangan (VR-22–26, 34–37, 43–45), `BagiHasilService`, `PembayaranService`, `PemantauanService` |
| B | ghazaly | `domain.pengguna`, `domain.nasabah`, `domain.pengajuan`, `repository`, `KatalogAturan`, aturan VR-01–21, 27–33, 38–42, `AuthService`, `NasabahService`, `PengajuanService`, `AnalisisService`, `KeputusanService`, `AkadService` |
| C | huszn | `ui` (JavaFX: FXML, controller, komponen), integrasi akhir |

**Aturan untuk AI:** hanya ubah file di package milik orang yang sedang bekerja denganmu. Jika perlu mengubah kontrak bersama (bagian 7), **berhenti dan beri tahu**, jangan ubah diam-diam.

## 3. Konsep syariah yang WAJIB benar di kode

1. **Bagi hasil bukan bunga.** Tidak boleh ada field `bunga`, `interestRate`, atau rate per tahun. Nisbah adalah persentase dari **hasil usaha**, bukan dari pokok.
2. **Nisbah** dinyatakan sebagai persentase; bagian bank + bagian nasabah = 100%. Tidak boleh berupa nominal tetap.
3. **Bagi hasil dihitung dari realisasi** laporan usaha bulanan, bukan dari proyeksi.
4. **Metode:** *Revenue sharing* (default) → dasar = pendapatan. *Profit-loss sharing* → dasar = laba (pendapatan − HPP − biaya operasional), minimal 0.
5. **Mudharabah:** modal 100% bank, nasabah mengelola. **Kerugian ditanggung bank**, kecuali komite memutuskan nasabah lalai/melanggar akad → ditanggung nasabah.
6. **Musyarakah:** bank dan nasabah sama-sama menyetor modal (porsi nasabah ≥ 20%). **Keuntungan dibagi sesuai nisbah** (boleh beda dari porsi modal), **kerugian dibagi sesuai porsi modal**.
7. **Jaminan** hanya untuk mitigasi penyimpangan; dieksekusi hanya jika ada kelalaian/wanprestasi yang diputuskan komite.
8. **Ta'zir** (denda) hanya untuk nasabah yang ditandai mampu tetapi menunda; dananya masuk **Dana Sosial**, bukan pendapatan bank.
9. Usaha harus **halal**; tujuan penggunaan harus **produktif** (bukan konsumtif / pelunasan utang berbunga).

Contoh angka (dipakai di test):
- Mudharabah RS 10:90, pendapatan Rp15.000.000 → bank Rp1.500.000, nasabah Rp13.500.000
- Mudharabah PLS 40:60, laba Rp5.000.000 → bank Rp2.000.000, nasabah Rp3.000.000
- Musyarakah modal bank Rp60 jt / nasabah Rp40 jt, rugi Rp10 jt → bank Rp6 jt, nasabah Rp4 jt

## 4. Aktor

| Peran | Bisa melakukan (`Aksi`) |
|---|---|
| Nasabah | AJUKAN, TANDA_TANGAN, INPUT_LAPORAN, BAYAR |
| Account Officer (merangkap analis) | VERIFIKASI, ANALISIS, INPUT_LAPORAN, BAYAR (atas nama nasabah) |
| Anggota Komite (`JabatanKomite`: ANGGOTA_KOMITE / KEPALA_CABANG) | PUTUSKAN |
| Admin | CAIRKAN, TUTUP |

Maker-checker: yang menganalisis (AO) tidak boleh memutuskan (komite). Ini dijamin oleh tipe: `HasilAnalisis` berisi `AccountOfficer`, `KeputusanKomite` berisi `AnggotaKomite`.

## 5. Alur dan state machine

Dua objek, dua status:

```
PENGAJUAN (StatusPengajuan)
DRAFT ──ajukan (nasabah, tidak ada ERROR di L1–L3; jika ada ERROR tetap DRAFT)──▶ DIAJUKAN
DIAJUKAN ──verifikasi AO──▶ DIVERIFIKASI ──analisis AO + semua WARNING dijustifikasi──▶ DIANALISIS
DIANALISIS ──keputusan komite──▶ DISETUJUI (jika matriks wewenang terpenuhi) | DITOLAK (satu TOLAK cukup) | DRAFT (REVISI)
DIAJUKAN ──data tidak lengkap (AO)──▶ DRAFT
DIAJUKAN ──screening syariah VR-32/VR-33 gagal (sistem, langsung setelah ajukan)──▶ DITOLAK
DRAFT / DIAJUKAN ──batalkan (nasabah)──▶ DIBATALKAN
DISETUJUI ──tanda tangan nasabah + bank──▶ AKAD_DITANDATANGANI
Status akhir: DITOLAK, DIBATALKAN, AKAD_DITANDATANGANI (lanjut jadi objek Pembiayaan)

PEMBIAYAAN (StatusPembiayaan) — dibuat oleh PembiayaanFactory dari Akad saat admin mencairkan
AKTIF ──tunggakan ≥ 1 hari (Kol ≥ 2)──▶ BERMASALAH ──tunggakan lunas / restrukturisasi──▶ AKTIF
AKTIF ──sisa pokok = 0──▶ LUNAS
BERMASALAH ──Kol 5 + keputusan komite (admin)──▶ MACET
Status akhir: LUNAS, MACET
```

Siklus bulanan saat AKTIF: nasabah/AO kirim `LaporanUsaha` → validasi L2/L6 → `hitungBagiHasil()` → tagihan = angsuran pokok + bagian bank → nasabah bayar `Setoran` → sisa pokok berkurang.

## 6. Arsitektur

```
ui (JavaFX: FXML + controller)          → hanya memanggil service, tanpa aturan bisnis
service (alur aplikasi, cek hak akses)  → memanggil domain dan repository
domain.* (inti OOP + aturan syariah)    → tidak bergantung pada ui/service/JavaFX
repository (interface + InMemory)       → menyimpan objek domain
```

Package root: `id.syirkahfund`

```
id.syirkahfund
├── Main.java
├── ui/            (controller, komponen, SceneManager)  + resources/fxml/
├── service/       (+ service/dto untuk record input form)
├── domain/
│   ├── common/      Money, Nisbah, Nik, NomorTelepon, exception
│   ├── pengguna/    Pengguna, Nasabah, AccountOfficer, AnggotaKomite, Admin, enum
│   ├── nasabah/     Usaha, Jaminan, enum
│   ├── pengajuan/   Pengajuan, HasilVerifikasi, HasilAnalisis, Skor5C, KeputusanKomite, Akad, RiwayatStatus, enum
│   ├── pembiayaan/  Pembiayaan (+2 turunan), Factory, LaporanUsaha, Setoran, JadwalSetoran, HasilBagi, PembagianKerugian, DanaSosial, enum
│   ├── bagihasil/   MetodeBagiHasil, RevenueSharing, ProfitLossSharing, JenisMetodeBagiHasil
│   └── validasi/    AturanValidasi, AturanDasar, PipelineValidasi, HasilValidasi, Pelanggaran, KonteksValidasi,
│                    KebijakanProduk, MatriksWewenang, TingkatWewenang, KatalogAturan, aturan/ (VR01FormatNik.java, dst.)
└── repository/    Repository, InMemoryRepository, PenggunaRepository, PengajuanRepository, PembiayaanRepository (+ impl)
```

Arah dependensi: `ui → service → domain`, `service → repository → domain`. **Domain tidak boleh meng-import `javafx.*`, `service`, atau `ui`.**

## 7. Kontrak bersama (signature yang dikunci)

Signature di bawah dipakai lintas anggota. **Jangan diubah tanpa persetujuan kelompok.** Isi method boleh berbeda selama perilakunya sesuai.

```java
// ===== domain.common =====
public final class Money implements Comparable<Money> {           // rupiah utuh, BigDecimal scale 0, RoundingMode.HALF_UP
    public static final Money NOL;
    public static Money of(long rupiah);
    public static Money of(BigDecimal nilai);
    public Money tambah(Money lain);
    public Money kurang(Money lain);
    public Money kali(BigDecimal faktor);                           // hasil dibulatkan ke rupiah
    public BigDecimal rasioTerhadap(Money pembagi);                 // pecahan scale 4, mis. 0.4053
    public boolean isNegatif();  public boolean isNol();
    public BigDecimal getNilai();
    public String format();                                         // "Rp1.500.000"
}
public final class Nisbah {                                         // pecahan: 0.0300 = 3%
    public Nisbah(BigDecimal bagianBank, BigDecimal bagianNasabah); // total != 1.0000 → NisbahTidakValidException
    public static Nisbah bankPersen(String persenBank);             // "3" → 0.0300 : 0.9700
    public Money untukBank(Money dasar);
    public Money untukNasabah(Money dasar);                         // = dasar − untukBank(dasar), supaya tidak ada selisih pembulatan
    public BigDecimal getBagianBank();  public BigDecimal getBagianNasabah();
}
public final class Nik { public Nik(String nilai); String kodeWilayah(); LocalDate tanggalLahirTersirat(); JenisKelamin jenisKelaminTersirat(); }
public final class NomorTelepon { public NomorTelepon(String nilai); String formatInternasional(); }
public abstract class DomainException extends RuntimeException { protected DomainException(String pesan); }
// turunan: NisbahTidakValidException, TransisiStatusTidakSahException, AksesDitolakException,
//          UsahaTidakHalalException, ValidasiGagalException(HasilValidasi hasil) { HasilValidasi getHasil(); }

// ===== domain.bagihasil =====
public interface MetodeBagiHasil { Money hitungDasar(LaporanUsaha laporan); String getNama(); }

// ===== domain.pembiayaan =====
public abstract class Pembiayaan {
    public final HasilBagi hitungBagiHasil(LaporanUsaha laporan);  // template method: dasar → nisbah → HasilBagi
    public abstract PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai);
    public abstract JenisAkad getJenisAkad();
    public void terimaSetoran(Setoran setoran);                     // kurangi sisaPokok; 0 → LUNAS
    public Money angsuranPokokBulanan();                            // plafon / tenor; sisa pembulatan di setoran terakhir
    public int hariTunggakan(LocalDate per);
    public Kolektibilitas kolektibilitas(LocalDate per);
    public void tandaiBermasalah();  public void pulihkan();  public void tutupMacet(Admin oleh);
    protected void ubahStatus(StatusPembiayaan baru, Pengguna oleh); // cek bisaPindahKe, catat RiwayatStatus
}

// ===== domain.validasi =====
public interface AturanValidasi<T> {
    String getKode();                    // "VR-24"
    LevelValidasi getLevel();            // L1_FORMAT .. L6_PEMANTAUAN
    List<Pelanggaran> periksa(T objek, KonteksValidasi konteks);    // list kosong = lulus
}
public abstract class AturanDasar<T> implements AturanValidasi<T> {
    protected AturanDasar(String kode, LevelValidasi level);
    protected Pelanggaran langgar(TingkatKeparahan keparahan, String field, String pesan);
}
public final class PipelineValidasi<T> {
    public PipelineValidasi<T> tambah(AturanValidasi<T> aturan);
    public HasilValidasi jalankan(T objek, KonteksValidasi konteks); // per level L1→L6; berhenti setelah level pertama yang berisi ERROR
}
public final class HasilValidasi {
    public boolean adaError();  public boolean adaWarningTanpaJustifikasi();  public boolean adaEskalasi();
    public List<Pelanggaran> semua();  public List<Pelanggaran> perLevel(LevelValidasi level);
    public HasilValidasi gabung(HasilValidasi lain);
}
public final class Pelanggaran {
    // kodeAturan, level, keparahan, field, pesan, justifikasi, dijustifikasiOleh
    public void beriJustifikasi(String teks, AccountOfficer oleh);  // hanya untuk WARNING, teks ≥ 20 karakter
    public boolean isTerselesaikan();                               // ERROR: false; WARNING: ada justifikasi; ESKALASI: true (diurus MatriksWewenang)
}
public record KonteksValidasi(LocalDate tanggal, Pengguna pengguna, MatriksWewenang matriks,
                              PengajuanRepository pengajuanRepo, PembiayaanRepository pembiayaanRepo) {
    public KebijakanProduk kebijakan(JenisAkad akad) { return KebijakanProduk.untuk(akad); }
}

// ===== repository =====
public interface Repository<T, ID> { void simpan(T entitas); Optional<T> cariById(ID id); List<T> semua(); }
public interface PenggunaRepository   extends Repository<Pengguna, String>   { Optional<Pengguna> cariByUsername(String username); }
public interface PengajuanRepository  extends Repository<Pengajuan, String>  { List<Pengajuan> cariByStatus(StatusPengajuan s); List<Pengajuan> cariByNasabah(Nasabah n); }
public interface PembiayaanRepository extends Repository<Pembiayaan, String> { List<Pembiayaan> cariByNasabah(Nasabah n); List<Pembiayaan> cariAktif(); }

// ===== service (semua menerima dependensi lewat konstruktor, termasuk java.time.Clock) =====
AuthService        : Pengguna login(String username, String password); void logout(); Pengguna getPenggunaAktif(); void wajibBoleh(Aksi aksi);
NasabahService     : HasilValidasi simpanNasabah(Nasabah n); HasilValidasi simpanUsaha(String idNasabah, Usaha u);
PengajuanService   : Pengajuan simpanDraft(FormPengajuan form); HasilValidasi ajukan(String idPengajuan); void batalkan(String idPengajuan); List<Pengajuan> milikSaya();
AnalisisService    : List<Pengajuan> antreanAo(); void verifikasi(String id, HasilVerifikasi h); void kembalikanKeDraft(String id, String catatan);
                     HasilValidasi pratinjauAnalisis(String id, HasilAnalisis h); void beriJustifikasi(String id, String kodeAturan, String teks); HasilValidasi kirimKeKomite(String id);
KeputusanService   : List<Pengajuan> antreanKomite(); HasilValidasi putuskan(String id, KeputusanKomite k); TingkatWewenang persetujuanKurang(String id);
AkadService        : Akad buatAkad(String idPengajuan); void tandaTangan(String nomorAkad, Pengguna oleh); Pembiayaan cairkan(String nomorAkad);
BagiHasilService   : HasilBagi kirimLaporan(String idPembiayaan, LaporanUsaha l); PembagianKerugian catatKerugian(String idPembiayaan, Money rugi, boolean lalai);
PembayaranService  : Money tagihanBerikutnya(String idPembiayaan); void bayar(String idPembiayaan, Setoran s);
PemantauanService  : void perbaruiKolektibilitas(); HasilValidasi periksaLaporan(String idPembiayaan, LaporanUsaha l); List<Pelanggaran> daftarPeringatan();
```

### Tambahan kontrak (disepakati 28-11-2026, TOLERAN-17)

```java
// ===== service =====
public class KonteksFactory {                                       // satu-satunya pembuat KonteksValidasi
    public KonteksFactory(AuthService auth, MatriksWewenang matriks, PengajuanRepository pengajuanRepo,
                          PembiayaanRepository pembiayaanRepo, Clock clock);
    public KonteksValidasi buat();                                  // tanggal dari Clock, pengguna aktif (null untuk proses sistem)
}
// Service yang menjalankan validasi (Nasabah, Pengajuan, Analisis, Keputusan, Akad, BagiHasil, Pemantauan)
// menerima KonteksFactory lewat konstruktor, sebelum parameter Clock.

// ===== domain.pengajuan =====
Akad          : void tandaTanganNasabah(LocalDate tanggal); void tandaTanganBank(LocalDate tanggal);   // tanggal dari Clock service
Pengajuan     : void catatHasilValidasi(HasilValidasi hasil);       // mengisi hasilValidasiTerakhir
HasilAnalisis : void catatHasilValidasi(HasilValidasi hasil);       // mengisi hasilValidasi

// ===== domain.validasi =====
MatriksWewenang : static MatriksWewenang standar();                 // ≤100 jt: 1; ≤250 jt: 2; >250 jt: 2 + Kepala Cabang
KebijakanProduk : record Rentang(BigDecimal min, BigDecimal maks)   // pengganti tipe Range di class diagram
```

- `PengajuanService.simpanDraft(form)`: `Usaha` dicari dari `getDaftarUsaha()` nasabah yang sedang login berdasarkan `form.idUsaha()`; jika tidak ditemukan → `IllegalArgumentException`.
- `Money`, `Nisbah`, `Nik`, `NomorTelepon` meng-override `equals`, `hashCode`, `toString` berdasarkan nilai (lingkup TOLERAN-18).
- Exception berada langsung di package `domain.common`; `InMemoryRepository` dan implementasinya di `repository.inmemory`.

**Pola hasil service:**
- Method yang tugasnya hanya memeriksa/mengubah status → mengembalikan `HasilValidasi` (UI menampilkannya di panel).
- Method yang menghasilkan objek (`kirimLaporan`, `cairkan`, `buatAkad`) → melempar `ValidasiGagalException` (berisi `HasilValidasi`) jika ada ERROR.
- Jika ada ERROR, status dan data **tidak berubah**.
- Input dari form dibungkus record di `service.dto` (misalnya `FormPengajuan`). Record dto boleh ditambah pemilik service tanpa diskusi.

## 8. Validasi bertingkat

| Level | Pertanyaan | Keparahan |
|---|---|---|
| L1 Format | bentuk input benar? | ERROR |
| L2 Konsistensi | data saling cocok? | ERROR |
| L3 Kelayakan | layak menurut kebijakan produk? | ERROR / WARNING bertingkat |
| L4 Syariah | sesuai prinsip syariah? | ERROR / ESKALASI |
| L5 Otorisasi | yang memproses berwenang? | ERROR / ESKALASI |
| L6 Pemantauan | pembiayaan aktif masih sehat? | WARNING / ubah status |

- **ERROR** = proses berhenti. **WARNING** = boleh lanjut setelah AO menulis justifikasi ≥ 20 karakter. **ESKALASI** = butuh persetujuan Kepala Cabang.
- Batas bertingkat: nilai **≤ normal → lulus; > normal dan ≤ maks → WARNING; > maks → ERROR** (untuk rasio). Untuk coverage: **≥ normal → lulus; ≥ minimal → WARNING; < minimal → ERROR**.
- Semua persentase disimpan sebagai pecahan `BigDecimal` scale 4 (40% = `0.4000`). Usia dan lama usaha dihitung dengan `Period.between(...)` dalam tahun/bulan penuh.
- **Angka kebijakan tidak boleh ditulis langsung di kelas aturan.** Selalu baca dari `KebijakanProduk`.

### KebijakanProduk

| Parameter | Mudharabah | Musyarakah |
|---|---|---|
| plafonMin – plafonMaks | Rp5.000.000 – Rp250.000.000 | Rp10.000.000 – Rp500.000.000 |
| tenorMin – tenorMaks (bulan) | 6 – 24 | 6 – 36 |
| usiaMinimal / usiaMinimalMenikah | 21 / 18 | 21 / 18 |
| usiaMaksJatuhTempo | 60 | 60 |
| lamaUsahaNormal / lamaUsahaMinimal (bulan) | 24 / 12 | 24 / 12 |
| rasioAngsuranNormal / Maks | 0.40 / 0.50 | 0.40 / 0.50 |
| coverageNormal / Minimal | 1.00 / 0.80 | 1.00 / 0.80 |
| kelipatanPlafonNormal / Maks (× pendapatan bulanan) | 3 / 5 | 3 / 5 |
| porsiModalNasabahMin | 0 (wajib 0) | 0.20 |
| rentang nisbah bank RS / PLS | 0.02–0.20 / 0.20–0.60 | sama |
| batasWajibNpwp | Rp50.000.000 | sama |
| masaBerlakuPenilaianBulan | 12 | 12 |

Faktor likuidasi jaminan: SHM 0.75, SHGB 0.70, BPKB_MOBIL 0.60, BPKB_MOTOR 0.50, DEPOSITO_SYARIAH 0.90, LAINNYA 0.40.

**Rumus:**
- `angsuranPokok = plafon / tenor`
- `estimasiBagiHasilBank = nisbahBank × dasar` (RS: pendapatan rata-rata usaha; PLS: laba bersih terverifikasi)
- `rasioAngsuran = (angsuranPokok + estimasiBagiHasilBank) / labaBersihTerverifikasi`
- `coverage = Σ nilaiLikuidasi jaminan / plafon`
- `tanggalJatuhTempo = tanggal pengajuan + tenor bulan`

### MatriksWewenang
- plafon ≤ Rp100.000.000 → 1 anggota komite
- ≤ Rp250.000.000 → 2 anggota komite
- > Rp250.000.000 → 2 anggota komite + Kepala Cabang
- ada pelanggaran ESKALASI → + Kepala Cabang
- satu keputusan TOLAK → langsung DITOLAK

### Kolektibilitas (hari tunggakan setoran tertua)
Kol 1 Lancar: 0 · Kol 2 DPK: 1–90 · Kol 3 Kurang Lancar: 91–120 · Kol 4 Diragukan: 121–180 · Kol 5 Macet: > 180. Kol ≥ 2 → status BERMASALAH.

### Katalog aturan (kelas: `domain.validasi.aturan.VRxxNamaAturan`)
| ID | Lv | Objek | Aturan | Keparahan |
|---|---|---|---|---|
| VR-01 | L1 | Nasabah | NIK 16 digit angka, 6 digit pertama ≠ 000000 | ERROR |
| VR-02 | L1 | Nasabah | Nama 3–100 karakter: huruf, spasi, titik, apostrof | ERROR |
| VR-03 | L1 | Nasabah | HP diawali 08 atau +628, 10–13 digit | ERROR |
| VR-04 | L1 | Nasabah | Email (jika diisi) nama@domain | ERROR |
| VR-05 | L1 | Nasabah | NPWP (jika diisi) 15 atau 16 digit | ERROR |
| VR-06 | L1 | Usaha | NIB (jika diisi) 13 digit | ERROR |
| VR-07 | L1 | Semua | Uang ≥ 0, rupiah utuh; uang wajib > 0 | ERROR |
| VR-08 | L1 | Semua | Tenor/tanggungan/karyawan bulat ≥ 0 | ERROR |
| VR-09 | L2 | Nasabah | Tgl lahir & jenis kelamin di NIK (digit 7–12, tgl +40 = perempuan) cocok | ERROR |
| VR-10 | L2 | Usaha | Mulai usaha tidak di masa depan, setelah nasabah 17 tahun | ERROR |
| VR-11 | L2 | Pengajuan | Mudharabah modal nasabah = 0; musyarakah > 0 + sumber diisi | ERROR |
| VR-12 | L2 | Pengajuan | Σ rincian penggunaan dana = plafon | ERROR |
| VR-13 | L2 | Usaha | Jika sewa: tgl akhir sewa wajib & setelah hari ini | ERROR |
| VR-14 | L2 | Laporan | Periode = bulan setelah laporan terakhir, tidak di masa depan | ERROR |
| VR-15 | L2 | Jaminan | Nilai pasar > 0, tgl penilaian tidak di masa depan | ERROR |
| VR-16 | L2 | Jaminan | Nomor dokumen tidak sedang diikat di pengajuan/pembiayaan lain | ERROR |
| VR-17 | L3 | Nasabah | Usia ≥ 21, atau ≥ 18 jika menikah | ERROR |
| VR-18 | L3 | Pengajuan | Usia saat jatuh tempo ≤ 60 | ERROR |
| VR-19 | L3 | Usaha | Lama usaha ≥ 24 bln; 12–23 WARNING; < 12 ERROR | W/E |
| VR-20 | L3 | Pengajuan | Plafon dalam rentang produk | ERROR |
| VR-21 | L3 | Pengajuan | Tenor dalam rentang produk | ERROR |
| VR-22 | L3 | Usaha | Laba bersih rata-rata > 0 | ERROR |
| VR-23 | L3 | Pengajuan | Plafon/pendapatan bulanan ≤ 3×; 3–5× WARNING; > 5× ERROR | W/E |
| VR-24 | L3 | Analisis | Rasio angsuran ≤ 40%; 40–50% WARNING; > 50% ERROR | W/E |
| VR-25 | L3 | Analisis | Coverage ≥ 100%; 80–99% WARNING; < 80% ERROR | W/E |
| VR-26 | L3 | Pengajuan | Musyarakah porsi modal nasabah ≥ 20% | ERROR |
| VR-27 | L3 | Pengajuan | NPWP wajib jika plafon > Rp50 jt | ERROR |
| VR-28 | L3 | Usaha | Sisa masa sewa ≥ tenor | WARNING |
| VR-29 | L3 | Nasabah | Tidak punya pembiayaan lain BERMASALAH/MACET | ERROR |
| VR-30 | L3 | Analisis | Skor 5C ≥ 18/25; 15–17 WARNING; < 15 atau ada nilai 1 ERROR | W/E |
| VR-31 | L3 | Jaminan | Penilaian ≤ 12 bulan | WARNING |
| VR-32 | L4 | Usaha | Kategori usaha halal → jika tidak: DITOLAK otomatis | ERROR |
| VR-33 | L4 | Pengajuan | Tujuan produktif → jika tidak: DITOLAK otomatis | ERROR |
| VR-34 | L4 | Akad | Nisbah persen, total 100% | ERROR |
| VR-35 | L4 | Analisis/Akad | Nisbah bank dalam rentang kebijakan | ESKALASI |
| VR-36 | L4 | Pembiayaan | Rugi ke nasabah / eksekusi jaminan hanya jika komite putuskan lalai | ERROR |
| VR-37 | L4 | Setoran | Ta'zir hanya untuk nasabah mampu-menunda, masuk Dana Sosial | ERROR |
| VR-38 | L5 | Aksi | Peran boleh melakukan aksi | ERROR |
| VR-39 | L5 | Aksi | Transisi status sah | ERROR |
| VR-40 | L5 | Keputusan | Pemutus ≠ AO yang menganalisis | ERROR |
| VR-41 | L5 | Keputusan | Jumlah/jabatan pemutus sesuai matriks wewenang | ESKALASI |
| VR-42 | L5 | Analisis | Semua WARNING dijustifikasi (≥ 20 karakter) sebelum ke komite | ERROR |
| VR-43 | L6 | Laporan | Laporan paling lambat tgl 10 bulan berikutnya | WARNING |
| VR-44 | L6 | Laporan | Pendapatan turun > 50% dari rata-rata 3 bulan | WARNING |
| VR-45 | L6 | Pembiayaan | Kolektibilitas dari hari tunggakan; Kol ≥ 2 → BERMASALAH | ubah status |

Pesan pelanggaran dalam Bahasa Indonesia, menyebut nilai aktual dan batasnya. Contoh: `"Rasio angsuran 40,5% di atas batas normal 40%; wajib justifikasi AO."`

## 9. Konvensi kode (wajib diikuti AI)

1. **Java 17**, Maven, JUnit 5, OpenJFX. Tidak menambah library lain tanpa persetujuan kelompok.
2. **Bahasa:** nama kelas/method/field domain dalam Bahasa Indonesia sesuai class diagram (`hitungBagiHasil`, `sisaPokok`). Kata teknis Java tetap Inggris (`get`, `is`, `Repository`, `Service`).
3. **Uang selalu `Money`**, persentase selalu `BigDecimal`. Dilarang `double`/`float` untuk uang atau rasio.
4. **Encapsulation:** semua field `private` (atau `protected` di abstract class). Tidak ada setter publik untuk field yang dijaga aturan (status, nisbah, sisa pokok). Value object `final` dan immutable.
5. **Status hanya berubah lewat method transisi** yang memanggil `bisaPindahKe()`; transisi tidak sah → `TransisiStatusTidakSahException`.
6. **Validasi di konstruktor value object** (Money, Nisbah, Nik, NomorTelepon). Validasi bisnis lewat aturan VR di pipeline, bukan `if` tersebar.
7. **Satu aturan = satu kelas** di `domain.validasi.aturan`, nama `VR24RasioAngsuran`, kode dan level diisi di konstruktor, angka dari `KebijakanProduk`, didaftarkan di `KatalogAturan`.
8. **Waktu:** tidak memanggil `LocalDate.now()` di domain. Tanggal datang dari parameter atau `KonteksValidasi.tanggal()`; service memakai `Clock` yang di-inject.
9. **Controller JavaFX tipis:** baca input → panggil service → tampilkan hasil. Tidak ada hitungan atau aturan di controller. Tangkap `DomainException` → tampilkan `Alert`.
10. **Satu instance service** dibuat di `Main` lalu dioper ke controller.
11. **Test:** nama kelas `XxxTest`, method deskriptif Bahasa Indonesia (`rasio40koma01PersenMenghasilkanWarning`). Aturan bertingkat diuji dengan `@ParameterizedTest` + `@CsvSource` di kedua sisi batas. Tanggal test pakai `Clock.fixed(2026-11-27)`.
12. **Javadoc singkat** pada abstract class, interface, dan method publik yang berisi aturan syariah.
13. Jangan membuat kelas/fitur di luar lingkup issue yang sedang dikerjakan. Jangan refactor file milik anggota lain.

## 10. Data demo "Dapur Bu Siti" (dipakai test integrasi dan demo)

- Nasabah: Siti Aminah, perempuan, lahir 14-03-1985, menikah, 2 tanggungan, NIK `3273015403850002`.
- Usaha: warung makan Sunda, kategori KULINER, mulai 2024-05-01, SEWA sampai 2029-12-31. Per bulan: pendapatan Rp45.000.000, HPP Rp27.000.000, biaya operasional Rp8.000.000 → laba Rp10.000.000.
- Pengajuan: MUSYARAKAH, plafon Rp60.000.000, tenor 24, modal sendiri Rp20.000.000 (porsi 25%), tujuan PERALATAN_USAHA; rincian: peralatan dapur Rp35.000.000 + renovasi Rp25.000.000.
- Jaminan: BPKB_MOBIL nilai pasar Rp90.000.000 (likuidasi Rp54.000.000), dinilai 2026-10-15.
- Analisis AO: laba terverifikasi Rp9.500.000, skor 5C 4/4/4/3/4 = 19, revenue sharing, nisbah bank 3%.
- Hasil yang diharapkan: tanpa NPWP → ERROR VR-27; tanggal lahir 15-03-1985 → ERROR VR-09; rasio angsuran (2.500.000 + 1.350.000) / 9.500.000 = **40,5% → WARNING VR-24**; coverage 54/60 = **90% → WARNING VR-25**; plafon ≤ Rp100 jt → cukup 1 anggota komite.
- Bulan pertama: pendapatan Rp45.000.000 → bagi hasil bank Rp1.350.000, tagihan Rp3.850.000.
- Kasus tambahan: usaha kategori MINUMAN_KERAS → DITOLAK otomatis (VR-32); plafon Rp300 jt → butuh Kepala Cabang (VR-41).

## 11. Urutan pengerjaan

**Jalur kritis:** TOLERAN-15 → 17 → 18 → 20/22 → 29/30 → 39/40 → 48 (integrasi) → 49 (test).

| Hari | Ahmad (A) | ghazaly (B) | huszn (C) |
|---|---|---|---|
| Sabtu 28 pagi | tunggu skeleton, review kontrak | **15** repo + skeleton, **17** kontrak (target merge 10:00) | **16** JavaFX di 3 laptop |
| Sabtu 28 | **18** → 19 → **20** → **22** → 23 → 21 | 24 → 25 → 26 | **27** → 28 |
| Minggu 29 | **34** → 36 → 41 → bantu 31/38 jika sempat | **29** → **30** → **35** → 31 → 32 → 33 → 37 → 38 → **39** → **40** | **42** → **43** → **44** → 45 (data dummy) |
| Senin 30 | 50 → **49** → 53 | 47 → 52 → 54 | 46 → **48** → 51 |

Tebal = Urgent. Item `[Bila sempat]` (55, 56, 57) hanya setelah semua Urgent/High selesai.

**Titik sinkron:** Sabtu 10:00 kontrak di-merge · Sabtu 21:00 domain + kerangka validasi di-merge · Minggu 21:00 semua service di-merge · Senin 12:00 **freeze fitur** (hanya bugfix) · Senin sore latihan demo.

## 12. Cara kerja Git + Linear dan Definition of Done

1. Ambil issue → pindahkan ke **In Progress** di Linear.
2. Buat branch dari `main`: `feature/TOLERAN-xx-nama-singkat`.
3. Kerjakan bersama AI. Commit kecil, pesan `TOLERAN-xx: apa yang berubah`.
4. `mvn test` hijau lokal → buka PR berjudul `TOLERAN-xx: judul issue` → pindahkan issue ke **In Review**.
5. Minimal 1 anggota lain me-review → merge (squash) → issue **Done**.
6. Rebase/pull `main` setiap selesai satu issue supaya konflik tetap kecil.

**DoD umum (semua issue kode):**
- [ ] Semua acceptance criteria di issue tercentang
- [ ] `mvn test` hijau, tidak ada test yang di-skip
- [ ] Mengikuti konvensi bagian 9 (Money, tanpa angka hard-coded, tanpa logika di controller)
- [ ] Nama kelas/method sesuai class diagram; jika berbeda, `.puml` diperbarui di PR yang sama
- [ ] PR di-review 1 anggota lain dan di-merge ke `main`

**DoD tambahan per jenis:**
- **Domain:** unit test untuk setiap method publik yang berisi logika; field private, tanpa setter yang tidak perlu; Javadoc pada abstract class/interface.
- **Validasi:** satu kelas per VR; test nilai batas di kedua sisi; pesan Bahasa Indonesia dengan nilai aktual dan batas; terdaftar di `KatalogAturan`.
- **Service:** memanggil `auth.wajibBoleh(aksi)`; ERROR tidak mengubah data; minimal satu test tanpa UI dengan repository in-memory.
- **UI JavaFX:** FXML + controller terpisah; field & kontrol sesuai tabel Form di dokumen; hasil validasi tampil di panel; dicoba manual dengan data Bu Siti; screenshot di PR.
- **Setup:** diverifikasi di 3 laptop; langkah ditulis di README.
- **Laporan & Demo:** direview anggota lain; disimpan di repo (`docs/`) atau drive bersama.

## 13. Template prompt (copy-paste)

**Memulai sesi:**
```
Kamu adalah pair programmer saya di proyek SyirkahFund. Konteks proyek lengkap ada di AGENTS.md / teks di atas — ikuti konvensi, kontrak, dan batas kepemilikan package di dalamnya.
Saya [NAMA], peran [A/B/C]. Hari ini [Sabtu/Minggu/Senin].
Issue yang dikerjakan: [TOLERAN-xx]
[PASTE DESKRIPSI ISSUE DARI LINEAR]

Langkah:
1. Ringkas dulu pemahamanmu tentang issue ini dan daftar file yang akan dibuat/diubah. Tunggu konfirmasi saya.
2. Tulis test lebih dulu (acceptance criteria + nilai batas), lalu implementasi sampai test hijau.
3. Jangan ubah kontrak bersama atau file di package anggota lain. Jika perlu, berhenti dan jelaskan alasannya.
4. Di akhir, cek DoD issue ini satu per satu dan tulis ringkasan untuk deskripsi PR.
```

**Saat review PR anggota lain:**
```
Review PR ini untuk proyek SyirkahFund berdasarkan konteks di atas. Periksa: (1) acceptance criteria issue [TOLERAN-xx], (2) konvensi bagian 9, (3) kebenaran aturan syariah bagian 3, (4) nilai batas validasi, (5) apakah ada perubahan kontrak bersama. Beri daftar temuan berurutan dari yang paling serius.
```

**Saat bingung/terblokir:**
```
Saya terblokir di [TOLERAN-xx] karena [masalah]. Berdasarkan kontrak bagian 7, apa yang bisa saya kerjakan dengan stub/data dummy supaya tidak menunggu [TOLERAN-yy]?
```