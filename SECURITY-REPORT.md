# Laporan keamanan V1.2

**Status release BLOCKED.** Fingerprint release resmi belum tersedia pada sesi ini. Sertifikat debug hanya berlaku sebagai tanda tangan artifact pengujian.

- Identitas dan tujuan chat berasal dari OfficialIdentity.java. URL kontak tanpa parameter teks. Metadata update tidak dapat mengubah identitas.
- Kunci AES-GCM dibuat per pemasangan di Android Keystore. Draf tersimpan di file privat yang diganti secara atomik dan tidak ikut backup. Uji Keystore dan pemulihan paksa pada HP masih diperlukan.
- Checkpoint ditulis sebelum membuka WhatsApp. Draf tertunda dikaitkan dengan ID antrean dan indeks item. Pemulihan dijeda. Click to Chat tidak memiliki receipt resmi sehingga konfirmasi pengguna tidak menjamin pengiriman tepat satu kali.
- Update membatasi metadata ke repositori resmi, aset dengan nama pasti, host pengalihan HTTPS GitHub yang diizinkan, batas ukuran dan versi naik. Validasi installer mengikat SHA-256, package ID, VersionCode, versionName, min SDK dan signer. Pemeriksaan tetap diblokir di debug atau jika signer resmi belum terverifikasi. Android meminta persetujuan pemasangan.
- Guard memakai API signer yang sesuai untuk Android 8 hingga 16. Release tanpa pin yang sah membatasi antrean dan updater. Pemeriksaan lokal serta R8 dapat dimodifikasi pada APK yang dibongkar. Pengujian APK dengan signer keliru dan false positive pada APK resmi masih memerlukan HP dan kunci yang sesuai.
- Release unsigned lolos build R8 dan resource shrinking. Mapping tetap di direktori build. Workflow debug tidak meminta atau memublikasikan keystore release.
- Overlay memakai SYSTEM_ALERT_WINDOW dengan persetujuan Android serta pilihan pengguna. Tidak ada Accessibility Service, pemantauan aplikasi lain, atau injeksi input. Selama handoff, antrean dijeda karena percakapan tidak bisa diverifikasi. Play mengembalikan pengguna ke Splitter. Panel di area atas, tidak tampil pada layar terkunci saat pemeriksaan, dan kedaluwarsa setelah maksimal 45 detik. Tanpa izin, kontrol dalam aplikasi tetap tersedia. Verifikasi peletakan terhadap UI WhatsApp dan perilaku dialog sistem masih menunggu perangkat fisik.

Pemilik perlu menyediakan fingerprint sertifikat publik SHA-256 dan menentukan jalur signing resmi. Jangan kirim private key, password, atau token melalui chat, repo, laporan atau ZIP. Generator metadata memerlukan APK yang sudah ditandatangani. Uji update serta retensi data memakai dua APK resmi yang kompatibel.


Pemeriksaan pasangan APK menolak signer yang berbeda. Streaming update memeriksa ukuran, SHA-256 dan pembatalan melalui helper yang sama dengan runtime. Uji fixture tidak mengizinkan pemasangan otomatis dan tidak mengganti pin resmi. Pemeriksaan signing resmi belum dapat dilanjutkan sampai pemilik memilih key resmi lama atau menyetujui pembuatan key baru. [Panduan signing](SIGNING.md)

Pasangan APK dari GitHub Actions telah diunduh ulang. Kedua APK cocok dengan SHA256SUMS dan signer debug yang sama. APK dengan signer debug lain ditolak pada validator pasangan lokal. Workflow resmi tersedia, tetapi key resmi belum dibuat di perangkat pemilik dan fingerprint belum diterima. Persetujuan pembuatan sudah diberikan. Validasi serta pemasangan melalui updater di perangkat masih NOT RUN.


- Overlay dibersihkan segera pada ACTION_SCREEN_OFF. Kontrol menolak sentuhan dari jendela yang tertutup oleh overlay lain. Dialog izin overlay, dialog update, dan dialog keamanan meminta Android 12+ menyembunyikan overlay tambahan. Pengujian sistem pada HP masih diperlukan, khususnya perilaku ROM Android 8–11.
- Workflow signing hanya manual dari main oleh akun XionManSit. Pengunggahan resmi dari repo publik dibatasi ke pasangan APK dalam ZIP terenkripsi AES-256 melalui GPG. Tidak ada keystore, APK resmi plaintext, password atau private key yang diunggah. Jalur produksi menolak debug dan memverifikasi pin signer.
- WhatsApp biasa dan aplikasi WhatsApp Business menggunakan Click to Chat yang memerlukan tindakan Kirim dari pengguna. Meta Cloud API memakai akun WhatsApp Business Platform dan tidak mencakup akun pribadi. Pesan layanan dalam jendela dukungan memiliki syarat tertentu, sedangkan pesan template atau penggunaan di luar jendela bisa berbiaya. Belum tersedia jalur yang memenuhi sekaligus kedua aplikasi, otomasi penuh, persetujuan penerima, verifikasi tujuan dan jaminan Rp0. Mode manual tetap aktif.

Validasi lokal dengan key fixture terpisah membuktikan skrip dapat menandatangani kedua release uji yang berpin sama, menolak pin keliru sebelum signing, membaca checksum APK yang dihasilkan, dan mengembalikan byte ZIP identik setelah dekripsi. Key dan APK fixture dibersihkan. Ini tidak memberi bukti signing resmi pemilik.

Koneksi GitHub dapat membaca source dan menyimpan commit, tetapi pembuatan Environment official-signing ditolak dengan HTTP 403. Pemilik perlu membentuk environment dari akun admin. APK developer-contact tetap mengarah ke https://wa.me/6285815190050. Tidak ada perubahan identitas.

Verifikasi ulang artifact kandidat versionCode 6 membuktikan SHA-256 dan tanda tangan kedua APK debug. Satu byte DEX diubah pada salinan pengujian, lalu apksigner menolak salinan tersebut karena digest mismatch. APK asli tetap valid. Ini adalah bukti host; perilaku Signature Guard dan installer pada HP masih NOT RUN.
