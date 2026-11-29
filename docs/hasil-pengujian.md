# Hasil Pengujian SyirkahFund (TOLERAN-49)

Dijalankan dengan `mvn clean test` (JUnit 5, OpenJDK 21.0.13, Maven 3.9.9) pada branch
`feature/TOLERAN-47-data-demo`, 29 November 2026.

**Ringkasan: 384 test, 384 lulus, 0 gagal, 0 error, 0 di-skip, 0 `@Disabled`.**

Semua test memakai `Clock.fixed(2026-11-27, Asia/Jakarta)` (lihat `src/test/java/id/syirkahfund/DataUji.java`),
sehingga hasilnya sama di setiap laptop dan tidak bergantung tanggal hari ini.

> Ulangi di `main` setelah semua PR di-merge, lalu perbarui angka di atas (DoD TOLERAN-49).

## Jumlah test per kelas

| Lapisan | Kelas test | Test |
|---|---|---:|
| domain.common | `MoneyTest`, `NisbahTest`, `NikTest`, `NomorTeleponTest` | 70 |
| domain.pengguna | `PenggunaTest` | 17 |
| domain.nasabah | `UsahaJaminanTest` | 11 |
| domain.pengajuan | `PengajuanTest`, `AnalisisKeputusanAkadTest` | 42 |
| domain.bagihasil | `MetodeBagiHasilTest` | 8 |
| domain.pembiayaan | `PembiayaanTest` | 26 |
| domain.validasi (kerangka) | `PipelineValidasiTest`, `KebijakanDanMatriksTest`, `KatalogAturanTest` | 28 |
| domain.validasi.aturan | `VR01FormatNikTest`, `AturanL1FormatTest` … `AturanL6PemantauanTest` | 150 |
| repository | `InMemoryRepositoryTest` | 4 |
| service (tanpa UI) | `LayananNasabahTest`, `SkenarioBuSitiTest`, `DataDemoTest` | 24 |
| kontrak | `KerangkaTest` | 4 |
| **Total** | | **384** |

## Acceptance criteria AC-01 s.d. AC-12

| AC | Skenario | Method test | Hasil |
|---|---|---|---|
| AC-01 | Nisbah 60:30 ditolak | `PembiayaanTest.ac01Nisbah60Banding30Ditolak` | Lulus |
| AC-02 | Modal 60 jt / 40 jt → porsi 60% : 40% | `PembiayaanTest.ac02Modal60Dan40JutaMenghasilkanPorsi60Banding40` | Lulus |
| AC-03 | Mudharabah RS 10:90, pendapatan 15 jt → Rp1.500.000 / Rp13.500.000 | `PembiayaanTest.ac03MudharabahRevenueSharing10Banding90` | Lulus |
| AC-04 | Mudharabah PLS 40:60, laba 5 jt → Rp2.000.000 / Rp3.000.000 | `PembiayaanTest.ac04MudharabahProfitLossSharing40Banding60` | Lulus |
| AC-05 | Mudharabah rugi 10 jt tidak lalai → bank Rp10.000.000 | `PembiayaanTest.ac05MudharabahRugiTidakLalaiDitanggungBank` | Lulus |
| AC-06 | Mudharabah rugi 10 jt lalai → nasabah Rp10.000.000 | `PembiayaanTest.ac06MudharabahRugiLalaiDitanggungNasabah` | Lulus |
| AC-07 | Musyarakah 60:40 rugi 10 jt → Rp6.000.000 / Rp4.000.000 | `PembiayaanTest.ac07Musyarakah60Banding40Rugi10Juta` | Lulus |
| AC-08 | Usaha minuman keras langsung DITOLAK, alasan di riwayat | `LayananNasabahTest.ac08UsahaMinumanKerasLangsungDitolakDenganAlasanDiRiwayat` | Lulus |
| AC-09 | AO yang menganalisis tidak bisa memutuskan | `AturanL5OtorisasiTest.ac09AoYangMenganalisisTidakBolehMemutuskan`, `SkenarioBuSitiTest.ac09AoTidakBisaMemutuskan` | Lulus |
| AC-10 | Transisi status tidak sah → `TransisiStatusTidakSahException` | `PembiayaanTest.ac10TransisiStatusTidakSah`, `PengajuanTest.transisiTidakSahMelemparExceptionDanStatusTetap` | Lulus |
| AC-11 | Setoran terakhir → LUNAS otomatis | `PembiayaanTest.ac11SetoranTerakhirMembuatLunas`, `SkenarioBuSitiTest.ac11SetoranTerakhirLewatServiceMembuatLunas` | Lulus |
| AC-12 | Lewat jatuh tempo → BERMASALAH; setelah dibayar → AKTIF | `SkenarioBuSitiTest.ac12LewatJatuhTempoBermasalahSetelahDibayarAktif` | Lulus |

## Kasus Dapur Bu Siti (AGENTS.md bagian 10)

| Harapan | Method test | Hasil |
|---|---|---|
| NIK 3273015403850002 → 14-03-1985, PEREMPUAN | `NikTest.nikBuSitiMenghasilkan14Maret1985DanPerempuan` | Lulus |
| Tanggal lahir 15-03-1985 → ERROR VR-09 | `KatalogAturanTest.nasabahBuSitiTanggalLahirSalahErrorVr09` | Lulus |
| Tanpa NPWP → hanya ERROR VR-27, tetap DRAFT | `KatalogAturanTest.pengajuanBuSitiTanpaNpwpErrorVr27DanBerhentiDiL3`, `LayananNasabahTest.ajukanDenganErrorTetapDraftLaluLulusSetelahNpwpDilengkapi` | Lulus |
| Rasio angsuran (2.500.000 + 1.350.000) / 9.500.000 = 40,53% → WARNING VR-24 | `AturanL3KeuanganTest.buSitiWarningDiVr24DanVr25` | Lulus |
| Coverage 54 / 60 = 90% → WARNING VR-25 | `AturanL3KeuanganTest.buSitiWarningDiVr24DanVr25` | Lulus |
| Plafon ≤ Rp100 jt → cukup 1 anggota komite | `AnalisisKeputusanAkadTest.plafon60JutaCukupSatuPersetujuan` | Lulus |
| Diajukan → Aktif lewat service tanpa UI | `SkenarioBuSitiTest.buSitiDariDiajukanSampaiAktifLaluBulanPertama` | Lulus |
| Bulan pertama: bagi hasil bank Rp1.350.000, tagihan Rp3.850.000 | `SkenarioBuSitiTest.buSitiDariDiajukanSampaiAktifLaluBulanPertama` | Lulus |
| Plafon Rp300 jt → butuh Kepala Cabang (VR-41) | `SkenarioBuSitiTest.plafon300JutaButuhKepalaCabang`, `DataDemoTest.kasus3Plafon300JutaButuhKepalaCabang` | Lulus |

## Test nilai batas

Aturan bertingkat diuji dengan `@ParameterizedTest` + `@CsvSource` di kedua sisi batas.

| Aturan | Nilai yang diuji → hasil | Method test |
|---|---|---|
| VR-01 NIK | 15 digit / huruf / diawali 000000 → ERROR; 16 digit sah → lulus | `AturanL1FormatTest.vr01NikTidakSahError`, `vr01NikSahLulus` |
| VR-02 Nama | 2 / 3 / 100 / 101 karakter → ERROR / lulus / lulus / ERROR | `AturanL1FormatTest.vr02Nama`, `vr02NamaLebihDari100KarakterError` |
| VR-03 HP | 9 / 10 / 13 / 14 digit | `NomorTeleponTest` |
| VR-05 NPWP | 14 / 15 / 16 / 17 digit | `AturanL1FormatTest.vr05Npwp15Atau16Digit` |
| VR-06 NIB | 12 / 13 / 14 digit | `AturanL1FormatTest.vr06Nib13Digit` |
| VR-12 Rincian | Rp59.999.999 untuk plafon Rp60.000.000 → ERROR | `AturanL2KonsistensiTest.vr12RincianKurangSeRupiahError` |
| VR-14 Periode | laporan terakhir Januari, laporan baru Maret → ERROR | `AturanL2KonsistensiTest.vr14LaporanTerakhirJanuariLaporanBaruMaretError` |
| VR-17 Usia | 20 belum menikah / 20 menikah / 18 menikah / 17 menikah → ERROR / lulus / lulus / ERROR | `AturanL3KelayakanTest.vr17UsiaMinimal` |
| VR-18 Jatuh tempo | usia 59 / 60 / 61 saat jatuh tempo | `AturanL3KelayakanTest.vr18UsiaSaatJatuhTempoMaks60` |
| VR-19 Lama usaha | 24 / 23 / 12 / 11 bulan → lulus / WARNING / WARNING / ERROR | `AturanL3KelayakanTest.vr19LamaUsaha` |
| VR-20 Plafon | Rp4.999.999 / Rp5 jt / Rp250 jt / Rp250.000.001 (mudharabah); Rp500 jt / Rp500.000.001 (musyarakah) | `AturanL3KelayakanTest.vr20RentangPlafon` |
| VR-21 Tenor | 5 / 6 / 24 / 25 (mudharabah); 36 / 37 (musyarakah) | `AturanL3KelayakanTest.vr21RentangTenor` |
| VR-23 Kelipatan plafon | 3,0000× / 3,0001× / 5,0000× / 5,0001× | `AturanL3KeuanganTest.vr23KelipatanPlafonTerhadapPendapatan45Juta` |
| VR-24 Rasio angsuran | 40,00 / 40,01 / 50,00 / 50,01% → lulus / WARNING / WARNING / ERROR | `AturanL3KeuanganTest.vr24RasioAngsuranDiKeduaSisiBatas` |
| VR-25 Coverage | 100 / 99,99 / 80 / 79,99% → lulus / WARNING / WARNING / ERROR | `AturanL3KeuanganTest.vr25CoverageDiKeduaSisiBatas` |
| VR-26 Porsi modal | 19,99% → ERROR; 20% → lulus | `AturanL3KeuanganTest.vr26PorsiModalNasabahMusyarakah` |
| VR-27 NPWP | plafon Rp50 jt tanpa NPWP → lulus; Rp50.000.001 → ERROR | `AturanL3KelayakanTest.vr27BatasNpwp` |
| VR-28 Sisa sewa | 37 / 38 bulan tenor (sisa sewa 37) | `AturanL3KelayakanTest.vr28SisaSewaDibandingTenor` |
| VR-30 Skor 5C | 18 / 17 / 14 / 20 dengan satu nilai 1 → lulus / WARNING / ERROR / ERROR | `AturanL3KelayakanTest.vr30Skor5C` |
| VR-31 Penilaian jaminan | tepat 12 bulan / 12 bulan + 1 hari | `AturanL3KelayakanTest.vr31PenilaianJaminanMaks12Bulan` |
| VR-35 Nisbah | RS 1,99 / 2 / 20 / 20,01%; PLS 19,99 / 20 / 60 / 60,01%; RS 25% → ESKALASI + Kepala Cabang | `AturanL4SyariahTest.vr35RentangNisbahDiKeduaSisi`, `vr35NisbahRs25PersenEskalasiDanMatriksMintaKepalaCabang` |
| VR-41 Wewenang | Rp100 jt / Rp100.000.001 / Rp250 jt / Rp250.000.001 dengan 1 dan 2 persetujuan | `AturanL5OtorisasiTest.vr41SatuPersetujuan`, `vr41DuaPersetujuanDiBatas250Juta` |
| VR-42 Justifikasi | 19 karakter → ditolak; 20 karakter → diterima | `PipelineValidasiTest.justifikasiKurangDari20KarakterDitolak` |
| VR-43 Batas laporan | kirim tgl 10 / tgl 11 bulan berikutnya | `AturanL6PemantauanTest.vr43LaporanPalingLambatTanggal10BulanBerikutnya` |
| VR-44 Penurunan pendapatan | Rp22.500.000 / Rp22.499.999 (rata-rata 45 jt) | `AturanL6PemantauanTest.vr44PendapatanTurunLebihDari50Persen` |
| VR-45 Kolektibilitas | tunggakan 0 / 1 / 90 / 91 / 120 / 121 / 180 / 181 hari → Kol 1 / 2 / 2 / 3 / 3 / 4 / 4 / 5 | `PembiayaanTest.hariTunggakanDanKolektibilitasDiBatas` |
| Matriks wewenang | Rp100 jt cukup 1; Rp100.000.001 butuh 2; > Rp250 jt butuh 2 + Kepala Cabang | `KebijakanDanMatriksTest.tingkatWewenangDiKeduaSisiBatas` |
| Pembulatan Money | 0,49 / 0,50 / 0,51 HALF_UP (positif dan negatif) | `MoneyTest.ofBigDecimalDibulatkanHalfUpKeRupiahUtuh` |
| Jadwal setoran | Rp10 jt / 7 bulan → 6 × Rp1.428.571 + Rp1.428.574 | `PembiayaanTest.jadwalSebanyakTenorDenganSisaPembulatanDiSetoranTerakhir` |

## Yang belum diukur

- **Coverage JaCoCo** belum diukur. Plugin JaCoCo belum ada di `pom.xml`, dan konvensi kelompok melarang menambah
  library tanpa persetujuan. Jika disetujui, tambahkan `org.jacoco:jacoco-maven-plugin` lalu jalankan
  `mvn test jacoco:report`.
- **UI JavaFX** belum punya test otomatis; diuji manual di TOLERAN-48 dengan skenario di `docs/naskah-demo.md`.
