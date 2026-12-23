# XMS WA Smart V1.2

Smart Floating Edition · XionManSit. Kandidat pengujian Android native. Package ID `io.github.wasmartsplitter`, versionCode 4, min SDK 26 dan target SDK 36. APK universal tanpa pustaka native per ABI.

1. Pilih WhatsApp atau WhatsApp Business dan masukkan nomor, atau gunakan pemilih kontak Android. Nomor Indonesia 08123456789, 628123456789, dan +628123456789 dinormalisasi ke format internasional.
2. Tempel teks sekali. Nomor baris tidak menjadi bagian dari pesan. Baris kosong dilewati dan pesan identik tetap menjadi item terpisah.
3. Pilih jeda 1, 2, 3, atau 5 detik. Nilai awal 2 detik. Konfirmasi persetujuan penerima lalu ketuk **Mulai**.
4. Periksa tujuan di WhatsApp, ketuk **Kirim**, kembali, lalu konfirmasikan progres. Opsi buka draf berikutnya berjalan hanya selama Splitter tetap fokus.
5. **Jeda** membatalkan pembukaan berikutnya. **Berhenti** mengakhiri antrean. Setelah pemulihan, periksa draf dan konfirmasikan penerima sebelum melanjutkan.

Full Auto Send melalui aplikasi WhatsApp pada HP tetap **BLOCKED**. [Click to Chat](https://faq.whatsapp.com/591339899867293) membuka draf. [WhatsApp Business Platform](https://developers.facebook.com/docs/whatsapp/cloud-api/overview) memakai akun bisnis, titik integrasi tepercaya, dan [tarif Meta](https://business.whatsapp.com/products/platform-pricing). Pengiriman otomatis umum tidak memiliki jaminan biaya Rp0. Progres menggunakan konfirmasi pengguna. Kontrol antrean tetap berada di aplikasi.

## Penyimpanan dan izin

Draf dan checkpoint memakai penyimpanan privat tanpa backup. Android Keystore memegang kunci AES-GCM. Hapus pesan lewat ikon tempat sampah atau hapus draf melalui **Hapus data lokal**. Pemilih kontak Android membatasi akses ke nomor terpilih. Tidak ada iklan, pelacakan, server draf, atau aksesibilitas untuk menekan Kirim.

Internet digunakan oleh pemeriksa rilis. Status jaringan digunakan saat membuka draf. Android 13+ dapat meminta izin notifikasi saat antrean pertama selesai. Getaran mengikuti kanal Android. Izin pemasangan dari sumber ini hanya digunakan setelah verifikasi APK resmi dan tindakan pengguna.

## Build dan gerbang rilis

```sh
bash scripts/test.sh
./gradlew :app:lintDebug :app:assembleDebug
./gradlew :app:assembleRelease
```

Gunakan JDK 21, Platform 36 dan Build Tools 35.0.0. Workflow mengemas APK debug, SHA256SUMS dan laporan. Build release tanpa konfigurasi signer resmi menghasilkan APK unsigned untuk uji R8 dan resource shrinking.

Untuk build resmi, gunakan `-PxmsOfficialCertSha256=<sha256>` dengan fingerprint sertifikat publik milik pemilik. Penandatanganan menggunakan key resmi di luar source. `scripts/release-metadata.py` membaca APK yang sudah ditandatangani dan menghasilkan metadata serta checksum. Updater memeriksa GitHub Releases melalui HTTPS, lalu memvalidasi ukuran, SHA-256, package, versi, min SDK, dan sertifikat APK. Debug dan pemasangan tanpa signer resmi yang terverifikasi tidak dapat memakai updater. Pemasangan membutuhkan persetujuan Android setelah antrean selesai atau dihentikan. Unduhan batal dapat dimulai ulang secara eksplisit. Resume unduhan parsial belum didukung. [Laporan keamanan](SECURITY-REPORT.md)
