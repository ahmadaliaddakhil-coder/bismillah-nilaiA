/**
 * Kelas aturan validasi, satu kelas per aturan, dengan nama {@code VRxxNamaAturan} (mis. {@code VR24RasioAngsuran}).
 * Setiap kelas extends {@link id.syirkahfund.domain.validasi.AturanDasar}, kode dan level diisi di konstruktor,
 * angka batas dibaca dari {@link id.syirkahfund.domain.validasi.KebijakanProduk}, lalu didaftarkan di
 * {@link id.syirkahfund.domain.validasi.KatalogAturan}.
 *
 * <table>
 *   <caption>Pembagian aturan VR ke issue Linear</caption>
 *   <tr><th>Aturan</th><th>Level</th><th>Issue</th></tr>
 *   <tr><td>VR-01 – VR-08</td><td>L1 Format</td><td>TOLERAN-31</td></tr>
 *   <tr><td>VR-09 – VR-16</td><td>L2 Konsistensi</td><td>TOLERAN-32</td></tr>
 *   <tr><td>VR-17 – VR-21, VR-27 – VR-31</td><td>L3 Kelayakan (non-keuangan)</td><td>TOLERAN-33</td></tr>
 *   <tr><td>VR-22 – VR-26</td><td>L3 Kelayakan (keuangan)</td><td>TOLERAN-34</td></tr>
 *   <tr><td>VR-32 – VR-33</td><td>L4 Syariah (screening)</td><td>TOLERAN-35</td></tr>
 *   <tr><td>VR-34 – VR-37</td><td>L4 Syariah (nisbah, kerugian, ta'zir)</td><td>TOLERAN-36</td></tr>
 *   <tr><td>VR-38 – VR-42</td><td>L5 Otorisasi</td><td>TOLERAN-37</td></tr>
 *   <tr><td>VR-43 – VR-45</td><td>L6 Pemantauan</td><td>TOLERAN-50</td></tr>
 * </table>
 */
package id.syirkahfund.domain.validasi.aturan;
