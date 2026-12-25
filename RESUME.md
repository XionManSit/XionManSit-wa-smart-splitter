# RESUME — V1.2.5 (perbaikan auto-click)

Checkpoint: `candidate/v1.2.5` (branch dari `v1.2.4` @ `9695134`, commit `096b600`).

- Perbaikan: auto-send fallback — `ACTION_CLICK` lalu tap koordinat `dispatchGesture` (StrokeDescription 50 ms) bila ditolak/tidak clickable; syarat `isClickable()` dilepas.
- Run `51713160134` SUCCESS: pair V1.2.4(v10)->V1.2.5(v11); signer `766938cd…c3bd`; SHA256 `4b3e5039fab0221d5df3e275787d3b96912cfa646801ef4c115608543888010c`; diunggah/terverifikasi di repo privat `v1.2.5/`.
- Baseline berikutnya: tag `v1.2.4` (belum dibuat; gunakan commit `9695134` atau buat tag).
- TERHANTAR: uji auto-click di HP bermasalah (agen tak punya perangkat). Minta pemilik pasang v1.2.5 di HP bermasalah, uji auto-send, dan laporkan hasil + (kalau gagal) model/Android/WhatsApp + alasan yang ditampilkan app. Jangan rilis tanpa persetujuan; jangan ubah Smart Update produksi.
