"""調色＋排字 → docs/cover/。compose.py 橫幅.npy 方形.npy 字型資料夾"""
import sys, os, base64, numpy as np, cv2, glob
import subprocess
OUT = os.path.abspath(os.path.dirname(__file__) + "/../../docs/cover"); os.makedirs(OUT, exist_ok=True)
def grade(p, cx, cy, left):
    a = np.load(p).astype(np.float32); H, W = a.shape[:2]
    m = np.stack([cv2.medianBlur(a[..., i], 3) for i in range(3)], -1); a = np.where((a > m * 1.6 + .03), m, a)          # 去掉零星亮點
    big = cv2.GaussianBlur(np.clip(a - .55, 0, 2), (0, 0), H / 45) * .5 + cv2.GaussianBlur(np.clip(a - .55, 0, 2), (0, 0), H / 14) * .35; a = a + big   # 光暈
    yy, xx = np.mgrid[0:H, 0:W]; d = np.hypot((xx - cx * W) / H, (yy - cy * H) / H); v = np.clip(1.18 - np.clip(d - .3, 0, 9) * 1.15, .1, 1)
    if left: v = v * np.clip(.42 + (xx / W - .12) * 1.5, .3, 1)
    x = a * v[..., None] * .92; x = (x * (2.51 * x + .03)) / (x * (2.43 * x + .59) + .14); x = np.clip(x, 0, 1) ** (1 / 2.2)
    g = np.random.default_rng(1).normal(0, .012, (H, W, 1)); return (np.clip(x + g, 0, 1) * 255).astype(np.uint8)
uri = lambda im: "data:image/png;base64," + base64.b64encode(cv2.imencode(".png", im[:, :, ::-1])[1]).decode()
b, q = uri(grade(sys.argv[1], .705, .5, True)), uri(grade(sys.argv[2], .5, .5, False))
def face(fam, pat, w): return "".join(f"@font-face{{font-family:'{fam}';font-weight:{w};src:url(data:font/woff2;base64,{base64.b64encode(open(f, 'rb').read()).decode()})}}" for f in glob.glob(sys.argv[3] + pat)[:1])
css = face("bc", "/barlow/package/files/barlow-condensed-latin-600-normal.woff2", 600)
step = "".join(f'<i style="top:{k * .155 + k * k * .012:.3f}em;color:rgba({244 - k * 9},{232 - k * 14},{196 - k * 17},1)">{c}</i>' for k, c in enumerate("DESCENT"))
html = f"""<meta charset=utf-8><link rel=stylesheet href="tc/package/700.css"><style>{css}*{{margin:0}}body{{width:1920px;height:1080px;background:url({b}) 0 0/100% 100%;position:relative;overflow:hidden;font-family:bc;font-weight:600;color:#f4e8c4}}
.a{{position:absolute;left:104px;top:118px}}.k{{font-size:62px;letter-spacing:.235em}}.t{{font-size:232px;line-height:.86;margin-top:22px;margin-left:-8px;letter-spacing:-.005em}}i{{font-style:normal;position:relative;display:inline-block}}
.c{{position:absolute;left:104px;bottom:104px;font-family:'Noto Sans TC';font-weight:700;font-size:58px;letter-spacing:.14em;color:#e6d6a6}}</style>
<div class=a><div class=k>BACKROOMS</div><div class=t>LIMINAL<br>{step}</div></div><div class=c>後室：閾限下沉</div>"""
page = sys.argv[3] + "/cover.html"; open(page, "w").write(html)
subprocess.run(["node", "-e", f"""const{{chromium}}=require('playwright');(async()=>{{const b=await chromium.launch();const p=await b.newPage({{viewport:{{width:1920,height:1080}}}});
await p.goto('file://{page}');await p.evaluate(()=>document.fonts.ready);await p.waitForTimeout(500);await p.screenshot({{path:'{OUT}/cover.png'}});await b.close()}})()"""], check=True)
q = grade(sys.argv[2], .5, .52, False)[:, :, ::-1]; cv2.imwrite(OUT + "/icon.png", cv2.resize(q, (512, 512), interpolation=cv2.INTER_AREA))
