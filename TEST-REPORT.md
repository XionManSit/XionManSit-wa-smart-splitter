# Laporan pengujian — WA Smart Splitter 1.1 Developer Edition

Baseline V1.1 `a71e002`. Perubahan meliputi identitas pengembang, popup awal, dan pemisahan Jeda dari Berhenti.

| Pemeriksaan | Hasil |
| --- | --- |
| `bash scripts/test.sh` | **64/64 PASS** pada JDK 21. Mencakup 55 pemeriksaan sebelumnya dan 9 pemeriksaan tambahan tentang penghentian antrean, penolakan konfirmasi setelah stop, pemeliharaan progres, dan status draf. |
| `./gradlew :app:lintDebug :app:assembleDebug` | **PASS** secara lokal. Android Lint tanpa temuan. |
| Paket APK lokal | **PASS** untuk package ID, versi 1.1 / versionCode 3, min SDK 26, target SDK 36, dan tanda tangan debug. APK tidak memuat pustaka native per ABI atau deklarasi izin aplikasi. |
| Uji perangkat Android fisik | **Belum dijalankan**. Cakupan tersisa termasuk tampilan HP/tablet, durasi dan animasi popup, rotasi, pemilih kontak, dua tautan kontak pengembang, dan pengiriman melalui kedua aplikasi WhatsApp. |
| Auto Send penuh di aplikasi WhatsApp pada HP | **Tidak tersedia** melalui Click to Chat. Pengguna menekan Kirim dan mengonfirmasi progres secara manual. |

Build GitHub menyimpan `wa-smart-splitter-v1.1-debug.apk` dan `SHA256SUMS` sebagai satu artifact ZIP. [Riwayat workflow](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)
