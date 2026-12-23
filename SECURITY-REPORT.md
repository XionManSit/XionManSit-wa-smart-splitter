# Laporan keamanan V1.2

**Status release BLOCKED.** Fingerprint release resmi belum tersedia pada sesi ini. Sertifikat debug hanya berlaku sebagai tanda tangan artifact pengujian.

- Identitas dan tujuan chat berasal dari OfficialIdentity.java. URL kontak tanpa parameter teks. Metadata update tidak dapat mengubah identitas.
- Kunci AES-GCM dibuat per pemasangan di Android Keystore. Draf tersimpan di file privat yang diganti secara atomik dan tidak ikut backup. Uji Keystore dan pemulihan paksa pada HP masih diperlukan.
- Checkpoint ditulis sebelum membuka WhatsApp. Draf tertunda dikaitkan dengan ID antrean dan indeks item. Pemulihan dijeda. Click to Chat tidak memiliki receipt resmi sehingga konfirmasi pengguna tidak menjamin pengiriman tepat satu kali.
- Update membatasi metadata ke repositori resmi, aset dengan nama pasti, host pengalihan HTTPS GitHub yang diizinkan, batas ukuran dan versi naik. Validasi installer mengikat SHA-256, package ID, VersionCode, versionName, min SDK dan signer. Pemeriksaan tetap diblokir di debug atau jika signer resmi belum terverifikasi. Android meminta persetujuan pemasangan.
- Guard memakai API signer yang sesuai untuk Android 8 hingga 16. Release tanpa pin yang sah membatasi antrean dan updater. Pemeriksaan lokal serta R8 dapat dimodifikasi pada APK yang dibongkar. Pengujian APK dengan signer keliru dan false positive pada APK resmi masih memerlukan HP dan kunci yang sesuai.
- Release unsigned lolos build R8 dan resource shrinking. Mapping tetap di direktori build. Workflow debug tidak meminta atau memublikasikan keystore release.
- Tidak ada izin overlay atau Accessibility Service. Click to Chat tidak memberi status percakapan, foreground WhatsApp, atau receipt untuk menjalankan overlay yang menjaga target secara aman.

Pemilik perlu menyediakan fingerprint sertifikat publik SHA-256 dan menentukan jalur signing resmi. Jangan kirim private key, password, atau token melalui chat, repo, laporan atau ZIP. Generator metadata memerlukan APK yang sudah ditandatangani. Uji update serta retensi data memakai dua APK resmi yang kompatibel.
