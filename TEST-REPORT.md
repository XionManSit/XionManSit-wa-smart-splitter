# Laporan pengujian V1.2

Basis pengembangan 9bf8c55. Checkpoint editor dan penyimpanan e59759d.

| Gerbang yang diukur | Hasil |
| --- | --- |
| Pemisahan teks dan normalisasi nomor | PASS melalui pemeriksaan JVM |
| Transisi antrean, jeda, stop dan duplikasi pada model | PASS melalui pemeriksaan JVM |
| Kebijakan aset, redirect, SHA-256 dan versi update | PASS pada fixture JVM |
| Generator metadata menolak APK debug | PASS pada APK debug nyata |
| Android Lint dan assembleDebug | PASS dalam build lokal |
| R8 dan resource shrinking | PASS untuk build release unsigned |
| GitHub Actions dan pemeriksaan ZIP/APK debug | PASS pada commit 1de2423. Unduhan ulang ZIP, SHA-256 APK dan tanda tangan debug cocok. |
| UI popup/editor/footer dan kompatibilitas HP/tablet | NOT RUN di perangkat |
| Keystore, notifikasi dan pengiriman aktual | NOT RUN di perangkat |
| Full Auto Send dan Floating Control | BLOCKED pada jalur WhatsApp yang diizinkan |
| Release resmi dengan signer sesuai | BLOCKED, fingerprint dan signing resmi belum tersedia |
| Secure Update akhir-ke-akhir dan data saat upgrade | NOT RUN, membutuhkan dua APK resmi kompatibel dan HP uji |

Tes JVM meluluskan 87 pemeriksaan, termasuk 64 sebelumnya, tiga kasus format nomor baru dan 20 kasus kebijakan update. Persentase gerbang di laporan tidak setara dengan persentase seluruh spesifikasi final. [Riwayat Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)


**Rekap gerbang kandidat: 7/12 PASS (58,3%), 2 BLOCKED dan 3 NOT RUN.** Ini cakupan gerbang pada tabel, bukan persentase penyelesaian semua fitur.

- Commit yang dibangun: `1de2423320efbfd2736446f9d698ffebe4d3d029`
- Paket: `io.github.wasmartsplitter`, versi 1.2, versionCode 4, min SDK 26, target SDK 36. Tidak ada pustaka native per ABI.
- Ukuran APK debug 69.492 byte.
- SHA-256 APK debug `140e465d8bb3f2d970c638486c15b267931bbb31f434afe04a30b111d9310a47`
- SHA-256 sertifikat **debug** `c83c4bb50ebc7bd0e1910a33b9701b066d1813e0f1f91853303dfa390039c9e6`. Fingerprint resmi belum tersedia.

[Run GitHub Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51324489455) · [ZIP APK dan laporan](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51324489455/artifacts/17658597581)
