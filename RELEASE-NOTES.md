# XMS WA Smart V1.2.2

Tag rilis `v1.2.2`, APK resmi `XMS-WA-Smart-V1.2.2.apk` (versionCode 8, min SDK 26).
Diterbitkan lewat workflow resmi dengan fingerprint sertifikat publik pemilik
`766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`.
Menggantikan kandidat V1.2.2 (tanpa tag) sebelumnya.

## Perubahan V1.2.2 (revisi 7 butir pemilik)

- **Halaman utama tidak lagi kosong.** Akar: `render()` menyembunyikan halaman
  saat ada antrean, termasuk setelah pemulihan checkpoint/rotasi/kembali dari
  settings. Sekarang halaman tampil di foreground (kecuali aplikasi di background),
  dengan statistik Total/Berhasil/Gagal dan status kesiapan.
- **Pop-Up pengaturan kecil** (190–220 dp) di bawah ikon roda gigi: Izin Floating,
  Izin Aksesibilitas (+ Full Auto Send opt-in), Jeda pesan, Notifikasi. Ada X dan
  ketuk luar untuk menutup; status izin direfresh saat kembali ke aplikasi dan
  tidak pernah menyesatkan. Tombol Hapus Data Lokal dihapus dari antarmuka
  (penyimpanan/checkpoint tetap berfungsi).
- **Pemilih tujuan segmented** satu baris `WhatsApp | WA Business` tanpa judul,
  indikator aktif, dikunci saat antrean aktif, dan memberi notifikasi bila
  aplikasi tujuan belum terpasang.
- **Nomor urut teks** dipindah ke logika murni (`LineNumbers`) yang menangani
  CRLF, baris kosong, dan baris wrap visual; nomor di gutter, tidak ikut
  disalin/kirim, dan dihitung ulang saat baris dihapus.
- **Pesan gagal** tetap kembali ke kolom teks (urutan asli, tanpa mengulang yang
  tidak pasti) tanpa halaman riwayat; checkpoint internal dipertahankan.
- Jalur **Smart Auto Update** dipertahankan (verifikasi SHA256/package/signer,
  tolak rusak/tidak sah, instalasi resmi, tolakan saat antrean aktif).

## Validasi

- 349 pemeriksaan host PASS (termasuk 23 tata letak, 12 nomor baris, 32 recovery,
  77 delivery, 74 Full Auto Send, 87 queue, 20 blocker, 22 aksesibilitas,
  14 enkripsi lokal).
- CI `Android Debug APK` PASS run `51505958657` (commit `9de13c4`): `lintDebug`,
  `assembleDebug`, pasangan v6→v8, dan job `protection` (mapping tidak dibundel,
  dekompilasi, tamper, resign).
- Uji fisik HP/emulator: **NOT RUN** (tanpa perangkat di lingkungan agen).
  Rilis ini disetujui pemilik; risiko perangkat ditanggung pemilik.
