"""Local classroom REST API, no third-party packages required.
Run on the PC, keep it bound to loopback; emulator reaches it via 10.0.2.2.
"""
import argparse
import hmac
import json
import os
import tempfile
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path

MAX_BYTES = 20 * 1024 * 1024
PATH = '/api/v1/inventory'


def validate(data):
    if not isinstance(data, dict) or data.get('version') != 1:
        return False
    items, events = data.get('equipment'), data.get('history')
    if not isinstance(items, list) or not isinstance(events, list) or len(items) > 1000 or len(events) > 20000:
        return False
    item_keys = {'id', 'inventory', 'name', 'category', 'location', 'responsible', 'status', 'notes', 'updated', 'photo'}
    event_keys = {'id', 'equipment_id', 'inventory', 'action', 'before', 'after', 'actor', 'date'}
    ids, inventories, history_ids = set(), set(), set()
    statuses = {'STOCK', 'ACTIVE', 'REPAIR', 'RETIRED'}
    categories = {'PC', 'LAPTOP', 'MONITOR', 'PRINTER', 'NETWORK', 'OTHER'}
    for item in items:
        if not isinstance(item, dict) or set(item) != item_keys:
            return False
        if not all(isinstance(item[k], str) for k in item_keys - {'updated', 'photo'}):
            return False
        if not item['id'] or not item['inventory'] or not item['name'].strip() or not item['location'].strip():
            return False
        if item['status'] not in statuses or item['category'] not in categories:
            return False
        if item['status'] == 'ACTIVE' and not item['responsible'].strip():
            return False
        if not isinstance(item['updated'], int) or (item['photo'] is not None and not isinstance(item['photo'], str)):
            return False
        key = item['inventory'].strip().lower()
        if item['id'] in ids or key in inventories:
            return False
        ids.add(item['id']); inventories.add(key)
    for event in events:
        if not isinstance(event, dict) or set(event) != event_keys:
            return False
        if not all(isinstance(event[k], str) for k in event_keys - {'date'}) or not isinstance(event['date'], int):
            return False
        if event['action'] not in {'CREATE', 'UPDATE', 'STATUS', 'DELETE'} or event['before'] not in statuses | {''} or event['after'] not in statuses | {''}:
            return False
        if not event['id'] or event['id'] in history_ids:
            return False
        history_ids.add(event['id'])
    return True


def make_handler(store, key):
    store = Path(store)
    class Handler(BaseHTTPRequestHandler):
        def reply(self, status, data):
            raw = json.dumps(data, ensure_ascii=False).encode('utf-8')
            self.send_response(status)
            self.send_header('Content-Type', 'application/json; charset=utf-8')
            self.send_header('Content-Length', str(len(raw)))
            self.end_headers()
            self.wfile.write(raw)

        def allowed(self):
            if self.path != PATH:
                self.reply(404, {'error': 'not found'}); return False
            supplied = self.headers.get('Authorization', '')
            if not hmac.compare_digest(supplied.encode(), ('Bearer ' + key).encode()):
                self.reply(401, {'error': 'unauthorized'}); return False
            return True

        def do_GET(self):
            if not self.allowed(): return
            if not store.exists():
                self.reply(404, {'error': 'upload a snapshot first'}); return
            try:
                data = json.loads(store.read_text(encoding='utf-8'))
                if not validate(data): raise ValueError('invalid stored snapshot')
            except (OSError, ValueError):
                self.reply(500, {'error': 'cannot read snapshot'}); return
            self.reply(200, data)

        def do_PUT(self):
            if not self.allowed(): return
            try:
                length = int(self.headers.get('Content-Length', '0'))
                if not 0 < length <= MAX_BYTES:
                    self.reply(413, {'error': 'invalid body size'}); return
                raw = self.rfile.read(length)
                data = json.loads(raw.decode('utf-8'))
                if not validate(data): raise ValueError('invalid snapshot')
            except (ValueError, UnicodeError):
                self.reply(400, {'error': 'invalid snapshot'}); return
            temp = None
            try:
                store.parent.mkdir(parents=True, exist_ok=True)
                with tempfile.NamedTemporaryFile(dir=store.parent, delete=False) as f:
                    temp = Path(f.name)
                    f.write(raw)
                os.replace(temp, store)
                self.reply(200, {'ok': True, 'count': len(data['equipment'])})
            except OSError:
                self.reply(500, {'error': 'cannot save snapshot'})
            finally:
                if temp is not None and temp.exists(): temp.unlink()
    return Handler


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--port', type=int, default=8765)
    parser.add_argument('--store', type=Path, default=Path(__file__).with_name('inventory.json'))
    args = parser.parse_args()
    key = os.environ.get('INVENTORY_API_KEY', 'demo-inventory-key')
    if not key: raise SystemExit('INVENTORY_API_KEY must not be empty')
    with HTTPServer(('127.0.0.1', args.port), make_handler(args.store, key)) as httpd:
        print(f'Inventory API: http://127.0.0.1:{args.port}{PATH}', flush=True)
        httpd.serve_forever()
