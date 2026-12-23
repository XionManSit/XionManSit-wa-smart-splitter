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

## Bukti GitHub dan pengunduhan ulang

- Commit APK 5c5d699. Android Debug APK berhasil membangun pasangan pada satu runner. SHA256SUMS untuk kedua APK, tanda tangan, dan package ID cocok setelah mengunduh ulang artifact.
- Signer debug publik SHA-256 c6d2c50780c634bf19e20b22283c117e7ac808f6e334b9f1e1755272fae372ec. Fingerprint ini hanya berlaku bagi pasangan uji dari run ini.
- Streaming APK GitHub dengan helper aplikasi memverifikasi byte, progres 0–100, dan SHA-256. Ini dilakukan pada host JDK, belum melalui unduhan serta installer di perangkat.
- Build lokal release unsigned lolos R8. Kontak developer pada DEX tetap https://wa.me/6285815190050.
- SHA-256 kandidat ca57c2a40dd99ffe1c5ca642bd7a25b051f575e237450b6550c6f331ef4731b1.

[Run GitHub Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51335437326) · [ZIP pasangan APK](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51335437326/artifacts/17664305397)
