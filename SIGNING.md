# Signing resmi milik XionManSit

Status **BLOCKED**. Belum ada rilis stabil di repositori dan APK yang terverifikasi sejauh ini adalah debug. Akses GitHub yang tersedia tidak dapat membaca daftar secret (HTTP 403). Keberadaan key resmi di perangkat atau penyimpanan pemilik belum dapat diverifikasi. Key baru belum dibuat.

## Jika pemilik sudah memiliki key

Gunakan key yang sama dengan APK resmi sebelumnya. Periksa APK resmi menggunakan Android Build Tools:

```sh
apksigner verify --verbose --print-certs APK-RESMI.apk
```

Cocokkan **Signer #1 certificate SHA-256 digest** dengan catatan pemilik. Fingerprint sertifikat publik bisa dicatat. Simpan file keystore, alias, dan password di jalur signing privat. Jangan masukkan key atau password ke source, log, artifact, atau chat.

## Jika key belum pernah dibuat

Pemilik perlu lebih dahulu menyetujui pembuatan serta penyimpanan key baru dan konsekuensi terhadap APK lama. APK dengan signer berbeda tidak dapat dipasang sebagai upgrade atas package yang sama. Setelah persetujuan, jalankan di mesin pemilik dengan jalur **di luar repo**:

```sh
keytool -genkeypair -v -storetype PKCS12 -keystore /lokasi-privat/xms-wa-smart-release.p12 \
  -alias xms-wa-smart-release -keyalg RSA -keysize 3072 -validity 10000
keytool -list -v -storetype PKCS12 -keystore /lokasi-privat/xms-wa-smart-release.p12 \
  -alias xms-wa-smart-release
```

Biarkan alat meminta password secara interaktif. Siapkan cadangan terenkripsi di bawah kontrol pemilik dan simpan password terpisah. Gunakan fingerprint publik SHA-256 tanpa titik dua untuk `-PxmsOfficialCertSha256=...`. Signing APK release dilakukan lewat jalur privat yang telah disetujui. Setelah signing, cocokkan fingerprint APK aktual melalui `apksigner verify --print-certs`, lalu jalankan generator metadata yang menolak APK debug.

Pasangan debug dalam satu artifact hanya untuk menguji kompatibilitas package/signature Android. Aplikasi debug tetap memblokir updater resmi. Pasangan dari run GitHub yang berbeda dapat memakai signer berbeda.
