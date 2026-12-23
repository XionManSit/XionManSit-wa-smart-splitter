# XMS WA Smart V1.2

Smart Floating Edition · XionManSit. Kandidat pengujian Android native. Package ID `io.github.wasmartsplitter`, versionCode 6, min SDK 26 dan target SDK 36. APK universal tanpa pustaka native per ABI.

1. Pilih WhatsApp atau WhatsApp Business dan masukkan nomor, atau gunakan pemilih kontak Android. Nomor Indonesia 08123456789, 628123456789, dan +628123456789 dinormalisasi ke format internasional.
2. Tempel teks sekali. Nomor baris tidak menjadi bagian dari pesan. Baris kosong dilewati dan pesan identik tetap menjadi item terpisah.
3. Pilih jeda 1, 2, 3, atau 5 detik. Nilai awal 2 detik. Konfirmasi persetujuan penerima lalu ketuk **Mulai**.
4. Periksa tujuan di WhatsApp, ketuk **Kirim** sendiri lalu konfirmasikan progres. Jika **Full Auto Send** diaktifkan secara eksplisit, layanan aksesibilitas dapat menekan **Kirim** untuk draf yang teksnya cocok persis dan membuka draf berikutnya setelah jeda. Opsi buka draf berikutnya berjalan selama Splitter aktif.
5. **Jeda** membatalkan pembukaan berikutnya. **Berhenti** mengakhiri antrean. Setelah pemulihan, periksa draf dan konfirmasikan penerima sebelum melanjutkan.

**Full Auto Send (opt-in):** sesuai instruksi pemilik 24 Des 2026, pengiriman otomatis melalui UI WhatsApp tersedia sebagai opsi yang tidak aktif secara bawaan. Fitur ini memakai [Click to Chat](https://faq.whatsapp.com/591339899867293) untuk membuka draf, lalu layanan aksesibilitas memverifikasi teks draf dan menekan **Kirim** satu kali. Tidak ada Cloud API, tidak ada biaya Meta, dan tidak ada kewajiban ADB. Karena Click to Chat tidak memberi receipt resmi, verifikasi UI bukan jaminan tepat satu kali; mode manual tetap tersedia dan menjadi fallback bila verifikasi gagal. Uji manual HP untuk Full Auto Send **NOT RUN**.


**Keputusan pemilik:** integrasi WhatsApp Business Cloud API dan sandbox dihapus dari cakupan proyek. Jangan mengembangkan kembali modul API tersebut. Pengiriman manual melalui Click to Chat dan Full Auto Send opt-in melalui UI WhatsApp (tanpa Cloud API) tetap tersedia.

## Kontrol mengambang

Aktifkan **Kontrol mengambang** dan pilih izinkan pada pengaturan Android. Panel kecil di bagian atas memiliki Play/Pause, Move, X dan progres yang dikonfirmasi. Seret Move untuk menggeser panel di area atas. Saat berpindah ke WhatsApp, antrean dijeda pada mode manual dan panel tersedia untuk handoff singkat. Play membuka kembali Splitter untuk meninjau draf. Panel sendiri tidak membaca percakapan aktif, tidak mengisi atau mengirim pesan; pengiriman otomatis hanya dilakukan layanan aksesibilitas setelah opt-in Full Auto Send.

## Navigasi dan Full Auto Send opt-in

Centang **Navigasi aksesibilitas (opsional)** lalu aktifkan layanan `XMS WA Smart Accessibility` di pengaturan Android. Saat panel berada di atas WhatsApp, tombol **Kembali** memanggil aksi navigasi Kembali Android agar Anda kembali ke XMS WA Smart setelah mengirim pesan. Layanan hanya menerima nama paket jendela aktif untuk `com.whatsapp`, `com.whatsapp.w4b`, dan aplikasi ini.

Full Auto Send adalah opt-in terpisah: centang **Kirim otomatis (Full Auto Send)**, setujui dialog penjelasan, dan aktifkan layanan aksesibilitas. Layanan memakai `canRetrieveWindowContent=true` dan `flagReportViewIds` hanya untuk mencari view ID `entry`, `input_edit_text`, atau `message_entry` serta tombol `send` pada jendela WhatsApp atau WhatsApp Business yang aktif. Teks kolom draf dibandingkan persis dengan pesan antrean di memori; layanan tidak menelusuri percakapan, tidak menyimpan atau mengirim isi pesan, dan tidak menekan Kirim bila teks berbeda, layar terkunci, antrean dijeda atau dihentikan, layanan tidak di-opt-in, atau batas waktu habis. Setelah satu klik, layanan menunggu kolom draf berubah; batas waktu atau status tak pasti menjeda antrean agar pengguna memeriksa chat. Tombol Play/Pause/Stop dan mode manual tetap dikontrol pengguna. Izin aksesibilitas secara teknis memberi kemampuan membaca konten jendela; kode membatasi pemakaian ke view ID tersebut dan layanan dapat dimatikan kapan saja. Uji manual layanan serta deteksi UI WhatsApp di HP masih **NOT RUN** dan bukan syarat untuk memakai aplikasi tanpa aksesibilitas.

## Penyimpanan dan izin

Draf dan checkpoint memakai penyimpanan privat tanpa backup. Android Keystore memegang kunci AES-GCM. Hapus pesan lewat ikon tempat sampah atau hapus draf melalui **Hapus data lokal**. Pemilih kontak Android membatasi akses ke nomor terpilih. Tidak ada iklan, pelacakan, server draf, atau aksesibilitas untuk membaca percakapan; layanan hanya memeriksa view ID draf dan tombol Kirim saat Full Auto Send di-opt-in dan tidak menyimpan isi percakapan.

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

Baseline mandat 6fc5875 meminta Accessibility Service opsional untuk navigasi dan kontrol XMS WA Smart dengan persetujuan pengguna, terintegrasi dengan floating panel Play/Pause/Stop, tanpa membaca percakapan atau menekan Kirim otomatis. Instruksi langsung pemilik 24 Des 2026 ("aktifkan full auto send lalu kerjakan sampai selesai") mengaktifkan WA-10 sebagai opt-in eksplisit: layanan boleh menekan Kirim hanya untuk draf antrean yang teksnya cocok persis setelah pengguna menyetujui dialog terpisah, tetap tanpa Cloud API, tanpa kewajiban ADB, dengan pengujian HP manual dan bukti PASS historis dipertahankan. Status: implementasi source dan validasi CI selesai (commit `7681eb3`, run `51443774212`); uji manual HP tetap **NOT RUN** dan belum dinyatakan rilis. Jangan merilis APK sebelum validasi dan persetujuan pemilik.

Status implementasi: `XmsAccessibilityService` opsional memakai `canRetrieveWindowContent=true`, `flagReportViewIds`, dan event `TYPE_WINDOW_STATE_CHANGED` untuk paket yang diizinkan. Navigasi menyediakan tombol Kembali di panel; Full Auto Send memakai `AutoSendPolicy` dengan timeout 12 detik untuk menunggu draf, timeout 5 detik untuk verifikasi setelah klik, polling 250 ms, grace mismatch 1,5 detik, satu klik per item, broadcast eksplisit paket, dan jeda aman saat layar terkunci, antrean dihentikan, atau status tak pasti. Pemeriksaan CI navigasi sebelumnya lulus pada commit `36ac81b`, run `51440984268`. Pemeriksaan CI terkini lulus pada commit `7681eb3`, run `51443774212`: 74 pemeriksaan Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, `lintDebug`, `assembleDebug`, dan verifikasi pasangan APK debug v5→v6. Uji manual layanan di HP tetap **NOT RUN**.
