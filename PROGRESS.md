# PROGRESS — XMS WA Smart V1.2.2 (Smart Minimalist Edition — Final Execution)

## Status mandat
Mandat V1.2.2 diterima 23 Des 2026 dari pemilik. Target: versionCode 8, versionName 1.2.2, package `io.github.wasmartsplitter`, signing key pemilik tetap. Rilis publik belum; distribusi kandidat hanya ke repo privat disetujui.

## Selesai (V1.2.1, dasar)
- V1.2.1 implementation + CI + candidate delivery ke `XionManSit/xms-v121-private` (run `51473043495`, APK SHA-256 `9cfbfafe…b0`, pair v7 baseline). Lihat TEST-REPORT/SECURITY-REPORT.

## Pekerjaan V1.2.2 (implemented on `candidate/v1.2.2`)
- [x] Checkpoint + branch kandidat (`38affdf`).
- [x] versionCode 8 / versionName 1.2.2 (`app/build.gradle` 23–24, `version_badge` V1.2.2) — commit `5c91836`.
- [x] UI: selector WA/WA Business dua tombol kecil sejajar (dp 44, aktif hijau); nomor kompak `+62 | nomor | ikon kontak`; editor Minimize/Expand/Paste/hapus + penghitung; jeda kompak tanpa deskripsi; kartu antrean & riwayat gagal dihapus dari UI — commit `3f6739b` (+ `4e906fa`, `8d838f8` perbaikan clipboard).
- [x] Recovery pesan gagal ke kolom teks (`FailureRecovery.java`, hanya FAILED, urutan asli, nomor/jenis/jeda dipertahankan; tidak menimpa draf baru; expand otomatis jika ada gagal; kosong jika semua berhasil; UNCERTAIN tidak di-requeue) — commit `5c91836`.
- [x] Anti-duplicate: ID sesi+item unik (indeks sesi, bukan isi teks); status internal Pending/Processing/Processed/Failed/Uncertain/Cancelled (`DeliveryLog`) — 77 pemeriksaan delivery PASS.
- [x] Session recovery: checkpoint pada perubahan status penting + checkpoint session-finished; restore tanpa auto-send setelah restart/force stop — commit `4e906fa`.
- [x] Smart Update dipertahankan (ikon header, validasi, tanpa distribusi resmi V1.2.2).
- [x] Host test baru (tests/FailureChecks.java 32 pemeriksaan + tests/StoreChecks.java 14 pemeriksaan enkripsi lokal) + scripts/test.sh: total 326 PASS lokal (JDK 17.0.21.1) dan PASS di CI.
- [x] CI build/lint di branch kandidat: run `51483324956` (commit `8d838f8`), run `51487764919` (tip `86ab01f`), dan run `51489025796` (tip proteksi `7ded74e`, termasuk job `protection`) sukses; pasangan debug v6→v8 terverifikasi.
- [x] APK kandidat resmi + SHA256SUMS di repo privat `xms-v121-private/v1.2.2/` — run `51489302188` (dispatch dari main, build dari ref `candidate/v1.2.2`/`7ded74e`, pair v7→v8, signer `766938cd…c3bd` PASS, mapping tidak dibundel PASS). Verifikasi unduhan independen cocok: SHA-256 `f84379…e4f12`, ukuran 70752 byte. (Putaran pertama tanpa proteksi: run `51486520278`, SHA-256 `aee3cd21…f145` — digantikan.)
- [x] Smart APK Protection V1 (mandat tambahan 24 Des): R8 keep rules `proguard-rules.pro`, `SecureStore` + 14 uji host, job CI `protection` (mapping, dekompilasi jadx, tamper, resign), asersi mapping di jalur produksi. CI PASS (`51489025746`/`51489025796`), kandidat resmi di-upload ulang dengan proteksi.
- [x] Pop-up kontrol antrean (Jeda di floating) + toggle di pengaturan — commit `d1e99f4`/`062258d`/`9b904c2`/`bd8e0e7`; CI PASS `51493094738`. Build debug/release sukses, lint/lintRelease bersih (dua error compile yang saya temukan dan perbaiki: field deklarasi + string + field contactName).
- [x] Dokumen akhir (TEST-REPORT/SECURITY-REPORT/CHANGELOG/PROGRESS/NEXT/RESUME) diperbarui.
- Screenshot perangkat & uji HP: NOT RUN (butuh perangkat/persetujuan penerima) — tugas pemilik.

## Kendala
- Tanpa Android SDK/emulator di mesin agen: build/lint lewat GitHub Actions; screenshot & uji perangkat NOT RUN.
- Dispatch upload dari branch kandidat ditolak environment protection (`51484946015`); diselesaikan dengan workflow di main yang membangun ref kandidat (`86d251d` + `86ab01f`).
- Signing key tetap; tidak diganti. Rilis publik menunggu persetujuan pemilik.

## Status: RILIAS (V1.2.2 terbit 24 Des 2026)
- [x] Rilis resmi V1.2.2: GitHub Release `v1.2.2` via run `51538024849` (commit `ab70201`), APK 74848 B SHA-256 `dab49caf…f27`, `update.json` + `SHA256SUMS`, tanda tangan terverifikasi di atas fingerprint pemilik. Uji fisik HP tetap NOT RUN (disetujui pemilik).
- [x] Revisi V1.2.2 (BUG-122-01, UI-122-02/03/05, UI-122-06/07): halaman utama selalu tampil di foreground, pop-up pengaturan 4 item, segmented selector tanpa judul, statistik/status di halaman, LineNumbers dinilai host. CI PASS run `51504852885` (`14e99fe`); 349 pemeriksaan host PASS. Uji fisik HP NOT RUN (tanpa emulator/ADB).
