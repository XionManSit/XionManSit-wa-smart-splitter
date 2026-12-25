# NEXT — Smart Universal Update System V1

## Selesai (25 Des 2026 — V1.2.4)
Sistem universal permanen aktif di `main`. V1.2.3 SUCCESS (`51580191777`, SHA `f747dac7…b7`); V1.2.4 bump candidate SUCCESS (`51708668873`, SHA `e4985814…5f9d`, pair v9→v10), diunggah/terverifikasi di `v1.2.4/`.

## Cara pakai untuk versi berikutnya (sekali konfigurasi)
1. Buat branch kandidat baru dengan source + versionCode/versionName di `app/build.gradle`.
2. Dispatch "Upload XMS Smart candidate (universal)" di `main` dengan `candidate_ref` = commit kandidat yang ditinjau/disetujui, `baseline_ref` = tag resmi terakhir (mis. `v1.2.2`), `dry_run=false`.
3. Workflow otomatis build (tanpa secrets) → sign/upload (terlindungi) → verifikasi → upload ke `v{versionName}/` repo privat.

## Kendala / catatan
- Uji HP fisik NOT RUN (tanpa perangkat). Tidak ada rilis resmi; Smart Update produksi tidak diubah; main tidak menerima source kandidat.
- Environment `official-signing` hanya izinkan `main` (policy existing) — dispatch selalu dari `main`.
