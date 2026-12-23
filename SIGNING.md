# Signing resmi milik XionManSit

Pemilik mengonfirmasi belum ada signing key resmi dan menyetujui key baru di bawah kendalinya. Buat key di terminal privat milik pemilik. Workspace pengembangan bersama tidak dipakai untuk menyimpan private key resmi. Jangan kirim file keystore, password, atau private key melalui chat, source, log, atau artifact.

Status: key resmi sudah dibuat pemilik dan environment `official-signing` sudah terisi. Workflow **Owner Signing Validation Pair** run `51345984570` selesai sukses dan memverifikasi kedua APK uji terhadap fingerprint publik `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`. Panduan di bawah tetap berlaku untuk pencadangan, rotasi key, dan validasi ulang. Isi arsip terenkripsi belum diverifikasi pada sesi ini.

## 1. Buat key dan cadangan di perangkat pemilik

Dari Linux dengan JDK, OpenSSL, Git dan Bash, jalankan skrip secara interaktif. Gunakan direktori baru dan privat di luar semua repo.

```sh
bash scripts/init-owner-signing.sh /lokasi-privat/xms-wa-signing
```

Masukkan password PKCS12 unik dan kuat melalui prompt. Skrip membuat satu pasangan key XionManSit, sertifikat publik, fingerprint publik, checksum keystore dan passphrase terpisah untuk arsip CI. Simpan password dan passphrase dalam password manager pemilik. Simpan minimal satu cadangan offline terenkripsi untuk PKCS12 dan sertifikat, pada media yang dikendalikan pemilik. Verifikasi sadapan salinan dengan `sha256sum -c keystore.backup.sha256` dan uji akses key pada salinan cadangan dengan `keytool -list -keystore xms-wa-smart-release.p12`. Simpan kredensial terpisah dari tiap media cadangan. File `archive-passphrase.txt` tetap privat dan dapat dihapus setelah tersimpan di password manager dan didaftarkan ke environment.

## 2. Konfigurasi GitHub Environment

Dalam repo ini, buat Environment **official-signing**. Batasi deployment branch ke **main**. Workflow juga membatasi pemicu manual ke akun XionManSit pada main. GitHub Actions Secrets di bawah adalah metode pemasokan key; jangan commit keystore.

Dalam Environment tersebut buat variable publik **XMS_RELEASE_CERT_SHA256** dari satu baris `certificate.sha256`. Buat empat secret:

| Nama | Nilai |
| --- | --- |
| XMS_RELEASE_KEYSTORE_B64 | Base64 dari PKCS12 privat |
| XMS_RELEASE_STORE_PASSWORD | Password PKCS12 |
| XMS_RELEASE_KEY_PASSWORD | Password key, sama dengan store untuk PKCS12 baru |
| XMS_RELEASE_PAIR_PASSPHRASE | Hasil acak 32 byte, satu baris heksadesimal dari `archive-passphrase.txt` |

Di terminal pemilik yang telah login sebagai admin repo, dua file bisa dipipa tanpa menampilkan isinya:

```sh
REPO=XionManSit/XionManSit-wa-smart-splitter
KEY_DIR=/lokasi-privat/xms-wa-signing
base64 < "$KEY_DIR/xms-wa-smart-release.p12" | tr -d '\n' |
  gh secret set XMS_RELEASE_KEYSTORE_B64 --repo "$REPO" --env official-signing
gh secret set XMS_RELEASE_PAIR_PASSPHRASE --repo "$REPO" --env official-signing < "$KEY_DIR/archive-passphrase.txt"
```

Masukkan password lewat prompt CLI atau halaman Environment Secrets. Gunakan variable Environment untuk fingerprint publik. Jangan menambahkan password ke perintah sebagai argumen string.

## 3. APK pengujian dan validasi

Jalankan workflow **Owner Signing Validation Pair** secara manual setelah secrets tersedia. Workflow membangun dua APK release dengan pin yang sama, memeriksa fingerprint sebelum dan setelah signing, menolak signer debug, dan mengunggah hanya ZIP terenkripsi GPG serta checksum ciphertext. Paket plaintext tidak menjadi artifact di repo publik. Workspace temporer runner dibersihkan. Workflow tidak membuat tag, GitHub Release, atau metadata update live.

Unduh artifact dari job tersebut dan jalankan `sha256sum -c SHA256SUMS.encrypted`, lalu gunakan `gpg --output xms-wa-owner-test-pair.zip --decrypt xms-wa-owner-test-pair.zip.gpg`. Masukkan passphrase melalui prompt. Setelah ekstraksi, jalankan `sha256sum -c SHA256SUMS` dan `apksigner verify --print-certs` untuk kedua APK. Bandingkan fingerprint dengan fingerprint publik pemilik.

Gunakan HP uji atau profil uji bersih. Jangan menghapus aplikasi lama untuk memaksa upgrade. Jika APK yang sedang terpasang memakai signer berbeda, Android akan menolak pembaruan. Uji draf/checkpoint dimulai pada APK dasar yang memakai signer sama dengan kandidat. Metadata untuk uji rilis publik memerlukan rilis stabil yang disetujui secara terpisah.

Jika akses Environment/Actions belum siap, skrip `scripts/sign-release-apk.sh` juga bisa dipakai dari terminal privat terhadap dua APK release yang dibangun dengan `-PxmsOfficialCertSha256=<fingerprint publik>`. Jangan mengaktifkan trace shell. Kata sandi diteruskan ke apksigner melalui environment, bukan literal dalam argumen.
