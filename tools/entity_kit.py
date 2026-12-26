#!/usr/bin/env python3
"""實體身體的零件庫：骨架（人形、野獸、鳥、多足、蛇、幽靈）、材質、臉。每一種實體的設定在 entity_bodies.py。

座標：y 向下，腳在 24，臉朝 -z。子部位（parent）的座標相對於父部位。顏色一律 0xRRGGBB。
settle() 會算出實際的最高、最低點，把腳放到地上，順便得到碰撞箱大小。
"""
import math

import numpy as np

import entity_models as em

P = math.pi
SIDES = ((-1, "r"), (1, "l"))
ARCH3, PAINT3, SCALE = {}, {}, {}


def rot(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return (np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]))


def ball(x, y, z, r, c, m="skin"):
    """三個交叉的方塊，看起來是圓的。"""
    a = round(r * 0.72 * 2) / 2
    return [(x - r, y - a, z - a, 2 * r, 2 * a, 2 * a, c, m), (x - a, y - r, z - a, 2 * a, 2 * r, 2 * a, c, m), (x - a, y - a, z - r, 2 * a, 2 * a, 2 * r, c, m)]


class Body:
    def __init__(self):
        self.parts, self.ops = [], []

    def a(self, name, pivot, cubes, anim=None, rot=(0, 0, 0), parent=None, **kw):
        out = []
        for c in cubes:
            c = list(c) + [0x808080, "skin"][len(c) - 6:] if len(c) < 8 else list(c)
            c[3:6] = [0 if v == 0 else max(1, round(v)) for v in c[3:6]]
            out.append(tuple(c))
        d = em.part(name, pivot, out, anim, rot, **kw)
        if parent:
            d["parent"] = parent
        self.parts.append(d)
        return self

    def add(self, part, *cubes):
        """在已有的部位上加方塊。"""
        d = next(p for p in self.parts if p["name"] == part)
        t = Body().a("x", (0, 0, 0), cubes).parts[0]["cubes"]
        d["cubes"] += t
        return self

    def drop(self, *names):
        self.parts = [p for p in self.parts if not any(p["name"].startswith(n) for n in names)]
        return self

    def paint(self, f):
        self.ops.append(f)
        return self

    def bounds(self):
        made, lo, hi = {}, np.full(3, 1e9), np.full(3, -1e9)
        for p in self.parts:
            R, v = rot(*p["rot"]), np.array(p["pivot"], float)
            if p.get("parent"):
                R0, v0 = made[p["parent"]]
                R, v = R0 @ R, R0 @ v + v0
            made[p["name"]] = R, v
            for c in p["cubes"]:
                for k in np.ndindex(2, 2, 2):
                    q = R @ (np.array(c["o"]) + np.array(c["s"]) * k) + v
                    lo, hi = np.minimum(lo, q), np.maximum(hi, q)
        return lo, hi


def reg(n, b, s=1.0, fly=False, w=None, h=None, static=False, hover=0):
    lo, hi = b.bounds()
    d = 24 - hover - hi[1]
    for p in b.parts:
        if "parent" not in p:
            p["pivot"][1] = round(p["pivot"][1] + d, 3)
    height = h or max(0.25, (24 - lo[1] - d) / 16 * 0.96)
    width = w or min(1.6, max(0.3, min(hi[0] - lo[0], hi[2] - lo[2]) / 16 * 0.85))
    a = f"x{n}"
    ARCH3[a] = dict(dims=(round(width, 2), round(height, 2)), parts=b.parts, **({"fly": True} if fly else {}), **({"static": True} if static else {}))
    PAINT3[a] = lambda P_, ops=tuple(b.ops): [f(P_) for f in ops]
    SCALE[n] = s
    return b


# ---------------- 臉 ----------------
def face(part, i=0, eyes="human", c=0x2A2A34, mouth="line", mc=0x5A3028, side="front", y=None, white=0xF0ECE4, blush=None, brow=None):
    """eyes: human 眼白＋瞳孔｜dot 小點｜glow 發光｜slit 發光細縫｜hollow 黑洞｜pit 黑洞裡一點光｜wide 大白眼｜many 一堆｜one 一隻大眼｜closed｜x｜none"""
    def f(P_):
        x0, y0, w, h = P_.at(part, i, side)
        ey = int(h * 0.4) if y is None else y
        L, R = max(0, int(w * 0.2)), w - 1 - max(0, int(w * 0.2))
        px = lambda *a, **k: P_.px(part, i, side, *a, **k)
        big = w >= 7
        for e, s in ((L, 1), (R, -1)):
            if eyes == "human":
                px(e, ey, white), px(e + s, ey, c)
                if big and h >= 8:
                    px(e, ey + 1, white), px(e + s, ey + 1, c)
            elif eyes == "dot":
                px(e, ey, c)
                big and px(e, ey + 1, c)
            elif eyes in ("glow", "slit"):
                px(e, ey, c, True), px(e + s, ey, c, True)
                if eyes == "glow" and big:
                    px(e, ey + 1, c, True)
            elif eyes == "hollow":
                P_.rect(part, i, side, min(e, e + s), ey, 2, 3 if big else 2, 0x0C0808)
            elif eyes == "pit":
                P_.rect(part, i, side, min(e, e + s), ey - (1 if big else 0), 2, 3 if big else 2, 0x0C0808)
                px(e + s * 0, ey, c, True)
            elif eyes == "wide":
                P_.rect(part, i, side, min(e, e + s), ey - 1, 2, 3, white)
                px(e + s, ey, c)
            elif eyes == "closed":
                px(e, ey + 1, c), px(e + s, ey + 1, c)
            elif eyes == "x":
                for a, b in ((0, 0), (1, 1), (0, 1), (1, 0)):
                    px(e + s * a, ey + b, c) if (a + b) % 2 == 0 else None
            if brow is not None and big:
                px(e, ey - 1, brow), px(e + s, ey - 1, brow)
            if blush is not None:
                px(e, ey + 2, blush)
        if eyes == "many":
            for a, b in ((1, 1), (w - 2, 1), (0, 3), (w - 1, 3), (2, 3), (w - 3, 3), (1, 5), (w - 2, 5)):
                if b < h:
                    px(a, b, c, True)
        if eyes == "one":
            m = w // 2
            for a in range(-2, 3):
                for b in range(-1, 2):
                    if abs(a) + abs(b) < 3:
                        px(m + a, ey + b, white, True)
            px(m, ey, c)
        my = min(h - 1, ey + 3)
        m0, m1 = L, R
        if mouth == "line":
            [px(a, my, mc) for a in range(m0 + 1, m1)]
        elif mouth == "smile":
            [px(a, my, mc) for a in range(m0 + 1, m1)]
            px(m0, my - 1, mc), px(m1, my - 1, mc)
        elif mouth == "frown":
            [px(a, my, mc) for a in range(m0 + 1, m1)]
            px(m0, min(h - 1, my + 1), mc), px(m1, min(h - 1, my + 1), mc)
        elif mouth == "teeth":
            for a in range(m0, m1 + 1):
                px(a, my, 0xE8E0C8 if a % 2 else 0x180808), px(a, min(h - 1, my + 1), 0x180808 if a % 2 else 0xE8E0C8)
        elif mouth == "open":
            P_.rect(part, i, side, m0 + 1, my - 1, max(1, m1 - m0 - 1), min(3, h - my + 1), 0x1A0608)
        elif mouth == "grin":
            for a in range(m0, m1 + 1):
                px(a, my, 0xF0ECE0)
            px(m0, my - 1, 0xF0ECE0), px(m1, my - 1, 0xF0ECE0)
    return f


def dots(part, i, sides, col, step=3, lit=False, off=0):
    def f(P_):
        for s in sides:
            x0, y0, w, h = P_.at(part, i, s)
            for y in range(1, h, step):
                for x in range((y // step + off) % 2 * (step // 2) + 1, w, step):
                    P_.px(part, i, s, x, y, col, lit)
    return f


def stripe(part, i, sides, col, step=3, vert=True, mul=None):
    def f(P_):
        for s in sides:
            x0, y0, w, h = P_.at(part, i, s)
            for y in range(h):
                for x in range(w):
                    if (x if vert else y) % step == 1:
                        P_.mul(part, i, s, x, y, mul) if mul else P_.px(part, i, s, x, y, col)
    return f


def stains(parts, col, k=10, r=3, sides=("front", "east", "west", "back")):
    def f(P_):
        for _ in range(k):
            n = P_.rnd.choice(parts)
            P_.blot(n, 0, P_.rnd.choice(sides), r, col)
    return f


def px(part, i, side, pts, col, lit=False):
    return lambda P_: [P_.px(part, i, side, x, y, col, lit) for x, y in pts]


def art(part, i, side, rows, pal, lit=""):
    """用字元畫圖；空白 = 透明，. = 不動。"""
    def f(P_):
        for y, r in enumerate(rows):
            for x, ch in enumerate(r):
                if ch == " ":
                    P_.clear_px(part, i, side, x, y)
                elif ch != ".":
                    P_.px(part, i, side, x, y, pal[ch], ch in lit)
    return f


# ---------------- 人形 ----------------
def human(skin=0xD2A890, top=0x8A8E94, bottom=0x33384A, shoe=0x1A181A, hair=None, hairc=0x2E2018, eyes="human", eyec=0x2A2A34, mouth="line", mc=0x7A4038,
          leg=12, torso=12, arm=12, width=8, thin=False, hunch=0.0, hw=7, hh=8, hd=7, hat=None, hatc=0x1A1A1E, coat=None, coatc=None, tie=None, hold=None, holdl=None, sleeve=None,
          apron=None, belt=None, tilt=0.05, m="cloth", sm="smooth", glove=None, neck=1, head=True, brow=None, pose=0.0, spread=0.0, collar=None, button=None, white=0xF0ECE4):
    b = Body()
    lw, aw = (2, 2) if thin else (4, 3)
    d = 3 if thin else 4
    W = width / 2
    hip = 24 - leg
    sl = top if sleeve is None else sleeve
    bd = [(-W, -torso, -d / 2, width, torso, d, top, m)]
    if neck:
        bd.append((-1.5, -torso - neck, -1.5, 3, neck, 3, skin, sm))
    b.a("body", (0, hip, 0), bd, "breathe", (hunch, 0, 0))
    if belt is not None:
        b.add("body", (-W - 0.25, -1.5, -d / 2 - 0.25, width + 0.5, 1, d + 0.5, belt, "smooth"))
    if collar is not None:
        b.add("body", (-W + 1, -torso - 0.3, -d / 2 - 0.5, width - 2, 2, d + 1, collar, "cloth"))
    if tie is not None:
        b.add("body", (-1, -torso + 0.5, -d / 2 - 0.4, 2, 8, 1, tie, "cloth"))
    if apron is not None:
        b.add("body", (-W + 1, -torso + 3, -d / 2 - 0.5, width - 2, torso - 3, 1, apron, "cloth"))
        b.a("apron", (0, hip, -d / 2 - 0.3), [(-W + 0.5, 0, -0.5, width - 1, min(8, leg - 2), 1, apron, "cloth")], "hair", i=1)
    if button is not None:
        b.paint(lambda P_: [P_.px("body", 0, "front", x, y, button, False) for y in range(2, torso - 1, 3) for x in (2, width - 3)])
    long = {"long": min(leg - 3, 9), "short": 4, "robe": leg - 0.5, "dress": leg - 2, "cloak": leg - 1}.get(coat, 0)
    cc = top if coatc is None else coatc
    if coat in ("robe", "dress"):
        t = long / 3
        b.a("skirt", (0, hip, 0), [(-W - 0.3 - k * 0.8, k * t, -d / 2 - 0.4 - k * 0.8, width + 0.6 + 1.6 * k, t + 0.6, d + 0.8 + 1.6 * k, cc, "cloth") for k in range(3)], "sway")
    elif coat in ("long", "short"):
        b.a("skirt", (0, hip, 0), [(-W - 0.4, 0, -d / 2 - 0.4, 2.5, long, d + 0.8, cc, "cloth"), (W - 2.1, 0, -d / 2 - 0.4, 2.5, long, d + 0.8, cc, "cloth"), (-W, 0, d / 2 - 0.6, width, long, 1, cc, "cloth")], "sway")
    elif coat == "cloak":
        b.a("skirt", (0, hip - torso, d / 2 + 0.2), [(-W - 1.5, 0, 0, width + 3, torso + long, 1, cc, "cloth"), (-W - 1.8, -0.5, -d - 0.6, width + 3.6, 3, d + 1.4, cc, "cloth"),
                                                    (-W - 1.8, 2, -d - 0.2, 1, torso + long - 3, d + 0.6, cc, "cloth"), (W + 0.8, 2, -d - 0.2, 1, torso + long - 3, d + 0.6, cc, "cloth")], "sway")
    if head:
        b.a("head", (0, -torso - neck + 0.2, -0.3), [(-hw / 2, -hh, -hd / 2, hw, hh, hd, skin, sm)], "twitch", (-hunch * 0.8, 0, tilt), parent="body")
        b.paint(face("head", 0, eyes, eyec, mouth, mc, brow=brow, white=white))
        hair_(b, hair, hairc, hw, hh, hd)
        hat_(b, hat, hatc, hw, hh, hd)
    if coat != "robe":
        for k, (s, n) in enumerate(SIDES):
            b.a(f"leg_{n}", (s * (W - lw / 2 if not thin else W * 0.5), hip, 0), [(-lw / 2, 0, -d / 2, lw, leg / 2, d, bottom, "cloth" if bottom != skin else sm)], "leg", ph=k)
            b.a(f"shin_{n}", (0, leg / 2, 0), [(-lw / 2, 0, -d / 2, lw, leg / 2 - 1, d, bottom, "cloth" if bottom != skin else sm), (-lw / 2, leg / 2 - 2, -d / 2 - 1.5, lw, 2, d + 1.5, shoe, "smooth")], "knee", ph=k, amp=0.7, parent=f"leg_{n}")
    for k, (s, n) in enumerate(SIDES):
        u = round(arm * 0.55)
        b.a(f"arm_{n}", (s * (W + aw / 2), -torso + 1.5, 0), [(-aw / 2, -1.5, -d / 2 + 0.25, aw, u + 1.5, d - (0 if thin else 0.5), sl, m if sl != skin else sm)], "arm", (-hunch * 0.9 - pose, 0, -s * (0.05 + spread)), parent="body", ph=1 - k)
        lo = arm - u
        g = skin if glove is None else glove
        b.a(f"fore_{n}", (0, u - 0.3, 0), [(-aw / 2 + 0.1, 0, -d / 2 + 0.35, aw - 0.2, max(1, lo - 3), d - 0.7, sl, m if sl != skin else sm), (-aw / 2 + 0.2, max(1, lo - 3), -1.5, aw - 0.4, 3, 3, g, sm)], rot=(-0.18, 0, s * 0.03), parent=f"arm_{n}")
        it = hold if n == "r" else holdl
        if it:
            b.a(f"item_{n}", (0, lo - 1.5, -0.5), it, rot=(0, 0, 0), parent=f"fore_{n}")
    return b


def hair_(b, kind, c, w, h, d, part="head"):
    if not kind:
        return
    X, Z = w / 2, d / 2
    cap = [(-X - 0.5, -h - 1, -Z - 0.5, w + 1, 3, d + 1, c, "hair")]
    back = lambda L: (-X - 0.5, -h + 2, 0, w + 1, L, Z + 0.5, c, "hair")
    if kind == "short":
        b.add(part, *cap, back(4), (-X - 0.5, -h + 2, -2, 1, 3, 2, c, "hair"), (X - 0.5, -h + 2, -2, 1, 3, 2, c, "hair"))
    elif kind == "bald":
        b.add(part, (-X - 0.5, -h + 3, 0, w + 1, 3, Z + 0.5, c, "hair"))
    elif kind in ("long", "wet"):
        b.add(part, *cap, back(h - 2), (-X - 0.6, -h + 2, -Z + 0.5, 1, h - 2, Z, c, "hair"), (X - 0.4, -h + 2, -Z + 0.5, 1, h - 2, Z, c, "hair"))
        b.a("hair0", (0, -1, Z - 0.5), [(-X - 0.5, 0, 0, w + 1, 11, 0, c, "strands"), (-X, 0, 0.6, w, 9, 0, c, "strands")], "hair", (0.08, 0, 0), parent=part, i=0)
        if kind == "wet":
            b.a("hair1", (0, -h - 0.5, -Z - 0.6), [(-X - 0.5, 0, 0, w + 1, 11, 0, c, "strands")], "hair", parent=part, i=3)
    elif kind == "bob":
        b.add(part, *cap, back(h - 3), (-X - 0.6, -h + 2, -Z, 1, h - 3, Z, c, "hair"), (X - 0.4, -h + 2, -Z, 1, h - 3, Z, c, "hair"))
    elif kind == "bun":
        b.add(part, *cap, back(3), (-2, -h - 3.5, 0, 4, 3, 4, c, "hair"))
    elif kind == "spiky":
        b.add(part, *cap, back(4), *[(x, -h - 3 + (k % 2), z, 2, 3, 2, c, "hair") for k, (x, z) in enumerate(((-X, -Z), (-1, -Z + 0.5), (X - 2, -Z), (-X, 1), (0, 1), (X - 2, 1.5)))])
    elif kind == "shaggy":
        b.add(part, (-X - 1.5, -h - 2.5, -Z - 1, w + 3, 5, d + 2.5, c, "hair"), (-X - 1.5, -h + 2, -1, w + 3, h - 3, Z + 2.5, c, "hair"))
        for k, (x, z, r) in enumerate(((-X - 1.6, 0, 0.3), (X + 1.6, 0, -0.3))):
            b.a(f"hair{k}", (x, -h - 1, z), [(0, 0, -Z - 1, 0, h + 1, d + 2, c, "strands")], "hair", (0, 0, r), parent=part, i=k)
    elif kind == "flow":
        b.add(part, *cap, back(h - 2), (-X - 0.6, -h + 2, -Z + 0.5, 1, h - 2, Z, c, "hair"), (X - 0.4, -h + 2, -Z + 0.5, 1, h - 2, Z, c, "hair"))
        for k in range(5):
            b.a(f"hair{k}", ((k - 2) * 2, -4, Z), [(-3, 0, 0, 6, 22, 0, c, "strands")], "hair", (0.35 + 0.12 * (k % 3), 0, (2 - k) * 0.22), parent=part, i=k)


def hat_(b, kind, c, w, h, d, part="head"):
    if not kind:
        return
    X, Z, T = w / 2, d / 2, -h
    if kind == "top":
        b.add(part, (-X - 2, T - 0.6, -Z - 2, w + 4, 1, d + 4, c, "smooth"), (-X, T - 7, -Z, w, 7, d, c, "smooth"), (-X - 0.2, T - 2, -Z - 0.2, w + 0.4, 1, d + 0.4, 0x6A1A1E, "smooth"))
    elif kind == "wide":
        b.add(part, (-X - 4, T - 0.6, -Z - 4, w + 8, 1, d + 8, c, "smooth"), (-X, T - 6, -Z, w, 6, d, c, "smooth"))
    elif kind == "fedora":
        b.add(part, (-X - 2, T, -Z - 2, w + 4, 1, d + 4, c, "cloth"), (-X, T - 3.5, -Z, w, 4, d, c, "cloth"), (-X - 0.2, T - 1, -Z - 0.2, w + 0.4, 1, d + 0.4, 0x0A0A0A, "smooth"))
    elif kind == "cap":
        b.add(part, (-X - 0.5, T - 1, -Z - 0.5, w + 1, 3, d + 1, c, "cloth"), (-X, T + 1, -Z - 3.5, w, 1, 4, c, "cloth"))
    elif kind == "bell":
        b.add(part, (-X, T - 3, -Z, w, 3, d, c, "cloth"), (-X - 0.2, T - 1, -Z - 0.2, w + 0.4, 1, d + 0.4, 0xD8A830, "smooth"))
    elif kind == "chef":
        b.add(part, (-X, T - 3, -Z, w, 4, d, c, "cloth"), (-X - 1, T - 7, -Z - 1, w + 2, 4, d + 2, c, "cloth"))
    elif kind == "gnome":
        b.add(part, (-X - 0.5, T - 1, -Z - 0.5, w + 1, 2, d + 1, c, "metal"), (-X + 1, T - 4, -Z + 1, w - 2, 3, d - 2, c, "metal"), (-1.5, T - 7, -1.5, 3, 3, 3, c, "metal"), (-0.5, T - 10, -0.5, 1, 3, 1, c, "metal"))
    elif kind == "crown":
        b.add(part, (-X - 0.5, T - 1, -Z - 0.5, w + 1, 2, d + 1, c, "metal"), *[(x, T - 4, z, 1, 3, 1, c, "metal") for x, z in ((-X - 0.5, -Z - 0.5), (-0.5, -Z - 0.5), (X - 0.5, -Z - 0.5), (-X - 0.5, Z - 0.5), (X - 0.5, Z - 0.5))])
    elif kind == "hood":
        b.add(part, (-X - 1, T - 1, -Z - 1, w + 2, 2, d + 2, c, "cloth"), (-X - 1, T + 1, Z - 1, w + 2, h, 2, c, "cloth"), (-X - 1, T + 1, -Z - 1, 1.5, h - 1, d + 1, c, "cloth"), (X - 0.5, T + 1, -Z - 1, 1.5, h - 1, d + 1, c, "cloth"), (-X - 1, -1, -Z - 1, w + 2, 2, d + 2, c, "cloth"))
    elif kind == "helmet":
        b.add(part, (-X - 0.6, T - 1, -Z - 0.6, w + 1.2, 4, d + 1.2, c, "metal"), (-X - 0.6, T + 5, -Z - 0.6, w + 1.2, h - 5, d + 1.2, c, "metal"), (-X - 0.6, T + 2, 0, w + 1.2, 4, Z + 0.6, c, "metal"), (-0.5, T + 2, -Z - 1.2, 1, 6, 1, c, "metal"))


# ---------------- 四足 ----------------
def beast(c, c2=None, L=14, W=6, H=6, leg=8, lw=2, head=(5, 5, 5), snout=(3, 3, 3), snc=None, neck=2, nrot=0.6, ears="cat", tail=("thin", 8), m="hair", eyes="glow", eyec=0x60D060,
          mane=None, horn=None, hornc=0xC8BCA0, foot=None, belly=None, claws=False, mouth="none", nose=0x201818, slim=0):
    c2 = c if c2 is None else c2
    foot = c2 if foot is None else foot
    b = Body()
    y = 24 - leg - 1
    b.a("rump", (0, y - H / 2, L * 0.25), [(-W / 2 + slim / 2, -H / 2 + slim / 2, -L * 0.25, W - slim, H - slim, L * 0.5, c, m)], "breathe")
    b.a("chest", (0, y - H / 2, -L * 0.25), [(-W / 2 - 0.5, -H / 2 - 0.5, -L * 0.25, W + 1, H + 1, L * 0.5, c, m)])
    if belly is not None:
        b.add("chest", (-W / 2 + 1, H / 2 - 0.2, -L * 0.2, W - 2, 1, L * 0.4, belly, m))
    b.a("neck", (0, -H / 2 + 2, -L * 0.25 + 1), [(-W / 4 - 0.5, -neck - 2, -2, W / 2 + 1, neck + 4, 4, c, m)], rot=(nrot, 0, 0), parent="chest")
    w, h, d = head
    b.a("head", (0, -neck - 1, 0), [(-w / 2, -h / 2 - 1, -d, w, h, d + 1, c, m)], "head", (-nrot, 0, 0), parent="neck")
    if snout:
        sw, sh, sd = snout
        b.add("head", (-sw / 2, h / 2 - 1 - sh, -d - sd, sw, sh, sd, c if snc is None else snc, m))
        b.paint(px("head", 1, "front", [(x, 0) for x in range(max(0, sw // 2 - 1), sw // 2 + 1)], nose))
        if mouth == "teeth":
            b.paint(lambda P_: [P_.px("head", 1, s_, x, sh - 1, 0xE8E0C8 if x % 2 else 0x200808) for s_ in ("front", "east", "west") for x in range(P_.at("head", 1, s_)[2])])
    b.paint(face("head", 0, eyes, eyec, "none", y=max(1, h // 2 - 1)))
    t = -h / 2 - 1
    if ears == "cat":
        b.add("head", (-w / 2, t - 2, -d / 2, 2, 2, 1, c, m), (w / 2 - 2, t - 2, -d / 2, 2, 2, 1, c, m))
    elif ears == "dog":
        b.add("head", (-w / 2 - 1, t, -d / 2, 1, 4, 3, c2, m), (w / 2, t, -d / 2, 1, 4, 3, c2, m))
    elif ears == "long":
        for s, n in SIDES:
            b.a(f"ear_{n}", (s * w * 0.3, t + 0.5, -d / 3), [(-1, -7, -0.5, 2, 7, 1, c, m)], "sway", (-0.2, 0, s * 0.3), parent="head")
    elif ears == "horse":
        b.add("head", (-w / 2, t - 2, -1, 1, 2, 1, c, m), (w / 2 - 1, t - 2, -1, 1, 2, 1, c, m))
    elif ears == "big":
        for s, n in SIDES:
            b.a(f"ear_{n}", (s * w / 2, t + 1, -1), [(0 if s > 0 else -5, 0, 0, 5, 6, 1, c2, "skin")], "sway", (0, s * -0.4, 0), parent="head")
    if horn == "antler":
        for s, n in SIDES:
            b.a(f"horn_{n}", (s * w * 0.3, t, -1), [(-0.5, -8, -0.5, 1, 8, 1, hornc, "wood"), (s * 0.5 - 0.5, -6, -3.5, 1, 1, 3, hornc, "wood"), (-0.5 if s > 0 else -2.5, -8, -0.5, 3, 1, 1, hornc, "wood"), (s * 2.5 - 0.5, -11, -0.5, 1, 3, 1, hornc, "wood")], rot=(-0.3, 0, s * 0.45), parent="head")
    elif horn == "two":
        for s, n in SIDES:
            b.a(f"horn_{n}", (s * w * 0.3, t, -d / 2), [(-1, -3, -1, 2, 3, 2, hornc, "smooth"), (-0.5, -5, -0.5, 1, 2, 1, hornc, "smooth")], rot=(-0.4, 0, s * 0.35), parent="head")
    elif horn == "tusk":
        b.add("head", (-w / 2 - 0.5, 0, -d - 2, 1, 1, 3, hornc, "smooth"), (w / 2 - 0.5, 0, -d - 2, 1, 1, 3, hornc, "smooth"), (-w / 2 - 0.5, -2, -d - 2.5, 1, 3, 1, hornc, "smooth"), (w / 2 - 0.5, -2, -d - 2.5, 1, 3, 1, hornc, "smooth"))
    if mane is not None:
        b.a("mane", (0, -neck - 3, 2), [(0, 0, -1, 0, neck + 7, 5, mane, "strands"), (-1, -1, -2, 2, neck + 4, 2, mane, "hair")], "hair", parent="neck", i=1)
    k, tl = tail or (None, 0)
    if k == "thin":
        b.a("tail", (0, -H / 2 + 1, L * 0.25 - 0.5), [(-0.5, -0.5, 0, 1, 1, tl / 2, c, m)], "tail", (0.6, 0, 0), parent="rump")
        b.a("tail2", (0, 0, tl / 2 - 0.3), [(-0.5, -0.5, 0, 1, 1, tl / 2, c, m)], "tail", (0.5, 0, 0), parent="tail")
    elif k == "bushy":
        b.a("tail", (0, -H / 2 + 1.5, L * 0.25 - 0.5), [(-1, -1, 0, 2, 2, 3, c, m), (-1.5, -1.5, 2, 3, 3, tl - 4, c, m), (-1, -1, tl - 2, 2, 2, 2, c2, m)], "tail", (-0.45, 0, 0), parent="rump")
    elif k == "horse":
        b.a("tail", (0, -H / 2 + 0.5, L * 0.25), [(-1, 0, 0, 2, tl, 2, mane if mane is not None else c2, "hair"), (-1.5, 2, 0.5, 3, tl, 0, mane if mane is not None else c2, "strands")], "tail", (0.25, 0, 0), parent="rump")
    elif k == "stub":
        b.a("tail", (0, -H / 2 + 1.5, L * 0.25), [(-1, -1, 0, 2, 2, 2, c2, m)], "tail", parent="rump")
    for i, (sx, z, hind) in enumerate(((-1, -L * 0.42, 0), (1, -L * 0.42, 0), (-1, L * 0.4, 1), (1, L * 0.4, 1))):
        ph = int(i in (0, 3))
        u = leg * 0.55
        b.a(f"leg{i}", (sx * (W / 2 - lw / 2 + 0.3), y - 1.5, z), [(-lw / 2 - (0.5 if hind else 0), -1.5, -lw / 2 - (0.5 if hind else 0), lw + (1 if hind else 0), u + 2, lw + (1 if hind else 0), c, m)], "leg", (-0.25 if hind else 0.12, 0, 0), ph=ph)
        b.a(f"shin{i}", (0, u, 0), [(-lw / 2, -0.5, -lw / 2, lw, leg - u + 1.5, lw, c2, m), (-lw / 2 - 0.2, leg - u + 0.5, -lw / 2 - 1, lw + 0.4, 1, lw + 1, foot, "smooth")], "knee", (0.45 if hind else -0.12, 0, 0), ph=ph, amp=0.6, parent=f"leg{i}")
        if claws:
            b.add(f"shin{i}", *[(-lw / 2 + q, leg - u + 0.7, -lw / 2 - 3, 0.5, 1, 2, 0xD8D0B8, "smooth") for q in (0, lw - 1)])
    return b


# ---------------- 鳥 ----------------
def bird(c, c2=None, belly=None, beak=(1, 1, 2), beakc=0xE0A020, legc=0xD08030, crest=None, tail=(4, 6), tailc=None, neck=1, eyes="dot", eyec=0x101010, m="hair", R=3, legh=3, wing=None):
    c2 = c if c2 is None else c2
    wing = c2 if wing is None else wing
    b = Body()
    y = 24 - legh - R
    b.a("body", (0, y, 0), [(-R, -R, -R - 1, 2 * R, 2 * R, 2 * R + 2, c, m), (-R + 1, -R + 1, R, 2 * R - 2, 2 * R - 2, 2, c, m)], "breathe", (-0.25, 0, 0))
    if belly is not None:
        b.add("body", (-R + 0.5, -R + 1, -R - 1.5, 2 * R - 1, 2 * R - 1.5, 2, belly, m))
    b.a("neck", (0, y - R + 1.5, -R), [(-1.5, -neck - 1, -1.5, 3, neck + 2, 3, c, m)], rot=(0.1, 0, 0))
    b.a("head", (0, -neck, 0), [(-2, -4, -2.5, 4, 4, 4, c, m), (-beak[0] / 2, -2.5, -2.5 - beak[2], beak[0], beak[1], beak[2], beakc, "smooth")], "head", (-0.1, 0, 0), parent="neck")
    b.paint(lambda P_: [(P_.px("head", 0, s, 1 if s == "west" else 2, 1, eyec, eyes == "glow"), P_.px("head", 0, s, 2 if s == "west" else 1, 1, 0xF0F0F0) if eyes == "human" else 0) for s in ("east", "west")])
    if crest is not None:
        b.a("crest", (0, -4, 0), [(0, -4, -1, 0, 4, 4, crest, "strands")], parent="head", rot=(-0.3, 0, 0))
    b.a("tail", (0, y - 0.5, R + 1), [(-tail[0] / 2, -0.5, 0, tail[0], 1, tail[1], tailc if tailc is not None else c2, m)], "tail", (-0.15, 0, 0))
    for k, (s, n) in enumerate(SIDES):
        b.a(f"wing_{n}", (s * R, y - R + 1, -1), [(-1 if s < 0 else 0, 0, -2, 1, 2 * R - 1.5, 2 * R + 2, wing, m), (-0.8 if s < 0 else -0.2, 1, 2 * R - 0.5, 1, 2, 3, c2, m)], "wing", (0.15, 0, 0), side=s)
        b.a(f"leg_{n}", (s * (R - 1.6), y + R - 1, 0), [(-0.5, 0, -0.5, 1, legh + 1, 1, legc, "smooth"), (-1, legh, -2, 2, 1, 3, legc, "smooth")], "leg", ph=k)
    return b


# ---------------- 多足 ----------------
def arach(c, c2, n=4, up=8, lo=10, w=2, body=(5, 4, 6), abd=(7, 6, 8), eyes="many", eyec=0xD02020, m="skin", lm="skin", tilt=0.6, head=(5, 4, 4), fang=0x1A1210, blade=None, y=12, legc2=None, spread=0.38):
    b = Body()
    B, A, H = body, abd, head
    b.a("body", (0, y, 0), [(-B[0] / 2, -B[1] / 2, -B[2] / 2, *B, c, m)], "breathe")
    if A:
        b.a("abd", (0, y - 0.5, B[2] / 2), [(-A[0] / 2, -A[1] / 2, 0, *A, c, m), (-A[0] / 2 + 1, -A[1] / 2 - 1, 1, A[0] - 2, A[1] + 2, A[2] - 2, c2, m), (-A[0] / 2 + 1, -A[1] / 2 + 1, A[2] - 0.5, A[0] - 2, A[1] - 2, 2, c, m)], "breathe", (0.2, 0, 0), amp=1.5)
    if H:
        b.a("head", (0, y, -B[2] / 2), [(-H[0] / 2, -H[1] / 2, -H[2], *H, c, m)], "head")
        b.paint(face("head", 0, eyes, eyec, "none", y=1))
        if fang is not None:
            for s, q in SIDES:
                b.a(f"fang_{q}", (s * H[0] * 0.28, H[1] / 2 - 0.5, -H[2]), [(-0.5, 0, -0.5, 1, 3, 1, fang, "smooth")], "jaw", (-0.3, 0, -s * 0.15), parent="head", amp=0.4)
    for i in range(2 * n):
        s = -1 if i % 2 == 0 else 1
        r = i // 2
        yaw = (r - (n - 1) / 2) * spread * 2
        b.a(f"sleg{i}", (s * B[0] / 2 * 0.8, y, (r - (n - 1) / 2) * B[2] / n), [(-up if s < 0 else 0, -w / 2, -w / 2, up, w, w, c2, lm)], "sleg", (0, s * -yaw if s < 0 else -yaw, -s * tilt), ph=i % 2, i=r)
        lc = c if legc2 is None else legc2
        cu = [(-w / 2 + 0.2, 0, -w / 2 + 0.2, w - 0.4, lo * 0.6, w - 0.4, lc, lm), (-w / 4, lo * 0.6, -w / 4, max(1, w / 2), lo * 0.4, max(1, w / 2), lc if blade is None else blade, lm if blade is None else "metal")]
        b.a(f"slo{i}", (s * (up - 0.5), 0, 0), cu, rot=(0, 0, s * (tilt - 0.28)), parent=f"sleg{i}")
    return b


# ---------------- 蛇、蟲 ----------------
def snake(c, c2, n=8, r=2.5, seg=5, head=(6, 5, 7), eyes="glow", eyec=0xF0E040, m="scales", rear=0, taper=0.55, headc=None, tongue=None, mouth="none", wave=2.2, feet=None, band=True):
    b = Body()
    z = -n * seg / 2
    y = lambda i: 24 - r - (rear * max(0, 1 - i / 3) ** 1.5 if rear else 0)
    hc = c if headc is None else headc
    b.a("head", (0, y(0) - (0.5 if rear else 0), z), [(-head[0] / 2, -head[1] / 2, -head[2], *head, hc, m)], "head", face=True)
    b.paint(face("head", 0, eyes, eyec, mouth, y=1))
    if tongue is not None:
        b.add("head", (-0.5, head[1] / 2 - 1.5, -head[2] - 3, 1, 1, 3, tongue, "smooth"))
    for i in range(n):
        q = max(0.5, r * (1 - taper * max(0, (i - n * 0.4) / (n * 0.6))))
        dy = y(min(i + 1, n)) - y(i)
        x = math.sin(i * 0.9) * wave
        L = math.hypot(seg, dy)
        b.a(f"seg{i}", (x, y(i), z + i * seg), [(-q, -q, -0.6, 2 * q, 2 * q, L + 1.2, c if (i % 2 == 0 or not band) else c2, m)], "seg", (-math.atan2(dy, seg), math.atan2(math.sin((i + 1) * 0.9) * wave - x, seg), 0), i=i)
        if feet is not None:
            for s, nn in SIDES:
                b.a(f"foot{i}{nn}", (s * q, q * 0.4, seg / 2), [(-5 if s < 0 else 0, -0.5, -0.5, 5, 1, 1, feet, "smooth"), (-5 if s < 0 else 4, 0, -0.5, 1, 3, 1, feet, "smooth")], "flail", (0, 0, 0), parent=f"seg{i}", i=i)
    return b


# ---------------- 幽靈 ----------------
def ghost(c, c2=None, eyes="glow", eyec=0xFF3040, mouth="none", head=(7, 7, 7), hood=True, arms=True, L=20, m="strands", W=9, hm="smooth", skin=None):
    c2 = c if c2 is None else c2
    b = Body()
    w, h, d = head
    b.a("head", (0, 0, 0), [(-w / 2, -h, -d / 2, w, h, d, c if skin is None else skin, hm)], "twitch")
    b.paint(face("head", 0, eyes, eyec, mouth))
    if hood:
        hat_(b, "hood", c, w, h, d)
    b.a("robe", (0, 0, 0), [(-W / 2, 0, -2.5, W, L * 0.35, 5, c, "cloth")], "float", amp=0.6)
    for k, (x, z, ww, dd, ll) in enumerate(((0, -2.8, W, 0, L), (0, 2.8, W + 1, 0, L * 1.1), (-W / 2 - 0.2, 0, 0, 6, L), (W / 2 + 0.2, 0, 0, 6, L), (0, 0, W - 2, 0, L * 1.15))):
        b.a(f"rag{k}", (x, 1, z), [(-ww / 2, 0, -dd / 2, ww, ll, dd, c if k % 2 else c2, m)], "hair", (0.05 * (k % 3), 0, 0), parent="robe", i=k)
    if arms:
        for k, (s, n) in enumerate(SIDES):
            b.a(f"arm_{n}", (s * (W / 2 + 0.5), 1.5, 0), [(-1, -1, -1, 2, 8, 2, c, "cloth"), (0, 2, -1.5, 0, 9, 4, c, m)], "arm", (-0.4, 0, -s * 0.2), ph=k, parent="robe")
            b.a(f"fore_{n}", (0, 7, 0), [(-0.5, 0, -0.5, 1, 7, 1, c2 if skin is None else skin, "skin"), (-1.5, 6, -0.5, 1, 4, 1, c2 if skin is None else skin, "skin"), (0.5, 6, -0.5, 1, 4, 1, c2 if skin is None else skin, "skin")], rot=(-0.6, 0, 0), parent=f"arm_{n}")
    return b


def tentacles(b, c, n=6, r=4, y=0, L=(8, 7), w=2, parent=None, m="skin", tip=None, out=0.6, anim="flail"):
    for i in range(n):
        a = 2 * P * i / n + 0.3
        b.a(f"ten{i}", (math.cos(a) * r, y, math.sin(a) * r), [(-w / 2, 0, -w / 2, w, L[0], w, c, m)], anim, (math.sin(a) * out, 0, -math.cos(a) * out), i=i, parent=parent)
        b.a(f"tip{i}", (0, L[0] - 0.3, 0), [(-w / 4, 0, -w / 4, max(1, w / 2), L[1], max(1, w / 2), c if tip is None else tip, m)], "flail" if anim else None, (-math.sin(a) * out * 0.7, 0, math.cos(a) * out * 0.7), i=i + 2, parent=f"ten{i}")
    return b
