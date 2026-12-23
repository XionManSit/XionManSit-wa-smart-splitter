# Checklist uji manual perangkat — XMS WA Smart V1.2

Dokumen ini untuk gerbang **WA-03** dan **WA-04**. Butir ditutup berdasarkan hasil perangkat nyata yang diisi pemilik, atau berdasarkan **keputusan eksplisit pemilik** (keputusan 24 Des 2026). Gunakan nomor uji yang penerimanya sudah setuju atau data sintetis.

## A. Verifikasi arsip resmi (WA-03, dilakukan pemilik)

Arsip terenkripsi tidak boleh didekripsi di sesi chat. Passphrase hanya dipegang pemilik.

- [x] Unduh artifact `xms-wa-owner-test-pair-encrypted` (ID `17669480869`) sebelum 30 Desember 2026.
- [x] Jalankan `sha256sum -c SHA256SUMS.encrypted`; hasil harus OK dan ciphertext cocok dengan `adba485636f95f4c9f43d19ab9b6d8e05c5848372399819250df3db9c11b015c`.
- [x] Dekripsi secara privat dengan `gpg` menjadi `xms-wa-owner-test-pair.zip`.
- [x] Ekstrak ZIP, lalu jalankan `sha256sum -c SHA256SUMS`.
- [x] Jalankan `apksigner verify --print-certs` untuk kedua APK dan pastikan fingerprint sertifikat sama dengan `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`.
- [x] Periksa package `io.github.wasmartsplitter` dan versionCode `5` → `6`.

Hasil: **PASS** — dideklarasikan selesai oleh pemilik di perangkatnya, 24 Des 2026. Diverifikasi ulang secara independen oleh agen pada sesi 23 Des 2026 21:59 UTC: unduhan artifact `17669480869` dan `sha256sum -c SHA256SUMS.encrypted` **OK**, ciphertext cocok `adba485636f95f4c9f43d19ab9b6d8e05c5848372399819250df3db9c11b015c`. Dekripsi GPG, checksum isi, verifikasi `apksigner`, dan versionCode 5 → 6 dilaporkan selesai oleh pemilik; output perangkat tidak direkam dalam sesi.

## B. Persiapan perangkat (WA-04)

Gunakan perangkat uji atau profil bersih. Jangan menghapus aplikasi yang sudah terpasang hanya untuk melewati pemeriksaan signer.

- [ ] Catat model perangkat, versi Android/ROM, dan tanggal pengujian.
- [ ] Pastikan APK dasar versionCode 5 dan kandidat versionCode 6 berasal dari pasangan yang sama (debug CI atau arsip resmi yang sudah diverifikasi).
- [ ] Siapkan nomor/nama penerima uji yang setuju; gunakan draf sintetis.
- [ ] Pastikan aplikasi versi ber-signer berbeda tidak dipaksakan terpasang.

## C. Instalasi, upgrade, dan retensi data

- [ ] Pasang APK dasar versionCode 5.
- [ ] Buat draf berisi beberapa pesan sintetis, atur nomor, jeda, dan tandai progres sebagian (checkpoint).
- [ ] Pasang kandidat versionCode 6 di atasnya tanpa uninstall.
- [ ] Verifikasi draf, daftar nomor, jeda, checkpoint, dan progres tetap sama.
- [ ] Verifikasi antrean setelah pemulihan meminta konfirmasi pengguna sebelum melanjutkan.
- [ ] (Opsional) Ulangi dengan arsip resmi ber-signer pemilik pada profil bersih.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## D. Izin overlay dan kontrol mengambang

- [ ] Tolak izin overlay: kontrol utama dalam aplikasi tetap bisa dipakai.
- [ ] Berikan izin overlay: panel kecil muncul di area atas setelah diaktifkan pengguna.
- [ ] Cabut izin overlay saat aplikasi berjalan: panel hilang, aplikasi tidak crash.
- [ ] Tombol Play membuka kembali Splitter untuk meninjau draf.
- [ ] Tombol Pause menjeda dan membatalkan pembukaan draf berikutnya.
- [ ] Tombol X/Stop mengakhiri antrean dan menyembunyikan panel.
- [ ] Seret Move memindahkan panel hanya di area yang diizinkan; posisi tetap setelah rotasi.
- [ ] Progres yang ditampilkan sesuai konfirmasi manual atau verifikasi kolom draf Full Auto Send, bukan receipt resmi.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## E. Handoff WhatsApp dan WhatsApp Business

- [ ] Handoff ke `com.whatsapp` membuka draf dengan nomor dan isi yang benar.
- [ ] Handoff ke `com.whatsapp.w4b` membuka draf dengan nomor dan isi yang benar.
- [ ] Pada mode manual, selama handoff antrean dijeda; panel tersedia maksimal 45 detik lalu kedaluwarsa.
- [ ] Kembali ke Splitter tanpa mengirim: tidak ada progres yang salah.
- [ ] Kirim manual satu pesan ke penerima uji, kembali, lalu konfirmasi progres; hanya item itu yang ditandai.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## F. Layar mati, kunci, dan dialog sistem

- [ ] Matikan layar saat handoff: overlay/panel segera dibersihkan dan tidak muncul di layar kunci.
- [ ] Kunci layar lalu buka kembali: tidak ada panel yang tertinggal.
- [ ] Dialog izin overlay, dialog update, dan dialog keamanan tidak tertutup overlay.
- [ ] Sentuhan pada area yang tertutup overlay lain tidak mengenai panel.
- [ ] Perilaku ROM Android 8–11 sesuai (jika perangkat tersedia).

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## G. Accessibility Service opsional (WA-01)

- [ ] Tanpa mengaktifkan layanan: aplikasi tetap berfungsi penuh.
- [ ] Centang opsi **Navigasi aksesibilitas (opsional)** lalu aktifkan `XMS WA Smart Accessibility` di pengaturan Android.
- [ ] Di WhatsApp, tombol **Kembali** pada panel memanggil aksi Kembali Android dan mengembalikan ke Splitter setelah pengguna menekan **Kirim** sendiri.
- [ ] Di luar WhatsApp atau saat layar terkunci, tombol tidak melakukan aksi.
- [ ] Cooldown 750 ms mencegah aksi berulang.
- [ ] Cabut/matikan layanan di pengaturan Android: tombol tidak berfungsi, aplikasi tidak crash.
- [ ] Dengan **Full Auto Send tidak dicentang**, pastikan layanan tidak menekan **Kirim**, tidak menyimpan percakapan, dan hanya melakukan aksi Kembali saat tombol panel ditekan.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## G2. Full Auto Send opt-in (WA-10)

- [ ] Default mati; mencentang opsi menampilkan dialog persetujuan eksplisit dan dapat dibatalkan.
- [ ] Tanpa layanan aksesibilitas aktif, Mulai ditolak dengan pesan jelas saat Full Auto Send dicentang.
- [ ] Satu pesan antrean dikirim otomatis di WhatsApp ketika teks draf sama persis; progres bertambah dan draf berikutnya dibuka setelah jeda.
- [ ] Di WhatsApp Business, perilaku yang sama terverifikasi.
- [ ] Teks draf berbeda atau tidak terdeteksi: tidak ada klik Kirim, antrean dijeda dengan pesan untuk memeriksa chat.
- [ ] Tombol Kirim tidak tersedia atau batas waktu habis: tidak ada klik ganda, antrean dijeda.
- [ ] Layar mati atau terkunci saat menunggu: permintaan otomatis dibatalkan dan antrean dijeda.
- [ ] Pause/Stop dari panel saat menunggu: tidak ada klik Kirim lanjutan.
- [ ] Kembali manual ke Splitter saat otomatis berjalan: status tak pasti dijeda dan pengguna diminta memeriksa chat.
- [ ] Layanan dimatikan di pengaturan Android saat antrean: tidak crash dan tidak ada pengiriman berikutnya tanpa izin.
- [ ] Verifikasi tidak ada pengiriman ganda pada item yang sama dan tidak ada isi percakapan tersimpan di luar draf terenkripsi.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## H. Keystore, pemulihan paksa, dan keamanan

- [ ] Tutup paksa (force stop) lalu buka kembali: draf masih dapat dipulihkan atau status pemulihan jelas.
- [ ] Reboot perangkat: data dan checkpoint tetap ada, draf tidak bocor ke backup.
- [ ] Hapus data lokal: draf dan checkpoint terhapus.
- [ ] APK dengan signer berbeda ditolak saat instalasi/upgrade.
- [ ] Updater tetap diblokir pada build debug dan tidak memasang APK tanpa metadata resmi yang valid.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## Lampiran — uji perangkat V1.2.1 Smart Minimalist Edition (24 Des 2026, dari mandat chat)

Ditemukan oleh pemilik: Full Auto Send V1.2 bekerja di HP (deklarasi pemilik; output tidak direkam). Butir buta untuk V1.2.1:

- [ ] Instal V1.2.1 di atas V1.2 (versionCode 6 → 7) tanpa uninstall; verifikasi draf, nomor, jeda, checkpoint, daftar, dan checkpoint pengiriman tetap ada.
- [ ] Tampilan halaman utama: judul, versi V1.2.1, ikon Smart Update, gear pengaturan, pilihan WA/WA Business, nomor, pemilih kontak, kolom tempel, penghitung pesan, tombol hapus, jeda 1/2/3/5, Full Auto Send, kontrol mengambang, Mulai, Pesan Gagal, footer UN dev · XionManSit kecil kiri bawah.
- [ ] Mulai langsung menuju WhatsApp; halaman utama tidak tampil; panel floating di atas WhatsApp hanya Play/Pause, Move, Progres, X.
- [ ] Play lanjut dari checkpoint terakhir tanpa membuka halaman utama; Pause menjeda tanpa pindah aplikasi; Move menggeser tanpa menutupi kontrol WhatsApp; Progres menampilkan diproses/total; X menghentikan + menyimpan checkpoint + menutup panel.
- [ ] Sesi tidak valid (layar terkunci/persetujuan dicabut) → otomatisasi berhenti dengan konfirmasi yang diperlukan.
- [ ] Kirim ulang pesan gagal (konfirmasi) membuka draf; pesan tidak pasti tidak diulang otomatis; pesan yang berhasil tidak diulang.
- [ ] Smart Completion: ringkasan berhasil/gagal/tidak pasti/tersisa, notifikasi sesuai izin, tanpa memaksa membuka halaman utama saat pengguna di WhatsApp.
- [ ] Hapus Data Lokal: konfirmasi, dinonaktifkan saat antrean aktif, tidak menghapus akun WhatsApp/kontak/percakapan atau data aplikasi lain; penanganan signing identitas tetap.
- [ ] Smart Update: deteksi rilis berikutnya, verifikasi SHA-256/ukuran/package/versionCode/sertifikat, tidak memasang saat antrean aktif, data pengguna dipertahankan pada update kompatibel.
- [ ] Android Lint lulus, build APK kandidat, dan keamanan signing (passphrase keystore tidak pernah keluar).
- [ ] Metrik prestasi (RAM/CPU/baterai/APK size) bila diinginkan pemilik.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## I. Gerbang rilis

- [x] WA-03 **PASS** (deklarasi pemilik 24 Des 2026 + verifikasi checksum ciphertext independen oleh agen); WA-04 ditutup dengan **keputusan eksplisit pemilik** 24 Des 2026 tanpa uji manual HP — butir checklist tetap NOT RUN, risiko ditanggung pemilik.
- [x] Metadata update (`update.json`, `SHA256SUMS`) dihasilkan dari APK resmi terverifikasi oleh workflow `official-release.yml`.
- [x] Uji updater end-to-end dua rilis stabil: ditunda dengan keputusan pemilik 24 Des 2026 (rilis pertama; updater memvalidasi SHA-256, ukuran, package, versionCode, min SDK, dan sertifikat APK).
- [x] Persetujuan akhir pemilik diberikan 24 Des 2026 (sesi chat): tag `v1.2.0`, GitHub Release, dan publikasi APK resmi disetujui.

Hasil: **PASS sesuai keputusan eksplisit pemilik 24 Des 2026**; rilis dijalankan melalui workflow `official-release.yml` dengan keystore Environment Secrets.

Gerbang di atas ditutup dengan bukti atau **keputusan eksplisit pemilik** (keputusan 24 Des 2026). Rilis dan perubahan signing key memerlukan persetujuan pemilik.
