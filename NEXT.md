# NEXT — Smart Universal Update System V1

## Selesai (24 Des 2026)
Sistem universal permanen aktif di `main` (`universal-upload.yml` reusable + `upload-candidate.yml` orchestrator). Run penuh V1.2.3 SUCCESS (`51580191777`), SHA256 `f747dac7adaddeb17e218a2059c23a5f6b996073b5a80ba378f10155f7ea9fb7`, diunggah dan terverifikasi di repo privat `v1.2.3/`. Dry run SUCCESS. Dokumen dan checkpoint diperbarui.

## Cara pakai untuk versi berikutnya (sekali konfigurasi)
1. Buat branch kandidat baru dengan source + versionCode/versionName di `app/build.gradle`.
2. Dispatch "Upload XMS Smart candidate (universal)" di `main` dengan `candidate_ref` = commit kandidat yang ditinjau/disetujui, `baseline_ref` = tag resmi terakhir (mis. `v1.2.2`), `dry_run=false`.
3. Workflow otomatis build (tanpa secrets) → sign/upload (terlindungi) → verifikasi → upload ke `v{versionName}/` repo privat.

## Kendala / catatan
- Uji HP fisik NOT RUN (tanpa perangkat). Tidak ada rilis resmi; Smart Update produksi tidak diubah; main tidak menerima source kandidat.
- Environment `official-signing` hanya izinkan `main` (policy existing) — dispatch selalu dari `main`.
