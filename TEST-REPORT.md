# Laporan pengujian V1.2 — resolusi blocker

Baseline publik c36e59a. Paket kandidat versionName 1.2 dan versionCode 5 dengan package ID io.github.wasmartsplitter.

| Pemeriksaan | Hasil |
| --- | --- |
| Regresi JVM pada area antrean dan update yang terdampak | **87/87 PASS** |
| Skenario baru untuk kondisi overlay, batas posisi, versi dan streaming | **20/20 PASS** |
| Android Lint dan assembleDebug lokal | **PASS**, lint tanpa temuan |
| SHA-256 dan tandatangan dua APK debug | **PASS** lokal. versionCode 4 → 5, package ID sama, satu signer yang cocok |
| Penolakan APK dengan signer berbeda | **PASS** pada validator pasangan host. Pengujian runtime Signature Guard pada HP belum dilakukan |
| Deteksi versi dan kebijakan sumber/payload | **PASS** pada fixture, termasuk ukuran salah, data berubah, pembatalan, dan penolakan downgrade |
| Overlay di WhatsApp, persetujuan izin, drag, ukuran serta layar terkunci | **NOT RUN** pada HP fisik |
| Akses rilis resmi, pengunduhan di perangkat, installer dan data setelah upgrade | **NOT RUN**. Tidak ada perangkat Android terhubung. Jalur updater resmi tetap dinonaktifkan pada APK debug |
| Full Auto Send pada kedua aplikasi WhatsApp | **BLOCKED**. Click to Chat hanya membuka draf. WhatsApp Business Platform memerlukan prasyarat bisnis dan tarif yang tidak menjamin Rp0 |
| Signing resmi dan persetujuan rilis | **BLOCKED**. Belum ditemukan APK release resmi. Fingerprint resmi masih perlu konfirmasi pemilik |

Instruksi uji perangkat tersedia di README. Pasangan dari satu artifact harus digunakan bersama. Pengujian APK debug membuktikan kompatibilitas versionCode, package ID dan tanda tangan, bukan keberhasilan instalasi maupun retensi data di perangkat. [Riwayat Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)
