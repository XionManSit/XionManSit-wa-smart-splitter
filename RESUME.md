# RESUME — V1.2.2 checkpoint

## Repo/branch
- Repo: XionManSit/XionManSit-wa-smart-splitter (public main; kandidat di branch `candidate/v1.2.2`).
- Last known main: `18fcbd5` (V1.2.1 + dokumen). V1.2.2 kerja di `candidate/v1.2.2`.

## Build/test
- JDK 17 portable: `/opt/data/jdk-17-17.0.21.1+2` (path eksak: `/opt/data/jdk-17.0.21.1+2/bin`); tanpa Android SDK lokal → CI (`android-debug.yml`) untuk build/lint.
- Host test: `bash scripts/test.sh` (target 280 PASS V1.2.1 + FailureChecks V1.2.2).
- CI run IDs terkait V1.2.1: `51473043495` (private upload V1.2.1 sukses), `51464555512` (self-decrypt), `51461908453` (rekonstruksi).

## Distribusi/privasi
- Repo privat: `XionManSit/xms-v121-private` (private, branch main). V1.2.1 ada di root; V1.2.2 di `v1.2.2/`.
- Secret: `XMS_PRIVATE_PUSH_TOKEN` (PAT fine-grained, repo-scoped) — aktif. Secret environment `official-signing`: keystore/store/key/passphrase (jangan dicetak).
- Jangan push secret/keystore/passphrase. Jangan ganti signing key/package ID.

## Cara lanjut
1. `git checkout candidate/v1.2.2` (sudah ada setelah branch dibuat).
2. Lanjut implementasi sesuai NEXT.md; commit pesan jelas; push branch.
3. CI: `android-debug.yml` otomatis per push; untuk kandidat tanda tangan pakai workflow one-off V1.2.2 (baseline `18fcbd5` v7 → candidate v8).
4. Uji host: `bash scripts/test.sh`. Uji HP/screenshot: owner (NOT RUN agen).
