package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.KasusKerugian;
import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.SetoranPembiayaan;
import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.aturan.VR01FormatNik;
import id.syirkahfund.domain.validasi.aturan.VR02NamaLengkap;
import id.syirkahfund.domain.validasi.aturan.VR03FormatTelepon;
import id.syirkahfund.domain.validasi.aturan.VR04FormatEmail;
import id.syirkahfund.domain.validasi.aturan.VR05FormatNpwp;
import id.syirkahfund.domain.validasi.aturan.VR06FormatNib;
import id.syirkahfund.domain.validasi.aturan.VR07NominalUang;
import id.syirkahfund.domain.validasi.aturan.VR08BilanganBulat;
import id.syirkahfund.domain.validasi.aturan.VR09KonsistensiNik;
import id.syirkahfund.domain.validasi.aturan.VR10TanggalMulaiUsaha;
import id.syirkahfund.domain.validasi.aturan.VR11ModalNasabah;
import id.syirkahfund.domain.validasi.aturan.VR12TotalRincianDana;
import id.syirkahfund.domain.validasi.aturan.VR13TanggalAkhirSewa;
import id.syirkahfund.domain.validasi.aturan.VR14PeriodeLaporan;
import id.syirkahfund.domain.validasi.aturan.VR15NilaiJaminan;
import id.syirkahfund.domain.validasi.aturan.VR16JaminanTidakGanda;
import id.syirkahfund.domain.validasi.aturan.VR17UsiaMinimal;
import id.syirkahfund.domain.validasi.aturan.VR18UsiaJatuhTempo;
import id.syirkahfund.domain.validasi.aturan.VR19LamaUsaha;
import id.syirkahfund.domain.validasi.aturan.VR20RentangPlafon;
import id.syirkahfund.domain.validasi.aturan.VR21RentangTenor;
import id.syirkahfund.domain.validasi.aturan.VR22LabaUsahaPositif;
import id.syirkahfund.domain.validasi.aturan.VR23KelipatanPlafon;
import id.syirkahfund.domain.validasi.aturan.VR24RasioAngsuran;
import id.syirkahfund.domain.validasi.aturan.VR25CoverageJaminan;
import id.syirkahfund.domain.validasi.aturan.VR26PorsiModalNasabah;
import id.syirkahfund.domain.validasi.aturan.VR27NpwpWajib;
import id.syirkahfund.domain.validasi.aturan.VR28SisaMasaSewa;
import id.syirkahfund.domain.validasi.aturan.VR29TanpaPembiayaanBermasalah;
import id.syirkahfund.domain.validasi.aturan.VR30Skor5C;
import id.syirkahfund.domain.validasi.aturan.VR31MasaPenilaianJaminan;
import id.syirkahfund.domain.validasi.aturan.VR32UsahaHalal;
import id.syirkahfund.domain.validasi.aturan.VR33TujuanProduktif;
import id.syirkahfund.domain.validasi.aturan.VR34NisbahPersen;
import id.syirkahfund.domain.validasi.aturan.VR35RentangNisbah;
import id.syirkahfund.domain.validasi.aturan.VR36KerugianKeNasabah;
import id.syirkahfund.domain.validasi.aturan.VR37Tazir;
import id.syirkahfund.domain.validasi.aturan.VR38PeranBolehAksi;
import id.syirkahfund.domain.validasi.aturan.VR39TransisiStatusSah;
import id.syirkahfund.domain.validasi.aturan.VR40PemutusBukanAnalis;
import id.syirkahfund.domain.validasi.aturan.VR41JumlahPemutus;
import id.syirkahfund.domain.validasi.aturan.VR42JustifikasiWarning;
import id.syirkahfund.domain.validasi.aturan.VR43BatasWaktuLaporan;
import id.syirkahfund.domain.validasi.aturan.VR44PenurunanPendapatan;
import id.syirkahfund.domain.validasi.aturan.VR45Kolektibilitas;

/**
 * Pendaftaran seluruh kelas aturan VR ke pipeline per form/proses; satu-satunya tempat aturan dirakit.
 * Kelas ini tidak berisi logika aturan. Setiap pemanggilan membuat pipeline baru (aturan tidak menyimpan state).
 * <p>
 * Aturan milik objek lain (Usaha, Nasabah, Jaminan) dipakai ulang di pipeline Pengajuan lewat
 * {@link AturanTerpetakan} dan {@link AturanPerElemen}.
 */
public class KatalogAturan {

    /** Form 1 Data Nasabah. */
    public PipelineValidasi<Nasabah> untukNasabah() {
        return new PipelineValidasi<Nasabah>()
                .tambah(new VR01FormatNik())
                .tambah(new VR02NamaLengkap())
                .tambah(new VR03FormatTelepon())
                .tambah(new VR04FormatEmail())
                .tambah(new VR05FormatNpwp())
                .tambah(new VR08BilanganBulat<Nasabah>().minimal("jumlahTanggungan", Nasabah::getJumlahTanggungan, 0))
                .tambah(new VR09KonsistensiNik())
                .tambah(new VR17UsiaMinimal())
                .tambah(new VR29TanpaPembiayaanBermasalah());
    }

    /** Form 2 Data Usaha. */
    public PipelineValidasi<Usaha> untukUsaha() {
        return new PipelineValidasi<Usaha>()
                .tambah(new VR06FormatNib())
                .tambah(new VR07NominalUang<Usaha>()
                        .wajibPositif("pendapatanRataRata", Usaha::getPendapatanRataRata)
                        .tidakNegatif("hppRataRata", Usaha::getHppRataRata)
                        .tidakNegatif("biayaOperasionalRataRata", Usaha::getBiayaOperasionalRataRata))
                .tambah(new VR08BilanganBulat<Usaha>().minimal("jumlahKaryawan", Usaha::getJumlahKaryawan, 0))
                .tambah(new VR10TanggalMulaiUsaha())
                .tambah(new VR13TanggalAkhirSewa())
                .tambah(new VR19LamaUsaha())
                .tambah(new VR22LabaUsahaPositif());
    }

    /**
     * Form 3–4 saat nasabah mengajukan: L1–L3 berisi ERROR → tetap DRAFT; L4 (VR-32/VR-33) gagal → DITOLAK otomatis.
     * WARNING di sini informatif; justifikasinya diberikan AO pada pipeline analisis.
     */
    public PipelineValidasi<Pengajuan> untukPengajuan() {
        return new PipelineValidasi<Pengajuan>()
                .tambah(new VR07NominalUang<Pengajuan>()
                        .wajibPositif("plafon", Pengajuan::getPlafonDiminta)
                        .tidakNegatif("modalNasabah", Pengajuan::getModalNasabah)
                        .tidakNegatif("proyeksiPendapatan", Pengajuan::getProyeksiPendapatan))
                .tambah(new VR08BilanganBulat<Pengajuan>().minimal("tenorBulan", Pengajuan::getTenorBulan, 1))
                .tambah(new VR11ModalNasabah())
                .tambah(new VR12TotalRincianDana())
                .tambah(AturanPerElemen.dari(new VR15NilaiJaminan(), Pengajuan::getDaftarJaminan))
                .tambah(AturanPerElemen.dari(new VR16JaminanTidakGanda(), Pengajuan::getDaftarJaminan))
                .tambah(AturanTerpetakan.dari(new VR10TanggalMulaiUsaha(), Pengajuan::getUsaha))
                .tambah(AturanTerpetakan.dari(new VR13TanggalAkhirSewa(), Pengajuan::getUsaha))
                .tambah(AturanTerpetakan.dari(new VR17UsiaMinimal(), Pengajuan::getNasabah))
                .tambah(new VR18UsiaJatuhTempo())
                .tambah(AturanTerpetakan.dari(new VR19LamaUsaha(), Pengajuan::getUsaha))
                .tambah(new VR20RentangPlafon())
                .tambah(new VR21RentangTenor())
                .tambah(AturanTerpetakan.dari(new VR22LabaUsahaPositif(), Pengajuan::getUsaha))
                .tambah(new VR23KelipatanPlafon())
                .tambah(new VR26PorsiModalNasabah())
                .tambah(new VR27NpwpWajib())
                .tambah(new VR28SisaMasaSewa())
                .tambah(AturanTerpetakan.dari(new VR29TanpaPembiayaanBermasalah(), Pengajuan::getNasabah))
                .tambah(AturanPerElemen.dari(new VR31MasaPenilaianJaminan(), Pengajuan::getDaftarJaminan))
                .tambah(AturanTerpetakan.dari(new VR32UsahaHalal(), Pengajuan::getUsaha))
                .tambah(new VR33TujuanProduktif())
                .tambah(new VR38PeranBolehAksi<>(Aksi.AJUKAN))
                .tambah(new VR39TransisiStatusSah(StatusPengajuan.DIAJUKAN));
    }

    /**
     * Form 5 pratinjau analisis AO (pengajuan DIVERIFIKASI dengan analisis tersimpan). Semua WARNING di sini
     * wajib dijustifikasi sebelum {@link #untukKirimKomite()}.
     */
    public PipelineValidasi<Pengajuan> untukAnalisis() {
        return new PipelineValidasi<Pengajuan>()
                .tambah(new VR07NominalUang<Pengajuan>()
                        .wajibPositif("plafonUsulan", p -> analisis(p) == null ? null : analisis(p).getPlafonUsulan())
                        .tidakNegatif("labaTerverifikasi",
                                p -> analisis(p) == null ? null : analisis(p).getLabaBersihTerverifikasi()))
                .tambah(AturanTerpetakan.dari(new VR19LamaUsaha(), Pengajuan::getUsaha))
                .tambah(new VR23KelipatanPlafon())
                .tambah(new VR24RasioAngsuran())
                .tambah(new VR25CoverageJaminan())
                .tambah(new VR28SisaMasaSewa())
                .tambah(new VR30Skor5C())
                .tambah(AturanPerElemen.dari(new VR31MasaPenilaianJaminan(), Pengajuan::getDaftarJaminan))
                .tambah(new VR34NisbahPersen())
                .tambah(new VR35RentangNisbah())
                .tambah(new VR38PeranBolehAksi<>(Aksi.ANALISIS));
    }

    /** Syarat kirim ke komite: semua WARNING analisis dijustifikasi (VR-42) dan transisi sah. */
    public PipelineValidasi<Pengajuan> untukKirimKomite() {
        return new PipelineValidasi<Pengajuan>()
                .tambah(new VR38PeranBolehAksi<>(Aksi.ANALISIS))
                .tambah(new VR39TransisiStatusSah(StatusPengajuan.DIANALISIS))
                .tambah(new VR42JustifikasiWarning());
    }

    /** Form 6 sebelum keputusan dicatat: pemutus berwenang dan bukan AO yang menganalisis (VR-40). */
    public PipelineValidasi<Pengajuan> untukKeputusan() {
        return new PipelineValidasi<Pengajuan>()
                .tambah(new VR34NisbahPersen())
                .tambah(new VR38PeranBolehAksi<>(Aksi.PUTUSKAN))
                .tambah(new VR39TransisiStatusSah(StatusPengajuan.DISETUJUI))
                .tambah(new VR40PemutusBukanAnalis());
    }

    /**
     * Setelah keputusan SETUJU dicatat: apakah matriks wewenang sudah terpenuhi (VR-41). Hasilnya hanya untuk
     * ditampilkan; jangan disimpan ke {@code Pengajuan.catatHasilValidasi} karena ESKALASI di sana berarti
     * "butuh Kepala Cabang".
     */
    public PipelineValidasi<Pengajuan> untukWewenang() {
        return new PipelineValidasi<Pengajuan>().tambah(new VR41JumlahPemutus());
    }

    /** Pembuatan akad dari pengajuan DISETUJUI. */
    public PipelineValidasi<Pengajuan> untukAkad() {
        return new PipelineValidasi<Pengajuan>()
                .tambah(new VR34NisbahPersen())
                .tambah(new VR39TransisiStatusSah(StatusPengajuan.AKAD_DITANDATANGANI));
    }

    /** Form 7 laporan usaha bulanan. */
    public PipelineValidasi<LaporanPembiayaan> untukLaporan() {
        return new PipelineValidasi<LaporanPembiayaan>()
                .tambah(new VR07NominalUang<LaporanPembiayaan>()
                        .tidakNegatif("pendapatan", lp -> lp.laporan().getPendapatan())
                        .tidakNegatif("hpp", lp -> lp.laporan().getHpp())
                        .tidakNegatif("biayaOperasional", lp -> lp.laporan().getBiayaOperasional()))
                .tambah(new VR14PeriodeLaporan())
                .tambah(new VR38PeranBolehAksi<>(Aksi.INPUT_LAPORAN))
                .tambah(new VR43BatasWaktuLaporan())
                .tambah(new VR44PenurunanPendapatan());
    }

    /** Form 9 pencatatan kerugian. */
    public PipelineValidasi<KasusKerugian> untukKerugian() {
        return new PipelineValidasi<KasusKerugian>()
                .tambah(new VR07NominalUang<KasusKerugian>().wajibPositif("rugi", KasusKerugian::rugi))
                .tambah(new VR36KerugianKeNasabah());
    }

    /** Form 8 setoran. */
    public PipelineValidasi<SetoranPembiayaan> untukSetoran() {
        return new PipelineValidasi<SetoranPembiayaan>()
                .tambah(new VR07NominalUang<SetoranPembiayaan>()
                        .tidakNegatif("pokok", sp -> sp.setoran().getPokok())
                        .tidakNegatif("bagiHasil", sp -> sp.setoran().getBagiHasil())
                        .tidakNegatif("tazir", sp -> sp.setoran().getTazir()))
                .tambah(new VR37Tazir())
                .tambah(new VR38PeranBolehAksi<>(Aksi.BAYAR));
    }

    /** Pemantauan berkala pembiayaan aktif (L6). */
    public PipelineValidasi<Pembiayaan> untukPemantauan() {
        return new PipelineValidasi<Pembiayaan>().tambah(new VR45Kolektibilitas());
    }

    private static HasilAnalisis analisis(Pengajuan p) {
        return p.getAnalisis();
    }
}
