# XMS WA Smart V1.2 — catatan kandidat

Tag rilis yang direncanakan adalah v1.2.0 dan nama APK resmi XMS-WA-Smart-V1.2.apk. Dokumen ini belum menyatakan rilis.

Validasi CI Full Auto Send opt-in lulus pada commit `7681eb3`, run `51443774212` (74 Full Auto Send, 22 aksesibilitas, 87 queue, 20 blocker, `lintDebug`, `assembleDebug`, pasangan APK debug v5→v6). Gerbang yang masih terbuka adalah uji fisik overlay, Accessibility Service opsional, dan Full Auto Send opt-in, verifikasi isi APK resmi oleh pemilik, serta uji fisik keamanan dan upgrade. Signing resmi di CI sudah PASS dengan fingerprint publik pemilik `766938cd32b9cae8f80843911a760350b748b8e0d329d03911bfc2cd8d84c3bd`; arsip pasangan APK resmi masih terenkripsi dan belum diverifikasi pemilik. APK debug tidak dapat memperbarui APK dengan signer berbeda. Jangan menghapus aplikasi lama untuk melewati validasi.

Setelah pemilik mendekripsi dan memverifikasi APK resmi beserta fingerprint, jalankan generator metadata, uji pemasangan dan upgrade menggunakan data sintetis, periksa artifact, dan minta persetujuan akhir pemilik sebelum membuat rilis.

Keputusan pemilik: pengembangan Cloud API/sandbox dihentikan dan dikeluarkan dari cakupan. Instruksi pemilik 24 Des 2026 mengaktifkan Full Auto Send sebagai opt-in eksplisit dengan validasi CI dan uji manual HP **NOT RUN**; pengiriman manual tetap dipertahankan. Rilis stabil belum dibuat.
