# NEXT — V1.2.2

1. Terapkan versionCode 8 / versionName 1.2.2 (app/build.gradle, strings version_badge).
2. Ubah MainActivity: selector dua tombol kecil; nomor kompak + ikon kontak; editor Minimize/Expand/Paste/hapus; jeda kompak; hapus kartu antrean & tombol riwayat gagal; tambah recovery otomatis ke kolom teks.
3. Tambah FailureRecovery.java (pure) + tests/FailureChecks.java; update scripts/test.sh.
4. Jalankan `bash scripts/test.sh` (host) dan perbaiki.
5. Commit + push `candidate/v1.2.2`; jalankan CI android-debug di branch (build/lint); perbaiki jika perlu.
6. Siapkan workflow one-off upload V1.2.2 (baseline V1.2.1 commit `18fcbd5` versionCode 7 → candidate versionCode 8) ke repo privat `xms-v121-private/v1.2.2/`; dispatch; verifikasi pair + upload + SHA256 independen.
7. Perbarui TEST-REPORT/SECURITY-REPORT/CHANGELOG/PROGRESS/NEXT/RESUME; commit/push.
8. Laporan akhir sesuai butir 21; status target READY FOR OWNER TEST; rilis publik belum.

## Kendala terbuka
- Screenshot & uji perangkat NOT RUN (butuh perangkat/emulator + persetujuan penerima).
- Token private repo: sudah berfungsi (PAT fine-grained 93 char); jangan pakai token yang dicabut/kedaluwarsa.
