# WA Smart Splitter V1.1 — Developer Edition

Aplikasi Android native berbahasa Indonesia untuk mengubah satu teks menjadi antrean draf WhatsApp. APK universal tanpa pustaka native khusus CPU. Min SDK Android 8.0 (API 26), target Android 16 (API 36).

## Cara pakai

1. Tempel teks sekali. Aplikasi melewati baris kosong dan mempertahankan urutan.
2. Pilih WhatsApp atau WhatsApp Business. Pilih nomor lewat pemilih kontak Android atau masukkan nomor internasional, misalnya `+628123456789`. Periksa nomor yang tampil.
3. Atur jeda 0–300 detik. Jika diinginkan, aktifkan **Buka draf berikutnya otomatis**. Centang persetujuan penerima dan ketuk **Mulai**.
4. Periksa tujuan dan isi draf di WhatsApp, lalu ketuk **Kirim** dari WhatsApp. Kembali ke Splitter dan ketuk **Tandai sudah dikirim**. Jika opsi otomatis aktif, Splitter membuka draf berikutnya setelah jeda, selama layar Splitter aktif. Pada mode manual, ketuk **Buka pesan**.
5. **Jeda** membatalkan pembukaan draf terjadwal. Ketuk **Lanjutkan antrean** untuk melanjutkan secara manual. **Berhenti** mengakhiri antrean dan mempertahankan progres yang sudah dikonfirmasi di layar. Meninggalkan layar Splitter juga membatalkan pembukaan terjadwal. Jika draf gagal dibuka, antrean dijeda pada pesan yang sama. Draf yang sudah terbuka dapat ditutup dari WhatsApp.

Progres dihitung dari konfirmasi pengguna. Jika draf belum dikirim, kembali dan pilih **Buka ulang draf** hanya setelah memeriksa WhatsApp agar pesan tidak terkirim dua kali. Aplikasi memakai tautan [Click to Chat](https://faq.whatsapp.com/591339899867293) dengan aplikasi tujuan yang dipilih. Pengiriman tetap dilakukan oleh pengguna di WhatsApp. Aplikasi tidak dapat membaca status diterima atau dibaca.

Splitter berjalan lokal tanpa server, iklan, pemanggilan API berbayar, izin internet, izin membaca seluruh kontak, atau layanan aksesibilitas. Pemilih Android memberi akses ke nomor yang dipilih. Isi antrean berada di memori dan state aktivitas untuk rekreasi oleh Android. Antrean yang dipulihkan dijeda sampai pengguna melanjutkan.

## Developer Edition

Popup XionManSit tampil saat sesi baru dibuka. Ringkasan hitung mundur dan bilah emas berjalan selama lima detik. Tombol X dan **Tutup** menutupnya lebih awal. Popup tidak ditampilkan kembali saat kembali dari WhatsApp atau saat layar dibuat ulang.

Nama pengembang dan **Hubungi Pengembang** pada footer membuka [chat XionManSit](https://wa.me/6285815190050) tanpa isi pesan.

## Batas pengiriman otomatis

Click to Chat membuka draf pada aplikasi WhatsApp pribadi atau aplikasi WhatsApp Business di HP. Pengguna menekan **Kirim** untuk setiap pesan. Tanda di Splitter adalah konfirmasi pengguna, sehingga Splitter tidak dapat memverifikasi atau menjamin pengiriman tepat satu kali di WhatsApp.

Otomatisasi pengiriman resmi tersedia pada [WhatsApp Business Platform](https://developers.facebook.com/docs/whatsapp/cloud-api/overview), layanan yang berbeda dari aplikasi WhatsApp Business. Layanan tersebut menggunakan akun bisnis, nomor yang terdaftar pada platform, kredensial yang harus dijaga di infrastruktur tepercaya, dan [ketentuan tarif](https://business.whatsapp.com/products/platform-pricing). V1.1 mempertahankan biaya Rp0 dengan Click to Chat.

## Build dan uji

```bash
bash scripts/test.sh
./gradlew :app:assembleDebug
```

Gunakan JDK 21 dan Android SDK Platform 36 dengan Build Tools 35.0.0. APK lokal berada di `app/build/outputs/apk/debug/app-debug.apk`.

Workflow **Android Debug APK** membangun dan memverifikasi tanda tangan APK debug di GitHub Actions. Artifact `wa-smart-splitter-v1.1-debug` berisi APK dan `SHA256SUMS`, dengan retensi 7 hari. APK ini untuk pengujian.

## Uji di perangkat Android

Pasang APK di perangkat yang memiliki WhatsApp. Gunakan kontak uji yang telah setuju menerima pesan dan teks sintetis dengan baris kosong. Cek pemilihan nomor, draf pertama, pembatalan draf, konfirmasi manual, jeda, berhenti/lanjut, dan urutan hasil pada percakapan uji. Ulangi pada WhatsApp Business. Cek juga aplikasi tujuan belum terpasang, konfirmasi ganda, Jeda/Lanjutkan/Berhenti, pembatalan timer saat berpindah aplikasi, dan pemulihan saat layar dibuat ulang. Pada HP dan tablet, periksa countdown lima detik, X, Tutup, rotasi, serta kedua cara membuka chat pengembang tanpa teks. Jika hanya draf yang sedang tertunda, pastikan tidak ada konfirmasi yang tercatat sebelum tindakan pengguna.
