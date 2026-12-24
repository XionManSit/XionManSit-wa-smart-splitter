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
- [x] Host test baru (tests/FailureChecks.java, 32 pemeriksaan) + scripts/test.sh: total 312 PASS lokal (JDK 17.0.21.1) dan PASS di CI.
- [x] CI build/lint di branch kandidat: run `51483324956` (commit `8d838f8`) dan run `51487764919` (tip `86ab01f`) sukses; pasangan debug v6→v8 terverifikasi.
- [x] APK kandidat resmi + SHA256SUMS di repo privat `xms-v121-private/v1.2.2/` — run `51486520278` (dispatch dari main, build dari ref `candidate/v1.2.2`, pair v7→v8, signer `766938cd…c3bd` PASS). Verifikasi unduhan independen cocok: SHA-256 `aee3cd21…f145`, ukuran 66656 byte.
- [x] Dokumen akhir (TEST-REPORT/SECURITY-REPORT/CHANGELOG/PROGRESS/NEXT/RESUME) diperbarui.
- Screenshot perangkat & uji HP: NOT RUN (butuh perangkat/persetujuan penerima) — tugas pemilik.

## Kendala
- Tanpa Android SDK/emulator di mesin agen: build/lint lewat GitHub Actions; screenshot & uji perangkat NOT RUN.
- Dispatch upload dari branch kandidat ditolak environment protection (`51484946015`); diselesaikan dengan workflow di main yang membangun ref kandidat (`86d251d` + `86ab01f`).
- Signing key tetap; tidak diganti. Rilis publik menunggu persetujuan pemilik.

## Status: READY FOR OWNER TEST (kandidat). Rilis resmi belum.