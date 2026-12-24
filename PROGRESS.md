# PROGRESS — XMS WA Smart V1.2.2 (Smart Minimalist Edition — Final Execution)

## Status mandat
Mandat V1.2.2 diterima 23 Des 2026 dari pemilik. Target: versionCode 8, versionName 1.2.2, package `io.github.wasmartsplitter`, signing key pemilik tetap. Rilis publik belum; distribusi kandidat hanya ke repo privat disetujui.

## Selesai (V1.2.1, dasar)
- V1.2.1 implementation + CI + candidate delivery ke `XionManSit/xms-v121-private` (run `51473043495`, APK SHA-256 `9cfbfafe…b0`, pair v7 baseline). Lihat TEST-REPORT/SECURITY-REPORT.

## Pekerjaan V1.2.2 (implemented on `candidate/v1.2.2`)
- [x] Checkpoint + branch kandidat.
- [ ] versionCode 8 / versionName 1.2.2.
- [ ] UI: selector WA/WA Business dua tombol kecil; nomor kompak (+62 | nomor | ikon kontak); editor Minimize/Expand/Paste/hapus + penghitung; jeda kompak tanpa deskripsi; hapus kartu antrean & riwayat gagal dari UI.
- [ ] Recovery pesan gagal ke kolom teks (hanya FAILED, urutan asli, pertahankan nomor/jenis/jeda); jangan timpa draf baru; expand otomatis jika ada gagal; kosongkan draf jika semua berhasil; UNCERTAIN tidak di-requeue + pemberitahuan ringkas.
- [ ] Anti-duplicate: ID sesi+item unik (bukan isi teks); status internal memadai (Pending/Processing/Processed/Failed/Uncertain/Cancelled).
- [ ] Session recovery: checkpoint pada status penting; restore tanpa auto-send setelah restart/force stop.
- [ ] Smart Update dipertahankan (ikon header, validasi, tanpa distribusi resmi V1.2.2).
- [ ] Host test baru (FailureRecovery + anti-duplicate) + script/test.sh.
- [ ] CI build/lint di branch kandidat; pair v7→v8 (baseline V1.2.1).
- [ ] APK kandidat + SHA256SUMS di repo privat `xms-v121-private/v1.2.2/`; verifikasi independen.
- [ ] Dokumen akhir (TEST-REPORT/SECURITY-REPORT/CHANGELOG/PROGRESS/NEXT/RESUME).
- Screenshot perangkat & uji HP: NOT RUN (butuh perangkat/persetujuan penerima).

## Kendala
- Tanpa Android SDK/emulator di mesin agen: build/lint lewat GitHub Actions; screenshot & uji perangkat NOT RUN.
- Signing key tetap; jangan diganti. Rilis publik menunggu persetujuan pemilik.
