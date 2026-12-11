import json
import tempfile
import threading
import unittest
import urllib.error
import urllib.request
from pathlib import Path
from http.server import HTTPServer
from server import make_handler

class ApiTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.store = Path(self.tmp.name) / 'data.json'
        self.server = HTTPServer(('127.0.0.1', 0), make_handler(self.store, 'test-key'))
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.url = f'http://127.0.0.1:{self.server.server_port}/api/v1/inventory'
        self.payload = {'version': 1, 'equipment': [{'id':'1','inventory':'IT-100','name':'PC','category':'PC','location':'Office','responsible':'','status':'STOCK','notes':'','updated':1,'photo':None}], 'history': []}
    def tearDown(self):
        self.server.shutdown(); self.server.server_close(); self.thread.join(); self.tmp.cleanup()
    def request(self, method='GET', payload=None, key='test-key'):
        data = None if payload is None else json.dumps(payload).encode()
        req = urllib.request.Request(self.url, data=data, method=method, headers={'Authorization':'Bearer '+key,'Content-Type':'application/json'})
        with urllib.request.urlopen(req, timeout=3) as r: return json.load(r)
    def test_roundtrip(self):
        self.assertEqual(self.request('PUT',self.payload)['count'],1)
        self.assertEqual(self.request(),self.payload)
    def test_unauthorized(self):
        with self.assertRaises(urllib.error.HTTPError) as e: self.request(key='wrong')
        self.assertEqual(e.exception.code,401)
    def test_empty_server(self):
        with self.assertRaises(urllib.error.HTTPError) as e: self.request()
        self.assertEqual(e.exception.code,404)
    def test_invalid_preserves_data(self):
        self.request('PUT',self.payload)
        with self.assertRaises(urllib.error.HTTPError) as e: self.request('PUT',{'version':9})
        self.assertEqual(e.exception.code,400)
        self.assertEqual(self.request(),self.payload)
    def test_duplicate_rejected(self):
        self.payload['equipment'].append(dict(self.payload['equipment'][0],id='2',inventory='it-100'))
        with self.assertRaises(urllib.error.HTTPError) as e: self.request('PUT',self.payload)
        self.assertEqual(e.exception.code,400)
    def test_active_requires_responsible(self):
        self.payload['equipment'][0]['status']='ACTIVE'
        with self.assertRaises(urllib.error.HTTPError) as e: self.request('PUT',self.payload)
        self.assertEqual(e.exception.code,400)
if __name__ == '__main__': unittest.main()
