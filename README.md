# XMS WA Smart V1.2

Smart Floating Edition · XionManSit. Kandidat pengujian Android native. Package ID `io.github.wasmartsplitter`, versionCode 6, min SDK 26 dan target SDK 36. APK universal tanpa pustaka native per ABI.

1. Pilih WhatsApp atau WhatsApp Business dan masukkan nomor, atau gunakan pemilih kontak Android. Nomor Indonesia 08123456789, 628123456789, dan +628123456789 dinormalisasi ke format internasional.
2. Tempel teks sekali. Nomor baris tidak menjadi bagian dari pesan. Baris kosong dilewati dan pesan identik tetap menjadi item terpisah.
3. Pilih jeda 1, 2, 3, atau 5 detik. Nilai awal 2 detik. Konfirmasi persetujuan penerima lalu ketuk **Mulai**.
4. Periksa tujuan di WhatsApp, ketuk **Kirim**, kembali, lalu konfirmasikan progres. Opsi buka draf berikutnya berjalan hanya selama Splitter tetap fokus.
5. **Jeda** membatalkan pembukaan berikutnya. **Berhenti** mengakhiri antrean. Setelah pemulihan, periksa draf dan konfirmasikan penerima sebelum melanjutkan.

Full Auto Send melalui aplikasi WhatsApp pada HP tetap **BLOCKED**. [Click to Chat](https://faq.whatsapp.com/591339899867293) membuka draf. [WhatsApp Business Platform](https://developers.facebook.com/docs/whatsapp/cloud-api/overview) memakai akun bisnis, titik integrasi tepercaya, dan [tarif Meta](https://business.whatsapp.com/products/platform-pricing). Pengiriman otomatis umum tidak memiliki jaminan biaya Rp0. Progres menggunakan konfirmasi pengguna. Kontrol mengambang opsional memakai izin Android untuk tampil di atas aplikasi lain. Jika izin ditolak, kontrol utama tetap tersedia.


**Keputusan pemilik:** integrasi WhatsApp Business Cloud API dan sandbox dihapus dari cakupan proyek. Jangan mengembangkan kembali modul API tersebut. Pengiriman manual melalui Click to Chat tetap aktif; Full Auto Send tetap tidak tersedia.

## Kontrol mengambang

Aktifkan **Kontrol mengambang** dan pilih izinkan pada pengaturan Android. Panel kecil di bagian atas memiliki Play/Pause, Move, X dan progres yang dikonfirmasi. Seret Move untuk menggeser panel di area atas. Saat berpindah ke WhatsApp, antrean dijeda dan panel tersedia untuk handoff singkat. Play membuka kembali Splitter untuk meninjau draf. Panel tidak membaca percakapan aktif, tidak mengisi atau mengirim pesan sendiri.

## Navigasi aksesibilitas opsional

Centang **Navigasi aksesibilitas (opsional)** lalu aktifkan layanan `XMS WA Smart Navigation` di pengaturan Android. Saat panel berada di atas WhatsApp, tombol **Kembali** memanggil aksi navigasi Kembali Android agar Anda kembali ke XMS WA Smart setelah menekan **Kirim** sendiri. Layanan hanya menerima nama paket jendela aktif untuk `com.whatsapp`, `com.whatsapp.w4b`, dan aplikasi ini; `canRetrieveWindowContent` dimatikan sehingga tidak ada pembacaan percakapan, tidak ada pengambilan data sensitif, dan tidak ada penekanan Kirim otomatis. Tombol Play/Pause/Stop tetap dikontrol pengguna. Uji manual layanan ini di HP masih **NOT RUN** dan bukan syarat untuk memakai aplikasi tanpa aksesibilitas.

## Penyimpanan dan izin

Draf dan checkpoint memakai penyimpanan privat tanpa backup. Android Keystore memegang kunci AES-GCM. Hapus pesan lewat ikon tempat sampah atau hapus draf melalui **Hapus data lokal**. Pemilih kontak Android membatasi akses ke nomor terpilih. Tidak ada iklan, pelacakan, server draf, atau aksesibilitas untuk membaca percakapan maupun menekan Kirim.

Internet digunakan oleh pemeriksa rilis. Status jaringan digunakan saat membuka draf. Android 13+ dapat meminta izin notifikasi saat antrean pertama selesai. Getaran mengikuti kanal Android. Izin pemasangan dari sumber ini hanya digunakan setelah verifikasi APK resmi dan tindakan pengguna.

## Build dan gerbang rilis

```sh
bash scripts/test.sh
./gradlew :app:lintDebug :app:assembleDebug
./gradlew :app:assembleRelease
```

Gunakan JDK 21, Platform 36 dan Build Tools 35.0.0. Workflow mengemas APK debug, SHA256SUMS dan laporan. Build release tanpa konfigurasi signer resmi menghasilkan APK unsigned untuk uji R8 dan resource shrinking.

Untuk build resmi, gunakan `-PxmsOfficialCertSha256=<sha256>` dengan fingerprint sertifikat publik milik pemilik. Penandatanganan menggunakan key resmi di luar source. `scripts/release-metadata.py` membaca APK yang sudah ditandatangani dan menghasilkan metadata serta checksum. Updater memeriksa GitHub Releases melalui HTTPS, lalu memvalidasi ukuran, SHA-256, package, versi, min SDK, dan sertifikat APK. Debug dan pemasangan tanpa signer resmi yang terverifikasi tidak dapat memakai updater. Pemasangan membutuhkan persetujuan Android setelah antrean selesai atau dihentikan. Unduhan batal dapat dimulai ulang secara eksplisit. Resume unduhan parsial belum didukung. [Laporan keamanan](SECURITY-REPORT.md)


## Pasangan APK uji

Artifact yang sama menyediakan APK dasar versionCode 5 dan kandidat versionCode 6, ditandatangani dengan signer debug yang sama pada satu runner. Pada perangkat uji bersih, pasang dasar, buat draf dan checkpoint sintetis, lalu pasang kandidat di atasnya melalui Android. Verifikasi draf tetap ada dan antrean minta konfirmasi. Jangan gunakan paket pasangan ini untuk menghapus aplikasi pengguna yang sudah memiliki signer lain. Prosedur updater resmi masih memerlukan APK berpin dan signer resmi serta rilis stabil. [Panduan signing](SIGNING.md)


## Signing resmi

Pemilik telah menyetujui key baru yang dibuat di perangkat privatnya. Workflow manual Owner Signing Validation Pair menerima key melalui Environment Secrets, lalu mengunggah hanya pasangan APK terenkripsi. Debug tetap memakai signer debug dan updater resmi diblokir pada debug. [Prosedur pemilik](SIGNING.md)

## Mandat pengembangan aksesibilitas — disetujui pemilik

Implementasikan Accessibility Service opsional untuk navigasi dan kontrol XMS WA Smart dengan persetujuan pengguna, terintegrasi dengan floating panel Play/Pause/Stop. Pengguna tetap mengonfirmasi dan melakukan pengiriman pesan. Jangan membaca percakapan, mengambil data sensitif, atau menekan Kirim otomatis. Tanpa Cloud API dan tanpa kewajiban ADB. Uji manual di HP, pertahankan bukti PASS sebelumnya. Status: implementasi dan pemeriksaan CI selesai (commit `36ac81b`, run `51440984268`); uji manual HP tetap **NOT RUN** dan belum dinyatakan rilis. Jangan merilis APK sebelum validasi dan persetujuan pemilik.

Status implementasi: `XmsAccessibilityService` opsional, konfigurasi `canRetrieveWindowContent=false`, hanya event `TYPE_WINDOW_STATE_CHANGED` untuk paket yang diizinkan, dan tombol Kembali di panel. Pemeriksaan CI lulus: 22 tes aksesibilitas, 87 queue, 20 blocker, `lintDebug`, `assembleDebug`, dan verifikasi pasangan APK debug v5→v6. Uji manual layanan di HP tetap **NOT RUN**.
