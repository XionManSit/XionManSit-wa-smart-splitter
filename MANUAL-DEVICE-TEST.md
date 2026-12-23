# Checklist uji manual perangkat — XMS WA Smart V1.2

Dokumen ini untuk gerbang **WA-03** dan **WA-04**. Semua butir di bawah berstatus **NOT RUN** sampai pemilik mengisi hasil dengan perangkat nyata. Jangan menandai lulus berdasarkan build CI atau tes host. Jangan gunakan percakapan atau nomor pribadi; gunakan nomor uji yang penerimanya sudah setuju atau data sintetis.

## A. Verifikasi arsip resmi (WA-03, dilakukan pemilik)

Arsip terenkripsi tidak boleh didekripsi di sesi chat. Passphrase hanya dipegang pemilik.

- [ ] Unduh artifact `xms-wa-owner-test-pair-encrypted` (ID `17669480869`) sebelum 30 Desember 2026.
- [ ] Jalankan `sha256sum -c SHA256SUMS.encrypted`; hasil harus OK dan ciphertext cocok dengan `adba485636f95f4c9f43d19ab9b6d8e05c5848372399819250df3db9c11b015c`.
- [ ] Dekripsi secara privat dengan `gpg` menjadi `xms-wa-owner-test-pair.zip`.
- [ ] Ekstrak ZIP, lalu jalankan `sha256sum -c SHA256SUMS`.
- [ ] Jalankan `apksigner verify --print-certs` untuk kedua APK dan pastikan fingerprint sertifikat sama dengan `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`.
- [ ] Periksa package `io.github.wasmartsplitter` dan versionCode `5` → `6`.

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
- [ ] Progres yang ditampilkan sesuai konfirmasi pengguna, bukan klaim pengiriman otomatis.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## E. Handoff WhatsApp dan WhatsApp Business

- [ ] Handoff ke `com.whatsapp` membuka draf dengan nomor dan isi yang benar.
- [ ] Handoff ke `com.whatsapp.w4b` membuka draf dengan nomor dan isi yang benar.
- [ ] Selama handoff antrean dijeda; panel tersedia maksimal 45 detik lalu kedaluwarsa.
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
- [ ] Centang opsi **Navigasi aksesibilitas (opsional)** lalu aktifkan `XMS WA Smart Navigation` di pengaturan Android.
- [ ] Di WhatsApp, tombol **Kembali** pada panel memanggil aksi Kembali Android dan mengembalikan ke Splitter setelah pengguna menekan **Kirim** sendiri.
- [ ] Di luar WhatsApp atau saat layar terkunci, tombol tidak melakukan aksi.
- [ ] Cooldown 750 ms mencegah aksi berulang.
- [ ] Cabut/matikan layanan di pengaturan Android: tombol tidak berfungsi, aplikasi tidak crash.
- [ ] Pastikan layanan tidak membaca percakapan, tidak mengambil data sensitif, dan tidak menekan **Kirim** otomatis.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## H. Keystore, pemulihan paksa, dan keamanan

- [ ] Tutup paksa (force stop) lalu buka kembali: draf masih dapat dipulihkan atau status pemulihan jelas.
- [ ] Reboot perangkat: data dan checkpoint tetap ada, draf tidak bocor ke backup.
- [ ] Hapus data lokal: draf dan checkpoint terhapus.
- [ ] APK dengan signer berbeda ditolak saat instalasi/upgrade.
- [ ] Updater tetap diblokir pada build debug dan tidak memasang APK tanpa metadata resmi yang valid.

Hasil: `NOT RUN` / `PASS` / `FAIL` — catatan:

## I. Gerbang rilis

- [ ] WA-03 dan WA-04 selesai dengan bukti.
- [ ] Metadata update (`update.json`, `SHA256SUMS`) dihasilkan dari APK resmi terverifikasi.
- [ ] Uji updater end-to-end dengan dua rilis stabil yang disetujui.
- [ ] Persetujuan akhir pemilik sebelum tag `v1.2.0`, GitHub Release, dan publikasi APK resmi.

Jangan membuat rilis atau mengubah signing key sebelum seluruh gerbang di atas lulus dan pemilik menyetujui.
