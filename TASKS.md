# XMS WA Smart V1.2 — pusat mandat pemilik

Baseline mandat 6fc5875. Baca file ini sebelum mengambil pekerjaan. Sinkronkan HEAD, cek checkpoint dan hindari konflik writer. Jangan ulang PASS tanpa alasan regresi.

| ID | Mandat | Status |
|---|---|---|
| WA-01 | Accessibility Service opsional untuk navigasi dan kontrol aplikasi, izin eksplisit pengguna, integrasi floating Play/Pause/Stop | PASS CI (commit `36ac81b`, run `51440984268`; uji manual HP NOT RUN) |
| WA-02 | Uji lokal perubahan aksesibilitas dan simpan checkpoint | PASS CI (run `51440984268`; checkpoint `071ed56`; Termux tanpa `javac`) |
| WA-03 | Verifikasi ZIP resmi dan fingerprint oleh pemilik | PENDING OWNER |
| WA-04 | Uji manual HP: instalasi, overlay, izin dicabut, layar mati, dialog keamanan, checkpoint, retensi draf, upgrade | PENDING DEVICE |
| WA-05 | Metadata update dan validasi updater resmi | PENDING |
| WA-06 | Rilis stabil setelah validasi dan persetujuan pemilik | BLOCKED |
| WA-07 | Signing resmi pasangan APK lama | PASS (run 51345984570) |
| WA-08 | Cloud API dan sandbox | REMOVED |
| WA-09 | Koneksi ADB wajib | REMOVED |
| WA-10 | Otomatisasi antrean dengan persetujuan pengguna, konfirmasi setiap pengiriman, pembatasan pengiriman dan Pause/Stop | READY |

Aturan: target Rp0; tanpa Cloud API; tanpa kewajiban ADB; pengujian HP manual. Pengguna tetap mengonfirmasi dan melakukan pengiriman. Jangan membaca percakapan, mengambil data sensitif, atau menekan Kirim otomatis. Pertahankan 107 PASS historis, jangan mengklaim tes baru lulus tanpa bukti. Resume unduhan parsial belum didukung dan bukan mandat aktif. Jangan mengubah signing key, menjalankan workflow berbayar atau merilis tanpa persetujuan. Laporkan commit, checkpoint dan status aktual; jangan mengklaim agen aktif tanpa ACK. WA-01 dan WA-02 sudah selesai; agen berikutnya harus memeriksa konflik writer dan mandat sebelum mengambil tugas terbuka.

Keputusan pemilik terbaru: aktifkan WA-10 dalam cakupan otomatisasi aman di atas. Tanpa Cloud API, tanpa kewajiban ADB. Pengiriman massal tanpa konfirmasi tetap di luar cakupan. Jangan menekan Kirim otomatis. Pertahankan PASS sebelumnya dan laporkan checkpoint.
