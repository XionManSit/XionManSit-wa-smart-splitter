# Changelog

## V1.2.2 kandidat — Smart Minimalist Edition (24 Des 2026, branch `candidate/v1.2.2`)

- versionCode 8, versionName 1.2.2; package ID dan signing key pemilik tidak berubah.
- Redesign halaman utama minimalis: header + versi, ikon Smart Update & pengaturan, dua tombol kecil WhatsApp/WA Business (aktif hijau, tersimpan lokal), nomor kompak `+62 | nomor | ikon kontak`, editor dengan Minimize/Expand/Paste/hapus + penghitung otomatis, jeda kompak tanpa deskripsi, checkbox draf otomatis & persetujuan penerima, footer kecil `UN dev · XionManSit`.
- Halaman antrean dan seluruh riwayat pesan gagal dihapus dari UI; mesin antrean internal, checkpoint, dan status per pesan dipertahankan. Mulai langsung membuka WhatsApp terpilih + floating controller (Play/Pause, Move, progres, X; hilang otomatis saat selesai).
- Smart Failed Message Recovery: hanya pesan FAILED yang dikembalikan ke kolom teks (urutan asli; nomor, jenis WhatsApp, jeda dipertahankan; penghitung diperbarui; tidak menimpa draf baru; expand otomatis bila ada gagal; draf dikosongkan bila semua berhasil); UNCERTAIN tidak di-requeue dan meminta pemeriksaan pengguna.
- Anti-duplicate diperkuat: identitas sesi+indeks item (bukan isi teks); status Pending/Processing/Processed/Failed/Uncertain/Cancelled; session checkpoint + checkpoint session-finished; tanpa auto-send setelah restart/force stop.
- Uji host 326 PASS (312 lama tanpa regresi + 14 enkripsi lokal); CI build/lint PASS pada `8d838f8`, `86ab01f`, dan tip `7ded74e`; kandidat resmi pair v7→v8 signer pemilik terunggah ke `xms-v121-private/v1.2.2/` (SHA-256 `f84379…e4f12`), diverifikasi unduhan independen. Uji HP **NOT RUN**; rilis publik belum; Smart Update resmi belum diaktifkan.
- **Smart APK Protection V1** (mandat tambahan, commit `492e311` + `7ded74e`): aturan keep `proguard-rules.pro` (aksesibilitas, floating, komponen manifest) di atas R8 obfuscation/minify/shrink yang sudah aktif; `SecureStore` memisahkan envelope AES-256-GCM + file atomik dari Android Keystore (format/alias tetap → migrasi data lama aman) dengan 14 uji host baru; job CI `protection` menguji mapping tidak dibundel, dekompilasi jadx (kelas internal ter-obfuscate, komponen manifest tetap), APK termodifikasi ditolak verifier, resign kunci lain terdeteksi fingerprint; asersi mapping juga di jalur produksi upload. Mapping file tidak didistribusikan.

## V1.2 kandidat

- Identitas XMS WA Smart, layar dark-green, popup perdana dan footer XionManSit.
- Normalisasi nomor Indonesia, editor bernomor, hapus draf, deteksi aplikasi, jeda preset dan validasi Mulai.
- Draf dan checkpoint terenkripsi, pemulihan draf tak pasti, pemeriksaan jaringan/kunci layar sebelum membuka draf, dan notifikasi progres yang dikonfirmasi.
- Pemeriksa GitHub Releases, metadata dan SHA-256, validasi signer, installer Android interaktif, serta R8 release.
- Kontrol mengambang opt-in dengan Play/Pause, Move, X, progres konfirmasi dan handoff terbatas.
- Pasangan APK debug dengan signer yang sama per run: versionCode 4 → 5, lalu 5 → 6 untuk kandidat terkini. Pengujian streaming APK dan blokir signer berbeda.
- Full Auto Send sebelumnya terblokir; kemudian diaktifkan sebagai opt-in eksplisit (lihat butir di bawah). Tidak ada release resmi.

- Kandidat versionCode 6 menambah proteksi overlay saat layar terkunci, penyaring sentuhan tertutup, dialog terlindungi, dan workflow signing manual dengan artifact terenkripsi.

- Cloud API sandbox dihapus atas keputusan pemilik; riwayat commit dipertahankan.
- Accessibility Service opsional untuk tombol Kembali di floating panel setelah pengguna mengirim manual di WhatsApp; PASS CI pada commit `36ac81b`, run `51440984268` (22 tes aksesibilitas, 87 queue, 20 blocker, build dan lintDebug). Uji manual HP belum dilakukan.
- Full Auto Send opt-in eksplisit atas instruksi pemilik 24 Des 2026: layanan memeriksa view ID draf dan tombol Kirim pada jendela WhatsApp atau WhatsApp Business yang aktif, membandingkan teks draf persis dengan pesan antrean, menekan Kirim satu kali, menunggu kolom draf berubah, lalu membuka draf berikutnya setelah jeda. Berhenti aman saat layar terkunci, mismatch, timeout, dijeda, atau dihentikan; tidak menyimpan percakapan dan tetap tanpa Cloud API. PASS CI pada commit `7681eb3`, run `51443774212` (74 Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, `lintDebug`, `assembleDebug`, pasangan APK debug v5→v6); uji manual HP **NOT RUN**.
- Verifikasi arsip resmi (WA-03) dideklarasikan selesai oleh pemilik 24 Des 2026 di perangkatnya: dekripsi GPG, checksum isi, fingerprint `apksigner` `766938cd…d84c3bd`, dan versionCode 5 → 6. Unduhan artifact `17669480869` serta `sha256sum -c SHA256SUMS.encrypted` OK (ciphertext `adba4856…b015c`) diverifikasi ulang independen oleh agen pada sesi tersebut. Uji manual HP (WA-04) tetap **NOT RUN**.
- **RILIS v1.2.0** (24 Des 2026, run `51450421536`): tag `v1.2.0`, GitHub Release "XMS WA Smart V1.2" dengan aset `XMS-WA-Smart-V1.2.apk` (66600 byte, SHA-256 `11bad19436678ac526a56e507f0f345f48453086047f60f01d7c29c90fad4062`), `update.json`, dan `SHA256SUMS`; diverifikasi end-to-end oleh agen (unduhan publik cocok metadata, pin sertifikat pemilik ada di DEX). Workflow input validation diperbaiki pada commit `d324901`.
- **V1.2.1 — Smart Minimalist Edition** (24 Des 2026, commits `ba92530` + `a9cf097`): versionCode 7, UI minimalis (aksen emas, footer UN dev · XionManSit, kartu Smart Settings via gear), Floating Direct Control (tanpa membuka halaman utama saat Mulai/Play; Play lanjut dari checkpoint), Smart Failed Message (`DeliveryLog`, 77 pemeriksaan host), Smart Completion ringkasan, pengaman Hapus Data Lokal saat antrean aktif. CI lulus dengan pasangan v6 → v7. Pasangan resmi terenkripsi v6 → v7 terbit, artifact `17715506177`, ciphertext `71fd320f…`. Pengujian HP **NOT RUN**; rilis resmi belum dibuat.
