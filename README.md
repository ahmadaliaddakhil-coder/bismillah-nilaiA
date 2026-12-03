# SyirkahFund

Aplikasi desktop **Java 17 + JavaFX** (tugas OOP kelompok) yang mensimulasikan bank syariah memproses
pembiayaan modal usaha dengan akad **mudharabah** dan **musyarakah**: pengajuan → verifikasi & analisis AO →
keputusan komite → akad → pencairan → laporan usaha bulanan, bagi hasil, dan setoran sampai lunas.
Fokus nilai: desain OOP yang bersih dan validasi bertingkat 6 level (L1 Format … L6 Pemantauan).

Data demo dimuat otomatis ketika aplikasi dijalankan. Gunakan akun pada bagian
[Akun demo](#akun-demo) untuk mencoba alur setiap peran.

## Prasyarat

- JDK 17 atau lebih baru (`java -version`)
- Maven 3.9+ (`mvn -v`)
- JavaFX tidak perlu dipasang manual; diunduh Maven (OpenJFX 21.0.5).

## Menjalankan

```bash
mvn test          # compile + jalankan unit test
mvn javafx:run    # jalankan aplikasi (jendela 1024×700 "SyirkahFund")
```

## Struktur package

Root: `id.syirkahfund`. Arah dependensi `ui → service → domain`, `service → repository → domain`.
Domain **tidak boleh** meng-import `javafx.*`, `service`, atau `ui`.

| Package                             | Isi                                                                                     | Pemilik                                              |
| ----------------------------------- | --------------------------------------------------------------------------------------- | ---------------------------------------------------- |
| `Main`                              | titik masuk JavaFX; merakit repository + service sekali                                 | C                                                    |
| `ui`                                | controller FXML, komponen, `SceneManager` (+ `resources/fxml`, `resources/css`)         | C                                                    |
| `service`                           | alur aplikasi + cek hak akses                                                           | B (Auth…Akad), A (BagiHasil, Pembayaran, Pemantauan) |
| `service.dto`                       | record input form (`FormPengajuan`)                                                     | pemilik service                                      |
| `domain.common`                     | `Money`, `Nisbah`, `Nik`, `NomorTelepon`, hierarki `DomainException`                    | A                                                    |
| `domain.pengguna`                   | `Pengguna` + 4 turunan, `Peran`, `Aksi`, enum pendukung                                 | B                                                    |
| `domain.nasabah`                    | `Usaha`, `Jaminan`, enum pendukung                                                      | B                                                    |
| `domain.pengajuan`                  | `Pengajuan`, verifikasi, analisis, `Skor5C`, keputusan komite, `Akad`, `RiwayatStatus`  | B                                                    |
| `domain.pembiayaan`                 | `Pembiayaan` (+ turunan), factory, laporan, setoran, bagi hasil, kerugian, `DanaSosial` | A                                                    |
| `domain.bagihasil`                  | strategi `MetodeBagiHasil` (revenue / profit-loss sharing)                              | A                                                    |
| `domain.validasi`                   | kerangka pipeline, `KebijakanProduk`, `MatriksWewenang`, `KatalogAturan`                | A (kerangka), B (katalog)                            |
| `domain.validasi.aturan`            | satu kelas per aturan `VRxxNamaAturan` (lihat `package-info.java`)                      | sesuai issue                                         |
| `repository`, `repository.inmemory` | interface repository + implementasi in-memory                                           | B                                                    |

Konteks lengkap, kontrak bersama, dan konvensi kode ada di [`AGENTS.md`](AGENTS.md) (salinan identik: `CLAUDE.md`).

## Alur kerja Git

1. Ambil issue di Linear → pindahkan ke **In Progress**.
2. Buat branch dari `main`: `feature/TOLERAN-xx-nama-singkat`.
3. Commit kecil dengan pesan `TOLERAN-xx: apa yang berubah`.
4. `mvn test` hijau → buka PR berjudul `TOLERAN-xx: judul issue` → issue ke **In Review**.
5. Minimal **1 reviewer** dari anggota lain → **squash merge** ke `main` → issue **Done**.
6. Pull/rebase `main` setiap selesai satu issue.

Kontrak bersama (AGENTS.md bagian 7) **tidak boleh diubah** tanpa persetujuan kelompok.

## Tautan

- Backlog Linear: https://linear.app/aliaddh/project/syirkahfund-sistem-pembiayaan-syariah-tugas-oop-3426cf6b25b8
- Tim Linear: https://linear.app/aliaddh/team/TOLERAN/all
- Dokumen sumber (product definition, class diagram, katalog validasi): https://claude.ai/artifact/XUSEcPnx2eFBVD4p8W9NK8
- Class diagram: [`docs/diagram/`](docs/diagram/)

## Akun demo

Semua akun berikut tersedia setelah aplikasi dimulai. Dropdown **Pilih akun demo** di layar masuk mengisi
username dan kata sandi akun mana pun di tabel ini.

| Peran | Username | Password | Untuk demo |
| ----- | -------- | -------- | ---------- |
| Nasabah | `siti` | `siti123` | Pengajuan Musyarakah Bu Siti |
| Nasabah | `joko` | `joko123` | Kasus usaha tidak halal (VR-32) |
| Nasabah | `hendra` | `hendra123` | Pengajuan Rp300 juta yang memerlukan persetujuan berjenjang |
| Nasabah | `ani` | `ani123` | Pembiayaan menunggak (Kol 2), untuk uji pemantauan dan pembayaran |
| Account Officer | `rina` | `ao123` | Verifikasi dan analisis Bu Siti (WARNING VR-24 40,53% dan VR-25 90%) |
| Anggota Komite | `budi` | `komite123` | Keputusan komite |
| Anggota Komite | `dewi` | `komite123` | Persetujuan kedua untuk kasus Hendra |
| Kepala Cabang | `kacab` | `kacab123` | Persetujuan akhir untuk kasus Hendra |
| Admin | `admin` | `admin123` | Tanda tangan bank dan pencairan |

## Alur demo manual per peran

### 1. Nasabah — mengajukan pembiayaan

1. Login sebagai `siti`, lalu buka tab **Profil & usaha**.
2. Isi NPWP `12.345.678.9-012.345` (atau klik **Isi data contoh**), lalu klik **Simpan NPWP**.
3. Buka tab **Ajukan**, klik **Isi data contoh**, lalu periksa akad Musyarakah,
   plafon Rp60.000.000, modal sendiri Rp20.000.000, dan rincian jaminan.
4. Klik **Kirim pengajuan**. Pengajuan baru akan masuk antrean AO.

> **Catatan:** data demo juga memuat draft Siti dengan NPWP kosong. UI saat ini belum menyediakan fitur untuk
> membuka dan mengirim ulang draft tersebut. Setelah mengisi NPWP, buat pengajuan baru lewat tab **Ajukan** seperti
> langkah di atas. Isi NPWP **sebelum** mengirim: pengiriman yang gagal tetap menyimpan draft yang mengikat nomor
> BPKB, sehingga pengiriman ulang dengan BPKB yang sama ditolak VR-16. Jangan restart aplikasi di tengah demo
> karena data yang sudah diubah akan di-seed ulang.

### 2. Account Officer — verifikasi dan analisis

1. Keluar, masuk sebagai `rina`. Di Beranda, klik **Verifikasi** pada baris Bu Siti.
2. Isi tanggal kunjungan, catatan, centang kelengkapan dokumen (atau **Isi data contoh**), lalu klik
   **Simpan verifikasi**. Bagian **Analisis kelayakan** baru aktif setelah verifikasi tersimpan.
3. Isi laba terverifikasi Rp9.500.000, plafon usulan Rp60.000.000, metode **Revenue Sharing**, dan nisbah bank 3%.
   Skor contoh: `4/4/4/3/4`.
4. Klik **Periksa analisis**. Jika muncul peringatan VR-24 dan VR-25, tulis justifikasi untuk setiap peringatan
   dan klik **Simpan**.
5. Klik **Kirim ke komite**. Pengajuan dengan WARNING yang belum dijustifikasi tidak dapat diteruskan.

### 3. Anggota Komite — memberikan keputusan

1. Keluar, masuk sebagai `budi`. Di Beranda, klik **Putuskan** pada baris Bu Siti.
2. Tinjau hasil analisis AO. Pilih **Setujui**; plafon, metode, dan nisbah sudah terisi dari usulan AO.
   Tulis alasan, atau klik **Isi data contoh**.
3. Klik **Setujui pengajuan**. Pengajuan Rp60 juta membutuhkan satu persetujuan anggota komite.

### 4. Nasabah dan Admin — tanda tangan dan pencairan

1. Setelah disetujui, masuk sebagai `siti`. Di Beranda, klik **Tanda tangani akad**, lalu **Tanda tangani akad**.
2. Keluar, masuk sebagai `admin`. Di Beranda, klik **Proses**, lalu **Tanda tangani atas nama bank**, lalu
   **Cairkan dana** (tombol berikutnya muncul setelah langkah sebelumnya selesai).
3. Masuk kembali sebagai Siti, klik **Lapor & bayar** di Beranda. Periode laporan pertama harus sama dengan
   bulan akad. Gunakan **Isi data contoh** untuk mengisi pendapatan Rp45.000.000, HPP Rp27.000.000,
   dan biaya operasional Rp8.000.000, lalu **Kirim laporan**.
4. Periksa bagi hasil bank Rp1.350.000. Form setoran mengisi nilai awal secara otomatis; klik **Bayar setoran**
   untuk mencatat pembayaran.

### Skenario tambahan

- **Hendra (persetujuan berjenjang):** pengajuan Rp300 juta sudah tersedia di antrean Komite. Masuk dan setujui
  bergantian sebagai `budi`, `dewi`, lalu `kacab`. Dua anggota komite dan Kepala Cabang harus menyetujui.
- **Joko (screening syariah):** usaha Bar Malam Braga tidak halal. Untuk menguji VR-32, buat pengajuan baru
  menggunakan usaha tersebut; sistem seharusnya menolak pengajuan.
- **Ani (pemantauan):** masuk sebagai `ani`, buka tab **Laporan & setoran**, lalu periksa status Kol 2.
  Nilai setoran awal terisi otomatis; pembayaran angsuran berikutnya menguji pemulihan status.
- **Kesalahan tanggal lahir Bu Siti (VR-09):** contoh tanggal salah 15-03-1985 tersedia melalui
  `DataDemo.sitiSalahKetikTanggalLahir()`; di layar masuk klik **Daftar sebagai nasabah**, lalu **Isi data contoh**.

Alur presentasi lebih lengkap tersedia di [`docs/naskah-demo.md`](docs/naskah-demo.md). Naskah tersebut dibuat
untuk demo 30 November 2026; untuk laporan pertama, selalu ikuti bulan akad karena validasi mengharuskan periode
laporan pertama sama dengan bulan akad.

## Troubleshooting

_Diisi selama setup di 3 laptop (TOLERAN-16)._
