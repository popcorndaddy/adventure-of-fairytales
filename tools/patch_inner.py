"""Make an inner class public in a class file's InnerClasses attribute (compile-time stand-in for a Forge access transformer)."""
import struct, sys
def patch(data, inner_name):
    b = bytearray(data); i = 10
    cp_count = struct.unpack('>H', b[8:10])[0]; utf = {}; classes = {}; k = 1
    while k < cp_count:
        tag = b[i]
        if tag == 1:
            n = struct.unpack('>H', b[i+1:i+3])[0]; utf[k] = b[i+3:i+3+n].decode('utf8', 'replace'); i += 3 + n
        elif tag == 7: classes[k] = struct.unpack('>H', b[i+1:i+3])[0]; i += 3
        elif tag in (8, 16, 19, 20): i += 3
        elif tag == 15: i += 4
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18): i += 5
        elif tag in (5, 6): i += 9; k += 1
        else: raise ValueError(tag)
        k += 1
    i += 6
    ic = struct.unpack('>H', b[i:i+2])[0]; i += 2 + 2 * ic
    for _ in range(2):  # fields, methods
        n = struct.unpack('>H', b[i:i+2])[0]; i += 2
        for _ in range(n):
            i += 6; ac = struct.unpack('>H', b[i:i+2])[0]; i += 2
            for _ in range(ac): ln = struct.unpack('>I', b[i+2:i+6])[0]; i += 6 + ln
    ac = struct.unpack('>H', b[i:i+2])[0]; i += 2; hits = 0
    for _ in range(ac):
        name = utf[struct.unpack('>H', b[i:i+2])[0]]; ln = struct.unpack('>I', b[i+2:i+6])[0]
        if name == 'InnerClasses':
            n = struct.unpack('>H', b[i+6:i+8])[0]; j = i + 8
            for _ in range(n):
                inner = struct.unpack('>H', b[j:j+2])[0]
                if utf.get(classes.get(inner)) == inner_name:
                    fl = struct.unpack('>H', b[j+6:j+8])[0]; fl = (fl & ~0x0006) | 0x0001
                    b[j+6:j+8] = struct.pack('>H', fl); hits += 1
                j += 8
        i += 6 + ln
    return bytes(b), hits
if __name__ == '__main__':
    import zipfile, shutil
    jar, inner = sys.argv[1], sys.argv[2]
    outer = inner.split('$')[0] + '.class'; own = inner + '.class'
    src = zipfile.ZipFile(jar); tmp = jar + '.tmp'
    with zipfile.ZipFile(tmp, 'w', zipfile.ZIP_DEFLATED) as out:
        for it in src.infolist():
            d = src.read(it.filename)
            if it.filename in (outer, own):
                d, h = patch(d, inner); print(it.filename, 'patched', h)
                if it.filename == own:  # the inner class's own top-level flags too
                    pass
            out.writestr(it, d)
    src.close(); shutil.move(tmp, jar)
