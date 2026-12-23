# Changelog

## V1.2 kandidat

- Identitas XMS WA Smart, layar dark-green, popup perdana dan footer XionManSit.
- Normalisasi nomor Indonesia, editor bernomor, hapus draf, deteksi aplikasi, jeda preset dan validasi Mulai.
- Draf dan checkpoint terenkripsi, pemulihan draf tak pasti, pemeriksaan jaringan/kunci layar sebelum membuka draf, dan notifikasi progres yang dikonfirmasi.
- Pemeriksa GitHub Releases, metadata dan SHA-256, validasi signer, installer Android interaktif, serta R8 release.
- Kontrol mengambang opt-in dengan Play/Pause, Move, X, progres konfirmasi dan handoff terbatas.
- Pasangan APK debug dengan signer yang sama per run: versionCode 4 → 5, lalu 5 → 6 untuk kandidat terkini. Pengujian streaming APK dan blokir signer berbeda.
- Full Auto Send tetap terblokir. Tidak ada release resmi.
- Prototipe sandbox WhatsApp Business Cloud API untuk nomor uji Meta tersedia terpisah di `sandbox/whatsapp-business/` (bukan bagian APK).

- Kandidat versionCode 6 menambah proteksi overlay saat layar terkunci, penyaring sentuhan tertutup, dialog terlindungi, dan workflow signing manual dengan artifact terenkripsi.
