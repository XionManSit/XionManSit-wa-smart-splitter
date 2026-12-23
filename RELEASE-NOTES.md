# XMS WA Smart V1.2

Tag rilis `v1.2.0`, APK resmi `XMS-WA-Smart-V1.2.apk` (versionCode 6, min SDK 26). Diterbitkan lewat workflow resmi dengan fingerprint sertifikat publik pemilik `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`.

## Fitur

- Pemecah pesan WhatsApp / WhatsApp Business dengan normalisasi nomor Indonesia (08…, 62…, +62…) dan pemilih kontak Android.
- Tempel teks sekali; baris kosong dilewati, pesan identik tetap item terpisah; nomor baris tidak ikut terkirim.
- Jeda antar draf 1/2/3/5 detik, antrean dengan Play/Pause/Stop, checkpoint, dan progres terkonfirmasi.
- Kontrol mengambang (overlay) dengan izin eksplisit pengguna; panel tidak tampil di layar kunci.
- Draf dan checkpoint terenkripsi AES-GCM di penyimpanan privat tanpa backup.
- Accessibility Service opsional untuk tombol Kembali navigasi dari panel.
- **Full Auto Send opt-in eksplisit** (default mati, dialog persetujuan terpisah): layanan membuka draf via Click to Chat, memverifikasi teks draf **cocok persis**, menekan Kirim **satu kali**, dan berhenti aman saat layar terkunci, teks berbeda, batas waktu habis, atau antrean dijeda/dihentikan. Tidak membaca atau menyimpan percakapan. Mode manual tetap bawaan dan menjadi fallback.
- Tanpa Cloud API, tanpa biaya Meta, tanpa ADB.
- Updater memvalidasi SHA-256, ukuran, package, versionCode, min SDK, dan sertifikat APK dari GitHub Releases.

## Validasi

- CI lulus pada commit `7681eb3`, run `51443774212`: 74 pemeriksaan Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, `lintDebug`, `assembleDebug`, pasangan APK debug v5→v6.
- Verifikasi arsip resmi (WA-03) dideklarasikan selesai pemilik 24 Des 2026; checksum ciphertext terverifikasi independen (OK).
- Uji manual HP (WA-04) ditutup dengan **keputusan eksplisit pemilik** 24 Des 2026 tanpa pengujian perangkat; risiko ditanggung pemilik.

Pengiriman manual melalui Click to Chat tetap tersedia sebagai fallback utama.