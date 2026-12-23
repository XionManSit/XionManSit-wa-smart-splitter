import io
import json
from contextlib import redirect_stdout
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from tempfile import TemporaryDirectory
from threading import Thread
import unittest
from urllib.request import build_opener

from sandbox_send import NoRedirect, SendError, main, normalize_recipient, send_queue, split_messages


class ApiTest(unittest.TestCase):
    def setUp(self):
        self.requests = []
        self.replies = []
        requests = self.requests
        replies = self.replies

        class Handler(BaseHTTPRequestHandler):
            def do_POST(self):
                body = self.rfile.read(int(self.headers['Content-Length']))
                requests.append((self.path, self.headers['Authorization'], json.loads(body)))
                status, result = replies.pop(0)
                self.send_response(status)
                if status == 307:
                    self.send_header('Location', '/unexpected')
                self.end_headers()
                self.wfile.write(json.dumps(result).encode())

            def log_message(self, *args):
                pass

        server = ThreadingHTTPServer(('127.0.0.1', 0), Handler)
        worker = Thread(target=server.serve_forever, daemon=True)
        worker.start()
        self.addCleanup(server.server_close)
        self.addCleanup(worker.join)
        self.addCleanup(server.shutdown)
        self.endpoint = f'http://127.0.0.1:{server.server_port}/v27.0/123/messages'
        self.events = []
        self.delays = []

    def send(self, lines):
        send_queue(self.endpoint, 'dummy', '6280000000000', lines,
                   build_opener(NoRedirect()), 2, self.delays.append, self.events.append)

    def test_order_duplicates_delay_and_receipts(self):
        self.replies[:] = [(200, {'messages': [{'id': f'wamid.test{i}'}]}) for i in range(3)]
        self.send(split_messages('uji α\n\nulang\nulang\n'))
        self.assertEqual([body['text']['body'] for _, _, body in self.requests], ['uji α', 'ulang', 'ulang'])
        for path, auth, body in self.requests:
            self.assertEqual((path, auth, body['to'], body['type']),
                             ('/v27.0/123/messages', 'Bearer dummy', '6280000000000', 'text'))
        self.assertEqual(self.delays, [2, 2])
        self.assertIn('3/3 diterima API: wamid.test2', self.events[-1])

    def test_rejection_stops_without_retry(self):
        self.replies[:] = [(200, {'messages': [{'id': 'wamid.test'}]}), (429, {})]
        with self.assertRaisesRegex(SendError, '2/3.*HTTP 429'):
            self.send(['a', 'b', 'c'])
        self.assertEqual(len(self.requests), 2)

    def test_redirect_is_not_followed(self):
        self.replies[:] = [(307, {})]
        with self.assertRaisesRegex(SendError, 'HTTP 307'):
            self.send(['a'])
        self.assertEqual(len(self.requests), 1)

    def test_malformed_receipt_stops(self):
        self.replies[:] = [(200, {'messages': [{'id': '\x1b[2J'}]})]
        with self.assertRaisesRegex(SendError, 'tidak pasti'):
            self.send(['a', 'b'])
        self.assertEqual(len(self.requests), 1)

    def test_missing_message_id_is_uncertain(self):
        self.replies[:] = [(200, {'messages': []})]
        with self.assertRaisesRegex(SendError, 'tidak pasti'):
            self.send(['a', 'b'])
        self.assertEqual(len(self.requests), 1)

    def test_queue_limits(self):
        for text in ('\n', 'x\n' * 6, 'x' * 501):
            with self.subTest(length=len(text)), self.assertRaises(ValueError):
                split_messages(text)

    def test_invalid_delay_is_rejected_before_network(self):
        with self.assertRaises(ValueError):
            send_queue(self.endpoint, 'dummy', '6280000000000', ['a'],
                       build_opener(NoRedirect()), 4, self.delays.append, self.events.append)
        self.assertEqual(self.requests, [])

    def test_recipient_normalization(self):
        for value in ('08123456789', '628123456789', '+628123456789', '+62 812-3456-789'):
            with self.subTest(value=value):
                self.assertEqual(normalize_recipient(value), '628123456789')
        for value in ('', '12345', '0812abc', '9123456789', '+0123456789'):
            with self.subTest(value=value), self.assertRaises(ValueError):
                normalize_recipient(value)

    def test_preview_makes_no_connection(self):
        with TemporaryDirectory() as directory:
            source = Path(directory) / 'pesan.txt'
            source.write_text('satu\n\ndua\n', encoding='utf-8')
            output = io.StringIO()
            with redirect_stdout(output):
                self.assertEqual(main(['--graph-version', 'v27.0', '--test-phone-id', '123',
                                       '--recipient', '08123456789', '--file', str(source)]), 0)
        self.assertIn('Pratinjau saja', output.getvalue())
        self.assertIn('2 pesan sintetis ke +628123456789', output.getvalue())
