# Laporan pengujian V1.2 — penyelesaian blocker

Checkpoint awal 4c6d46a. Kandidat versionName 1.2 dan versionCode 6 dengan package ID io.github.wasmartsplitter.

| Pemeriksaan | Hasil |
| --- | --- |
| Bukti sebelumnya | **107 PASS dipertahankan**. Tidak ada regresi lama yang dijalankan ulang secara lokal |
| Build dan lint perubahan overlay | **PASS** lokal. Uji layar mati, sentuhan tertutup dan dialog sistem di perangkat masih diperlukan |
| Pipeline signing release | **PASS** lokal dengan key fixture sementara. Dua build R8 dengan pin, versionCode 5 → 6 dan satu signer, penolakan pin keliru, SHA-256 APK, serta enkripsi dan dekripsi ZIP cocok |
| Key fixture | **PASS** dibersihkan setelah validasi. Tidak ada key fixture atau APK release fixture yang diunggah |
| Artifact pasangan debug | Bukti pada run commit kandidat. Keduanya memakai signer debug yang sama dalam satu runner |
| Instalasi APK, Smart APK Update dan retensi draf di HP | **NOT RUN**. ADB tidak menemukan perangkat Android; tidak ada rilis stabil bertanda tangan resmi |
| Signing resmi dan lingkungan GitHub | **BLOCKED** sampai pemilik membuat key di perangkat privat dan menyimpan Secrets. GitHub API menolak administrasi environment dengan HTTP 403 untuk koneksi ini |
| Full Auto Send | **BLOCKED** pada syarat kedua aplikasi, integrasi resmi, dan Rp0. Fallback manual tetap aktif |

## Pengujian langsung yang masih diperlukan

Pada HP uji, pasang dua APK dari ZIP yang sama menurut urutan versionCode. Buat draf dan checkpoint sintetis pada APK dasar sebelum memasang kandidat. Bandingkan isi, nomor, progres dan jeda setelah upgrade. Pada kandidat, uji izin overlay ditolak/dicabut, handoff ke WhatsApp dan WhatsApp Business, Play/Pause/Move/X, progres terkonfirmasi, layar mati saat handoff, serta dialog keamanan. Gunakan chat yang penerimanya setuju. Uji updater resmi lagi lewat APK yang bersigner pemilik setelah sumber rilis stabil tersedia. Jangan hapus aplikasi lama untuk melewati signer mismatch.

[Riwayat build GitHub Actions](https://github.com/XionManSit/XionManSit-wa-smart-splitter/actions/workflows/android-debug.yml)
