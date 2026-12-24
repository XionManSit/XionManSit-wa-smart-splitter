# NEXT — V1.2.2

## Selesai (24 Des 2026, sesi 02 + Smart APK Protection V1)
Mandat V1.2.2 Smart Minimalist Edition **dan** mandat tambahan Smart APK Protection V1 selesai: implementasi, uji host (326 PASS), CI debug+protection (run `51489025796`), upload kandidat resmi berproteksi ke repo privat (run `51489302188`), dokumen diperbarui. Status: READY FOR OWNER TEST.

## Tersisa untuk pemilik (bukan pekerjaan agen)
1. Uji HP/screenshot: pasang `xms-v121-private/v1.2.2/XMS-WA-Smart-V1.2.2.apk` (SHA-256 `f84379…e4f12`, 70752 byte) — uji tampilan, floating, recovery gagal, upgrade V1.2.1 → V1.2.2 tanpa uninstall (versionCode 7→8, signer sama), retensi data lokal (format draf lama kompatibel), enkripsi Keystore nyata (alias `xms-wa-smart-draft-v1`), SignatureGuard di perangkat.
2. Verifikasi signer di HP (`apksigner`, fingerprint `766938cd…c3bd`), lalu keputusan rilis publik & aktivasi Smart Update V1.2.2.
3. Jika ingin kandidat baru: dispatch ulang workflow "Upload V1.2.2 to private repo" **dari main** (branch kandidat ditolak environment `official-signing`).

## Kendala terbuka
- Screenshot & uji perangkat NOT RUN (butuh perangkat/emulator + persetujuan penerima).
- Token private repo aktif (PAT fine-grained 93 char); jangan pakai token yang dicabut/kedaluwarsa.