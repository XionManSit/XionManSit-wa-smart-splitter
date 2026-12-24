# RESUME — V1.2.2 checkpoint

## Repo/branch
- Repo: XionManSit/XionManSit-wa-smart-splitter (public main; kandidat di branch `candidate/v1.2.2`).
- V1.2.1 dasar: `18fcbd5` (versionCode 7). V1.2.2 lengkap + Smart APK Protection V1 di `candidate/v1.2.2` (proteksi: commit `492e311` + `7ded74e`).

## Build/test
- JDK 17 portable: `/opt/data/jdk17/bin` (Temurin 17.0.21.1, diunduh ulang 24 Des 2026 sesi 02; jalur lama `/opt/data/jdk-17.0.21.1+2` tidak ada lagi). `unzip` tidak tersedia di host — ekstrak zip dengan `jar xf` (JDK); jadx dijalankan dengan `JAVA_HOME=/opt/data/jdk17 PATH=/opt/data/jdk17/bin:$PATH ./jadx/bin/jadx` (perlu `chmod +x jadx/bin/jadx`).
- Tanpa Android SDK lokal → CI (`android-debug.yml`, job `debug` + `protection`) untuk build/lint/tamper/dekompilasi. Run tip `7ded74e`: `51489025796` sukses.
- Host test: `bash scripts/test.sh` = 87 queue + 20 blocker + 22 aksesibilitas + 74 Full Auto Send + 77 delivery + 32 recovery + **14 enkripsi lokal (StoreChecks)** = **326 PASS** (lokal & CI).
- StoreChecks memakai kunci JDK untuk logika envelope; Keystore Android nyata hanya bisa diuji di HP.

## Distribusi/privasi
- Repo privat: `XionManSit/xms-v121-private` (private, branch main). V1.2.1 di root; V1.2.2 di `v1.2.2/`.
- APK kandidat V1.2.2 **berproteksi**: `v1.2.2/XMS-WA-Smart-V1.2.2.apk` (70752 byte, SHA-256 `f843794452df888f9845e8498cd08e3f31b6f4f663137b3b2ec306443e9e4f12`), signer resmi pemilik `766938cd…c3bd`, pair v7→v8 (run `51489302188`, dispatch dari main; **branch kandidat ditolak environment protection — jangan dispatch upload dari `candidate/v1.2.2`**). Putaran pertama tanpa proteksi (`aee3cd21…f145`, run `51486520278`) sudah digantikan.
- Mapping R8 hanya di runner; tidak dibundel ke APK; tidak diunggah (diacak job `protection` + jalur produksi upload).
- Secret: `XMS_PRIVATE_PUSH_TOKEN` (PAT fine-grained, repo-scoped) aktif. Secret environment `official-signing`: keystore/store/key/passphrase (jangan dicetak). Jangan push secret/keystore/passphrase. Jangan ganti signing key/package ID.

## Cara lanjut
Semua pekerjaan agen selesai (READY FOR OWNER TEST), termasuk Smart APK Protection V1. Jika pemilik minta revisi:
1. `git checkout candidate/v1.2.2`; ubah; `bash scripts/test.sh` (harus 326 PASS); commit; push.
2. CI Android Debug (job `debug` + `protection`) dispatch pada ref `candidate/v1.2.2`; perbaiki jika gagal.
3. Ulangi upload: dispatch "Upload V1.2.2 to private repo" **dari main** (bukan dari branch kandidat).
4. Uji HP/screenshot/keystore nyata: pemilik (NOT RUN agen).