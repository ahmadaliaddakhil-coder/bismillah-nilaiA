# Laporan Tugas Pemrograman Berorientasi Objek

## SyirkahFund — Simulasi Pembiayaan Modal Usaha Syariah

**Kelompok:** Ahmad Ali Addakhil · ghazaly · huszn
**Teknologi:** Java 21, JavaFX, Maven, JUnit 5
**Repositori:** `bismillah-nilaiA`, tag rilis `v1.0`

---

## 1. Latar belakang dan rumusan masalah

Usaha mikro dan kecil di Indonesia sering membutuhkan tambahan modal, misalnya untuk membeli peralatan atau
merenovasi tempat usaha. Bank syariah menyalurkan modal ini tanpa bunga. Sebagai gantinya, bank dan nasabah
**berbagi hasil usaha** dengan perbandingan (nisbah) yang disepakati di akad. Prosesnya panjang:

1. nasabah mengajukan,
2. Account Officer (AO) memverifikasi dan menganalisis kelayakan,
3. komite memutuskan sesuai batas wewenangnya,
4. akad ditandatangani,
5. dana dicairkan,
6. setiap bulan nasabah melaporkan hasil usaha lalu membayar setoran pokok ditambah bagian bank dari hasil usaha.

Di setiap langkah ada aturan: format data, konsistensi antar-field, kelayakan menurut kebijakan produk, kesesuaian
syariah, kewenangan pemroses, dan pemantauan setelah dana cair.

**Rumusan masalah:** bagaimana memodelkan proses tersebut sebagai aplikasi berorientasi objek sehingga
(a) aturan syariah dijamin oleh struktur kelas, bukan oleh `if` yang tersebar, (b) aturan validasi mudah
ditambah tanpa mengubah alur, dan (c) setiap angka dapat diuji dengan nilai batas.

**Ruang lingkup:** dua akad bagi hasil, yaitu mudharabah dan musyarakah, dengan empat peran (Nasabah, Account
Officer, Anggota Komite/Kepala Cabang, Admin) dan 45 aturan validasi dalam 6 level.

> **Catatan:** semua angka kebijakan (batas plafon, tenor, rasio angsuran, coverage, rentang nisbah, matriks
> wewenang, dan lain-lain) adalah **kebijakan fiktif untuk simulasi**. Angka ini bukan regulasi OJK, Bank
> Indonesia, atau kebijakan bank tertentu.

## 2. Konsep syariah yang dimodelkan

### 2.1 Mudharabah

Bank (shahibul maal) menyediakan **100% modal**, nasabah (mudharib) mengelola usaha. Keuntungan dibagi sesuai
nisbah. **Kerugian ditanggung bank** sebagai pemilik modal, kecuali kerugian timbul karena nasabah lalai atau
melanggar akad. Jaminan hanya boleh dieksekusi jika nasabah terbukti melanggar perjanjian.
Dasar: **Fatwa DSN-MUI No. 07/DSN-MUI/IV/2000** tentang Pembiayaan Mudharabah (Qiradh).

### 2.2 Musyarakah

Bank dan nasabah **sama-sama menyetor modal** (dalam simulasi ini porsi nasabah minimal 20%). Keuntungan dibagi
sesuai nisbah, yang boleh berbeda dari porsi modal. **Kerugian dibagi sesuai porsi modal.**
Dasar: **Fatwa DSN-MUI No. 08/DSN-MUI/IV/2000** tentang Pembiayaan Musyarakah.

### 2.3 Bagi hasil, bukan bunga

- Nisbah adalah persentase dari **hasil usaha nyata** (realisasi laporan bulanan), bukan persentase dari pokok
  dan bukan nominal tetap. Di kode tidak ada field `bunga` atau `interestRate`.
- Dua metode diperbolehkan: **revenue sharing** (dasar = pendapatan) dan **profit-loss sharing** (dasar = laba,
  minimal 0). Dasar: **Fatwa DSN-MUI No. 15/DSN-MUI/IX/2000** tentang Prinsip Distribusi Hasil Usaha dalam Lembaga
  Keuangan Syari'ah. Fatwa ini membolehkan keduanya dan menyatakan revenue sharing lebih maslahat saat ini, sehingga
  revenue sharing menjadi default.

### 2.4 Ta'zir dan Dana Sosial

Denda (ta'zir) hanya untuk nasabah yang **mampu tetapi sengaja menunda** pembayaran. Nasabah yang belum mampu
karena force majeure tidak boleh didenda. Dana denda masuk **Dana Sosial**, bukan pendapatan bank.
Dasar: **Fatwa DSN-MUI No. 17/DSN-MUI/IX/2000** tentang Sanksi atas Nasabah Mampu yang Menunda-nunda Pembayaran.

### 2.5 Syarat usaha

Usaha harus **halal** (bukan minuman keras, perjudian, produk babi, atau rentenir) dan tujuan dana harus
**produktif** (bukan konsumtif atau pelunasan utang berbunga). Pengajuan yang melanggar **ditolak otomatis**.

## 3. Arsitektur

```
ui (JavaFX: FXML + controller)          → hanya memanggil service
service (alur aplikasi, hak akses)      → memanggil domain dan repository
domain.* (inti OOP + aturan syariah)    → tidak bergantung pada ui/service/JavaFX
repository (interface + in-memory)      → menyimpan objek domain
```

| Package | Isi |
|---|---|
| `domain.common` | Value object `Money`, `Nisbah`, `Nik`, `NomorTelepon`; exception domain |
| `domain.pengguna` | `Pengguna` (abstract) dan 4 peran |
| `domain.nasabah` | `Usaha`, `Jaminan` |
| `domain.pengajuan` | `Pengajuan` + state machine, `HasilAnalisis`, `Skor5C`, `KeputusanKomite`, `Akad` |
| `domain.pembiayaan` | `Pembiayaan` (abstract) + 2 turunan, `PembiayaanFactory`, laporan, setoran, jadwal |
| `domain.bagihasil` | Strategi `RevenueSharing` dan `ProfitLossSharing` |
| `domain.validasi` | Kerangka pipeline, `KebijakanProduk`, `MatriksWewenang`, `KatalogAturan`, 45 kelas aturan |
| `service` | 9 service + `KonteksFactory` + `DataDemo` |
| `repository` | `Repository<T, ID>` generik dan implementasi in-memory |

Domain tidak pernah memanggil `LocalDate.now()`. Waktu berasal dari `java.time.Clock` yang di-inject, sehingga
test bisa memakai tanggal tetap (27-11-2026).

## 4. Class diagram

Class diagram dibuat dengan PlantUML. Sumbernya ada di `docs/diagram/`:

| Diagram | Berkas |
|---|---|
| Lengkap | `syirkahfund-class-diagram-lengkap.puml` |
| Pengguna dan pengajuan | `1-pengguna-pengajuan.puml` / `.png` |
| Pembiayaan dan bagi hasil | `2-pembiayaan-bagihasil.puml` / `.png` |
| Service dan repository | `3-service-repository.puml` / `.png` |
| Common | `4-common.puml` / `.png` |
| Validasi | `5-validasi.puml` / `.png` |

![Pembiayaan dan bagi hasil](diagram/2-pembiayaan-bagihasil.png)

![Validasi](diagram/5-validasi.png)

> Gambar PNG/SVG dirender ulang dari `.puml` di tag `v1.0`:
> `java -jar plantuml.jar -tpng -tsvg docs/diagram/*.puml`

## 5. Empat pilar OOP

Semua potongan kode di bawah diambil dari repositori. Komentar Javadoc dan import dipangkas.

### 5.1 Encapsulation

Uang selalu disimpan sebagai `Money`, value object immutable dengan rupiah utuh. Konstruktornya privat dan
pembulatannya terkunci, sehingga tidak ada kode lain yang bisa membuat uang pecahan atau memakai `double`.

```java
// domain/common/Money.java
public final class Money implements Comparable<Money> {
    private static final RoundingMode PEMBULATAN = RoundingMode.HALF_UP;
    public static final Money NOL = new Money(BigDecimal.ZERO);
    private final BigDecimal nilai;

    private Money(BigDecimal nilai) {
        this.nilai = Objects.requireNonNull(nilai, "nilai").setScale(0, PEMBULATAN);
    }

    public Money kali(BigDecimal faktor) {
        return new Money(nilai.multiply(Objects.requireNonNull(faktor, "faktor")));
    }
```

`Nisbah` menolak objek yang tidak sah sejak konstruktor. Nisbah yang totalnya bukan 100% tidak pernah ada di
sistem (AC-01):

```java
// domain/common/Nisbah.java
public Nisbah(BigDecimal bagianBank, BigDecimal bagianNasabah) {
    this.bagianBank = normalisasi(Objects.requireNonNull(bagianBank, "bagianBank"), "bank");
    this.bagianNasabah = normalisasi(Objects.requireNonNull(bagianNasabah, "bagianNasabah"), "nasabah");
    BigDecimal total = this.bagianBank.add(this.bagianNasabah);
    if (total.compareTo(SATU) != 0) {
        throw new NisbahTidakValidException("Total nisbah " + persen(total) + ... + ") harus tepat 100%.");
    }
}
```

Status tidak punya setter. Status hanya berubah lewat method transisi yang memeriksa state machine dan mencatat
riwayat (siapa, kapan) untuk audit:

```java
// domain/pembiayaan/Pembiayaan.java
protected void ubahStatus(StatusPembiayaan baru, Pengguna oleh) {
    if (!status.bisaPindahKe(baru)) {
        throw new TransisiStatusTidakSahException("Pembiayaan berstatus " + status + " tidak bisa pindah ke "
                + baru + ".");
    }
    riwayat.add(new RiwayatStatus<>(status, baru, oleh, LocalDateTime.now(clock), null));
    status = baru;
}
```

### 5.2 Inheritance

- `Pengguna` (abstract) → `Nasabah`, `AccountOfficer`, `AnggotaKomite`, `Admin`
- `Pembiayaan` (abstract) → `PembiayaanMudharabah`, `PembiayaanMusyarakah` (→ `PembiayaanMusyarakahMutanaqisah`,
  opsional)
- `AturanDasar<T>` (abstract) → 45 kelas aturan `VR01FormatNik` … `VR45Kolektibilitas`
- `DomainException` (abstract) → `NisbahTidakValidException`, `TransisiStatusTidakSahException`,
  `AksesDitolakException`, `UsahaTidakHalalException`, `ValidasiGagalException`
- `InMemoryRepository<T, ID>` (abstract) → tiga repository in-memory

Logika bersama, seperti jadwal setoran, penerimaan setoran, hari tunggakan, dan kolektibilitas, cukup ditulis
sekali di `Pembiayaan`.

### 5.3 Polymorphism

**Kerugian** dihitung berbeda menurut jenis akad. Pemanggil cukup memanggil `p.tanggungKerugian(...)` tanpa
memeriksa jenisnya:

```java
// domain/pembiayaan/PembiayaanMudharabah.java — rugi ke bank, kecuali nasabah lalai
public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
    pastikanRugiPositif(rugi);
    return nasabahLalai
            ? new PembagianKerugian(rugi, Money.NOL, rugi, true)
            : new PembagianKerugian(rugi, rugi, Money.NOL, false);
}

// domain/pembiayaan/PembiayaanMusyarakah.java — rugi sesuai porsi modal
public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
    pastikanRugiPositif(rugi);
    Money bank = rugi.kali(porsiModalBank());
    return new PembagianKerugian(rugi, bank, rugi.kurang(bank), nasabahLalai);
}
```

Hasilnya: mudharabah rugi Rp10 jt → bank Rp10 jt (AC-05) atau nasabah Rp10 jt jika lalai (AC-06). Musyarakah
modal 60:40 rugi Rp10 jt → bank Rp6 jt, nasabah Rp4 jt (AC-07).

**Hak akses** tidak memakai rantai `if (peran == ...)`. Setiap peran menjawab sendiri lewat `bolehMelakukan`:

```java
// domain/pengguna/Nasabah.java
private static final Set<Aksi> AKSI = EnumSet.of(Aksi.AJUKAN, Aksi.TANDA_TANGAN, Aksi.INPUT_LAPORAN, Aksi.BAYAR);

@Override
public boolean bolehMelakukan(Aksi aksi) {
    return AKSI.contains(aksi);
}
```

### 5.4 Abstraction

- `MetodeBagiHasil` adalah interface: kelas akad tidak tahu metode mana yang dipakai, hanya tahu ada `hitungDasar`.
- `AturanValidasi<T>` adalah interface: pipeline tidak tahu isi aturan, hanya kode, level, dan `periksa`.
- `Repository<T, ID>` adalah interface: service tidak tahu data disimpan di memori.
- `Pembiayaan` adalah abstract class: `tanggungKerugian` dan `getJenisAkad` wajib diisi turunan.

## 6. Design pattern

| Pattern | Di mana | Manfaat |
|---|---|---|
| **Template Method** | `Pembiayaan.hitungBagiHasil` (`final`) | Urutan dasar → nisbah → `HasilBagi` terkunci; turunan tidak bisa mengubahnya |
| **Strategy** | `MetodeBagiHasil` → `RevenueSharing`, `ProfitLossSharing` | Metode bagi hasil bisa ditukar tanpa mengubah kelas akad |
| **Factory** | `PembiayaanFactory.buatDari(akad)` | Memilih turunan `Pembiayaan` sesuai `JenisAkad` saat dana cair |
| **Chain/Pipeline** | `PipelineValidasi<T>` + `AturanValidasi<T>` | Aturan dijalankan per level L1 → L6, berhenti di level pertama yang berisi ERROR |
| **Adapter** | `AturanTerpetakan`, `AturanPerElemen` | Aturan milik `Usaha`/`Jaminan` dipakai ulang di pipeline `Pengajuan` |
| **Value Object** | `Money`, `Nisbah`, `Nik`, `NomorTelepon` | Immutable, divalidasi di konstruktor, dibandingkan berdasarkan nilai |
| **State machine** | `StatusPengajuan`, `StatusPembiayaan` (`bisaPindahKe`) | Transisi tidak sah ditolak (AC-10) |
| **Repository** | `Repository<T, ID>` + `InMemoryRepository` | Logika bisnis terpisah dari penyimpanan |
| **Dependency Injection** | Semua service menerima dependensi lewat konstruktor, termasuk `Clock` | Mudah diuji tanpa UI |

Template method dan strategy bekerja bersama:

```java
// domain/pembiayaan/Pembiayaan.java
public final HasilBagi hitungBagiHasil(LaporanUsaha laporan) {
    Objects.requireNonNull(laporan, "laporan");
    Money dasar = metode.hitungDasar(laporan);           // strategi: pendapatan atau laba
    HasilBagi hasil = new HasilBagi(laporan.getPeriode(), dasar, nisbah.untukBank(dasar),
            nisbah.untukNasabah(dasar), metode.getNama());
    daftarLaporan.add(laporan);
    daftarBagiHasil.add(hasil);
    return hasil;
}

// domain/bagihasil/ProfitLossSharing.java
public Money hitungDasar(LaporanUsaha laporan) {
    Money laba = laporan.laba();
    return laba.isNegatif() ? Money.NOL : laba;
}
```

Factory:

```java
// domain/pembiayaan/PembiayaanFactory.java
return switch (akad.getJenisAkad()) {
    case MUDHARABAH -> new PembiayaanMudharabah(akad, akad.getPlafon(), akad.getNisbah(),
            akad.getMetode().buatStrategi(), clock);
    case MUSYARAKAH -> new PembiayaanMusyarakah(akad, akad.getPlafon(), akad.getNisbah(),
            akad.getMetode().buatStrategi(), akad.getModalNasabah(), clock);
    case MUSYARAKAH_MUTANAQISAH -> throw new IllegalArgumentException(
            "Musyarakah mutanaqisah belum didukung (TOLERAN-56).");
};
```

## 7. Validasi bertingkat

| Level | Pertanyaan | Keparahan | Contoh |
|---|---|---|---|
| L1 Format | Bentuk input benar? | ERROR | VR-01 NIK 16 digit |
| L2 Konsistensi | Data saling cocok? | ERROR | VR-09 tanggal lahir cocok dengan NIK |
| L3 Kelayakan | Layak menurut kebijakan produk? | ERROR / WARNING | VR-24 rasio angsuran ≤ 40% |
| L4 Syariah | Sesuai prinsip syariah? | ERROR / ESKALASI | VR-32 usaha halal, VR-35 rentang nisbah |
| L5 Otorisasi | Pemroses berwenang? | ERROR / ESKALASI | VR-40 pemutus ≠ AO, VR-41 matriks wewenang |
| L6 Pemantauan | Pembiayaan masih sehat? | WARNING / ubah status | VR-45 kolektibilitas |

- **ERROR** menghentikan proses, dan data serta status tidak berubah.
- **WARNING** boleh lanjut setelah AO menulis justifikasi minimal 20 karakter (VR-42).
- **ESKALASI** membutuhkan persetujuan Kepala Cabang.

Satu aturan = satu kelas. Angka batas tidak pernah ditulis di kelas aturan, selalu dibaca dari `KebijakanProduk`.
Contoh VR-24:

```java
// domain/validasi/aturan/VR24RasioAngsuran.java (dipangkas)
KebijakanProduk k = konteks.kebijakan(objek.getJenisAkad());
BigDecimal rasio = a.rasioAngsuran(objek);
if (rasio.compareTo(k.getRasioAngsuranNormal()) <= 0) {
    return lulus();
}
if (rasio.compareTo(k.getRasioAngsuranMaks()) <= 0) {
    return gagal(TingkatKeparahan.WARNING, "rasioAngsuran", teks + " di atas batas normal "
            + persen(k.getRasioAngsuranNormal()) + "; wajib justifikasi AO.");
}
return gagal(TingkatKeparahan.ERROR, "rasioAngsuran", teks + " di atas batas maksimal "
        + persen(k.getRasioAngsuranMaks()) + ".");
```

`KatalogAturan` merakit aturan menjadi pipeline per form (Form 1 nasabah, Form 2 usaha, Form 3–4 pengajuan,
Form 5 analisis, Form 6 keputusan, Form 7 laporan, Form 8 setoran, pemantauan). Setiap VR-01 s.d. VR-45
terdaftar di minimal satu pipeline; hal ini dibuktikan oleh `KatalogAturanTest`.

**Matriks wewenang** (fiktif): plafon ≤ Rp100 jt butuh 1 anggota komite; ≤ Rp250 jt butuh 2 anggota;
> Rp250 jt butuh 2 anggota + Kepala Cabang. Ada ESKALASI → tambah Kepala Cabang. Satu keputusan TOLAK langsung
menolak pengajuan.

## 8. Studi kasus: Dapur Bu Siti

Siti Aminah memiliki warung makan Sunda sejak Mei 2024 dengan pendapatan Rp45 jt, HPP Rp27 jt, dan biaya
operasional Rp8 jt per bulan, sehingga labanya Rp10 jt. Ia mengajukan musyarakah Rp60 jt tenor 24 bulan
dengan modal sendiri Rp20 jt dan jaminan BPKB mobil bernilai pasar Rp90 jt.

| Langkah | Hasil sistem |
|---|---|
| Form 1, tanggal lahir salah ketik 15-03-1985 | ERROR VR-09 (NIK menyiratkan 14-03-1985), data tidak tersimpan |
| Ajukan tanpa NPWP | ERROR VR-27 (plafon > Rp50 jt wajib NPWP), tetap DRAFT |
| Ajukan setelah NPWP diisi | DIAJUKAN |
| Analisis AO: laba terverifikasi Rp9,5 jt, RS nisbah bank 3% | Rasio (2.500.000 + 1.350.000) / 9.500.000 = **40,53% → WARNING VR-24**; coverage 54 / 60 = **90% → WARNING VR-25** |
| Kirim ke komite tanpa justifikasi | ERROR VR-42 |
| AO menulis justifikasi, kirim ulang | DIANALISIS |
| 1 anggota komite setuju (plafon ≤ Rp100 jt) | DISETUJUI |
| Tanda tangan nasabah + bank, admin mencairkan | `PembiayaanMusyarakah` AKTIF, 24 baris jadwal |
| Laporan bulan pertama pendapatan Rp45 jt | Bagi hasil bank 3% = **Rp1.350.000**; tagihan = Rp2.500.000 + Rp1.350.000 = **Rp3.850.000** |

Kasus tambahan di data demo: usaha minuman keras **ditolak otomatis** (VR-32); plafon Rp300 jt membutuhkan
**Kepala Cabang** (VR-41); pembiayaan yang menunggak menjadi **BERMASALAH** dan kembali **AKTIF** setelah dibayar
(AC-12).

## 9. Hasil pengujian

**384 test JUnit 5, semuanya lulus, tanpa test yang di-skip.** Rincian dan penelusuran setiap acceptance
criteria (AC-01 s.d. AC-12) serta test nilai batas ke method test ada di [`hasil-pengujian.md`](hasil-pengujian.md).

- Unit test untuk semua kelas domain dan 45 aturan validasi, dengan `@ParameterizedTest` di kedua sisi batas
  (mis. rasio 40,00 / 40,01 / 50,00 / 50,01%).
- Test integrasi tanpa UI (`SkenarioBuSitiTest`): Bu Siti dari pengajuan sampai setoran bulan pertama, plus
  AC-09, AC-11, AC-12, eskalasi Kepala Cabang, ta'zir, dan kerugian.
- `DataDemoTest` memastikan keempat kasus demo bisa dimainkan berurutan.

## 10. Keterbatasan dan pengembangan lanjut

- Data disimpan di memori; aplikasi dimulai ulang dari data demo setiap kali dijalankan.
- Musyarakah mutanaqisah (porsi bank menurun) dan penyaluran Dana Sosial belum diimplementasikan penuh.
- Nominal ta'zir diisi manual oleh AO; belum ada rumus otomatis.
- Coverage test belum diukur dengan JaCoCo.

## Referensi

1. Dewan Syariah Nasional MUI. Fatwa No. 07/DSN-MUI/IV/2000 tentang Pembiayaan Mudharabah (Qiradh).
   https://ojk.go.id/id/kanal/syariah/regulasi/fatwa-dsn-mui/Pages/fatwa-nomor-07-dsn-mui-iv-2000.aspx
2. Dewan Syariah Nasional MUI. Fatwa No. 08/DSN-MUI/IV/2000 tentang Pembiayaan Musyarakah (13 April 2000).
   https://tafsirq.com/fatwa/dsn-mui/pembiayaan-musyarakah
3. Dewan Syariah Nasional MUI. Fatwa No. 15/DSN-MUI/IX/2000 tentang Prinsip Distribusi Hasil Usaha dalam Lembaga
   Keuangan Syari'ah (16 September 2000).
   https://tafsirq.com/fatwa/dsn-mui/prinsip-distribusi-hasil-usaha-dalam-lembaga-keuangan-syariah
4. Dewan Syariah Nasional MUI. Fatwa No. 17/DSN-MUI/IX/2000 tentang Sanksi atas Nasabah Mampu yang Menunda-nunda
   Pembayaran. https://tafsirq.com/fatwa/dsn-mui/sanksi-atas-nasabah-mampu-yang-menunda-nunda-pembayaran

Naskah resmi seluruh fatwa tersedia di kanal Fatwa DSN-MUI situs OJK (ojk.go.id → Syariah → Regulasi → Fatwa
DSN-MUI) dan kompilasi dokumen Ditbinganis Badilag MA.
