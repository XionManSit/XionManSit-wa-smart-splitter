# RESUME — V1.2.6 (perbaikan auto-send pencarian luas)

Checkpoint: `candidate/v1.2.6` (branch dari `v1.2.5` @ `096b600`, commit `2258996`).

- Perbaikan: bila id kirim eksak tidak ditemukan → pencarian luas (view-id leaf "send"/bukan "sender" atau content-desc send/kirim, harus clickable) + tap fallback koordinat; traversal recycle-safe; log `XmsAutoSend`.
- Run `51715780031` SUCCESS: pair V1.2.5(v11)->V1.2.6(v12); signer `766938cd…c3bd`; SHA256 `a5527d0ddf4cca13d0bdce9868a0d38cc53dc4739ecbdeb132dfda30f223e6e3`; diunggah/terverifikasi di repo privat `v1.2.6/`.
- Baseline berikutnya: tag `v1.2.6` (belum dibuat; gunakan commit `2258996` atau buat tag).
- TERHANTAR: uji auto-send di HP bermasalah (agen tak punya perangkat). Minta pemilik pasang v1.2.6 di HP bermasalah, uji, dan laporkan hasil + (kalau gagal) log `XmsAutoSend` / model-Android-WhatsApp. Jangan rilis tanpa persetujuan; jangan ubah Smart Update produksi.

## Menunggu rilis (pemilik mengizinkan, syarat: uji HP berhasil)

- Uji `XMS-Smart-V1.2.6.apk` di 1 HP bermasalah.
- Jika berhasil: jalankan `Official Release` dari `main` dengan `tag=v1.2.6`, `commit=e1fc26270c48e8fa6c1cdc90d47cd4e4935d8741`, `publish=true`.
- Dry run `51867521383` PASS (tidak diterbitkan). Pembuatan tag saat publish belum teruji.
