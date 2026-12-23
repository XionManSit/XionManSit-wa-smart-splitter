# WA Smart Splitter V1.0

Aplikasi Android native berbahasa Indonesia untuk mengubah satu teks menjadi antrean draf WhatsApp. Android 8.0 (API 26) atau lebih baru.

## Cara pakai

1. Tempel teks sekali. Aplikasi melewati baris kosong dan mempertahankan urutan.
2. Pilih WhatsApp atau WhatsApp Business. Pilih nomor lewat pemilih kontak Android atau masukkan nomor internasional, misalnya `+628123456789`. Periksa nomor yang tampil.
3. Atur jeda 0–300 detik, lalu centang persetujuan penerima dan ketuk **Mulai**.
4. Periksa tujuan dan isi draf di WhatsApp, lalu ketuk **Kirim** dari WhatsApp. Kembali ke Splitter dan ketuk **Tandai sudah dikirim**. Setelah jeda, buka draf berikutnya dari Splitter.
5. **Berhenti** menjeda antrean. Anda dapat melanjutkan secara manual. Draf yang sudah terbuka tetap dapat ditutup dari WhatsApp.

Progres dihitung dari konfirmasi pengguna. Jika draf belum dikirim, kembali dan pilih **Buka ulang draf** hanya setelah memeriksa WhatsApp agar pesan tidak terkirim dua kali. Aplikasi memakai tautan [Click to Chat](https://faq.whatsapp.com/591339899867293) dengan aplikasi tujuan yang dipilih. Pengiriman tetap dilakukan oleh pengguna di WhatsApp. Aplikasi tidak dapat membaca status diterima atau dibaca.

Splitter berjalan lokal tanpa server, iklan, pemanggilan API berbayar, izin internet, izin membaca seluruh kontak, atau layanan aksesibilitas. Pemilih Android memberi akses ke nomor yang dipilih. Isi antrean berada di memori dan state aktivitas untuk rekreasi oleh Android. Antrean yang dipulihkan dijeda sampai pengguna melanjutkan.

## Build dan uji

```bash
bash scripts/test.sh
./gradlew :app:assembleDebug
```

Gunakan JDK 21 dan Android SDK Platform 36 dengan Build Tools 35.0.0. APK lokal berada di `app/build/outputs/apk/debug/app-debug.apk`.

Workflow **Android Debug APK** membangun dan memverifikasi tanda tangan APK debug di GitHub Actions. Artifact `wa-smart-splitter-v1.0-debug` berisi APK dan `SHA256SUMS`, dengan retensi 7 hari. APK ini untuk pengujian.

## Uji di perangkat Android

Pasang APK di perangkat yang memiliki WhatsApp. Gunakan kontak uji yang telah setuju menerima pesan dan teks sintetis dengan baris kosong. Cek pemilihan nomor, draf pertama, pembatalan draf, konfirmasi manual, jeda, berhenti/lanjut, dan urutan hasil pada percakapan uji. Ulangi pada WhatsApp Business. Cek juga keadaan aplikasi tujuan belum terpasang dan rekreasi layar saat antrean aktif.
