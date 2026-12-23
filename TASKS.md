# XMS WA Smart V1.2 — pusat mandat pemilik

Baseline mandat 6fc5875. Instruksi langsung pemilik 24 Des 2026 ("aktifkan full auto send lalu kerjakan sampai selesai") mengubah WA-10 dari BLOCKED menjadi tugas aktif opt-in. Baca file ini sebelum mengambil pekerjaan. Sinkronkan HEAD, cek checkpoint dan hindari konflik writer. Jangan ulang PASS tanpa alasan regresi.

| ID | Mandat | Status |
|---|---|---|
| WA-01 | Accessibility Service opsional untuk navigasi dan kontrol aplikasi, izin eksplisit pengguna, integrasi floating Play/Pause/Stop | PASS CI (commit `36ac81b`, run `51440984268`; uji manual HP NOT RUN) |
| WA-02 | Uji lokal perubahan aksesibilitas dan simpan checkpoint | PASS CI (run `51440984268`; run `51443774212` untuk Full Auto Send; Termux tanpa `javac`) |
| WA-03 | Verifikasi ZIP resmi dan fingerprint oleh pemilik | PASS (deklarasi pemilik 24 Des 2026 di perangkatnya; unduhan artifact dan checksum ciphertext diverifikasi independen oleh agen; detail di MANUAL-DEVICE-TEST.md bagian A) |
| WA-04 | Uji manual HP: instalasi, overlay, izin dicabut, layar mati, dialog keamanan, checkpoint, retensi draf, upgrade | DITUTUP KEPUTUSAN PEMILIK 24 Des 2026 (sesi chat): rilis dilanjutkan tanpa uji manual HP; butir checklist tetap NOT RUN; risiko ditanggung pemilik |
| WA-05 | Metadata update dan validasi updater resmi | PASS (run `51450421536`: `update.json` + `SHA256SUMS` dibuat dari APK resmi oleh `release-metadata.py`; diverifikasi independen oleh agen 24 Des 2026: SHA-256 `11bad194…d4062`, ukuran 66600, URL aset, dan pin sertifikat di DEX cocok) |
| WA-06 | Rilis stabil setelah validasi dan persetujuan pemilik | **TERBIT**: tag `v1.2.0` + GitHub Release "XMS WA Smart V1.2" via run `51450421536`; APK resmi `XMS-WA-Smart-V1.2.apk` (versionCode 6) terverifikasi end-to-end |
| WA-07 | Signing resmi pasangan APK lama | PASS (run 51345984570) |
| WA-08 | Cloud API dan sandbox | REMOVED |
| WA-09 | Koneksi ADB wajib | REMOVED |
| WA-10 | Full Auto Send opt-in tanpa konfirmasi per pesan (instruksi pemilik 24 Des 2026) | PASS CI (commit `7681eb3`, run `51443774212`: 74 Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, lintDebug, assembleDebug, pasangan APK debug v5→v6; uji manual HP NOT RUN) |

Keputusan pemilik 24 Des 2026 (sesi chat): blok **Aturan** yang sebelumnya tercatat di sini **ditarik**. Teks aturan lama tetap tersedia pada riwayat git (commit sebelum `penarikan ini`). Instruksi langsung pemilik terkini berlaku sebagai mandat. Perilaku aplikasi tidak berubah karena penarikan ini.
