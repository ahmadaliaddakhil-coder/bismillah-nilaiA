# Naskah Demo SyirkahFund (TOLERAN-53)

**Durasi target:** ± 12 menit demo (dari total presentasi ± 20 menit).
**Data:** semua dari `service.DataDemo`, dimuat otomatis saat aplikasi start. Tidak ada input panjang dan tidak
ada improvisasi data. Akun ada di README → "Akun demo".

| Peran saat demo | Orang | Tugas |
|---|---|---|
| Operator aplikasi | huszn | Mengklik dan mengetik di aplikasi |
| Narator validasi dan alur | ghazaly | Menjelaskan level validasi, state machine, maker-checker |
| Narator syariah dan bagi hasil | Ahmad | Menjelaskan akad, nisbah, kerugian, kolektibilitas |

## Persiapan (sebelum dosen masuk)

1. `git checkout v1.0` lalu `mvn clean javafx:run` di laptop demo. Pastikan layar login muncul.
2. Tanggal laptop = tanggal demo (Senin 30-11-2026). Laporan pertama Bu Siti memakai **periode bulan ini
   (2026-11)**.
3. Siapkan teks yang akan di-paste:
   - NPWP Bu Siti: `12.345.678.9-012.345`
   - Justifikasi VR-24: `Ada kontrak katering kantor Rp5 jt/bulan mulai Desember.`
   - Justifikasi VR-25: `Nasabah menambah jaminan tabungan dalam 3 bulan.`
   - Alasan komite: `Usaha stabil, warning sudah dijustifikasi AO dengan wajar.`
4. Tutup aplikasi lain dan perbesar font layar proyektor.

## Kasus 1 — Dapur Bu Siti (± 7 menit)

| # | Akun | Layar / klik | Yang terlihat | Narasi |
|---|---|---|---|---|
| 1.1 | — | Form 1 Data Nasabah, isi data Bu Siti dengan tanggal lahir **15-03-1985** → Simpan | Panel validasi: **ERROR VR-09**, NIK menyiratkan 14-03-1985 | ghazaly: L1–L2 menangkap salah ketik; data tidak tersimpan |
| 1.2 | `siti` / `siti123` | Login → Pengajuan Saya → draft Musyarakah Rp60 jt → **Ajukan** | **ERROR VR-27** NPWP wajib untuk plafon di atas Rp50 jt; status tetap DRAFT | ghazaly: ERROR tidak mengubah status |
| 1.3 | `siti` | Profil → isi NPWP → Simpan → kembali → **Ajukan** | Status **DIAJUKAN** | |
| 1.4 | `rina` / `ao123` | Logout → login → Antrean AO → pengajuan Bu Siti → Verifikasi: tanggal kunjungan hari ini, catatan, centang data lengkap → Simpan | Status **DIVERIFIKASI** | |
| 1.5 | `rina` | Analisis: laba terverifikasi **9.500.000**, skor 5C **4/4/4/3/4**, plafon usulan 60.000.000, Revenue Sharing, nisbah bank **3** → **Pratinjau** | Label rasio **40,53%** dan coverage **90%**; dua **WARNING**: VR-24 dan VR-25 | Ahmad: rasio = (2,5 jt pokok + 1,35 jt bagi hasil) / 9,5 jt; nisbah dari hasil usaha, bukan bunga |
| 1.6 | `rina` | **Kirim ke komite** tanpa justifikasi | **ERROR VR-42** | ghazaly: WARNING wajib dijustifikasi minimal 20 karakter |
| 1.7 | `rina` | Paste justifikasi VR-24 dan VR-25 → **Kirim ke komite** | Status **DIANALISIS** | |
| 1.8 | `budi` / `komite123` | Logout → login → Antrean Komite → Bu Siti → info "Butuh 1 dari 1 persetujuan" → **Setuju**, paste alasan → Simpan | Status **DISETUJUI** | ghazaly: maker-checker, AO tidak punya tombol putuskan (VR-40) |
| 1.9 | `siti` | Login → Akad → **Tanda tangan** | Menunggu tanda tangan bank | |
| 1.10 | `admin` / `admin123` | Login → Akad → **Tanda tangan bank** → **Cairkan** | Pembiayaan **AKTIF**, jadwal 24 bulan | Ahmad: Factory membuat `PembiayaanMusyarakah` dari akad |
| 1.11 | `siti` | Login → Form 7 Laporan Usaha: periode **2026-11**, pendapatan 45.000.000, HPP 27.000.000, biaya 8.000.000 → Kirim | Bagi hasil bank **Rp1.350.000**, nasabah Rp43.650.000 | Ahmad: revenue sharing 3% × pendapatan realisasi |
| 1.12 | `siti` | Form 8 Setoran | Tagihan **Rp3.850.000** → Bayar → sisa pokok **Rp57.500.000** | |

## Kasus 2 — Usaha minuman keras (± 1 menit)

| # | Akun | Layar / klik | Yang terlihat | Narasi |
|---|---|---|---|---|
| 2.1 | `joko` / `joko123` | Login → Pengajuan Saya → draft Rp80 jt → **Ajukan** | **ERROR VR-32**, status langsung **DITOLAK**, alasan di riwayat | Ahmad: usaha harus halal; screening L4 menolak otomatis |

## Kasus 3 — Plafon Rp300 jt butuh Kepala Cabang (± 2 menit)

| # | Akun | Layar / klik | Yang terlihat | Narasi |
|---|---|---|---|---|
| 3.1 | `budi` / `komite123` | Antrean Komite → Katering Hendra (Rp300 jt) → info "Butuh 2 anggota komite + Kepala Cabang" → **Setuju** | **ESKALASI VR-41**: masih butuh 2 persetujuan lagi, termasuk Kepala Cabang; status tetap DIANALISIS | ghazaly: matriks wewenang dibaca dari `MatriksWewenang`, bukan ditulis di kode |
| 3.2 | `dewi` / `komite123` | Login → Setuju | Masih DIANALISIS, butuh Kepala Cabang | |
| 3.3 | `kacab` / `kacab123` | Login → Setuju | Status **DISETUJUI** | |

## Kasus 4 — Pembiayaan bermasalah (± 1 menit)

| # | Akun | Layar / klik | Yang terlihat | Narasi |
|---|---|---|---|---|
| 4.1 | `rina` / `ao123` | Dashboard pemantauan → pembiayaan Bu Ani | Status **BERMASALAH**, label **Kol 2 (DALAM PERHATIAN KHUSUS)**, tunggakan ± 20 hari | Ahmad: kolektibilitas dari hari tunggakan; Kol ≥ 2 = BERMASALAH (VR-45) |
| 4.2 | `ani` / `ani123` | Login → Form 8 → bayar angsuran pertama | Status kembali **AKTIF** (AC-12) | |

## Jika ada yang gagal saat demo

- Aplikasi error: tutup lalu `mvn javafx:run` ulang. Data demo dimuat ulang dari awal.
- Layar belum siap: tunjukkan `SkenarioBuSitiTest` dijalankan dari IDE. Test itu memainkan alur yang sama
  lewat service.
- Tanggal laptop berbeda bulan: di langkah 1.11 isi periode dengan bulan saat ini.

## Latihan

- [ ] Latihan penuh bertiga #1 (tanggal: ______), durasi: ______
- [ ] Latihan penuh bertiga #2 di laptop demo dari tag `v1.0`
