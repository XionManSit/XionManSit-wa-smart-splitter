# XMS WA Smart V1.2 — pusat mandat pemilik

Baseline mandat 6fc5875. Instruksi langsung pemilik 24 Des 2026 ("aktifkan full auto send lalu kerjakan sampai selesai") mengubah WA-10 dari BLOCKED menjadi tugas aktif opt-in. Baca file ini sebelum mengambil pekerjaan. Sinkronkan HEAD, cek checkpoint dan hindari konflik writer. Jangan ulang PASS tanpa alasan regresi.

| ID | Mandat | Status |
|---|---|---|
| WA-01 | Accessibility Service opsional untuk navigasi dan kontrol aplikasi, izin eksplisit pengguna, integrasi floating Play/Pause/Stop | PASS CI (commit `36ac81b`, run `51440984268`; uji manual HP NOT RUN) |
| WA-02 | Uji lokal perubahan aksesibilitas dan simpan checkpoint | PASS CI (run `51440984268`; run `51443774212` untuk Full Auto Send; Termux tanpa `javac`) |
| WA-03 | Verifikasi ZIP resmi dan fingerprint oleh pemilik | PASS (deklarasi pemilik 24 Des 2026 di perangkatnya; unduhan artifact dan checksum ciphertext diverifikasi independen oleh agen; detail di MANUAL-DEVICE-TEST.md bagian A) |
| WA-04 | Uji manual HP: instalasi, overlay, izin dicabut, layar mati, dialog keamanan, checkpoint, retensi draf, upgrade | PENDING DEVICE |
| WA-05 | Metadata update dan validasi updater resmi | PENDING |
| WA-06 | Rilis stabil setelah validasi dan persetujuan pemilik | BLOCKED |
| WA-07 | Signing resmi pasangan APK lama | PASS (run 51345984570) |
| WA-08 | Cloud API dan sandbox | REMOVED |
| WA-09 | Koneksi ADB wajib | REMOVED |
| WA-10 | Full Auto Send opt-in tanpa konfirmasi per pesan (instruksi pemilik 24 Des 2026) | PASS CI (commit `7681eb3`, run `51443774212`: 74 Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, lintDebug, assembleDebug, pasangan APK debug v5→v6; uji manual HP NOT RUN) |

Aturan: target Rp0; tanpa Cloud API; tanpa kewajiban ADB; pengujian HP manual. Full Auto Send hanya aktif setelah opt-in eksplisit untuk aksesibilitas dan Full Auto Send, memeriksa kolom draf dan tombol Kirim untuk teks yang cocok persis, menekan Kirim satu kali, dan berhenti saat layar terkunci, antrean dijeda atau dihentikan, atau batas waktu habis. Jangan membaca percakapan di luar pemeriksaan draf, mengambil data sensitif, atau menyimpan isi percakapan. Mode manual tetap bawaan. Pertahankan 107 PASS historis, jangan mengklaim tes baru lulus tanpa bukti. Resume unduhan parsial belum didukung dan bukan mandat aktif. Jangan mengubah signing key, menjalankan workflow berbayar atau merilis tanpa persetujuan. Laporkan commit, checkpoint dan status aktual; jangan mengklaim agen aktif tanpa ACK. WA-01 dan WA-02 (navigasi) sudah selesai; agen berikutnya harus memeriksa konflik writer dan mandat sebelum mengambil tugas terbuka.
