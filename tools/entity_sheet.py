#!/usr/bin/env python3
"""把實體的模型和貼圖離線畫成一張圖，不用開遊戲就能看樣子。用法：entity_sheet.py out.png [編號 …]（不給編號＝全部）"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_entities import faces  # noqa: E402

RES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "mod", "src", "main", "resources")
ENT = {e["n"]: e for e in json.load(open(os.path.join(RES, "backrooms_entities.json"), encoding="utf-8"))}
MOD = json.load(open(os.path.join(RES, "backrooms_entity_models.json"), encoding="utf-8"))
LANG = json.load(open(os.path.join(RES, "assets/backrooms/lang/zh_tw.json"), encoding="utf-8"))
FONT = next((p for p in ("/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc", "/usr/share/fonts/truetype/wqy/wqy-zenhei.ttc") if os.path.exists(p)), None)


def rot(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return (np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]))


def draw(n, W=220, H=260, yaw=0.6, pitch=0.28):
    e = ENT[n]
    tex = np.array(Image.open(os.path.join(RES, f"assets/backrooms/textures/entity/e_{n}.png")).convert("RGBA")).astype(float)
    view = rot(pitch, 0, 0) @ rot(0, yaw, 0)
    quads, made = [], {}
    for p in MOD[e["arch"]]["parts"]:
        R, piv = rot(*p["rot"]), np.array(p["pivot"], float)
        if p.get("parent"):
            R0, p0 = made[p["parent"]]
            R, piv = R0 @ R, R0 @ piv + p0
        made[p["name"]] = R, piv
        for c in p["cubes"]:
            o, s = np.array(c["o"], float), np.array(c["s"], float)
            f = faces(c)
            # 每個面：左上角、u 方向、v 方向、法線（y 向下，臉朝 -z）
            X, Y, Z = np.eye(3)
            sides = {"front": (o + s[0] * X * 0, X * s[0], Y * s[1], -Z), "back": (o + X * s[0] + Z * s[2], -X * s[0], Y * s[1], Z),
                     "east": (o + Z * s[2], -Z * s[2], Y * s[1], -X), "west": (o + X * s[0], Z * s[2], Y * s[1], X),
                     "top": (o + Z * s[2], X * s[0], -Z * s[2], -Y), "bottom": (o + Y * s[1] + Z * s[2], X * s[0], -Z * s[2], Y)}
            for name, (a, du, dv, nrm) in sides.items():
                nv = view @ R @ nrm
                if nv[2] >= 0 or (min(s) == 0 and abs(nrm @ s) > 0):
                    continue
                light = 0.62 + 0.38 * max(0, float(nv @ np.array([-0.35, -0.75, -0.55])))
                u0, v0, fw, fh = f[name]
                for j in range(fh):
                    for i in range(fw):
                        t = tex[v0 + j, u0 + i]
                        if t[3] < 20:
                            continue
                        pts = [view @ (R @ (a + du * x / fw + dv * y / fh) + piv) for x, y in ((i, j), (i + 1, j), (i + 1, j + 1), (i, j + 1))]
                        quads.append((sum(q[2] for q in pts) / 4, pts, tuple(int(min(255, k * light)) for k in t[:3])))
    xs = [q[0] for _, ps, _ in quads for q in ps]
    ys = [q[1] for _, ps, _ in quads for q in ps]
    k = min((W - 24) / (max(xs) - min(xs)), (H - 56) / (max(ys) - min(ys)), 7) * 2
    cx, by = (max(xs) + min(xs)) / 2, max(ys)
    im = Image.new("RGB", (W * 2, H * 2), (112, 108, 96))
    d = ImageDraw.Draw(im)
    for _, ps, col in sorted(quads, key=lambda q: -q[0]):
        d.polygon([(W + (q[0] - cx) * k, H * 2 - 64 + (q[1] - by) * k) for q in ps], fill=col, outline=col)
    im = im.resize((W, H), Image.LANCZOS)
    ft = ImageFont.truetype(FONT, 14) if FONT else None
    ImageDraw.Draw(im).text((6, H - 22), f"{n} {LANG[f'entity.backrooms.e_{n}']}", font=ft, fill=(255, 240, 190))
    return im


def sheet(ids, out, cols=8, **kw):
    from concurrent.futures import ProcessPoolExecutor
    with ProcessPoolExecutor() as ex:
        ims = list(ex.map(draw, ids))
    w, h = ims[0].size
    s = Image.new("RGB", (w * min(cols, len(ims)), h * math.ceil(len(ims) / cols)), (112, 108, 96))
    for i, im in enumerate(ims):
        s.paste(im, (i % cols * w, i // cols * h))
    s.save(out)


if __name__ == "__main__":
    sheet([int(x) for x in sys.argv[2:]] or sorted(ENT), sys.argv[1])
