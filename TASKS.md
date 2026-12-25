# XMS WA Smart V1.2 — pusat mandat pemilik

Baseline mandat 6fc5875. Instruksi langsung pemilik 24 Des 2026 ("aktifkan full auto send lalu kerjakan sampai selesai") mengubah WA-10 dari BLOCKED menjadi tugas aktif opt-in. Baca file ini sebelum mengambil pekerjaan. Sinkronkan HEAD, cek checkpoint dan hindari konflik writer. Jangan ulang PASS tanpa alasan regresi.

| ID | Mandat | Status |
|---|---|---|
| WA-01 | Accessibility Service opsional untuk navigasi dan kontrol aplikasi, izin eksplisit pengguna, integrasi floating Play/Pause/Stop | PASS CI (commit `36ac81b`, run `51440984268`; uji manual HP NOT RUN) |
| WA-02 | Uji lokal perubahan aksesibilitas dan simpan checkpoint | PASS CI (run `51440984268`; run `51443774212` untuk Full Auto Send; Termux tanpa `javac`) |
| WA-03 | Verifikasi ZIP resmi dan fingerprint oleh pemilik | PASS (deklarasi pemilik 24 Des 2026 di perangkatnya; unduhan artifact dan checksum ciphertext diverifikasi independen oleh agen; detail di MANUAL-DEVICE-TEST.md bagian A) |
| WA-04 | Uji manual HP: instalasi, overlay, izin dicabut, layar mati, dialog keamanan, checkpoint, retensi draf, upgrade | DITUTUP KEPUTUSAN PEMILIK 24 Des 2026 (sesi chat): rilis dilanjutkan tanpa uji manual HP; butir checklist tetap NOT RUN; risiko ditanggung pemilik |
| WA-05 | Metadata update dan validasi updater resmi | PASS (run `51450421536`: `update.json` + `SHA256SUMS` dibuat dari APK resmi oleh `release-metadata.py`; diverifikasi independen oleh agen 24 Des 2026: SHA-256 `11bad194…d4062`, ukuran 66600, URL aset, dan pin sertifikat di DEX cocok) |
| WA-06 | Rilis stabil setelah validasi dan persetujuan pemilik | **TERBIT**: tag `v1.2.0` + GitHub Release "XMS WA Smart V1.2" via run `51450421536`; APK resmi `XMS-WA-Smart-V1.2.apk` (versionCode 6) terverifikasi end-to-end |
| WA-07 | Signing resmi pasangan APK lama | PASS (run 51345984570) |
| WA-08 | Cloud API dan sandbox | REMOVED |
| WA-09 | Koneksi ADB wajib | REMOVED |
| WA-10 | Full Auto Send opt-in tanpa konfirmasi per pesan (instruksi pemilik 24 Des 2026) | PASS CI (commit `7681eb3`, run `51443774212`: 74 Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, lintDebug, assembleDebug, pasangan APK debug v5→v6; uji manual HP NOT RUN) |

Keputusan pemilik 24 Des 2026 (sesi chat): blok **Aturan** yang sebelumnya tercatat di sini **ditarik**. Teks aturan lama tetap tersedia pada riwayat git (commit sebelum `penarikan ini`). Instruksi langsung pemilik terkini berlaku sebagai mandat. Perilaku aplikasi tidak berubah karena penarikan ini.

## Mandat V1.2.1 — Smart Minimalist Edition (24 Des 2026, sesi chat)

**Deklarasi pemilik 24 Des 2026:** Full Auto Send V1.2 telah diuji pemilik di HP dan pengiriman otomatis bekerja (deklarasi pemilik; output perangkat tidak direkam dalam sesi).

Mandat: lanjutkan dari source terbaru; V1.2.1 versionCode 7; package ID dan signing resmi dipertahankan; UI minimalis hijau gelap + aksen emas; Smart Floating Direct Control (Mulai/Play tanpa membuka halaman utama); Smart Failed Message dengan status internal (menunggu/diproses/berhasil-UI/gagal terkonfirmasi/tidak pasti/dihentikan); Smart Completion; Smart Settings; Hapus Data Lokal dengan pengaman antrean aktif; mesin Full Auto Send, updater, dan identitas developer dipertahankan; optimasi RAM/CPU/baterai/APK; pengujian wajib terhadap perubahan; larangan rilis/mengubah stabil V1.2 tanpa persetujuan pemilik; kandidat metadata tidak menggantikan metadata stabil.

| ID | Mandat V1.2.1 | Status |
|---|---|---|
| WA-11 | Naik versi 1.2.1, versionCode 7, kompatibilitas package + signing resmi | PASS (CI lulus; pasangan v6 → v7) |
| WA-12 | Smart Minimalist UI: hijau gelap + aksen emas, ikon profesional, teks ringkas, footer UN dev · XionManSit kecil kiri bawah | PASS CI (kode UI); tampilan HP NOT RUN |
| WA-13 | Smart Floating Direct Control: Mulai sembunyikan halaman utama dan buka WhatsApp; Play lanjut dari checkpoint tanpa membuka halaman utama; floating hanya Play/Pause, Move, Progres, X | PASS CI (kode) — uji HP NOT RUN |
| WA-14 | Smart Failed Message: tombol Pesan Gagal (n), daftar (urutan, isi, alasan), kirim ulang dengan konfirmasi, tanpa mengulang yang berhasil/tidak pasti | PASS CI (DeliveryLog 77 pemeriksaan host) — uji HP NOT RUN |
| WA-15 | Smart Completion: ringkasan + notifikasi sesuai izin, tanpa memaksa membuka halaman utama | PASS CI (kode) — uji HP NOT RUN |
| WA-16 | Smart Settings: halaman pengaturan minimalis | PASS CI (kode) — uji HP NOT RUN |
| WA-17 | Smart Local Data Clear: konfirmasi + nonaktif saat antrean aktif + reset antrean/log | PASS CI (kode) — uji HP NOT RUN |
| WA-18 | Kandidat: APK resmi terenkripsi pasangan v6→v7 (artifact `17715506177`, run `51457034290`), metadata kandidat, SHA256SUMS, dokumen | BERSIHAN MESIN — metadata & verifikasi dekripsi + uji HP ditangani pemilik |

Uji perangkat fisik tetap hanya oleh pemilik; agen mencatat hasil yang dilaporkan dan tidak mengisi PASS tanpa bukti.

## Mandat revisi 7 butir (24 Des 2026, sesi chat terbaru) — branch `main`

Catatan: mandat ini menggantikan WA-13 pada aspek "halaman utama tersembunyi saat antrean aktif". Halaman utama **wajib tampil** di foreground (BUG-122-01); kontrol mengambang tetap berfungsi di atasnya.

| ID | Mandat | Status |
|---|---|---|
| BUG-122-01 | Perbaiki halaman utama kosong (header saja); tampil normal + tetap tampil setelah buka ulang/kembali dari settings/rotasi/pemulihan checkpoint | PASS kode + host (23 pemeriksaan tata letak) — uji HP NOT RUN |
| UI-122-02 | Roda gigi → pop-up kecil 190–220 dp, 4 item (Floating, Aksesibilitas, Jeda, Notifikasi), X + ketuk luar, tema hijau/emas, indikator akurat, tanpa tombol Hapus Data Lokal | PASS kode + host — uji HP NOT RUN |
| UI-122-03 | Identitas header permanen (judul/deskripsi/developer/logo), hanya versi berubah, ikon update+settings kanan atas | PASS kode (tidak ada kode identitas diubah) — uji HP NOT RUN |
| BUG-122-04 | Perbaiki Smart Auto Update: otomatis, manual, pop-up, versi terpasang/terbaru, SHA256+package+signer, tolak rusak/tidak sah, instalasi resmi, tanpa saat antrean aktif, jaringan gagal, tanpa pembaruan palsu, halaman tidak kosong | PASS kode (jalur update dipertahankan, tanpa perubahan fungsional) — uji HP NOT RUN |
| UI-122-05 | Segmented WhatsApp \| WA Business satu baris, tanpa judul, indikator aktif, kunci saat antrean aktif, notifikasi jika aplikasi tidak terpasang, nomor di bawahnya | PASS kode — uji HP NOT RUN |
| UI-122-06 | Pesan gagal kembali ke kolom teks, tanpa halaman riwayat, statistik/status selama proses+ringkasan, checkpoint internal | PASS kode + host (32 recovery, 77 delivery) — uji HP NOT RUN |
| UI-122-07 | Nomor urut otomatis, tepat di gutter, tidak ikut salin/kirim, menyesuaikan scroll, wrap visual, re-number setelah hapus | PASS kode + host (12 LineNumbers) — uji HP NOT RUN |

Build/lint: CI PASS run `51504852885` (`14e99fe`) — `lintDebug`/`lintRelease`, `assembleDebug`/`assembleRelease`, pasangan v6→v8, job `protection`; 349 pemeriksaan host PASS. Uji fisik HP/emulator: NOT RUN (tanpa perangkat/ADB di lingkungan agen). APK kandidat debug tersedia sebagai artifact run ini; pemasangan/upgrade dan uji fisik ditangani pemilik.

## Mandat V1.2.3 — Ultra Minimalist Edition (24 Des 2026, `V123-OWNER-SPEC.md` @ `6566792`)

| ID | Mandat V1.2.3 | Status |
|---|---|---|
| V123-01 | Label `XMS Smart`, ikon X emas latar hijau gelap + kilau | PASS kode (lint CI); uji HP NOT RUN |
| V123-02 | Ultra Minimalist: header kompak, tombol tujuan sama lebar + indikator aktif hijau/border/centang, nomor kompak, editor + penghitung, jeda 1/2/3 (default 2), tanpa Grup/Ulang/riwayat | PASS kode; uji HP NOT RUN |
| V123-03 | Smart Bubble 360° Mini 48 dp: ring emas, Play/Pause tengah, hitungan, X kanan atas, drag bebas tanpa Move, posisi tersimpan, auto-hide | PASS kode + 14 uji host BubbleMath; interaksi visual HP NOT RUN |
| V123-04 | Pertahankan V1.2.2: recovery gagal, anti-duplikat, enkripsi, SignatureGuard, R8/protection, Smart Update, persetujuan | PASS (regresi 363 host + CI protection) |
| V123-05 | versionName 1.2.3, versionCode 9, package/signing tetap, upgrade aman (clamp draf lama) | PASS (pasangan 6→9 di CI; upgrade fisik NOT RUN) |
| V123-06 | APK kandidat bertanda pemilik `XMS-Smart-V1.2.3.apk` + SHA256 | **BLOCKED** — workflow hanya bisa dispatch dari branch default; mandat melarang mengubah main (butuh persetujuan pemilik) |
| V123-07 | Tanpa rilis resmi, main utuh, tanpa layanan berbayar | PASS (tidak ada rilis; biaya Rp0) |

## Mandat — Smart Universal Update System V1 (24 Des 2026, `V123-UNIVERSAL-UPDATE.md`)

| ID | Mandat | Status |
|---|---|---|
| U-01 | Workflow universal reusable untuk semua versi; ganti workflow per-versi | PASS (main `a9afb97`, diuji run `51580191777` + dry run `51574588490`) |
| U-02 | Deteksi versionName/versionCode, nama APK `XMS-Smart-V{versionName}.apk`, upload ke folder versi repo privat | PASS (deteksi V1.2.3/9; upload `v1.2.3/`) |
| U-03 | Build tanpa secrets terpisah dari sign/upload terlindungi (environment, least privilege, kandidat tidak berjalan di job ber-secret) | PASS (struktur + run) |
| U-04 | Verifikasi package, cert pin, kenaikan versionCode, SHA256, kompatibilitas upgrade | PASS (pair 8→9, pin `766938cd…`, sha256sum -c) |
| U-05 | Konfigurasi sekali; penambahan workflow ke main diizinkan tanpa ubah source V1.2.2; tidak merge kandidat; Smart Update produksi tidak diubah | PASS (workflow saja di main; source V1.2.2 utuh) |
| U-06 | Checkpoint, laporan, bukti CI, APK + SHA256; tanpa rilis otomatis; tanpa biaya | PASS (checkpoint, laporan; run sukses; Rp0) |
| U-07 | Bloker V1.2.3 diselesaikan dengan sistem universal (bukan workflow baru tiap versi) | PASS (upload V1.2.3 lewat universal; SHA `f747dac7…b7`) |

## V1.2.4 bump candidate (25 Des 2026)

| ID | Mandat | Status |
|---|---|---|
| V124-01 | Branch kandidat v1.2.4 dari v1.2.3, bump versionCode 10 / versionName 1.2.4 tanpa fitur baru | PASS (`9695134`) |
| V124-02 | Build + sign + verifikasi pair v9→v10 + upload/verifikasi di repo privat `v1.2.4/` lewat sistem universal | PASS (`51708668873`), SHA256 `e4985814…5f9d` |
| V124-03 | Tanpa rilis resmi / tanpa ubah Smart Update produksi / uji HP NOT RUN | Pascakondisi |

