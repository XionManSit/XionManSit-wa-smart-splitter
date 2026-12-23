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
| GitHub Actions dan pemeriksaan ZIP/APK debug | Bukti pada run commit build |
| UI popup/editor/footer dan kompatibilitas HP/tablet | NOT RUN di perangkat |
| Keystore, notifikasi dan pengiriman aktual | NOT RUN di perangkat |
| Full Auto Send dan Floating Control | BLOCKED pada jalur WhatsApp yang diizinkan |
| Release resmi dengan signer sesuai | BLOCKED, fingerprint dan signing resmi belum tersedia |
| Secure Update akhir-ke-akhir dan data saat upgrade | NOT RUN, membutuhkan dua APK resmi kompatibel dan HP uji |

Tes JVM meluluskan 87 pemeriksaan, termasuk 64 sebelumnya, tiga kasus format nomor baru dan 20 kasus kebijakan update. Persentase gerbang di laporan tidak setara dengan persentase seluruh spesifikasi final. [Riwayat Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)
