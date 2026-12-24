# Instruksi tambahan pemilik — Smart Universal Update System V1

Lanjutkan V1.2.3 dari checkpoint terbaru. Baca V123-OWNER-SPEC.md dan laporan terbaru. Ganti workflow per versi dengan workflow universal yang dapat digunakan kembali. Pertahankan seluruh scope desain yang disetujui.

- Deteksi versionName/versionCode dari konfigurasi kandidat; nama XMS-Smart-V{versionName}.apk.
- Build, signing resmi, verifikasi package ID, sertifikat, kenaikan versionCode, SHA256 dan kompatibilitas upgrade; upload APK kandidat dan checksum ke folder versi repository privat.
- Konfigurasi workflow dan izin signing sekali. Penambahan workflow universal yang diperlukan ke main diizinkan, tanpa mengubah source aplikasi resmi V1.2.2. Jangan merge source kandidat atau mengubah Smart Update produksi.
- Gunakan workflow terpercaya dari main, aktor pemilik, commit kandidat immutable yang ditinjau dan disetujui, environment protection dan least privilege. Jangan menjalankan kode kandidat tak terpercaya dengan akses signing key atau token upload. Pisahkan build tanpa secrets dari signing/upload yang terlindungi; jangan melemahkan kebijakan keamanan. Jika izin pemilik diperlukan, laporkan langkah minimum.
- Rilis resmi dan metadata Smart Update hanya setelah persetujuan eksplisit pemilik; tidak ada rilis otomatis kandidat.
- Simpan checkpoint, laporan, bukti CI, APK dan SHA256. Lanjutkan hanya pekerjaan belum selesai; jangan ulang PASS tanpa alasan teknis. Hindari konflik dengan agen aktif; baca HEAD terbaru sebelum commit.
- Target Rp0; jangan aktifkan billing. Selesaikan blocker V1.2.3 dengan sistem universal, bukan workflow baru tiap versi. Pertahankan package ID, signing key, data pengguna dan semua pengamanan yang ada.

Status: rancangan disetujui pemilik; implementasi dan pengujian belum terverifikasi. Jangan klaim PASS tanpa bukti.
