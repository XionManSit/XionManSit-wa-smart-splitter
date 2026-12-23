# XMS WA Business Sandbox

Prototipe eksperimental untuk mengirim maksimal lima pesan teks sintetis melalui **Meta WhatsApp Cloud API** dari **nomor uji Meta** ke penerima uji yang sudah diverifikasi dan memberi persetujuan.

Modul ini terpisah dari APK XMS WA Smart. Tidak ada otomasi aplikasi WhatsApp pribadi, tidak ada Accessibility Service, dan tidak ada pengiriman massal. Full Auto Send untuk akun WhatsApp pribadi tetap **BLOCKED**.

## Batasan yang wajib dipatuhi

- Gunakan **Phone Number ID nomor uji Meta**, bukan nomor produksi. Jangan pasang metode pembayaran pada akun uji.
- Hanya kirim ke penerima yang terdaftar di allowlist uji Meta (maksimal lima nomor) dan sudah setuju menerima pesan uji.
- Penerima harus mengirim pesan ke nomor uji terlebih dahulu agar jendela layanan 24 jam terbuka. Jangan kirim di luar jendela tersebut; skrip ini hanya mengirim teks layanan biasa, bukan template.
- Meta membatasi nomor uji hanya ke penerima terdaftar. Sejak 1 Oktober 2026, 1.000 pesan layanan pertama per bulan per nomor bisnis gratis; setelah itu atau jika akun memiliki metode pembayaran, tagihan dapat muncul. Program tidak dapat memverifikasi status akun Anda, jadi pastikan sendiri akun uji tidak memiliki metode pembayaran.
- Token sementara Meta dimasukkan lewat terminal dan tidak ditampilkan. Jangan pernah mengirim token, kata sandi, atau kredensial lewat chat, repo, atau log. Token sementara biasanya kedaluwarsa dalam 60 menit.
- Message ID hanya bukti API menerima permintaan, bukan bukti pesan sudah dibaca atau sampai. Jangan retry otomatis; cek chat uji dulu bila hasil tidak pasti.

## Pengujian lokal

Jalankan dari direktori ini:

```sh
python3 -W error::ResourceWarning -m unittest -v
```

Tes memakai server tiruan lokal dan tidak menghubungi Meta.

## Pratinjau (tanpa koneksi)

```sh
python3 sandbox_send.py --graph-version v27.0 --test-phone-id 123123 \
  --recipient 08123456789 --file pesan-uji.txt
```

Nomor Indonesia `08...`, `628...`, dan `+628...` dinormalisasi ke format internasional. Default-nya hanya pratinjau; tidak ada koneksi ke Meta.

## Pengiriman nyata ke nomor uji

1. Buka Meta for Developers > aplikasi Anda > WhatsApp > API Setup. Pilih nomor uji, catat **Phone Number ID** dan versi Graph API.
2. Tambahkan satu nomor penerima uji yang Anda kuasai atau yang pemiliknya setuju, lalu selesaikan verifikasi OTP. Jangan memakai nomor pelanggan.
3. Dari nomor penerima itu, kirim pesan ke nomor uji agar jendela layanan 24 jam terbuka.
4. Jalankan dari terminal interaktif:

```sh
python3 sandbox_send.py --graph-version v27.0 --test-phone-id 123123 \
  --recipient 08123456789 --file pesan-uji.txt --send
```

5. Ketik `UJI META` saat diminta, lalu masukkan token sementara Meta tanpa menampilkannya di layar.
6. Cocokkan urutan dan jumlah pesan yang benar-benar tiba di chat uji. Jika gagal atau waktu habis, periksa chat sebelum mengulang agar tidak mengirim ganda.

Jeda antaritem mengikuti preset 1, 2, 3, atau 5 detik seperti APK (`--delay 2` default). Pengiriman berhenti pada kegagalan pertama tanpa mencoba ulang.

Dokumentasi resmi:

- https://developers.facebook.com/docs/whatsapp/cloud-api/overview
- https://developers.facebook.com/documentation/business-messaging/whatsapp/get-started
- https://business.whatsapp.com/products/platform-pricing
