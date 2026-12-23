"""檢查生成器裡 m("…") 用到的方塊，都有真的定義（要先跑過 gen_data.py）。"""
import glob, os, re, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blocks3 import BLOCKS3
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "mod", "src", "main")
have = {os.path.basename(f)[:-5] for f in glob.glob(root + "/resources/assets/backrooms/blockstates/*.json")} | {b[0] for b in BLOCKS3}
bad = []
for f in glob.glob(root + "/java/dev/backrooms/gen/*.java"):
    t = open(f, encoding="utf-8").read()
    for m in re.finditer(r'\bm\("(\w+)"(\s*\+)?', t):
        ok = any(h.startswith(m[1]) for h in have) if m[2] else m[1] in have
        if not ok: bad.append((os.path.basename(f), m[1]))
print("缺少：", bad) if bad else print("方塊名稱都對得上")
sys.exit(bool(bad))
import collections, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blocks3 import BLOCKS3  # noqa: E402
dup = [k for k, c in collections.Counter(b[0] for b in BLOCKS3).items() if c > 1]
if dup: print("方塊 id 重複（遊戲會開不起來）：", dup); sys.exit(1)
