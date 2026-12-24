# NEXT — XMS Smart V1.2.3

## Selesai (24 Des 2026)
Mandat V1.2.3 selesai di `candidate/v1.2.3`: label XMS Smart, ikon X emas, indikator aktif centang, bubble 48 dp dengan drag bebas, jeda 1/2/3, versi 9/1.2.3. Uji host 363 PASS; CI PASS run `51563050688` (`d8daf73`). Main tidak diubah; V1.2.2 resmi utuh.

## Tersisa (pemilik)
1. **Unblock kandidat bertanda pemilik**: `private-upload-v123.yml` (pair v8→v9, nama `XMS-Smart-V1.2.3.apk`) hanya bisa dispatch dari branch default. Setujui penambahan workflow ke `main` (satu file workflow, tanpa sentuhan kode), atau dispatch sendiri setelah menambahkannya.
2. Uji HP fisik: pasang APK kandidat, cek tampilan Ultra Minimalist, indikator aktif, drag/tap bubble + posisi tersimpan, pause/resume/X nyata, auto-hide setelah selesai, upgrade V1.2.2 → 1.2.3 tanpa hilang data.
3. Keputusan rilis resmi v1.2.3 (butuh persetujuan terpisah).

## Kendala terbuka
- Dispatch upload dari branch kandidat ditolak (workflow tidak terdaftar di branch default; environment `official-signing` membatasi ke main — riwayat `51484946015`).
- Uji perangkat NOT RUN di lingkungan agen.
