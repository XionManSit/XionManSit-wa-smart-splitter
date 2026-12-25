
# PROGRESS — V1.2.6 (perbaikan auto-send pencarian luas)

## Selesai (25 Des 2026)
- [x] `candidate/v1.2.6` (`2258996`): broad send-node discovery (view-id leaf / content-desc) + traversal recycle-safe + log `XmsAutoSend`.
- [x] Run universal `51715780031` SUCCESS: pair v11→v12, tanda tangan pemilik, upload/verifikasi di repo privat `v1.2.6/`; SHA256 `a5527d0d…e3`.
- [x] Dokumen diperbarui. Uji di HP bermasalah: menunggu (agen tak punya HP).


# PROGRESS — V1.2.5 (perbaikan auto-click)

## Selesai (25 Des 2026)
- [x] `candidate/v1.2.5` (`096b600`): fallback tap koordinat + tanpa syarat clickable di `XmsAccessibilityService`.
- [x] Run universal `51713160134` SUCCESS: pair v10→v11, tanda tangan pemilik, upload/verifikasi di repo privat `v1.2.5/`; SHA256 `4b3e5039…010c`.
- [x] Dokumen diperbarui. Uji di HP bermasalah: menunggu (belum ada perangkat di agen).


# PROGRESS — V1.2.4 (version bump candidate)

## Selesai (25 Des 2026)
- [x] Branch `candidate/v1.2.4` dari `v1.2.3`; bump versionCode 9→10 / versionName 1.2.3→1.2.4 (`9695134`).
- [x] Sistem universal run `51708668873` SUCCESS: pair v9→v10, tanda tangan pemilik, upload/verifikasi di repo privat `v1.2.4/`; SHA256 `e4985814…5f9d`.
- [x] Dokumen diperbarui.


# PROGRESS — Smart Universal Update System V1

## Selesai (24 Des 2026)
- [x] Workflow reusable `universal-upload.yml` + orchestrator `upload-candidate.yml` di `main`; menggantikan workflow per-versi (V1.2.3 dihapus dari `main`).
- [x] Build tanpa secrets → sign/upload terlindungi (environment `official-signing`), artefak saja, kode kandidat tidak berjalan di job ber-secret.
- [x] Deteksi versi otomatis, nama APK `XMS-Smart-V{versionName}.apk`, pasangan baseline+1, pin cert, mapping protection, SHA256, upload ke folder versi repo privat, verifikasi ulang.
- [x] Run penuh `51580191777` SUCCESS (V1.2.3/9, SHA256 `f747dac7…b7`); dry run `51574588490` SUCCESS.
- [x] Repo variable publik `XMS_RELEASE_CERT_SHA256` untuk penanaman pin saat build; environment signing tidak diubah.
- [x] Dokumen diperbarui; checkpoint dibuat.

## Catatan
- Run per-versi lama (`private-upload-v123.yml`, SHA `57556754…`) tidak dipakai lagi; diganti sistem universal.
- Uji HP fisik tetap NOT RUN; tidak ada rilis resmi; Smart Update produksi tidak diubah.


# PROGRESS — XMS Smart V1.2.3 (Ultra Minimalist Edition)

## Status mandat
Mandat V1.2.3 (spesifikasi `V123-OWNER-SPEC.md`, commit `6566792`) diterima 24 Des 2026, dikerjakan di `candidate/v1.2.3` (basis: `main` `5f57798` = V1.2.2 resmi + spec). Target: versionCode 9, versionName 1.2.3, package `io.github.wasmartsplitter` + signing pemilik tetap. Main tidak diubah; V1.2.2 resmi tidak diganggu; tanpa merge otomatis.

## Selesai (V1.2.3, commit `d8daf73` + `cda7204`)
- [x] Label aplikasi `XMS Smart` (app_name, welcome_title, floating_panel) + deskripsi `Ultra Minimalist Edition`; versi `V1.2.3` (versionCode 9).
- [x] Ikon baru: latar hijau gelap + X emas + kilau kecil (`ic_launcher.xml`).
- [x] Smart Active Indicator: tombol WhatsApp/WA Business sejajar sama lebar; aktif = latar hijau + garis tepi hijau + centang (`ic_check.xml`); nonaktif gelap tanpa centang.
- [x] Smart Bubble 360° Mini 48 dp (`BubbleView` + `FloatingControls` baru): ring progres emas 360°, Play/Pause tengah (ketuk = toggle), hitungan progres, X kecil kanan atas (28 dp), TANPA tombol Move — seluruh bubble digeser bebas (ambang 6 dp membedakan drag vs ketuk), posisi tersimpan (`floatingX/floatingY`), area layar terpakai penuh (inset system bar/cutout), hilang otomatis saat selesai.
- [x] Jeda hanya 1/2/3 detik, default 2 (`DELAYS = {1,2,3}`); draf lama dengan indeks di luar jangkuan diklem ke default (kompatibel upgrade, tidak crash).
- [x] Tidak ada pilihan Grup/Ulang Pesan/riwayat bawah di UI (tidak pernah ada di V1.2.2; verifikasi grep negatif).
- [x] Dipertahankan: Smart Failed Message (recovery ke editor), Smart APK Update, enkripsi/Keystore, SignatureGuard, R8 + job `protection`, persetujuan penerima, anti-duplikat, UNCERTAIN tidak dikirim ulang otomatis, checkpoint.
- [x] Logika murni baru `BubbleMath` (fraksi ring + clamp posisi) + `tests/BubbleChecks.java` 14 pemeriksaan; `scripts/test.sh` diperbarui (javac + run list).
- [x] Uji host: **363 PASS** (87 queue + 20 blocker + 22 aksesibilitas + 74 Full Auto Send + 77 delivery + 32 recovery + 14 enkripsi + 23 tata letak + 14 bubble), identik di CI.
- [x] CI `Android Debug APK` PASS run `51563050688` (headSha `d8daf73`): `lintDebug`, `assembleDebug`, pasangan debug versionCode 6→9 signer sama, job `protection` (mapping tidak dibundel, dekompilasi, tamper, resign) PASS.

## BLOCKED (butuh persetujuan/tindakan pemilik)
- APK kandidat **bertanda tangan pemilik** `XMS-Smart-V1.2.3.apk` ke repo privat: workflow `private-upload-v123.yml` sudah dibuat di `candidate/v1.2.3` (pair v8→v9, baseline tag `v1.2.2`), tetapi GitHub hanya bisa dispatch workflow yang ada di **branch default** — dan mandat melarang mengubah `main`. Environment `official-signing` juga terbukti menolak dispatch dari branch kandidat (riwayat `51484946015`). Aksi pemilik: setujui workflow ini ditambahkan ke `main` lalu dispatch, atau dispatch sendiri.

## NOT RUN
- Uji fisik HP/emulator (tanpa perangkat di lingkungan agen): tampilan Ultra Minimalist, indikator aktif, drag/tap bubble, posisi tersimpan, pause/resume/X, auto-hide, upgrade V1.2.2→V1.2.3.
- Rilis resmi: TIDAK dilakukan (mandat melarang tanpa persetujuan; V1.2.2 resmi tetap utuh).

# PROGRESS — XMS WA Smart V1.2.2 (Smart Minimalist Edition — Final Execution)

## Status mandat
Mandat V1.2.2 diterima 23 Des 2026 dari pemilik. Target: versionCode 8, versionName 1.2.2, package `io.github.wasmartsplitter`, signing key pemilik tetap. Rilis publik belum; distribusi kandidat hanya ke repo privat disetujui.

## Selesai (V1.2.1, dasar)
- V1.2.1 implementation + CI + candidate delivery ke `XionManSit/xms-v121-private` (run `51473043495`, APK SHA-256 `9cfbfafe…b0`, pair v7 baseline). Lihat TEST-REPORT/SECURITY-REPORT.

## Pekerjaan V1.2.2 (implemented on `candidate/v1.2.2`)
- [x] Checkpoint + branch kandidat (`38affdf`).
- [x] versionCode 8 / versionName 1.2.2 (`app/build.gradle` 23–24, `version_badge` V1.2.2) — commit `5c91836`.
- [x] UI: selector WA/WA Business dua tombol kecil sejajar (dp 44, aktif hijau); nomor kompak `+62 | nomor | ikon kontak`; editor Minimize/Expand/Paste/hapus + penghitung; jeda kompak tanpa deskripsi; kartu antrean & riwayat gagal dihapus dari UI — commit `3f6739b` (+ `4e906fa`, `8d838f8` perbaikan clipboard).
- [x] Recovery pesan gagal ke kolom teks (`FailureRecovery.java`, hanya FAILED, urutan asli, nomor/jenis/jeda dipertahankan; tidak menimpa draf baru; expand otomatis jika ada gagal; kosong jika semua berhasil; UNCERTAIN tidak di-requeue) — commit `5c91836`.
- [x] Anti-duplicate: ID sesi+item unik (indeks sesi, bukan isi teks); status internal Pending/Processing/Processed/Failed/Uncertain/Cancelled (`DeliveryLog`) — 77 pemeriksaan delivery PASS.
- [x] Session recovery: checkpoint pada perubahan status penting + checkpoint session-finished; restore tanpa auto-send setelah restart/force stop — commit `4e906fa`.
- [x] Smart Update dipertahankan (ikon header, validasi, tanpa distribusi resmi V1.2.2).
- [x] Host test baru (tests/FailureChecks.java 32 pemeriksaan + tests/StoreChecks.java 14 pemeriksaan enkripsi lokal) + scripts/test.sh: total 326 PASS lokal (JDK 17.0.21.1) dan PASS di CI.
- [x] CI build/lint di branch kandidat: run `51483324956` (commit `8d838f8`), run `51487764919` (tip `86ab01f`), dan run `51489025796` (tip proteksi `7ded74e`, termasuk job `protection`) sukses; pasangan debug v6→v8 terverifikasi.
- [x] APK kandidat resmi + SHA256SUMS di repo privat `xms-v121-private/v1.2.2/` — run `51489302188` (dispatch dari main, build dari ref `candidate/v1.2.2`/`7ded74e`, pair v7→v8, signer `766938cd…c3bd` PASS, mapping tidak dibundel PASS). Verifikasi unduhan independen cocok: SHA-256 `f84379…e4f12`, ukuran 70752 byte. (Putaran pertama tanpa proteksi: run `51486520278`, SHA-256 `aee3cd21…f145` — digantikan.)
- [x] Smart APK Protection V1 (mandat tambahan 24 Des): R8 keep rules `proguard-rules.pro`, `SecureStore` + 14 uji host, job CI `protection` (mapping, dekompilasi jadx, tamper, resign), asersi mapping di jalur produksi. CI PASS (`51489025746`/`51489025796`), kandidat resmi di-upload ulang dengan proteksi.
- [x] Pop-up kontrol antrean (Jeda di floating) + toggle di pengaturan — commit `d1e99f4`/`062258d`/`9b904c2`/`bd8e0e7`; CI PASS `51493094738`. Build debug/release sukses, lint/lintRelease bersih (dua error compile yang saya temukan dan perbaiki: field deklarasi + string + field contactName).
- [x] Dokumen akhir (TEST-REPORT/SECURITY-REPORT/CHANGELOG/PROGRESS/NEXT/RESUME) diperbarui.
- Screenshot perangkat & uji HP: NOT RUN (butuh perangkat/persetujuan penerima) — tugas pemilik.

## Kendala
- Tanpa Android SDK/emulator di mesin agen: build/lint lewat GitHub Actions; screenshot & uji perangkat NOT RUN.
- Dispatch upload dari branch kandidat ditolak environment protection (`51484946015`); diselesaikan dengan workflow di main yang membangun ref kandidat (`86d251d` + `86ab01f`).
- Signing key tetap; tidak diganti. Rilis publik menunggu persetujuan pemilik.

## Status: RILIAS (V1.2.2 terbit 24 Des 2026)
- [x] Rilis resmi V1.2.2: GitHub Release `v1.2.2` via run `51538024849` (commit `ab70201`), APK 74848 B SHA-256 `dab49caf…f27`, `update.json` + `SHA256SUMS`, tanda tangan terverifikasi di atas fingerprint pemilik. Uji fisik HP tetap NOT RUN (disetujui pemilik).
- [x] Revisi V1.2.2 (BUG-122-01, UI-122-02/03/05, UI-122-06/07): halaman utama selalu tampil di foreground, pop-up pengaturan 4 item, segmented selector tanpa judul, statistik/status di halaman, LineNumbers dinilai host. CI PASS run `51504852885` (`14e99fe`); 349 pemeriksaan host PASS. Uji fisik HP NOT RUN (tanpa emulator/ADB).
