# Changelog

## V1.2 kandidat

- Identitas XMS WA Smart, layar dark-green, popup perdana dan footer XionManSit.
- Normalisasi nomor Indonesia, editor bernomor, hapus draf, deteksi aplikasi, jeda preset dan validasi Mulai.
- Draf dan checkpoint terenkripsi, pemulihan draf tak pasti, pemeriksaan jaringan/kunci layar sebelum membuka draf, dan notifikasi progres yang dikonfirmasi.
- Pemeriksa GitHub Releases, metadata dan SHA-256, validasi signer, installer Android interaktif, serta R8 release.
- Kontrol mengambang opt-in dengan Play/Pause, Move, X, progres konfirmasi dan handoff terbatas.
- Pasangan APK debug dengan signer yang sama per run: versionCode 4 → 5, lalu 5 → 6 untuk kandidat terkini. Pengujian streaming APK dan blokir signer berbeda.
- Full Auto Send tetap terblokir. Tidak ada release resmi.

- Kandidat versionCode 6 menambah proteksi overlay saat layar terkunci, penyaring sentuhan tertutup, dialog terlindungi, dan workflow signing manual dengan artifact terenkripsi.

- Cloud API sandbox dihapus atas keputusan pemilik; riwayat commit dipertahankan.
- Accessibility Service opsional untuk tombol Kembali di floating panel setelah pengguna mengirim manual di WhatsApp; tanpa pembacaan percakapan, tanpa Kirim otomatis, dan uji manual HP belum dilakukan. PASS CI pada commit `36ac81b`, run `51440984268` (22 tes aksesibilitas, 87 queue, 20 blocker, build dan lintDebug).
