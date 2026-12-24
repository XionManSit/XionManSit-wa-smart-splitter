# NEXT — V1.2.2

## Selesai (24 Des 2026, sesi 02)
Semua butir 1–8 NEXT sebelumnya selesai: implementasi, uji host (312 PASS), CI build/lint pada tip kandidat (run `51487764919`), upload kandidat resmi ke repo privat (run `51486520278`), dokumen diperbarui. Status: READY FOR OWNER TEST.

## Tersisa untuk pemilik (bukan pekerjaan agen)
1. Uji HP/screenshot: pasang `xms-v121-private/v1.2.2/XMS-WA-Smart-V1.2.2.apk` (SHA-256 `aee3cd21…f145`) — uji tampilan, floating, recovery gagal, upgrade V1.2.1 → V1.2.2 tanpa uninstall, retensi data lokal.
2. Verifikasi signer di HP (`apksigner`, fingerprint `766938cd…c3bd`), lalu keputusan rilis publik & aktivasi Smart Update V1.2.2.
3. Jika ingin kandidat baru: dispatch ulang workflow "Upload V1.2.2 to private repo" dari main (branch kandidat ditolak environment `official-signing`).

## Kendala terbuka
- Screenshot & uji perangkat NOT RUN (butuh perangkat/emulator + persetujuan penerima).
- Token private repo aktif (PAT fine-grained 93 char); jangan pakai token yang dicabut/kedaluwarsa.