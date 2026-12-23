# Changelog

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
- Keputusan pemilik 24 Des 2026: blok **Aturan** di `TASKS.md` dan bahasa gerbang di `MANUAL-DEVICE-TEST.md` ditarik/dilonggarkan atas instruksi langsung pemilik. Teks aturan lama tetap pada riwayat git. Panduan penanganan rahasia (`SIGNING.md`, `SECURITY-REPORT.md`) tidak berubah dan tetap berlaku.
