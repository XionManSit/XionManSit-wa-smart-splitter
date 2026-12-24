# RESUME — V1.2.2 checkpoint

## Repo/branch
- Repo: XionManSit/XionManSit-wa-smart-splitter (public main; kandidat di branch `candidate/v1.2.2`).
- V1.2.1 dasar: `18fcbd5` (versionCode 7). V1.2.2 lengkap di `candidate/v1.2.2` (tip `86ab01f` + commit dokumen).

## Build/test
- JDK 17 portable: `/opt/data/jdk17/bin` (Temurin 17.0.21.1, diunduh ulang 24 Des 2026 sesi 02; jalur lama `/opt/data/jdk-17.0.21.1+2` tidak ada lagi).
- Tanpa Android SDK lokal → CI (`android-debug.yml`) untuk build/lint. Run terbaru tip: `51487764919` sukses.
- Host test: `bash scripts/test.sh` = 87 queue + 20 blocker + 22 aksesibilitas + 74 Full Auto Send + 77 delivery + 32 recovery = **312 PASS** (lokal & CI).

## Distribusi/privasi
- Repo privat: `XionManSit/xms-v121-private` (private, branch main). V1.2.1 di root; V1.2.2 di `v1.2.2/`.
- APK kandidat V1.2.2: `v1.2.2/XMS-WA-Smart-V1.2.2.apk` (66656 byte, SHA-256 `aee3cd219a63059ab144356feaa41a8f97bae849e28c371247b04a4b17c8f145`), signer resmi pemilik `766938cd…c3bd`, pair v7→v8 (run `51486520278`, dispatch dari main; branch kandidat ditolak environment protection — jangan dispatch upload dari `candidate/v1.2.2`).
- Secret: `XMS_PRIVATE_PUSH_TOKEN` (PAT fine-grained, repo-scoped) aktif. Secret environment `official-signing`: keystore/store/key/passphrase (jangan dicetak). Jangan push secret/keystore/passphrase. Jangan ganti signing key/package ID.

## Cara lanjut
Semua pekerjaan agen selesai (READY FOR OWNER TEST). Jika pemilik minta revisi:
1. `git checkout candidate/v1.2.2`; ubah; `bash scripts/test.sh` (harus 312 PASS); commit; push.
2. CI Android Debug otomatis per push/dispatch; perbaiki jika gagal.
3. Ulangi upload: dispatch "Upload V1.2.2 to private repo" **dari main** (bukan dari branch kandidat).
4. Uji HP/screenshot: pemilik (NOT RUN agen).