#!/usr/bin/env python3
"""Standalone Meta WhatsApp Cloud API sandbox sender.

This is an experimental CLI for Meta's test phone number and verified test
recipients only. It is not part of the Android APK, does not automate the
WhatsApp consumer app, and is not a production or bulk sender.
"""
import argparse
import getpass
import json
from pathlib import Path
import re
import sys
import time
from urllib.error import HTTPError, URLError
from urllib.request import HTTPRedirectHandler, Request, build_opener

MAX_MESSAGES = 5
MAX_CHARS = 500
DELAYS = (1, 2, 3, 5)


class SendError(Exception):
    pass


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, *args, **kwargs):
        return None


def normalize_recipient(value):
    """Normalize an Indonesian number like the Android NumberedEditor flow."""
    trimmed = value.strip()
    international = trimmed.startswith('+')
    digits = []
    for index, char in enumerate(trimmed):
        if index == 0 and international:
            continue
        if '0' <= char <= '9':
            digits.append(char)
        elif not (char.isspace() or char in '-().'):
            raise ValueError('Nomor tujuan mengandung karakter tidak valid.')
    number = ''.join(digits)
    if not international:
        if number.startswith('08'):
            number = '62' + number[1:]
        elif not number.startswith('628'):
            raise ValueError('Gunakan nomor Indonesia 08..., 628..., atau +628....')
    minimum = 10 if number.startswith('628') else 7
    if not minimum <= len(number) <= 15 or number.startswith('0'):
        raise ValueError('Panjang atau awalan nomor tujuan tidak valid.')
    return number


def send_one(endpoint, token, recipient, line, opener):
    body = {'messaging_product': 'whatsapp', 'recipient_type': 'individual',
            'to': recipient, 'type': 'text', 'text': {'preview_url': False, 'body': line}}
    request = Request(endpoint, method='POST', data=json.dumps(body).encode('utf-8'),
                      headers={'Authorization': f'Bearer {token}', 'Content-Type': 'application/json'})
    try:
        with opener.open(request, timeout=15) as response:
            data = json.loads(response.read(65536))
        message_id = data['messages'][0]['id']
        if not isinstance(message_id, str) or not re.fullmatch(r'[A-Za-z0-9._+/=-]+', message_id):
            raise ValueError('invalid message ID')
    except HTTPError as exc:
        status = exc.code
        exc.close()
        raise SendError(f'Meta menolak permintaan (HTTP {status}); cek pengaturan/jendela layanan di Meta.') from None
    except (OSError, URLError, ValueError, KeyError, TypeError, IndexError):
        raise SendError('Hasil permintaan tidak pasti. Cek chat uji sebelum mencoba lagi.') from None
    return message_id


def send_queue(endpoint, token, recipient, lines, opener, delay, sleep, report):
    if not lines:
        raise ValueError('Antrean pesan kosong.')
    if delay not in DELAYS:
        raise ValueError('Jeda harus 1, 2, 3, atau 5 detik.')
    for index, line in enumerate(lines, start=1):
        if index > 1:
            sleep(delay)
        try:
            receipt = send_one(endpoint, token, recipient, line, opener)
        except SendError as exc:
            raise SendError(f'Berhenti di item {index}/{len(lines)}. {exc}') from None
        report(f'{index}/{len(lines)} diterima API: {receipt} (belum bukti pesan sampai)')


def split_messages(text):
    lines = [line for line in text.splitlines() if line.strip()]
    if not 1 <= len(lines) <= MAX_MESSAGES or any(len(line) > MAX_CHARS for line in lines):
        raise ValueError('Gunakan 1-5 baris pesan sintetis, maksimum 500 karakter per baris.')
    return lines


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--graph-version', required=True, help='Versi dari API Setup Meta, misalnya v27.0')
    parser.add_argument('--test-phone-id', required=True, help='Phone Number ID dari pengirim uji Meta')
    parser.add_argument('--recipient', required=True, help='Nomor uji terdaftar: 08..., 628..., atau +628...')
    parser.add_argument('--file', required=True, type=Path, help='File teks UTF-8 berisi pesan sintetis')
    parser.add_argument('--delay', type=int, choices=DELAYS, default=2)
    parser.add_argument('--send', action='store_true', help='Benar-benar kirim ke Meta; default hanya pratinjau')
    args = parser.parse_args(argv)
    if (not re.fullmatch(r'v[1-9][0-9]{0,2}\.[0-9]+', args.graph_version)
            or not re.fullmatch(r'[0-9]{1,30}', args.test_phone_id)):
        parser.error('Versi Graph atau Phone Number ID tidak valid.')
    try:
        recipient = normalize_recipient(args.recipient)
        lines = split_messages(args.file.read_text(encoding='utf-8'))
    except (OSError, ValueError) as exc:
        parser.error(str(exc))
    print(f'{len(lines)} pesan sintetis ke +{recipient}, jeda {args.delay} detik.')
    for index, line in enumerate(lines, start=1):
        print(f'{index}: {line!r}')
    if not args.send:
        print('Pratinjau saja: tidak ada koneksi ke Meta.')
        return 0
    if not (sys.stdin.isatty() and sys.stderr.isatty()):
        parser.error('Pengiriman hanya dari terminal interaktif.')
    print('Lanjut hanya jika ID adalah nomor uji Meta tanpa metode bayar, penerima uji '
          'sudah terdaftar dan setuju, dan baru saja mengirim pesan ke nomor uji Meta.')
    if input('Untuk menegaskan semuanya, ketik UJI META: ') != 'UJI META':
        print('Dibatalkan; tidak ada pesan dikirim.')
        return 1
    token = getpass.getpass('Token sementara Meta (tidak ditampilkan): ').strip()
    if not token or not token.isascii() or any(not 33 <= ord(c) <= 126 for c in token):
        parser.error('Token tidak valid.')
    endpoint = f'https://graph.facebook.com/{args.graph_version}/{args.test_phone_id}/messages'
    try:
        send_queue(endpoint, token, recipient, lines, build_opener(NoRedirect()), args.delay, time.sleep, print)
    except SendError as exc:
        print(exc, file=sys.stderr)
        return 1
    return 0


if __name__ == '__main__':
    raise SystemExit(main())
