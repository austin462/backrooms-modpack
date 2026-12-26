#!/usr/bin/env python3
"""專屬模型：最常遇到的實體，每一種照 Wiki 的描述自己做一個身體（entity_models.py 是大家共用的樣板）。

方塊的顏色可以是 1／2／3（實體設定的主色、副色、第三色）或直接寫 0xRRGGBB；第 8 格是材質：
  skin 皮膚｜ribs 肋骨｜hair 頭髮毛皮｜strands 一縷一縷、下緣參差（鏤空）｜flesh 露出的肉｜cloth 布｜smooth 平滑｜sac 透光的膿囊｜mist 黑霧（鏤空）｜wing 翅膀（鏤空）
PAINT 裡的函式在材質之上再畫細節（眼睛、牙齒、傷口）。
"""
import math
import random

import numpy as np

import entity_models as em


def part(*a, parent=None, **kw):
    d = em.part(*a, **kw)
    if parent:
        d["parent"] = parent
    return d


def rgb(c):
    return np.array(((c >> 16) & 255, (c >> 8) & 255, c & 255), dtype=float)


SIDES = ((-1, "r"), (1, "l"))

# ---------------- 笑魘：身體看不見，只看得到眼睛和牙齒 ----------------
SMILER = dict(dims=(0.7, 2.2), parts=[
    part("mist0", (0, 2, 1), [(-7, -14, 0, 14, 36, 0, 0x040406, "mist")], "sway"),
    part("mist1", (0, 2, 1), [(0, -14, -6, 0, 36, 12, 0x040406, "mist")], "sway"),
    part("head", (0, -4, -3), [(-9, -8, 0, 18, 15, 0, 0x000000, "none")], "head"),
])


def paint_smiler(P):
    f = ("head", 0, "front")
    P.clear(*f)
    w = 0xFFFDF0
    for cx in (4, 13):                                   # 反光的圓眼
        for y in range(5):
            for x in range(5):
                r = math.hypot(x - 2, y - 2)
                if r < 2.5:
                    P.px(*f, cx - 2 + x, 1 + y, w if r > 0.9 else 0x201C14, r > 0.9)
    for x in range(18):                                  # 咧到耳邊的嘴：上下兩排尖牙咬在一起
        t = (x - 8.5) / 8.5
        top = 11 - 5.2 * t * t
        h = 3.6 * (1 - abs(t) ** 3)
        for y in range(15):
            if top - h / 2 - 0.4 <= y <= top + h / 2 + 0.4:
                gap = (x % 2 == 0 and y < top) or (x % 2 == 1 and y > top + 0.6)
                P.px(*f, x, y, 0x0A0806 if gap and abs(t) < 0.9 else w, not (gap and abs(t) < 0.9))


# ---------------- 獵犬：皮包骨的人，四肢著地，黑長髮垂到嘴邊 ----------------
def crawl_limbs(skin, front, hind, foot=True):
    out = []
    for k, (s, n) in enumerate(SIDES):
        x, y, z, up, lo, w = front
        out += [part(f"fu_{n}", (s * x, y, z), [(-w / 2, -1, -w / 2, w, up + 1, w, skin, "skin")], "leg", rot=(0.55, 0, -s * 0.38), ph=k),
                part(f"fl_{n}", (0, up - 0.5, 0), [(-1, 0, -1, 2, lo, 2, skin, "skin")], "knee", rot=(-0.85, 0, s * 0.42), ph=k, amp=0.5, parent=f"fu_{n}"),
                part(f"fh_{n}", (0, lo, 0), [(-2, -1, -3, 4, 1, 4, skin, "skin"), (-2, -1, -5, 1, 1, 2, skin, "skin"), (0, -1, -6, 1, 1, 3, skin, "skin"), (1.5, -1, -5, 1, 1, 2, skin, "skin")],
                     rot=(0.3, 0, -s * 0.04), parent=f"fl_{n}")]
        x, y, z, up, lo, w = hind
        out += [part(f"hu_{n}", (s * x, y, z), [(-w / 2, -1, -w / 2, w, up + 1, w, skin, "skin")], "leg", rot=(-0.75, 0, -s * 0.22), ph=1 - k),
                part(f"hl_{n}", (0, up - 0.5, 0), [(-1, 0, -1, 2, lo, 2, skin, "skin")], "knee", rot=(1.25, 0, s * 0.2), ph=1 - k, amp=0.7, parent=f"hu_{n}"),
                part(f"hf_{n}", (0, lo, 0), [(-1.5, -1, -4, 3, 1, 5, skin, "skin")], rot=(-0.5, 0, 0), parent=f"hl_{n}")]
    return out


HAIR = 0x100E10
HOUND = dict(dims=(0.9, 1.2), parts=[
    part("pelvis", (0, 9, 8), [(-3, -3, -1, 6, 6, 5, 1, "skin")], rot=(-0.25, 0, 0)),
    part("waist", (0, 9, 2), [(-2.5, -2, -1, 5, 4, 8, 1, "ribs")], rot=(0.08, 0, 0)),
    part("chest", (0, 8, -3), [(-4, -4, -6, 8, 8, 9, 1, "ribs"), (-1, -5, -5, 2, 1, 2, 1, "skin"), (-1, -5, -2, 2, 1, 2, 1, "skin"), (-1, -5, 1, 2, 1, 2, 1, "skin")], "breathe", rot=(0.12, 0, 0)),
    part("neck", (0, 6, -8), [(-2, -2, -5, 4, 4, 6, 1, "skin")], rot=(0.35, 0, 0)),
    part("head", (0, 8, -13), [(-3, -4, -5, 6, 6, 6, 1, "skin"), (-3.5, -5, -5, 7, 2, 7, HAIR, "hair")], "twitch"),
    part("jaw", (0, 2, 0), [(-2, 0, -5, 4, 2, 5, 1, "skin"), (-2, -1, -5, 4, 1, 0, 0xD8D0B0, "none")], "jaw", rot=(0.35, 0, 0), parent="head"),
    part("hair_r", (-3.5, -4, -2), [(0, 0, -3, 0, 13, 7, HAIR, "strands")], "hair", i=0, rot=(0, 0, 0.12), parent="head"),
    part("hair_l", (3.5, -4, -2), [(0, 0, -3, 0, 13, 7, HAIR, "strands")], "hair", i=2, rot=(0, 0, -0.12), parent="head"),
    part("hair_b", (0, -4, 2), [(-4, 0, 0, 8, 11, 0, HAIR, "strands")], "hair", i=4, rot=(0.5, 0, 0), parent="head"),
    part("hair_f", (0, -5, -5), [(-4, 0, 0, 8, 10, 0, HAIR, "strands")], "hair", i=1, rot=(-0.1, 0, 0), parent="head"),
    part("mane0", (0, 4, -6), [(-5, 0, 0, 10, 9, 0, HAIR, "strands"), (-3, -1.5, -1, 6, 3, 5, HAIR, "hair")], "hair", i=2, rot=(0.7, 0, 0)),
    part("mane1", (0, 4, -2), [(-4, 0, 0, 8, 8, 0, HAIR, "strands")], "hair", i=3, rot=(0.95, 0, 0)),
    part("tail", (0, 8, 12), [(-1, -1, 0, 2, 2, 7, 1, "skin"), (0, 0, 0, 0, 7, 8, HAIR, "strands")], "tail", rot=(-0.35, 0, 0)),
    part("tail2", (0, 0, 6.5), [(-0.5, -0.5, 0, 1, 1, 8, 1, "skin"), (0, 0, 0, 0, 9, 9, HAIR, "strands")], "tail", rot=(-0.3, 0, 0), parent="tail"),
] + crawl_limbs(1, (4, 6, -6, 9, 11, 2), (3, 9, 9, 9, 11, 3)))


def paint_hound(P):
    f = ("head", 0, "front")
    for x in (0, 4):
        P.rect(*f, x, 1, 2, 2, 0x0A0808)
        P.px(*f, x + (x == 0), 2, P.e["glow"], True)
    P.rect(*f, 0, 4, 6, 2, 0x140606)
    for x in range(0, 6, 2):
        P.px(*f, x, 4, 0xD8D0B0)
    P.clear("jaw", 1, "front")
    for x in (0, 2, 3):
        P.px("jaw", 1, "front", x, 0, 0xD8D0B0)
    P.rect("jaw", 0, "top", 0, 0, 4, 5, 0x401010)
    c = ("hair_f", 0, "front")                         # 前面的頭髮留縫，看得到眼睛
    for x in (2, 5):
        for y in range(2, 10):
            P.clear_px(*c, x, y)


# ---------------- 爆酸者：同樣爬行，但浮腫、背上長滿膿囊，被自己的酸融化 ----------------
BURSTER = dict(dims=(1.0, 1.1), parts=[
    part("body", (0, 12, 1), [(-4, -4, -7, 8, 7, 8, 1, "skin"), (-3.5, -3, 1, 7, 6, 7, 1, "skin")], "breathe", rot=(0.05, 0, 0)),
    part("sacs", (0, 8, 0), [(-4, -5, -5, 5, 5, 5, 2, "sac"), (0, -4, -1, 5, 5, 6, 2, "sac"), (-5, -3, 1, 5, 4, 5, 2, "sac"), (1, -2, -6, 3, 3, 3, 2, "sac"), (-2, -2, 6, 3, 3, 3, 2, "sac"), (4, 1, -3, 2, 3, 4, 2, "sac")], "breathe", amp=3),
    part("belly", (0, 15, 0), [(-3, 0, -4, 6, 2, 8, 2, "sac"), (-3, 2, -1, 6, 6, 0, 2, "strands")], "breathe", amp=3),
    part("head", (0, 11, -7), [(-3, -4, -6, 6, 7, 6, 1, "skin"), (-4, -3, -4, 2, 3, 3, 2, "sac"), (-3, 3, -6, 6, 6, 0, 2, "strands")], "twitch"),
] + crawl_limbs(1, (4, 10, -4, 8, 8, 3), (3, 12, 6, 8, 9, 3)))


def paint_burster(P):
    f = ("head", 0, "front")
    P.rect(*f, 0, 2, 2, 2, 0x0C1004)
    P.rect(*f, 4, 1, 2, 3, 0x0C1004)
    P.px(*f, 1, 3, 0xE8FF70, True)
    P.px(*f, 4, 2, 0xE8FF70, True)
    P.rect(*f, 1, 5, 4, 2, 0x202808)
    for x, y in ((1, 6), (3, 6), (4, 5)):
        P.px(*f, x, y, 0xC8F040, True)
    for _ in range(26):                                 # 被酸蝕出的洞
        n, i = P.rnd.choice((("body", 0), ("body", 1), ("head", 0)))
        s = P.rnd.choice(("east", "west", "top", "back"))
        P.blot(n, i, s, 2, 0x5A5A18)


# ---------------- 竊皮者：高大、淡黃、深陷的白眼，身上掛著剝下來的人皮 ----------------
PEEL = 0xB87C64
STEALER = dict(dims=(0.7, 2.6), parts=[
    part("pelvis", (0, 5, 1), [(-3, -2, -2, 6, 4, 4, 1, "skin")]),
    part("belly", (0, 4, 1), [(-2.5, -8, -2, 5, 8, 3, 1, "ribs")], rot=(0.12, 0, 0)),
    part("chest", (0, -3, 0), [(-5, -8, -3, 10, 9, 5, 1, "ribs"), (-1, -7, 2, 2, 7, 1, 1, "skin")], "breathe", rot=(0.3, 0, 0)),
    part("neck", (0, -10, -3), [(-1.5, -5, -1.5, 3, 6, 3, 1, "skin")], rot=(0.55, 0, 0)),
    part("head", (0, -13, -5), [(-3, -7, -4, 6, 8, 6, 1, "skin"), (-3.5, -7.5, -1, 7, 7, 4, PEEL, "peel")], "twitch"),
    part("jaw", (0, 1, 0), [(-2, 0, -4, 4, 3, 4, 1, "skin")], "jaw", rot=(0.3, 0, 0), parent="head"),
    part("cape", (0, -10, 1), [(-6, 0, 0, 12, 20, 0, PEEL, "strands")], "hair", i=0, rot=(0.15, 0, 0)),
    part("bib", (0, -8, -5), [(-4, 0, 0, 8, 13, 0, PEEL, "strands")], "hair", i=2, rot=(-0.05, 0, 0)),
    part("skirt", (0, 4, -1.5), [(-4, 0, 0, 8, 12, 0, PEEL, "strands")], "hair", i=3),
] + [q for k, (s, n) in enumerate(SIDES) for q in (
    part(f"arm_{n}", (s * 5.5, -9, -1), [(-1.5, -1, -1.5, 3, 13, 3, 1, "skin"), (s * 1.5, 0, -1.5, 0, 12, 4, PEEL, "strands")], "arm", rot=(-0.12, 0, -s * 0.1), ph=1 - k),
    part(f"fore_{n}", (0, 11, 0), [(-1, 0, -1, 2, 13, 2, 1, "skin")], rot=(-0.35, 0, s * 0.06), parent=f"arm_{n}"),
    part(f"hand_{n}", (0, 13, 0), [(-1.5, -1, -1.5, 3, 4, 3, 1, "skin"), (-2, 2, -1.5, 1, 6, 1, 1, "skin"), (0, 3, -1.5, 1, 7, 1, 1, "skin"), (1.5, 2, -1, 1, 6, 1, 1, "skin"), (-s * 2, 0, 0, 1, 4, 1, 1, "skin")], rot=(-0.15, 0, 0), parent=f"fore_{n}"),
    part(f"leg_{n}", (s * 2, 6, 1), [(-1.5, 0, -1.5, 3, 10, 3, 1, "skin")], "leg", rot=(-0.2, 0, 0), ph=k),
    part(f"shin_{n}", (0, 9, 0), [(-1, 0, -1, 2, 9, 2, 1, "skin"), (-1.5, 8, -4, 3, 1, 5, 1, "skin")], "knee", rot=(0.2, 0, 0), ph=k, amp=0.8, parent=f"leg_{n}"))])


def paint_stealer(P):
    f = ("head", 0, "front")
    for x in (0, 4):
        P.rect(*f, x, 2, 2, 3, 0x1A120A)
        P.px(*f, x + (x == 0), 3, 0xFFFFFF, True)
    P.rect(*f, 2, 4, 2, 1, 0x6A5638)
    P.rect(*f, 1, 6, 4, 2, 0x2A0C08)
    P.rect("jaw", 0, "top", 0, 0, 4, 4, 0x3A100C)
    for x in range(4):
        if x != 1:
            P.px("jaw", 0, "front", x, 0, 0xE0D8B8)
    for n, i in (("chest", 0), ("belly", 0), ("arm_r", 0), ("arm_l", 0), ("fore_r", 0), ("fore_l", 0), ("leg_r", 0), ("leg_l", 0)):
        for s in ("front", "east", "west", "back"):      # 章魚吸盤似的小凸起
            x0, y0, w, h = P.at(n, i, s)
            for y in range(1, h, 3):
                for x in range((y // 3) % 2, w, 2):
                    P.mul(n, i, s, x, y, 0.8)


# ---------------- 悲屍：駝背、瘦得見骨、皮剝落見肉、頭髮快掉光 ----------------
FLESH, PANTS = 0x7A2A22, 0x2C2E34
WRETCH = dict(dims=(0.6, 1.8), parts=[
    part("pelvis", (0, 11, 2), [(-3, -2, -2, 6, 4, 4, PANTS, "cloth")]),
    part("belly", (0, 10, 2), [(-2.5, -6, -1.5, 5, 7, 3, 1, "ribs")], rot=(0.35, 0, 0)),
    part("chest", (0, 5, 0), [(-4, -8, -2, 8, 9, 5, 1, "ribs"), (-1, -7, 3, 2, 8, 1, 1, "skin")], "breathe", rot=(0.62, 0, 0)),
    part("head", (0, -2, -5), [(-3.5, -7, -4, 7, 7, 7, 1, "skin"), (-3, 0, -4, 6, 1, 0, 0xCFC49A, "none")], "twitch", rot=(0.12, 0, 0.14)),
    part("jaw", (0, 0.5, 1), [(-2.5, 0, -5, 5, 2, 5, FLESH, "flesh")], "jaw", rot=(0.55, 0.12, 0), parent="head"),
    part("hair_a", (-3.6, -7, 0), [(0, 0, -3, 0, 11, 6, 0x2A241E, "strands")], "hair", i=0, parent="head"),
    part("hair_b", (0, -7.1, 3.1), [(-3, 0, 0, 5, 10, 0, 0x2A241E, "strands")], "hair", i=2, rot=(0.12, 0, 0), parent="head"),
    part("rag", (0, 1, -4), [(-4, 0, 0, 8, 9, 0, 0x5A584E, "strands")], "hair", i=1, rot=(0.1, 0, 0)),
] + [q for k, (s, n) in enumerate(SIDES) for q in (
    part(f"arm_{n}", (s * 4.8, 0, -3), [(-1, -1, -1, 2, 9, 2, 1, "skin")], "arm", rot=(-0.25, 0, -s * 0.12), ph=1 - k),
    part(f"fore_{n}", (0, 8, 0), [(-1, 0, -1, 2, 10 if s < 0 else 8, 2, FLESH if s < 0 else 1, "flesh" if s < 0 else "skin")], rot=(-0.4, 0, 0), parent=f"arm_{n}"),
    part(f"hand_{n}", (0, 10 if s < 0 else 8, 0), [(-1.5, 0, -1.5, 3, 2, 3, 1, "skin"), (-1.5, 2, -1.5, 1, 4, 1, 0x3A3226, "skin"), (0, 2, -1.5, 1, 5, 1, 0x3A3226, "skin"), (1, 2, 0, 1, 3, 1, 0x3A3226, "skin")], rot=(-0.2, 0, 0), parent=f"fore_{n}"),
    part(f"leg_{n}", (s * 2, 12, 2), [(-1.5, 0, -1.5, 3, 7, 3, PANTS, "cloth")], "leg", rot=(-0.38, 0, -s * 0.05), ph=k),
    part(f"shin_{n}", (0, 6, 0), [(-1, 0, -1, 2, 7, 2, 1, "skin"), (-1.5, 6, -4, 3, 1, 5, 1, "skin")], "knee", rot=(0.42, 0, 0), ph=k, amp=0.8, parent=f"leg_{n}"))])


def paint_wretch(P):
    for _ in range(34):
        n, i = P.rnd.choice((("chest", 0), ("belly", 0), ("head", 0), ("arm_r", 0), ("arm_l", 0), ("shin_r", 0), ("shin_l", 0)))
        P.blot(n, i, P.rnd.choice(("front", "east", "west", "back", "top")), 3, 0x8A2E26)
    f = ("head", 0, "front")
    P.rect(*f, 0, 2, 3, 3, 0x120606)
    P.rect(*f, 4, 2, 3, 2, 0x120606)
    P.px(*f, 1, 3, 0xD8C8B0)
    P.px(*f, 5, 3, 0xB02018)
    P.rect(*f, 3, 4, 1, 2, 0x2A0E0A)
    P.rect(*f, 1, 6, 6, 1, 0x1A0606)
    P.clear("head", 1, "front")
    for x in (0, 1, 3, 5):
        P.px("head", 1, "front", x, 0, 0xCFC49A)
    P.rect("jaw", 0, "top", 0, 1, 5, 4, 0x200606)
    for x in (0, 2, 4):
        P.px("jaw", 0, "front", x, 0, 0xCFC49A)


# ---------------- 肢團：纏在一起的手腳，中間一張嘴 ----------------
TONES = (0xC89A80, 0xA8765C, 0xD8B49C, 0x8A5C48, 0xB88A78, 0x9A8478)


def limb(i, pos, rot, bend, up, lo, w, hand):
    t = TONES[i % len(TONES)]
    out = [part(f"u{i}", pos, [(-w / 2, -1, -w / 2, w, up + 1, w, t, "skin")], "flail" if hand else "leg", i=i, ph=i % 2, rot=rot),
           part(f"l{i}", (0, up - 0.5, 0), [(-1, 0, -1, 2, lo, 2, t, "skin")], rot=bend, parent=f"u{i}")]
    if hand:
        out.append(part(f"h{i}", (0, lo, 0), [(-1.5, 0, -1, 3, 3, 2, t, "skin"), (-2, 2, -1, 1, 4, 1, t, "skin"), (-0.5, 3, -1, 1, 4, 1, t, "skin"), (1, 2, -1, 1, 4, 1, t, "skin")], rot=(-0.4, 0, 0), parent=f"l{i}"))
    else:
        out.append(part(f"h{i}", (0, lo, 0), [(-1.5, -1, -4, 3, 1, 5, t, "skin")], rot=(-rot[0] - bend[0], 0, 0), parent=f"l{i}"))
    return out


CLUMP = dict(dims=(1.3, 1.3), parts=[
    part("core", (0, 9, 0), [(-6, -5, -5, 12, 11, 10, 1, "flesh"), (-8, -3, -3, 5, 8, 7, TONES[1], "skin"), (3, -7, -3, 6, 8, 6, TONES[2], "skin"), (-4, -8, -1, 7, 5, 6, TONES[3], "skin"), (-3, -2, 3, 8, 7, 5, TONES[4], "skin")], "breathe", amp=1.6),
    part("lip", (0, 11, -5), [(-4, -4, -1, 8, 1, 1, 0xD8CDA8, "none"), (-4, 2, -1, 8, 1, 1, 0xD8CDA8, "none")], "breathe", amp=1.6),
] + sum((limb(*a) for a in (
    (0, (-5, 12, -3), (-0.5, 0, 0.75), (0.5, 0, -0.75), 8, 9, 3, False), (1, (5, 12, -3), (-0.5, 0, -0.75), (0.5, 0, 0.75), 8, 9, 3, False),
    (2, (-5, 12, 4), (0.5, 0, 0.7), (-0.35, 0, -0.7), 8, 9, 3, False), (3, (5, 12, 4), (0.5, 0, -0.7), (-0.35, 0, 0.7), 8, 9, 3, False),
    (4, (-7, 6, -2), (-1.3, 0, 1.0), (-0.7, 0, 0), 8, 9, 3, True), (5, (7, 5, -2), (-1.5, 0, -0.9), (-0.5, 0, 0), 8, 8, 2, True),
    (6, (-2, 1, 1), (-2.7, 0, 0.5), (-0.8, 0, 0), 7, 8, 2, True), (7, (5, 0, 1), (-2.9, 0, -0.6), (-0.6, 0, 0), 8, 8, 3, True),
    (8, (-3, 5, 6), (2.0, 0, 0.6), (0.6, 0, 0), 7, 8, 2, True), (9, (3, 14, -5), (-1.0, 0, -0.2), (-0.7, 0, 0), 6, 7, 2, True))), []))


def paint_clump(P):
    f = ("core", 0, "front")
    P.rect(*f, 2, 3, 8, 6, 0x1A0406)
    P.rect(*f, 3, 4, 6, 4, 0x080103)
    for x in range(2, 10):
        P.px(*f, x, 3 + x % 2, 0xD8CDA8)
        P.px(*f, x, 8 - x % 2, 0xD8CDA8)
    for i in (0, 1):
        P.clear("lip", i, "front")
        for x in range(0, 8, 2):
            P.px("lip", i, "front", x + i, 0, 0xD8CDA8)
        for s in ("top", "bottom", "east", "west", "back"):
            P.clear("lip", i, s)
    for n, i, s, x, y in (("core", 1, "front", 1, 2), ("core", 2, "front", 3, 3), ("core", 2, "west", 2, 2), ("core", 3, "front", 2, 1)):
        P.rect(n, i, s, x, y, 2, 2, 0xE8E0D0)             # 長在不該長的地方的眼睛
        P.px(n, i, s, x + 1, y + 1, 0x201410)


# ---------------- 屍鼠：黑毛、長身、角尖發紅光 ----------------
RAT = dict(dims=(0.8, 0.6), parts=[
    part("rump", (0, 18, 3), [(-4, -4, -3, 8, 8, 8, 1, "hair")], "breathe"),
    part("chest", (0, 18, -3), [(-3, -3, -4, 6, 6, 6, 1, "hair")]),
    part("head", (0, 17, -7), [(-2.5, -3, -4, 5, 5, 4, 1, "hair"), (-1.5, -1, -8, 3, 3, 4, 1, "hair"), (-1, -1, -9, 2, 1, 1, 2, "skin"), (-1, 2, -8, 2, 2, 0, 0xE0D49A, "none"),
                                (-5, -6, -1, 3, 4, 0, 2, "skin"), (2, -6, -1, 3, 4, 0, 2, "skin")], "head"),
    part("horn_r", (-1.5, -3, -3), [(-0.5, -4, -0.5, 1, 4, 1, 0x6A4424, "skin")], rot=(-0.4, 0, -0.35), parent="head"),
    part("horn_l", (1.5, -3, -3), [(-0.5, -4, -0.5, 1, 4, 1, 0x6A4424, "skin")], rot=(-0.4, 0, 0.35), parent="head"),
    part("horn_r2", (0, -4, 0), [(-0.5, -4, -0.5, 1, 4, 1, 0x6A4424, "skin")], rot=(0.8, 0, 0), parent="horn_r"),
    part("horn_l2", (0, -4, 0), [(-0.5, -4, -0.5, 1, 4, 1, 0x6A4424, "skin")], rot=(0.8, 0, 0), parent="horn_l"),
    part("tail0", (0, 19, 8), [(-1, -1, 0, 2, 2, 7, 2, "skin")], "tail", rot=(-0.25, 0, 0)),
    part("tail1", (0, 0, 6.5), [(-0.5, -0.5, 0, 1, 1, 8, 2, "skin")], "tail", rot=(0.15, 0, 0), parent="tail0"),
    part("tail2", (0, 0, 7.5), [(-0.5, -0.5, 0, 1, 1, 7, 2, "skin")], "tail", rot=(0.25, 0, 0), parent="tail1"),
] + [part(f"leg{i}", (sx * (3 if sz > 0 else 2.5), 20, 5 if sz > 0 else -4), [(-1, 0, -1, 2, 3, 2, 1, "hair"), (-1, 3, -3, 2, 1, 4, 2, "skin")], "leg", ph=(i in (0, 3)) * 1)
     for i, (sx, sz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1)))])


def paint_rat(P):
    g = P.e["glow"]
    for s, x in (("front", 0), ("front", 4)):
        P.px("head", 0, s, x, 1, g, True)
    for s in ("east", "west"):
        P.px("head", 0, s, 1 if s == "west" else 2, 1, g, True)
    for n in ("horn_r2", "horn_l2"):
        for s in ("front", "back", "east", "west"):
            P.rect(n, 0, s, 0, 0, 1, 2, g, True)
        P.px(n, 0, "top", 0, 0, g, True)
    for _ in range(9):                                   # 掉毛露出的皮
        P.blot(P.rnd.choice(("rump", "chest")), 0, P.rnd.choice(("east", "west", "top", "back")), 3, 0x8A5A54)


# ---------------- 死亡飛蛾：毛茸茸的胸、分節的腹、四片破翅膀 ----------------
MOTH = dict(dims=(1.1, 0.8), fly=True, parts=[
    part("thorax", (0, 14, 0), [(-3, -3, -3, 6, 6, 6, 1, "hair"), (-4, -4, -4, 8, 8, 2, 2, "hair")]),
    part("abdomen", (0, 14, 3), [(-3, -2, 0, 6, 5, 4, 1, "hair"), (-2, -1, 4, 4, 4, 4, 2, "hair"), (-1, 0, 8, 2, 2, 3, 1, "hair")], "breathe", rot=(-0.35, 0, 0)),
    part("head", (0, 13, -4), [(-2, -2, -4, 4, 4, 4, 2, "hair"), (-3, -2, -4, 1, 3, 3, 0x7A1008, "smooth"), (2, -2, -4, 1, 3, 3, 0x7A1008, "smooth"), (-0.5, 2, -4, 1, 5, 0, 0x1A1410, "skin")], "head"),
    part("ant_r", (-1, -2, -3), [(-3, -8, 0, 4, 8, 0, 2, "none")], "sway", rot=(0.5, 0, -0.35), parent="head"),
    part("ant_l", (1, -2, -3), [(-1, -8, 0, 4, 8, 0, 2, "none")], "sway", rot=(0.5, 0, 0.35), parent="head"),
    part("wing_r", (-3, 12, -1), [(-16, 0, -7, 16, 0, 12, 1, "wing")], "wing", side=-1),
    part("wing_l", (3, 12, -1), [(0, 0, -7, 16, 0, 12, 1, "wing")], "wing", side=1),
    part("hind_r", (-3, 13, 2), [(-11, 0, -1, 11, 0, 11, 2, "wing")], "wing", side=-1),
    part("hind_l", (3, 13, 2), [(0, 0, -1, 11, 0, 11, 2, "wing")], "wing", side=1),
] + [part(f"claw{i}", (s * 2, 17, -2 + 2 * j), [(0, 0, -0.5, 0, 6, 1, 0x1E1812, "skin")], "flail", i=i, rot=(0.2 * (j - 1), 0, -s * 0.45))
     for i, (s, j) in enumerate((s, j) for s in (-1, 1) for j in range(3))])


def paint_moth(P):
    g = P.e["glow"]
    for i, out in ((1, "east"), (2, "west")):
        for s in (out, "front"):
            x0, y0, w, h = P.at("head", i, s)
            for y in range(h):
                for x in range(w):
                    if (x + y) % 2 == 0:
                        P.px("head", i, s, x, y, g, True)
    for n, stem in (("ant_r", 3), ("ant_l", 0)):           # 羽狀觸角
        P.clear(n, 0, "front")
        for y in range(8):
            P.px(n, 0, "front", stem, y, 0x4A3A24)
            if y < 6:
                for d in range(1, 4 - (y > 3) - (y < 1)):
                    if (y + d) % 2:
                        P.px(n, 0, "front", stem - d if stem else stem + d, y, 0x8A7450)
    for n, left in (("wing_r", True), ("wing_l", False), ("hind_r", True), ("hind_l", False)):
        x0, y0, w, h = P.at(n, 0, "top")
        fore = n.startswith("wing")
        for y in range(h):
            for x in range(w):
                u = (w - 1 - x if left else x) / (w - 1)         # 0 = 翅根，1 = 翅尖
                v = 1 - y / (h - 1)                              # 貼圖上緣 = 後緣 → v 0 = 後，1 = 前
                hi, lo = (1 - 0.1 * u * u, 0.5 - 0.5 * u if u < 0.75 else 0.12 + 1.6 * (u - 0.75)) if fore else (1 - 0.45 * u, 0.25 - 0.25 * math.sin(u * 3.1))
                jag = 0.09 * ((x * 7 + y * 3) % 3)
                if v > hi or v < lo + jag * (u > 0.4) or u > 0.93 and (y % 3 == 0):
                    P.clear_px(n, 0, "top", x, y)
                    continue
                r = math.hypot((u - 0.62) * (w - 1), (v - (0.62 if fore else 0.5)) * (h - 1))
                if r < 1.1:
                    P.px(n, 0, "top", x, y, 0x120C08)
                elif r < 2.1:
                    P.px(n, 0, "top", x, y, 0xC8A060)
                elif r < 3.1:
                    P.px(n, 0, "top", x, y, 0x2E2014)
                elif (x + 2 * y) % 5 == 0 or v > hi - 0.1:
                    P.mul(n, 0, "top", x, y, 0.62)


# ---------------- 無面靈：普通人的衣服和頭髮，臉是一片空白 ----------------
SKIN, SHIRT, TROUSER, SHOE, HAIRB = 0xD2A890, 0xB8BCC0, 0x33384A, 0x18161A, 0x2E2018
FACELING = dict(dims=(0.6, 1.9), parts=[
    part("body", (0, 0, 0), [(-4, 0, -2, 8, 12, 4, SHIRT, "cloth"), (-1.5, -1, -1.5, 3, 1, 3, SKIN, "skin"), (-1, 1, -2.5, 2, 8, 1, 0x6A1E22, "cloth"), (-4.5, 11, -2.5, 9, 1, 5, 0x1A1410, "smooth")]),
    part("head", (0, -1, 0), [(-3.5, -8, -3.5, 7, 8, 7, SKIN, "smooth"), (-4, -9, -4, 8, 3, 8, HAIRB, "hair"), (-4, -6, 0, 8, 4, 4, HAIRB, "hair"), (-4, -6, -2, 1, 3, 2, HAIRB, "hair"), (3, -6, -2, 1, 3, 2, HAIRB, "hair")], "twitch", rot=(0, 0, 0.06)),
] + [q for k, (s, n) in enumerate(SIDES) for q in (
    part(f"arm_{n}", (s * 5.5, 2, 0), [(-1.5, -2, -2, 3, 9, 4, SHIRT, "cloth"), (-1, 7, -1.5, 2, 4, 3, SKIN, "skin")], "arm", rot=(0, 0, -s * 0.04), ph=1 - k),
    part(f"leg_{n}", (s * 2, 12, 0), [(-2, 0, -2, 4, 6, 4, TROUSER, "cloth")], "leg", ph=k),
    part(f"shin_{n}", (0, 6, 0), [(-2, 0, -2, 4, 5, 4, TROUSER, "cloth"), (-2, 4, -4, 4, 2, 6, SHOE, "smooth")], "knee", ph=k, amp=0.7, parent=f"leg_{n}"))])


def paint_faceling(P):
    f = ("head", 0, "front")
    for x, y in ((1, 3), (5, 3), (1, 4), (5, 4), (3, 5), (2, 6), (3, 6), (4, 6)):    # 五官該在的地方只有一點點凹陷
        P.mul(*f, x, y, 0.93)
    P.rect("body", 0, "front", 2, 0, 1, 2, 0xE0E2E4)
    P.rect("body", 0, "front", 5, 0, 1, 2, 0xE0E2E4)
    P.px("body", 3, "front", 4, 0, 0xB8A050)


# ---------------- 鈍人：深灰、比例像人但不太對，沒有臉也沒有耳朵 ----------------
DULLER = dict(dims=(0.7, 2.3), parts=[
    part("hips", (0, 7, 0), [(-3, -1, -2, 6, 4, 4, 1, "smooth")]),
    part("belly", (0, 0, 0), [(-3.5, 0, -2, 7, 7, 4, 1, "smooth")]),
    part("chest", (0, -7, 0), [(-6, 0, -3, 12, 7, 6, 1, "smooth"), (-4, -1, -2, 8, 1, 4, 1, "smooth")], "breathe"),
    part("neck", (0, -7, 0), [(-1.5, -4, -1.5, 3, 5, 3, 1, "smooth")]),
    part("head", (0, -10, 0), [(-3, -10, -3.5, 6, 10, 7, 1, "smooth"), (-2, -11, -2.5, 4, 1, 5, 1, "smooth"), (-3.5, -9, -2.5, 7, 7, 5, 1, "smooth")], "head", rot=(0, 0, -0.16)),
] + [q for k, (s, n) in enumerate(SIDES) for q in (
    part(f"arm_{n}", (s * 7, -5, 0), [(-1.5, -2, -2, 3, 13, 4, 1, "smooth")], "arm", rot=(0, 0, -s * 0.05), ph=1 - k),
    part(f"fore_{n}", (0, 11, 0), [(-1, 0, -1.5, 2, 11, 3, 1, "smooth"), (-1.5, 10, -2, 3, 6, 4, 1, "smooth")], rot=(-0.12, 0, s * 0.05), parent=f"arm_{n}"),
    part(f"leg_{n}", (s * 2, 9, 0), [(-1.5, 0, -2, 3, 15, 4, 1, "smooth"), (-1.5, 14, -4, 3, 1, 3, 1, "smooth")], "leg", ph=k))])


def paint_duller(P):
    f = ("head", 0, "front")
    for y in range(2, 8):
        for x in range(1, 5):
            P.mul(*f, x, y, 0.86 if 3 <= y <= 6 else 0.93)


ARCH2 = {"smiler": SMILER, "hound": HOUND, "burster": BURSTER, "stealer": STEALER, "wretch": WRETCH, "clump": CLUMP, "rat": RAT, "deathmoth": MOTH,
         "faceling": FACELING, "duller": DULLER}
for _k, _d in (("hound", 1.2), ("burster", 1.7), ("clump", 2.4), ("wretch", 0.8)):   # 腳掌剛好踩在地上
    for _p in ARCH2[_k]["parts"]:
        if "parent" not in _p:
            _p["pivot"][1] -= _d
PAINT = {"smiler": paint_smiler, "hound": paint_hound, "burster": paint_burster, "stealer": paint_stealer, "wretch": paint_wretch, "clump": paint_clump, "rat": paint_rat,
         "deathmoth": paint_moth, "faceling": paint_faceling, "duller": paint_duller}

SHADE = {"top": 1.1, "bottom": 0.7, "east": 0.93, "west": 0.89, "front": 1.0, "back": 0.9}


class Paint:
    def __init__(self, a, e, faces):
        self.e, self.rnd = e, random.Random(e["n"] * 97)
        tw, th = a["tex"]
        self.img, self.glow = np.zeros((th, tw, 4)), np.zeros((th, tw, 4))
        self.cubes = {(p["name"], i): c for p in a["parts"] for i, c in enumerate(p["cubes"])}
        self.faces = faces

    def n_(self, n):
        """這個部位有幾個方塊。"""
        return sum(k[0] == n for k in self.cubes)

    def at(self, n, i, s):
        return self.faces(self.cubes[n, i])[s]

    def px(self, n, i, s, x, y, col, lit=False):
        x0, y0, w, h = self.at(n, i, s)
        if 0 <= x < w and 0 <= y < h:
            self.img[y0 + y, x0 + x] = (*rgb(col), 255)
            if lit:
                self.glow[y0 + y, x0 + x] = (*rgb(col), 255)

    def rect(self, n, i, s, x, y, w, h, col, lit=False):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.px(n, i, s, xx, yy, col, lit)

    def mul(self, n, i, s, x, y, k):
        x0, y0, w, h = self.at(n, i, s)
        if 0 <= x < w and 0 <= y < h:
            self.img[y0 + y, x0 + x, :3] *= k

    def clear_px(self, n, i, s, x, y):
        x0, y0, w, h = self.at(n, i, s)
        if 0 <= x < w and 0 <= y < h:
            self.img[y0 + y, x0 + x, 3] = 0

    def clear(self, n, i, s):
        x0, y0, w, h = self.at(n, i, s)
        self.img[y0:y0 + h, x0:x0 + w, 3] = 0

    def blot(self, n, i, s, r, col):
        """一塊不規則的斑（傷口、掉毛）。"""
        x0, y0, w, h = self.at(n, i, s)
        cx, cy = self.rnd.randrange(max(1, w)), self.rnd.randrange(max(1, h))
        for y in range(h):
            for x in range(w):
                d = math.hypot(x - cx, y - cy) + self.rnd.random() * 1.2
                if d < r * 0.62:
                    self.px(n, i, s, x, y, col)
                    self.mul(n, i, s, x, y, 0.75 + self.rnd.random() * 0.4)
                elif d < r * 0.95:
                    self.mul(n, i, s, x, y, 0.72)


def material(P, c, base, mat, s):
    x0, y0, w, h = P.faces(c)[s]
    if w == 0 or h == 0:
        return
    r = P.rnd
    blotch = np.array([[r.uniform(-1, 1) for _ in range(w // 3 + 2)] for _ in range(h // 3 + 2)])
    col = [r.uniform(0.72, 1.18) for _ in range(w)]
    ends = [int(h * r.uniform(0.45, 1.05)) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            v = blotch[y // 3][x // 3] * 0.05 + r.uniform(-0.03, 0.03)
            px, a = base.copy(), 255
            if s in ("front", "back", "east", "west"):
                v -= 0.14 * y / max(1, h - 1)
            if mat == "ribs" and s != "top":
                v += -0.24 if y % 3 == 1 else 0.05 if y % 3 == 2 else 0
            elif mat == "hair":
                v += (col[x] - 1) * 0.9 + (-0.1 if (y + x * 2) % 5 == 0 else 0)
            elif mat == "strands":
                v += (col[x] - 1) * 0.8
                if y >= ends[x] or (col[x] < 0.77 and y > 2):
                    a = 0
            elif mat == "flesh":
                px = px * (1 - 0.35 * (blotch[y // 3][x // 3] > 0.25)) + np.array([26, 0, 0]) * (blotch[y // 3][x // 3] > 0.25)
                v -= 0.22 if (x * 2 + y + int(3 * blotch[y // 3][x // 3])) % 6 == 0 else 0
            elif mat == "cloth":
                v += (-0.12 if col[x] < 0.82 else 0) + (0.03 if (x + y) % 2 else -0.02)
            elif mat == "smooth":
                v *= 0.6
            elif mat == "peel":
                v -= 0.2 if (x + y * 2) % 7 == 0 else 0
                if r.random() < 0.12:
                    a = 0
            elif mat == "metal":
                v = v * 0.5 + (0.10 if y == 0 or x == 0 else -0.16 if y == h - 1 or x == w - 1 else 0) + (0.05 if (x + y) % 5 == 0 else 0)
                if w > 3 and h > 3 and x in (1, w - 2) and y in (1, h - 2):
                    v -= 0.3
            elif mat == "stone":
                v = v * 1.6 + (-0.22 if (x * 3 + y * 5 + int(4 * blotch[y // 3][x // 3])) % 13 == 0 else 0)
            elif mat == "wood":
                v += (col[x if s in ("front", "back", "top", "bottom") else 0] - 1) * 0.5 + (-0.12 if (y + int(col[x] * 9)) % 7 == 0 else 0)
            elif mat == "scales":
                v += -0.17 if (x + (y // 2) * 2) % 4 == 0 and y % 2 == 0 else 0.05 if (x + (y // 2) * 2) % 4 == 2 else 0
            elif mat == "leaf":
                q = r.random()
                v += -0.35 if q < 0.22 else 0.16 if q > 0.75 else 0
            elif mat == "straw":
                v += (col[x] - 1) * 1.1 + (-0.2 if (x * 5 + y) % 9 == 0 else 0)
            elif mat == "carpet":
                v += 0.07 if (x + y) % 2 else -0.07
            elif mat == "gel":
                v += 0.25 if x == 1 and y < h * 0.6 else -0.1 if x >= w - 1 else 0.05
            elif mat == "glow":
                v = v * 0.4 + 0.02
                P.glow[y0 + y, x0 + x] = (*np.clip(px * 0.9, 0, 255), 255)
            elif mat == "sac":
                d = math.hypot((x + 0.5) / w - 0.4, (y + 0.5) / h - 0.35)
                v += 0.75 - 1.5 * d
                if d < 0.38:
                    P.glow[y0 + y, x0 + x] = (*np.clip(px * (1.0 - d), 0, 255), 255)
            elif mat == "mist":
                d = abs((x + 0.5) / w - 0.5) * 2
                f = (1 - d ** 1.6) * min(1, (h - y) / h * 1.7) * min(1, (y + 2) / 8)
                a = 255 if r.random() < f * 0.95 else 0
            if mat not in ("strands", "mist", "none") and (y == h - 1 or x in (0, w - 1)):
                v -= 0.05
            P.img[y0 + y, x0 + x] = (*np.clip(px * (1 + v) * SHADE[s], 0, 255), a)


def fill(a, e, faces):
    P = Paint(a, e, faces)
    pal = {1: e["c1"], 2: e["c2"], 3: e.get("c3", e["c2"])}
    for c in P.cubes.values():
        for s in faces(c):
            material(P, c, rgb(pal.get(c["c"], c["c"])), c.get("p", "skin"), s)
    PAINT[e["arch"]](P)
    for c in P.cubes.values():                       # 沒有厚度的面：背面是正面的鏡像
        f = faces(c)
        z = [round(v) for v in c["s"]]
        for a_, b_, k, flip in (("front", "back", 2, True), ("east", "west", 0, True), ("top", "bottom", 1, False)):
            if z[k] == 0:
                (x0, y0, w, h), (x1, y1, _, _) = f[a_], f[b_]
                for t in (P.img, P.glow):
                    m = t[y0:y0 + h, x0:x0 + w].copy()
                    t[y1:y1 + h, x1:x1 + w] = m[:, ::-1] if flip else m
    return P.img, (P.glow if P.glow[:, :, 3].any() else None)
