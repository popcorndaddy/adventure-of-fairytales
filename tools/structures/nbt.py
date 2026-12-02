"""Minimal NBT writer (gzip) for structure templates."""
import struct, gzip, io
class Byte(int): pass
class Short(int): pass
class Long(int): pass
class Float(float): pass
class IntArr(list): pass
def _payload(v, out):
    if isinstance(v, Byte): out.write(struct.pack('>b', v)); return 1
    if isinstance(v, Short): out.write(struct.pack('>h', v)); return 2
    if isinstance(v, Long): out.write(struct.pack('>q', v)); return 4
    if isinstance(v, bool): out.write(struct.pack('>b', int(v))); return 1
    if isinstance(v, int): out.write(struct.pack('>i', v)); return 3
    if isinstance(v, Float): out.write(struct.pack('>f', v)); return 5
    if isinstance(v, float): out.write(struct.pack('>d', v)); return 6
    if isinstance(v, str): b = v.encode('utf-8'); out.write(struct.pack('>H', len(b)) + b); return 8
    if isinstance(v, IntArr): out.write(struct.pack('>i', len(v))); [out.write(struct.pack('>i', i)) for i in v]; return 11
    if isinstance(v, list):
        if not v: out.write(struct.pack('>bi', 0, 0)); return 9
        t = _tag(v[0]); out.write(struct.pack('>bi', t, len(v)))
        for e in v: _payload(e, out)
        return 9
    if isinstance(v, dict):
        for k, e in v.items():
            buf = io.BytesIO(); t = _payload(e, buf)
            kb = k.encode('utf-8'); out.write(struct.pack('>bH', t, len(kb)) + kb + buf.getvalue())
        out.write(b'\x00'); return 10
    raise TypeError(type(v))
def _tag(v):
    return _payload(v, io.BytesIO())
def write(path, root):
    buf = io.BytesIO(); buf.write(struct.pack('>bH', 10, 0)); _payload(root, buf)
    with gzip.open(path, 'wb') as f: f.write(buf.getvalue())
