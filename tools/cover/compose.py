"""調色＋字標 → docs/cover/。compose.py 橫幅.npy 方形.npy 字型資料夾"""
import sys, os, base64, numpy as np, cv2, glob
import subprocess
OUT = os.path.abspath(os.path.dirname(__file__) + "/../../docs/cover"); os.makedirs(OUT, exist_ok=True)
from grade import grade
uri = lambda im: "data:image/png;base64," + base64.b64encode(cv2.imencode(".png", im[:, :, ::-1])[1]).decode()
b, q = uri(grade(sys.argv[1], .705, .5, True)), uri(grade(sys.argv[2], .5, .5, False))
from logo_box import box
L, (x0, y0, x1, y1) = box(sys.argv[3] + "/../logo.png"); k = 820 / (x1 - x0)                          # 字寬 820，左緣對齊 92
html = f"""<meta charset=utf-8><style>*{{margin:0}}body{{width:1920px;height:1080px;background:url({b}) 0 0/100% 100%;overflow:hidden}}img{{position:absolute;width:{L.shape[1] * k:.1f}px;left:{92 - x0 * k:.1f}px;top:{500 - (y0 + y1) / 2 * k:.1f}px}}</style>
<img src="{'data:image/png;base64,' + base64.b64encode(cv2.imencode('.png', L)[1]).decode()}">"""
page = sys.argv[3] + "/cover.html"; open(page, "w").write(html)
subprocess.run(["node", "-e", f"""const{{chromium}}=require('playwright');(async()=>{{const b=await chromium.launch();const p=await b.newPage({{viewport:{{width:1920,height:1080}}}});
await p.goto('file://{page}');await p.evaluate(()=>document.fonts.ready);await p.waitForTimeout(500);await p.screenshot({{path:'{OUT}/cover.png'}});await b.close()}})()"""], check=True)
q = grade(sys.argv[2], .5, .52, False)[:, :, ::-1]; cv2.imwrite(OUT + "/icon.png", cv2.resize(q, (512, 512), interpolation=cv2.INTER_AREA))
