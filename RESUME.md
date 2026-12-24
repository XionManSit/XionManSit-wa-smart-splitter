# RESUME — Smart Universal Update System V1

Checkpoint: `main` `a9afb97` (workflow universal + orchestrator, private-upload-v123 dihapus), kandidat `4854bb8` (V1.2.3 app/docs).

- Sistem: `universal-upload.yml` (reusable: build tanpa secrets → sign/upload di environment official-signing) + `upload-candidate.yml` (orchestrator dispatch dari main). Run penuh `51580191777` SUCCESS; SHA256 `f747dac7adaddeb17e218a2059c23a5f6b996073b5a80ba378f10155f7ea9fb7`; diunggah/terverifikasi di repo privat `v1.2.3/`.
- Config: repo variable publik `XMS_RELEASE_CERT_SHA256` (pin untuk build), secrets keystore/token hanya di job terlindungi, environment `official-signing` (policy: main only) tidak diubah.
- Berikutnya: lihat NEXT.md (pakai sistem ini untuk versi berikutnya; uji HP; keputusan rilis terpisah).
- Jangan merge source kandidat ke main; jangan ubah Smart Update produksi; jangan rilis tanpa persetujuan.
