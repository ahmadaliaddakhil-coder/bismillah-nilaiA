---
marp: true
paginate: true
title: SyirkahFund
---

<!-- Bisa langsung dibuka dengan Marp (VS Code extension "Marp for VS Code") atau disalin ke PowerPoint/Google Slides. -->

# SyirkahFund

### Simulasi pembiayaan modal usaha syariah

Ahmad Ali Addakhil · ghazaly · huszn
Tugas Pemrograman Berorientasi Objek — Java 21 + JavaFX

---

## Masalah

- UMKM butuh modal usaha; bank syariah menyalurkannya **tanpa bunga**, dengan **bagi hasil**
- Prosesnya panjang: ajukan → verifikasi → analisis → komite → akad → cair → laporan dan setoran bulanan
- Setiap langkah punya aturan: format, konsistensi, kelayakan, **syariah**, kewenangan, pemantauan

**Tujuan:** memodelkan aturan ini sebagai desain OOP yang bersih, mudah ditambah, dan bisa diuji

---

## Konsep akad

| | Mudharabah | Musyarakah |
|---|---|---|
| Modal | 100% bank | Bank + nasabah (nasabah ≥ 20%) |
| Untung | Sesuai nisbah | Sesuai nisbah |
| Rugi | Bank, kecuali nasabah **lalai** | Sesuai **porsi modal** |
| Fatwa DSN-MUI | No. 07/DSN-MUI/IV/2000 | No. 08/DSN-MUI/IV/2000 |

- Nisbah = % dari **hasil usaha nyata** (No. 15/DSN-MUI/IX/2000): revenue sharing atau profit-loss sharing
- Ta'zir hanya untuk nasabah mampu-menunda, masuk **Dana Sosial** (No. 17/DSN-MUI/IX/2000)

---

## Arsitektur

```
ui (JavaFX)  →  service  →  domain (OOP + aturan syariah)
                   ↓
              repository (in-memory)
```

- Domain tidak bergantung pada JavaFX maupun service
- Waktu dari `Clock` yang di-inject, sehingga test bisa memakai tanggal tetap
- 9 service, 45 kelas aturan, 384 test

---

## Encapsulation & Abstraction

- `Money`: rupiah utuh, immutable, konstruktor privat, tanpa `double`
- `Nisbah`: total ≠ 100% → ditolak sejak konstruktor (AC-01)
- Status tanpa setter: hanya lewat `ubahStatus()` → cek `bisaPindahKe()` + catat riwayat
- Interface: `MetodeBagiHasil`, `AturanValidasi<T>`, `Repository<T, ID>`

---

## Inheritance & Polymorphism

```java
// Mudharabah: rugi ke bank kecuali lalai
return nasabahLalai ? new PembagianKerugian(rugi, NOL, rugi, true)
                    : new PembagianKerugian(rugi, rugi, NOL, false);

// Musyarakah: rugi sesuai porsi modal
Money bank = rugi.kali(porsiModalBank());
```

- `Pengguna` → 4 peran; hak akses lewat `bolehMelakukan(aksi)`, tanpa `if (peran == ...)`
- `AturanDasar<T>` → 45 aturan `VR01FormatNik` … `VR45Kolektibilitas`

---

## Design pattern

| Pattern | Kelas |
|---|---|
| Template Method | `Pembiayaan.hitungBagiHasil()` (`final`) |
| Strategy | `RevenueSharing`, `ProfitLossSharing` |
| Factory | `PembiayaanFactory.buatDari(akad)` |
| Pipeline | `PipelineValidasi<T>` per level L1 → L6 |
| Adapter | `AturanTerpetakan`, `AturanPerElemen` |
| State machine | `StatusPengajuan`, `StatusPembiayaan` |
| Repository + DI | semua service via konstruktor |

---

## Validasi bertingkat

| Level | Contoh | Keparahan |
|---|---|---|
| L1 Format | NIK 16 digit | ERROR |
| L2 Konsistensi | Tanggal lahir cocok dengan NIK | ERROR |
| L3 Kelayakan | Rasio angsuran ≤ 40% / ≤ 50% | WARNING / ERROR |
| L4 Syariah | Usaha halal, rentang nisbah | ERROR / ESKALASI |
| L5 Otorisasi | Pemutus ≠ AO, matriks wewenang | ERROR / ESKALASI |
| L6 Pemantauan | Kolektibilitas | WARNING → BERMASALAH |

WARNING lanjut jika ada justifikasi AO ≥ 20 karakter · ESKALASI butuh Kepala Cabang
Angka dibaca dari `KebijakanProduk` (kebijakan fiktif)

---

## Studi kasus: Dapur Bu Siti

- Musyarakah Rp60 jt, 24 bulan, modal sendiri Rp20 jt, jaminan BPKB mobil
- Tanggal lahir salah → **VR-09** · tanpa NPWP → **VR-27**
- Rasio (2,5 jt + 1,35 jt) / 9,5 jt = **40,53% → WARNING**
- Coverage 54 / 60 jt = **90% → WARNING**
- Plafon ≤ Rp100 jt → 1 anggota komite → disetujui → cair
- Bulan 1: bagi hasil bank **Rp1.350.000**, tagihan **Rp3.850.000**

---

## Demo

1. Dapur Bu Siti: dari VR-09 sampai setoran bulan pertama
2. Usaha minuman keras → **ditolak otomatis** (VR-32)
3. Plafon Rp300 jt → **butuh Kepala Cabang** (VR-41)
4. Tunggakan → **BERMASALAH** → dibayar → **AKTIF** (AC-12)

---

## Pengujian

- **384 test JUnit 5, semua lulus, 0 di-skip**
- AC-01 s.d. AC-12 masing-masing punya method test
- Nilai batas di kedua sisi: 40,00 / 40,01 / 50,00 / 50,01% …
- Test integrasi Bu Siti tanpa UI: `SkenarioBuSitiTest`

---

## Penutup

- Aturan syariah dijamin oleh **struktur kelas**: tipe, polymorphism, value object
- Aturan baru = satu kelas baru + satu baris di `KatalogAturan`
- Pengembangan lanjut: musyarakah mutanaqisah, penyimpanan database, penyaluran Dana Sosial

**Terima kasih**
