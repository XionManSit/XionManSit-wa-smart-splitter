
## V1.2.6 — perbaikan auto-send: pencarian tombol kirim luas (25 Des 2026, `candidate/v1.2.6` `2258996`)

- Masalah: pesan tidak terkirim otomatis di sebagian HP. v1.2.5 menambal "ACTION_CLICK ditolak/tidak clickable", tapi TIDAK menambal kasus tombol kirim tidak ditemukan (view ID WhatsApp berubah).
- Perbaikan: `XmsAccessibilityService` — jika id `send` eksak tidak ditemukan, lakukan pencarian luas (traversal aman-recycle): node dengan view-id leaf berisi "send" (bukan "sender") ATAU content-desc "send"/"kirim"/"send message"/"kirim pesan" (harus clickable), lalu tap (ACTION_CLICK → koordinat). Ditambah log `XmsAutoSend` untuk diagnosa.
- Run universal `51715780031` SUCCESS: build tanpa secrets → sign/upload terlindungi; PASS pair V1.2.5(v11) -> V1.2.6(v12); PASS fingerprint pemilik `766938cd…c3bd`; upload + verifikasi di repo privat `v1.2.6/`. SHA256: `a5527d0ddf4cca13d0bdce9868a0d38cc53dc4739ecbdeb132dfda30f223e6e3`.
- BELUM diuji di perangkat bermasalah (agen tak punya HP): kandidat untuk uji di HP pengguna. Tanpa rilis resmi; Smart Update produksi tidak diubah; uji HP fisik NOT RUN.
- Checkpoint ZIP `xms-v126-checkpoint.zip` (90 berkas, 192.360 byte) SHA-256 `59895b6b81683c7802054e1208a0a4e29a804796155ef64d94fe8509b8aabe55` di `/opt/data/` (tree `a01857b` + workflow universal dari `main`, tanpa keystore/token/data pribadi).


## V1.2.5 — perbaikan auto-click (25 Des 2026, `candidate/v1.2.5` `096b600`)

- Laporan: sebagian HP tidak support auto-klik (auto-send via accessibility).
- Perbaikan: `XmsAccessibilityService` — tombol kirim kini ditap lewat `ACTION_CLICK`, lalu fallback koordinat `dispatchGesture` (StrokeDescription 50 ms) bila `ACTION_CLICK` ditolak atau node tidak `clickable`; syarat `isClickable()` dilepas (node visible dengan bounds tetap bisa ditap). Baseline: V1.2.4.
- Run universal `51713160134` SUCCESS: build tanpa secrets → sign/upload terlindungi; PASS pair V1.2.4(v10) -> V1.2.5(v11); PASS fingerprint pemilik `766938cd…c3bd`; upload + verifikasi di repo privat `v1.2.5/`. SHA256: `4b3e5039fab0221d5df3e275787d3b96912cfa646801ef4c115608543888010c`.
- Belum diuji di perangkat bermasalah (agen tak punya HP): ini kandidat untuk uji di HP pengguna. Tanpa rilis resmi; Smart Update produksi tidak diubah; uji HP fisik NOT RUN.
- Checkpoint ZIP `xms-v125-checkpoint.zip` (90 berkas, 190.784 byte) SHA-256 `58022b6ff33ad2416b27fc2e9a294e6649d809c7b4dd96bce972251a74f9d95d` di `/opt/data/` (tree `0027c3c` + workflow universal dari `main`, tanpa keystore/token/data pribadi).


## V1.2.4 — version bump candidate (25 Des 2026, `candidate/v1.2.4` `9695134`)

- Branch `candidate/v1.2.4` dari `candidate/v1.2.3` (`21e0c2e`); perubahan hanya `app/build.gradle`: versionCode 9→10, versionName 1.2.3→1.2.4 (tanpa fitur/source logika baru).
- Sistem universal, run penuh `51708668873` SUCCESS: build tanpa secrets → sign/upload terlindungi; PASS pair V1.2.3 (v9) -> V1.2.4 (v10); PASS tanda tangan fingerprint pemilik `766938cd…c3bd`; upload + verifikasi di repo privat `v1.2.4/`. SHA256: `e4985814e478faa68d82acea70119fa8867212baf6a27ae7a9828ed1434c5f9d`.
- Baseline: tag `v1.2.3` @ `21e0c2e` (v9; tag dibuat 25 Des 2026 untuk dipakai `baseline_ref` versi berikutnya). Tanpa rilis resmi; Smart Update produksi tidak diubah; uji HP fisik NOT RUN.
- Checkpoint ZIP `xms-v124-checkpoint.zip` (90 berkas, 189.142 byte) SHA-256 `81c08e21d725be11c6a8bfd4fcee753f8f185576076165181ddf8c5e086cce3e` di `/opt/data/` (tree `e16d5a5` + workflow universal dari `main`, tanpa keystore/token/data pribadi).


## Smart Universal Update System V1 (24 Des 2026, `main` `a9afb97`+`2d00330`+`a2efacc`, kandidat `4854bb8`)

- Sistem permanen: `universal-upload.yml` (reusable, `workflow_call`) + `upload-candidate.yml` (orchestrator `workflow_dispatch` dari `main`). Workflow per-versi `private-upload-v123.yml` dihapus dari `main`; V1.2.2 historis tetap.
- Model keamanan: job `build` (tanpa secrets; hanya pin sertifikat publik sebagai repo variable `XMS_RELEASE_CERT_SHA256` untuk menanam `OFFICIAL_CERT_SHA256` di dex) → job `sign-upload` (`environment: official-signing`, pemilik/main, least privilege `contents: read`) yang hanya memproses artefak (zipalign/apksigner/git push), TIDAK menjalankan kode kandidat dengan kunci/token. Baseline di-build tanpa secrets, ditandatangani di job terlindungi.
- Validasi permanen: deteksi versionName/versionCode dari `app/build.gradle`, nama APK `XMS-Smart-V{versionName}.apk`, folder `v{versionName}` di repo privat, pasangan baseline+1, pin sertifikat, mapping tidak dibundel, sha256sum -c, verifikasi ulang setelah upload.
- Run penuh pertama `51580191777` SUCCESS: build tanpa secrets → sign/upload terlindungi; PASS pair V1.2.2 (v8) -> V1.2.3 (v9); PASS tanda tangan dengan fingerprint pemilik `766938cd…c3bd`; PASS mapping tidak dibundel; upload ke `v1.2.3/`; PASS verifikasi di repo (`sha256sum -c` + `apksigner` + `aapt2`). SHA256 kandidat: `f747dac7adaddeb17e218a2059c23a5f6b996073b5a80ba378f10155f7ea9fb7` (menggantikan upload per-versi `57556754…` yang tidak dipakai lagi).
- Dry run `51574588490` SUCCESS (build-only, tanpa signing/upload).
- Yang diperbaiki saat implementasi (bukti iterasi): duplikasi `concurrency` antara pemanggil dan reusable (menyebabkan 0 job), `inputs` di job-level `if` reusable (dipindah ke output job build), deklarasi `secrets` di `workflow_call`, pin cert dari environment variable (bukan repo variable), penanaman pin cert saat build (gradle `xmsOfficialCertSha256`), dan ekstraksi fingerprint `apksigner` (`$NF` bukan `$3`).
- Repo variable publik ditambahkan: `XMS_RELEASE_CERT_SHA256` (fingerprint publik, bukan rahasia) untuk job build. Environment `official-signing` tidak diubah; secret keystore/token tetap hanya di job terlindungi.
- Tidak ada perubahan source aplikasi, tidak ada merge kandidat ke `main`, tidak ada perubahan Smart Update produksi, tidak ada rilis resmi.
- Checkpoint ZIP `xms-v123-universal-checkpoint.zip` (89 berkas, 186.598 byte) SHA-256 `9f236e2ccdf4f7f57954a4bee1aeeaeb0cb10ed1c869f7b2a46ae51817074d0c` di `/opt/data/` (tree candidate `eadf073` + workflow universal dari `main`, tanpa keystore/token/data pribadi).


## V1.2.3 Ultra Minimalist (24 Des 2026, `candidate/v1.2.3`, commit `d8daf73` + `cda7204`)

- Label `XMS Smart` (app_name/welcome_title/floating_panel), deskripsi `Ultra Minimalist Edition`, `version_badge` V1.2.3; `app/build.gradle` versionCode 9 (urutan valid: 6 resmi → 7 → 8 resmi → 9), versionName 1.2.3; package `io.github.wasmartsplitter` dan signing tidak berubah.
- Ikon: `ic_launcher.xml` vektor baru — latar hijau gelap (#123528/#172720), X emas (#F0CD78, stroke 5 round-cap), kilau kecil (#F7E3B0).
- Smart Active Indicator: `styleClientChoice` — aktif: latar `GREEN` + stroke `#3ba97f` + ikon centang (`ic_check.xml`, tint `GOLD`); nonaktif: `PALE`, tanpa centang; kedua tombol weight sama.
- Smart Bubble 360° Mini: `BubbleView` (48 dp) menggambar lingkaran, ring progres emas `BubbleMath.fraction` 0..1 dari diproses/total, ikon Play/Pause (path/rect), hitungan "n/m"; `FloatingControls` baru: X 28 dp kanan atas (stop), drag bebas di seluruh bubble (ambang 6 dp; ketuk = Play/Pause via `toggleFloating` → pause menyimpan checkpoint, resume hanya kerja belum terkonfirmasi), clamp posisi `BubbleMath.clamp` ke area layar terpakai (inset system bar + cutout, API 30+; fallback `Display.getSize`), posisi tersimpan `floatingX/floatingY`, tanpa tombol Move, auto-hide via `renderFloating` saat antrean tidak aktif.
- Jeda: `DELAYS = {1, 2, 3}`, default `setSelection(1)` = 2 detik; draf lama indeks ≥ panjang diklem ke 1 (tidak `throw`) — upgrade aman.
- Grup/Ulang Pesan/riwayat bawah: tidak ada di UI (grep negatif; hanya string legacy untuk alur konfirmasi antrean).
- Regresi beralasan (yang berubah): bubble → `BubbleChecks` 14 pemeriksaan (fraksi 0/0.4/1/klamp, clamp posisi); jeda → semua uji antrean tetap pakai detik aktual; sisanya tidak diulang (363 total PASS, naik dari 349 karena 14 bubble baru).
- CI `Android Debug APK` PASS run `51563050688` (headSha `d8daf73`): `lintDebug`, `assembleDebug`, pasangan debug versionCode 6→9 signer runner sama (`eab0b5…`), job `protection` PASS (mapping tidak dibundel, dekompilasi, tamper, resign).
- **BLOCKED**: kandidat bertanda pemilik `XMS-Smart-V1.2.3.apk` (pair v8→v9, baseline tag `v1.2.2`) — workflow `private-upload-v123.yml` ada di `candidate/v1.2.3` tetapi GitHub hanya mendaftarkan workflow_dispatch di branch default; mandat melarang mengubah `main`; environment `official-signing` menolak branch kandidat (riwayat `51484946015`).
- **NOT RUN**: uji fisik HP/emulator (drag/tap, posisi, pause/resume/X nyata, auto-hide, upgrade tanpa hilang data). Tidak ada rilis resmi; V1.2.2 resmi utuh.
- Checkpoint ZIP `xms-v123-revision.zip` (86 berkas, 180344 byte) SHA-256 `397672295b4a15c4ffd3984871b2b145a93fa644b5fc5fc2f928d65aefaa9345` di `/opt/data/` (tanpa keystore/token/data pribadi). Tip kandidat: `1c95e86`, CI PASS run `51563758550`.

# Laporan pengujian V1.2 — penyelesaian blocker

## V1.2.2 Smart Minimalist Edition + Smart APK Protection V1 (24 Des 2026)

Implementasi mandat pemilik pada branch `candidate/v1.2.2` (commits `38affdf` → `7ded74e`):

- Uji host (JDK 17.0.21.1, `bash scripts/test.sh`): **87 queue + 20 blocker + 22 aksesibilitas + 74 Full Auto Send + 77 delivery + 32 recovery + 14 enkripsi lokal = 326 PASS**, identik di runner CI. Termasuk 32 pemeriksaan `FailureChecks` (contoh mandat 5 pesan #2/#4 gagal → draf "pesan dua\npesan empat"; isi identik tetap identitas indeks berbeda; UNCERTAIN tidak di-requeue; tidak menimpa draf baru) dan 14 pemeriksaan `StoreChecks` (envelope AES-256-GCM: IV baru tiap tulis, plaintext tidak muncul di berkas, cadangan .bak dipulihkan, ciphertext dipalsukan → gagal aman, kunci berbeda → gagal, delete bersih).
- CI Android Debug APK: **PASS** pada commit `8d838f8` (run `51483324956`), tip `86ab01f` (run `51487764919`), dan tip proteksi `7ded74e` (run `51489025796`): `lintDebug`, `assembleDebug`, pasangan APK debug v6→v8 signer runner sama.
- **Smart APK Protection V1** — job `protection` di CI **PASS** (run `51489025796`): build release `lintRelease`+`assembleRelease` dengan R8 obfuscation+minify+shrinkResources; `mapping.txt` dibuat runner (bukti obfuscation) dan **tidak** ada di dalam APK; APK release obfuscated lolos `apksigner verify` dengan kunci fixture; dekompilasi jadx 1.5.7: komponen manifest tetap (MainActivity, XmsAccessibilityService, UpdateApkProvider), 13 kelas internal ter-obfuscate menjadi nama satu-huruf (`a.java`, `b.java`, …); APK termodifikasi 1 byte DEX **ditolak** verifier (digest mismatch); APK dimodifikasi + resign kunci lain lolos verify tetapi **fingerprint sertifikat berubah → SignatureGuard INVALID → pengiriman diblokir**; tidak ada berkas keystore/kunci/API key di APK.
- Verifikasi dekompilasi lokal independen oleh agen (jadx 1.5.7 pada APK kandidat resmi): komponen manifest KEPT; MessageQueue/DeliveryLog/FailureRecovery/DraftStore/SignatureGuard/SecureStore/NumberedEditor/UpdateController/PhoneNumber/FloatingPolicy/AccessibilityPolicy/AutoSendPolicy/UpdatePolicy semua ter-rename; isi APK hanya `classes.dex`, `AndroidManifest.xml`, `res/`, `META-INF/` — tanpa mapping, tanpa berkas kunci. AndroidManifest.xml dan struktur dasar APK tetap dapat diperiksa (tidak ada klaim 100% tidak bisa dibongkar).
- Kandidat resmi dengan proteksi: run `51489302188` (dispatch dari **main**, membangun ref `candidate/v1.2.2`/`7ded74e`) memverifikasi **`PASS: package io.github.wasmartsplitter, versionCode 7 -> 8, signer SHA-256 766938cd…d84c3bd`** + **`PASS: mapping.txt tidak dibundel ke APK kandidat`**, lalu mengunggah `XMS-WA-Smart-V1.2.2.apk` + `SHA256SUMS` ke `XionManSit/xms-v121-private` (private) pada `v1.2.2/`.
- Verifikasi unduhan independen oleh agen: APK dari repo privat **70752 byte**, SHA-256 `f843794452df888f9845e8498cd08e3f31b6f4f663137b3b2ec306443e9e4f12` cocok `SHA256SUMS`.
- Dispatch upload dari branch kandidat ditolak environment protection (`51484946015`) — jalur produksi tetap hanya main (`9c0b9b8`, `86d251d`, `3543cf4`); keystore/package ID tidak berubah.
- **NOT RUN**: uji HP/screenshot (tampilan, Minimize/Expand, pemilihan kontak, floating Play/Pause/Move/X, upgrade V1.2.1 → V1.2.2 tanpa uninstall, retensi data lokal, gangguan jaringan/force stop/restart). Keystore Android nyata (alias `xms-wa-smart-draft-v1`) hanya bisa diverifikasi di perangkat — host test memakai kunci JDK untuk logika envelope. Tidak ada pengiriman WhatsApp sungguhan; menunggu pemilik dan persetujuan penerima.
- Smart Update V1.2.2 tidak diaktifkan; tidak ada rilis publik.

Checkpoint awal 4c6d46a. Kandidat versionName 1.2 dan versionCode 6 dengan package ID io.github.wasmartsplitter.

| Pemeriksaan | Hasil |
| --- | --- |
| Bukti sebelumnya | **107 PASS dipertahankan**. Tidak ada regresi lama yang dijalankan ulang secara lokal |
| Build dan lint perubahan overlay | **PASS** lokal. Uji layar mati, sentuhan tertutup dan dialog sistem di perangkat masih diperlukan |
| Pipeline signing release | **PASS** lokal dengan key fixture sementara. Dua build R8 dengan pin, versionCode 5 → 6 dan satu signer, penolakan pin keliru, SHA-256 APK, serta enkripsi dan dekripsi ZIP cocok |
| Key fixture | **PASS** dibersihkan setelah validasi. Tidak ada key fixture atau APK release fixture yang diunggah |
| Artifact pasangan debug | Bukti pada run commit kandidat. Keduanya memakai signer debug yang sama dalam satu runner |
| Instalasi APK, Smart APK Update dan retensi draf di HP | **NOT RUN**. Pengujian manual HP belum dilakukan; tidak ada rilis stabil bertanda tangan resmi |
| Signing resmi dan lingkungan GitHub | **PASS** pada workflow manual Owner Signing Validation Pair run `51345984570`. Dua APK release ditandatangani dan diverifikasi terhadap fingerprint publik pemilik. Verifikasi arsip (WA-03) dideklarasikan selesai oleh pemilik 24 Des 2026 di perangkatnya; `sha256sum -c SHA256SUMS.encrypted` **OK** dan ciphertext cocok `adba485636f95f4c9f43d19ab9b6d8e05c5848372399819250df3db9c11b015c` diverifikasi ulang independen oleh agen pada sesi tersebut; dekripsi GPG dan verifikasi `apksigner` dilaporkan pemilik |
| Full Auto Send opt-in | **PASS CI** pada commit `7681eb3`, run Android Debug APK `51443774212`: 74 pemeriksaan Full Auto Send PASS; 22 aksesibilitas, 87 queue, 20 blocker PASS; `lintDebug` dan `assembleDebug` sukses; pasangan APK debug v5→v6 terverifikasi (artifact `17710550103`, kedaluwarsa 2026-12-30). Uji manual HP dan deteksi UI WhatsApp **NOT RUN**; tidak ada klaim pengiriman perangkat |
| Accessibility Service opsional | **PASS CI historis** pada commit `36ac81b`, run Android Debug APK `51440984268` (22 pemeriksaan aksesibilitas PASS; 87 queue + 20 blocker PASS; build dan lintDebug sukses; pasangan APK debug v5→v6 terverifikasi). Uji manual layanan di HP **NOT RUN**. Lingkungan Termux sesi ini tidak memiliki `javac`, sehingga tes logika Java dijalankan oleh CI. Sejak perubahan Full Auto Send, layanan memakai `canRetrieveWindowContent=true` dan `flagReportViewIds` hanya untuk memeriksa view ID draf dan tombol Kirim saat Full Auto Send di-opt-in, tidak menyimpan percakapan, dan tidak menekan Kirim di luar opt-in tersebut |

## Pengujian langsung yang masih diperlukan

**Keputusan pemilik:** koneksi ADB bukan syarat penyelesaian atau rilis. Hentikan pekerjaan khusus koneksi ADB; gunakan instalasi dan pengujian manual langsung di HP. Pertahankan bukti PASS dan seluruh gerbang keamanan serta pengujian perangkat; jangan menandai pengujian yang belum dilakukan sebagai PASS.

Pada HP uji, pasang dua APK dari ZIP yang sama menurut urutan versionCode. Buat draf dan checkpoint sintetis pada APK dasar sebelum memasang kandidat. Bandingkan isi, nomor, progres dan jeda setelah upgrade. Pada kandidat, uji izin overlay ditolak/dicabut, handoff ke WhatsApp dan WhatsApp Business, Play/Pause/Move/X, progres terkonfirmasi, layar mati saat handoff, serta dialog keamanan. Untuk Full Auto Send, uji dialog persetujuan opt-in, deteksi teks draf dan tombol Kirim pada kedua aplikasi, pembatalan saat layar terkunci, mismatch teks, timeout, stop/pause, tidak ada klik ganda, dan fallback manual. Gunakan chat yang penerimanya setuju. Uji updater resmi lagi lewat APK yang bersigner pemilik setelah sumber rilis stabil tersedia. Jangan hapus aplikasi lama untuk melewati signer mismatch.

[Riwayat build GitHub Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)

## Bukti build kandidat

GitHub Actions berhasil pada commit 31bf46d. Kedua APK debug diunduh ulang dan lolos SHA256SUMS, package ID, versionCode 5 → 6, dan pemeriksaan signer yang sama. Android Build Tools menolak APK fixture yang satu byte DEX-nya diubah dengan SHA-256 digest mismatch. APK kandidat berisi izin overlay, izin perlindungan dialog, dan URL kontak developer yang disetujui.

- SHA-256 kandidat: `4cfdd7688984a6bba6ea0c1a120adbb3a9907784eb38730d35e8794df2cd0221`
- Fingerprint signer **debug** pasangan ini: `777806f7058bb947317c213faba8eb4c2239434a0f14b28aef916dfba8270020`
- Signing pemilik, installer aktual, dan retensi data di HP tetap belum terverifikasi.

[Run GitHub Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51338776242) · [ZIP pasangan debug dan SHA256SUMS](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51338776242/artifacts/17665855124)

## V1.2.2 revisi UI + popup pengaturan (24 Des 2026, `main`, commit `97223dc` → `9de13c4`)

- **BUG-122-01** — Akar: `render()` menyembunyikan halaman utama (`setup.setVisibility(GONE)`) selama ada antrean, termasuk saat pemulihan checkpoint/rotasi/kembali dari pengaturan Android; hanya header yang terlihat. Perbaikan: `PageVisibility` (kelas murni, host-tested) hanya menyembunyikan halaman bila aplikasi di background; di foreground halaman **selalu** tampil, termasuk saat antrean aktif, auto handoff, dan checkpoint selesai. `onResume` men-set `forcePage` saat pertama kali/return dari background; rotasi membuat activity baru lalu render dengan halaman tampil. Ditambah `delayInfo`, baris **statistik Total/Berhasil/Gagal**, dan **status kesiapan** (nomor, pesan, persetujuan, ketersediaan aplikasi tujuan) di halaman utama. Uji: 23 pemeriksaan `LayoutChecks` PASS (termasuk 8 kasus halaman tampil/sembunyi).
- **UI-122-02** — Roda gigi kini membuka `PopupWindow` lebar `min(220dp, layar−32dp)` menempel di bawah ikon (8dp), tema hijau gelap + aksen emas, ada X dan ketuk luar untuk menutup; tidak membuka halaman. Isi: (1) Izin Floating + indikator hijau/merah dari `Settings.canDrawOverlays`, (2) Izin Aksesibilitas (+ sub-opsional Full Auto Send) dari `XmsAccessibilityService.isEnabled`, (3) Jeda pesan (dialog pilihan 1/2/3/5 detik, tersimpan), (4) Notifikasi (status `POST_NOTIFICATIONS`/listener). Status direfresh saat dibuka dan di `onResume`; tidak ada status palsu; izin hanya dibuka lewat alasan + pengaturan Android (tidak dilewati). Tombol **Hapus Data Lokal dihapus dari antarmuka**; fungsi hapus tidak tersedia sebagai tombol (penyimpanan/checkpoint tetap berfungsi).
- **UI-122-03** — Identitas header dipertahankan (`XMS WA Smart`, `Smart Minimalist Edition`, `UN dev · XionManSit`, logo asli); hanya nomor versi yang berubah; ikon update + pengaturan tetap kanan atas; tema hijau gelap/emas.
- **BUG-122-04** — Jalur Smart Update tetap dipertahankan (otomatis saat buka, manual via ikon awan, pop-up, verifikasi SHA256/package/signer, tolak rusak/tidak sah, instalasi resmi, tolakan saat antrean aktif, penanganan jaringan gagal, tanpa pembaruan palsu). **Tidak ada perubahan kode update** pada revisi ini; halaman utama tidak bisa kosong akibat gagal server karena `PageVisibility` hanya bergantung pada `foreground`.
- **UI-122-05** — Pemilih tujuan satu baris segmented `WhatsApp | WA Business` tanpa judul, indikator aktif (hijau), kontrol: pilihan diblokir + toasts saat antrean aktif (`queue_locked_client`) dan saat aplikasi tujuan belum terpasang (`package_unavailable`); kolom nomor tepat di bawah pemilih.
- **UI-122-06** — Mekanisme pesan gagal kembali ke kolom teks sudah ada (`FailureRecovery` + `recoverFinishedIfNeeded`; 32 pemeriksaan `RecoveryChecks` PASS, termasuk contoh 5 pesan #2/#4 → draf "pesan dua\npesan empat", UNCERTAIN tidak di-ulang otomatis). Tidak ada halaman riwayat; statistik/status selalu tersedia; checkpoint internal dipertahankan.
- **UI-122-07** — Nomor urut dipindah ke kelas murni `LineNumbers` (pemisah `\R`, menangani CRLF/baris kosong/wrap visual) dan dipakai `NumberedEditor`; nomor di gutter terpisah, tidak ikut disalin/kirim, menyesuaikan scroll, dan dihitung ulang saat baris dihapus. 12 pemeriksaan `LineNumbers` PASS (termasuk `satu\r\ndua` → `[0,6]`, baris kosong, teks 200 char).
- Build/lint: CI PASS run `51505958657` (`9de13c4`) — `lintDebug`/`lintRelease`, `assembleDebug`/`assembleRelease`, pasangan v6→v8, job `protection`; 349 pemeriksaan host PASS. — `lintDebug`, `assembleDebug`, pasangan v6→v8, job `protection`; 349 pemeriksaan host PASS.
- **NOT RUN**: uji fisik HP/emulator (tidak ada perangkat/ADB di lingkungan agen): tampilan pop-up, indikator izin aktual, rotasi, kembali dari pengaturan, pemulihan checkpoint, floating, dan upgrade tanpa kehilangan data.
- Checkpoint/backup: ZIP `xms-v122-revision.zip` (80 berkas, 170966 byte) SHA-256 `621d6973c0d0faf3a32690d6429f431af9e8d1f44d834fcfd96ae32a063afc3e` di `/tmp/` (tanpa keystore/token/data pribadi).

## V1.2.1 Smart Minimalist Edition (24 Des 2026)

Implementasi dari mandat pemilik (sesi chat), commit `ba92530` + `a9cf097`:

- WA-11: versionName 1.2.1, versionCode 7, package ID & signing resmi dipertahankan. CI Android Debug lulus dengan pasangan **v6 → v7** (signer debug sama).
- WA-12: UI minimalis — aksen emas (`#F0CD78`), footer `UN dev · XionManSit` kecil kiri bawah, judul/bagian berulang dirapikan, panel pengaturan (Smart Settings) dipindah ke kartu tersembunyi via ikon gear.
- WA-13: Smart Floating Direct Control — Mulai langsung membuka WhatsApp tanpa menampilkan halaman; Play lanjut dari checkpoint tanpa membuka halaman utama (allowBackground latar dengan izin overlay + persetujuan + jaringan/layar + instalasi aplikasi); panel hanya Play/Pause, Move, Progres, X (tombol Kembali dihapus dari panel); progres = diproses/berhasil per `DeliveryLog`, bukan hanya berhasil; X menghentikan, membatalkan aksi berikutnya, menyimpan checkpoint. `XmsAccessibilityService` tidak lagi menarik aplikasi ke depan.
- WA-14: Smart Failed Message — `DeliveryLog` (host-tested, 77 pemeriksaan) dengan status internal WAITING/PROCESSING/SENT/FAILED/UNCERTAIN/STOPPED; tombol Pesan Gagal (n) di halaman; daftar dengan urutan, isi terpotong, alasan; kirim ulang dengan konfirmasi (hanya untuk gagal terkonfirmasi); tidak pasti tidak diulang otomatis; titik proses = SENT + FAILED (bukan hanya berhasil).
- WA-15: Smart Completion — ringkasan `Selesai · X terkirim · Y gagal · Z tidak pasti · T tersisa` di status dan notifikasi ringkasan; tidak memaksa membuka halaman utama.
- WA-16: Smart Settings — ikon gear memunculkan kartu pengaturan (status aksesibilitas, FAS, floating, Smart Update, Hapus Data Lokal, versi).
- WA-17: Hapus Data Lokal menonaktifkan saat antrean aktif, membatalkan proses otomatis, dan me-reset antrean + log.
- WA-18: kandidat resmi — run `51457034290` menghasilkan pasangan resmi terenkripsi **v6 → v7** (signer `766938cd…`, verifikasi PASS), artifact `17715506177`, ciphertext `71fd320f…`. Setelah pemilik mengganti secret passphrase environment, rekonstruksi run `51461908453` → artifact `17716817400`, ciphertext `b0ed6bae…`. Workflow kini memverifikasi dekripsi otomatis dengan secret yang sama sebelum upload (ZIP, SHA256SUMS, SOURCE-COMMIT, pasangan v6→v7); run `51464555512` sukses → artifact final **`17718277985`**, ciphertext `9c2ee6b2…` (`sha256sum -c` OK). Unggahan tanpa enkripsi ke penyimpanan privat: **TIDAK DILAKUKAN** pada putaran pertama (repo publik, tanpa kredensial storage/PAT; APK signed hanya di dalam arsip GPG) sesuai ketentuan pemilik. Setelah pemilik memperbarui `XMS_PRIVATE_PUSH_TOKEN` (PAT fine-grained 93 char dengan akses ke repo privat), run `51473043495` sukses: hanya `XMS-WA-Smart-V1.2.1.apk` (70696 byte) + `SHA256SUMS` diunggah ke `XionManSit/xms-v121-private` (private, branch `main`), tanpa enkripsi GPG dan tanpa keystore/password/token. SHA256 APK `9cfbfafea2162fc8e1e16bac90261f8e943a17a3dcca1a29f3906559c1ced5b0`; verifikasi upload PASS (sha256sum + apksigner `766938cd…c3bd` + package/versionCode 7) dan unduhan independen cocok. Metadata kandidat & verifikasi dekripsi arsip GPG ditangani pemilik. Pengujian HP **NOT RUN**.

Pending yang wajib: verifikasi dekripsi arsip oleh pemilik, uji perangkat V1.2.1 (termasuk upgrade V1.2 → V1.2.1 tanpa data hilang, floating di WhatsApp, Play/Pause/Move/X, kirim ulang gagal, Hapus Data Lokal saat antrean aktif), lalu metrik prestasi.

## Bukti signing pemilik (V1.2)

Workflow manual **Owner Signing Validation Pair** berhasil pada commit 9d6ab56. Log langkah build, sign, verify, dan encrypt menunjukkan `PASS: package io.github.wasmartsplitter, versionCode 5 -> 6, signer SHA-256 766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd` untuk kedua APK release.

- Fingerprint publik pemilik: `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`
- Artifact terenkripsi `xms-wa-owner-test-pair-encrypted` ID `17669480869` (kedaluwarsa 2026-12-30). Isinya hanya `xms-wa-owner-test-pair.zip.gpg` dan `SHA256SUMS.encrypted`
- SHA-256 ciphertext: `adba485636f95f4c9f43d19ab9b6d8e05c5848372399819250df3db9c11b015c` — cocok dengan `SHA256SUMS.encrypted` setelah diunduh ulang
- Paket GPG memakai AES-256 dengan passphrase; dekripsi dan verifikasi APK plaintext tetap menjadi tugas pemilik. Pemasangan dan upgrade pasangan resmi di HP **NOT RUN**.

[Run workflow](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51345984570) · [Artifact terenkripsi](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/runs/51345984570/artifacts/17669480869)

Keputusan pemilik: pengembangan Cloud API/sandbox dihentikan dan dikeluarkan dari cakupan. Instruksi pemilik 24 Des 2026 mengaktifkan Full Auto Send sebagai opt-in eksplisit melalui layanan aksesibilitas; mode manual dan fallback tetap dipertahankan. Uji perangkat belum dilakukan.

## Rilis resmi V1.2.2 (24 Des 2026)

- GitHub Release `v1.2.2` ("XMS WA Smart V1.2.2", non-draft, non-prerelease) terbit
  lewat workflow **Official Release** run `51538024849` (headSha `ab70201`), dengan
  target commit `ab70201` dan tag `v1.2.2` (`refs/tags/v1.2.2`).
- Aset: `XMS-WA-Smart-V1.2.2.apk` (74848 byte, SHA-256 `dab49caf3ae9d0964985aae76160c5b05866b32913f959b9d0be90bc9c81fb27`),
  `update.json` (package `io.github.wasmartsplitter`, versionCode 8, versionName 1.2.2,
  minSdk 26), dan `SHA256SUMS`. Unduhan independen: `sha256sum -c` PASS.
- Tanda tangan: APK diverifikasi terhadap fingerprint publik pemilik
  `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`
  (log CI: "PASS: signed APK verified against the owner public fingerprint").
- Catatan: rilis ini disetujui pemilik; uji fisik HP/emulator tetap NOT RUN
  (risiko perangkat ditanggung pemilik, sesuai keputusan WA-04).
