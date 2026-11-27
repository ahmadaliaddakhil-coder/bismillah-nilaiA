# SyirkahFund

Aplikasi desktop **Java 17 + JavaFX** (tugas OOP kelompok) yang mensimulasikan bank syariah memproses
pembiayaan modal usaha dengan akad **mudharabah** dan **musyarakah**: pengajuan → verifikasi & analisis AO →
keputusan komite → akad → pencairan → laporan usaha bulanan, bagi hasil, dan setoran sampai lunas.
Fokus nilai: desain OOP yang bersih dan validasi bertingkat 6 level (L1 Format … L6 Pemantauan).

> Status saat ini: **kerangka** (TOLERAN-15, TOLERAN-17). Semua tipe dan signature kontrak sudah ada;
> method berisi logika masih `throw new UnsupportedOperationException("TODO TOLERAN-xx")`.
> Cari tag issue-mu: `grep -rn "TODO TOLERAN-18" src/`.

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

| Package | Isi | Pemilik |
|---|---|---|
| `Main` | titik masuk JavaFX; merakit repository + service sekali | C |
| `ui` | controller FXML, komponen, `SceneManager` (+ `resources/fxml`, `resources/css`) | C |
| `service` | alur aplikasi + cek hak akses | B (Auth…Akad), A (BagiHasil, Pembayaran, Pemantauan) |
| `service.dto` | record input form (`FormPengajuan`) | pemilik service |
| `domain.common` | `Money`, `Nisbah`, `Nik`, `NomorTelepon`, hierarki `DomainException` | A |
| `domain.pengguna` | `Pengguna` + 4 turunan, `Peran`, `Aksi`, enum pendukung | B |
| `domain.nasabah` | `Usaha`, `Jaminan`, enum pendukung | B |
| `domain.pengajuan` | `Pengajuan`, verifikasi, analisis, `Skor5C`, keputusan komite, `Akad`, `RiwayatStatus` | B |
| `domain.pembiayaan` | `Pembiayaan` (+ turunan), factory, laporan, setoran, bagi hasil, kerugian, `DanaSosial` | A |
| `domain.bagihasil` | strategi `MetodeBagiHasil` (revenue / profit-loss sharing) | A |
| `domain.validasi` | kerangka pipeline, `KebijakanProduk`, `MatriksWewenang`, `KatalogAturan` | A (kerangka), B (katalog) |
| `domain.validasi.aturan` | satu kelas per aturan `VRxxNamaAturan` (lihat `package-info.java`) | sesuai issue |
| `repository`, `repository.inmemory` | interface repository + implementasi in-memory | B |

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

_Diisi setelah data seed selesai (TOLERAN-47)._

| Peran | Username | Password |
|---|---|---|
| | | |

## Troubleshooting

_Diisi selama setup di 3 laptop (TOLERAN-16)._
