#!/usr/bin/env python3
"""實體的身體樣板（原版風格的方塊模型）。

每個樣板是一串部位，每個部位有轉軸點、方塊與動畫角色。座標是模型像素（y 向下，腳在 y=24，臉朝 -z），
跟原版生物模型一樣。UV 由 pack() 自動排版，所以 Java（組模型）和 Python（畫貼圖）讀同一份資料，永遠對得上。

角色（anim）：head 跟著視線轉｜leg/arm 走路擺動（ph=相位 0/1）｜wing 拍翅（side=±1）｜tail 搖擺
｜seg 蛇形波動（i=第幾節）｜float 上下飄｜spin 自轉｜wheel 輪子｜sleg 蜘蛛腳（ph）｜flail 亂揮（i）｜sway 晃動
"""
import math

P = math.pi


def part(name, pivot, cubes, anim=None, rot=(0, 0, 0), **kw):
    """cubes: [(x, y, z, w, h, d, 色號)]，色號 1=主色 2=副色；第一個方塊的正面是「臉」（head 部位）。"""
    d = {"name": name, "pivot": list(pivot), "rot": list(rot), "anim": anim or "",
         "cubes": [{"o": list(c[:3]), "s": list(c[3:6]), "c": c[6] if len(c) > 6 else 1, **({"p": c[7]} if len(c) > 7 else {})} for c in cubes]}
    d.update(kw)
    return d


def humanoid(head=(8, 8, 8), body=(8, 12, 4), arm=(4, 12, 4), leg=(4, 12, 4), headc=None, extra_head=()):
    bw, bh, bd = body
    lw, lh, ld = leg
    aw, ah, ad = arm
    hw, hh, hd = head
    top = 24 - lh - bh          # 身體頂端
    return [
        part("body", (0, top, 0), [(-bw / 2, 0, -bd / 2, bw, bh, bd, 2)]),
        part("head", (0, top, 0), [(-hw / 2, -hh, -hd / 2, hw, hh, hd, 1)] + list(extra_head), "head", face=True),
        part("arm_r", (-bw / 2 - aw / 2, top + 2, 0), [(-aw / 2, -2, -ad / 2, aw, ah, ad, 1)], "arm", ph=1),
        part("arm_l", (bw / 2 + aw / 2, top + 2, 0), [(-aw / 2, -2, -ad / 2, aw, ah, ad, 1)], "arm", ph=0),
        part("leg_r", (-lw / 2, 24 - lh, 0), [(-lw / 2, 0, -ld / 2, lw, lh, ld, 2)], "leg", ph=0),
        part("leg_l", (lw / 2, 24 - lh, 0), [(-lw / 2, 0, -ld / 2, lw, lh, ld, 2)], "leg", ph=1),
    ]


def quad(body=(8, 7, 12), leg=(3, 6, 3), head=(6, 6, 5), snout=(3, 3, 2), tail=(2, 2, 6), neck_up=0):
    bw, bh, bd = body
    lw, lh, ld = leg
    by = 24 - lh - bh / 2
    hw, hh, hd = head
    parts = [
        part("body", (0, by, 0), [(-bw / 2, -bh / 2, -bd / 2, bw, bh, bd, 1)]),
        part("head", (0, by - bh / 2 + 1 - neck_up, -bd / 2), [(-hw / 2, -hh / 2 - 1, -hd, hw, hh, hd, 1),
                                                                (-snout[0] / 2, 0, -hd - snout[2], snout[0], snout[1], snout[2], 2)]
             + ([(-2, -hh / 2 - 1, -2, 4, neck_up + hh / 2 + 2, 4, 1)] if neck_up else []), "head", face=True),
    ]
    for i, (sx, sz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        parts.append(part(f"leg{i}", (sx * (bw / 2 - lw / 2), 24 - lh, sz * (bd / 2 - ld / 2 - 0.5)),
                          [(-lw / 2, 0, -ld / 2, lw, lh, ld, 2)], "leg", ph=(i in (0, 3)) * 1))
    if tail:
        parts.append(part("tail", (0, by - bh / 2 + 1, bd / 2), [(-tail[0] / 2, 0, 0, *tail, 2)], "tail", rot=(-0.6, 0, 0)))
    return parts


ARCH = {
    # 人形
    "humanoid": dict(dims=(0.6, 1.95), parts=humanoid()),
    "tall": dict(dims=(0.6, 2.5), parts=humanoid(head=(6, 7, 6), body=(6, 16, 3), arm=(2, 20, 2), leg=(3, 16, 3))),
    "small": dict(dims=(0.5, 1.2), parts=humanoid(head=(8, 8, 8), body=(6, 6, 4), arm=(2, 7, 2), leg=(2, 6, 2))),
    "boxhead": dict(dims=(0.6, 2.0), parts=humanoid(head=(10, 9, 8))),
    "headless": dict(dims=(0.6, 1.6), parts=[p for p in humanoid() if p["name"] != "head"]),
    # 四肢著地的類人（獵犬、爆酸者）
    "crawler": dict(dims=(0.9, 1.1), parts=[
        part("body", (0, 11, 0), [(-4, -3, -8, 8, 6, 16, 1)]),
        part("head", (0, 10, -8), [(-3, -4, -6, 6, 6, 6, 1)], "head", face=True),
        part("leg0", (-3, 12, -6), [(-1, 0, -1, 2, 12, 2, 2)], "leg", ph=0),
        part("leg1", (3, 12, -6), [(-1, 0, -1, 2, 12, 2, 2)], "leg", ph=1),
        part("leg2", (-3, 12, 6), [(-1, 0, -1, 2, 12, 2, 2)], "leg", ph=1),
        part("leg3", (3, 12, 6), [(-1, 0, -1, 2, 12, 2, 2)], "leg", ph=0),
    ]),
    # 動物
    "quad": dict(dims=(0.6, 0.85), parts=quad()),
    "quad_tall": dict(dims=(1.0, 1.7), parts=quad(body=(8, 8, 16), leg=(3, 12, 3), head=(5, 5, 7), snout=(3, 3, 2),
                                                   tail=(2, 6, 2), neck_up=6)),
    # 克拉肯：外套膜、兩隻眼、八條觸手（一條兩節）
    "kraken": dict(dims=(1.6, 1.9), fly=True, parts=[
        part("mantle", (0, 6, 0), [(-7, -14, -6, 14, 16, 12, 1), (-5, -19, -4, 10, 5, 8, 1), (-11, -15, -1, 22, 7, 2, 2)], "float", face=True, amp=0.4),
        part("brow", (0, 8, 0), [(-6, 0, -5, 12, 4, 10, 2)], "float", amp=0.4),
    ] + [part(f"arm{i}", (math.cos(i * P / 4 + P / 8) * 5, 11, math.sin(i * P / 4 + P / 8) * 5),
              [(-1.5, 0, -1.5, 3, 13, 3, 1), (-1, 13, -1, 2, 11, 2, 2)], "flail", i=i,
              rot=(math.sin(i * P / 4 + P / 8) * 0.9, 0, -math.cos(i * P / 4 + P / 8) * 0.9)) for i in range(8)]),
    # 長裙：貝麗、骷髏女皇
    "gown": dict(dims=(0.6, 2.0), parts=[
        part("skirt", (0, 12, 0), [(-4, -1, -2.5, 8, 4, 5, 2), (-5, 3, -3.5, 10, 4, 7, 2), (-6, 7, -4.5, 12, 5, 9, 2)], "sway"),
        part("body", (0, 0, 0), [(-3.5, 0, -2, 7, 12, 4, 2)]),
        part("head", (0, 0, 0), [(-3.5, -8, -3.5, 7, 8, 7, 1), (-4, -8.5, -4, 8, 2, 8, 3), (-4, -7, 2, 8, 12, 2, 3), (-4, -7, -2, 1, 9, 5, 3), (3, -7, -2, 1, 9, 5, 3)], "head", face=True),
        part("arm_r", (-4.5, 2, 0), [(-1, -2, -1.5, 2, 7, 3, 2), (-1, 5, -1, 2, 6, 2, 1)], "arm", ph=1),
        part("arm_l", (4.5, 2, 0), [(-1, -2, -1.5, 2, 7, 3, 2), (-1, 5, -1, 2, 6, 2, 1)], "arm", ph=0),
    ]),
    "queen": dict(dims=(0.7, 2.8), parts=[
        part("skirt", (0, 6, 0), [(-3.5, -2, -2.5, 7, 6, 5, 2), (-5, 4, -4, 10, 7, 8, 2), (-7, 11, -5.5, 14, 7, 11, 2)], "sway"),
        part("body", (0, -12, 0), [(-3, 0, -1.5, 6, 7, 3, 1), (-3.5, 7, -2, 7, 10, 4, 2)]),
        part("head", (0, -12, 0), [(-3, -7, -3, 6, 7, 6, 1), (-3.5, -9, -3.5, 7, 2, 7, 3), (-3.5, -13, -3.5, 1, 4, 1, 3), (2.5, -13, -3.5, 1, 4, 1, 3),
                                   (-0.5, -14, -3.5, 1, 5, 1, 3), (-3.5, -13, 2.5, 1, 4, 1, 3), (2.5, -13, 2.5, 1, 4, 1, 3)], "head", face=True),
        part("arm_r", (-4, -10, 0), [(-1, -1, -1, 2, 20, 2, 1)], "arm", ph=1),
        part("arm_l", (4, -10, 0), [(-1, -1, -1, 2, 20, 2, 1)], "arm", ph=0),
    ]),
    # 無首的騎士：馬＋騎在上面、沒有頭、舉著劍的人
    "rider": dict(dims=(1.3, 2.6), parts=[q for q in quad(body=(9, 9, 18), leg=(3, 12, 3), head=(5, 6, 8), snout=(4, 4, 3), tail=(3, 8, 2), neck_up=6)] + [
        part("torso", (0, 3, 1), [(-4, -12, -2, 8, 12, 4, 2)]),
        part("thigh_r", (-5, 1, 1), [(-1.5, 0, -2, 3, 11, 4, 2)]),
        part("thigh_l", (5, 1, 1), [(-1.5, 0, -2, 3, 11, 4, 2)]),
        part("arm_l", (6, -7, 1), [(-2, -2, -2, 4, 11, 4, 2)], rot=(-0.9, 0, 0)),
        part("arm_r", (-6, -7, 1), [(-2, -2, -2, 4, 11, 4, 2), (-0.5, 8, -20, 1, 2, 22, 1)], rot=(-0.5, 0, 0)),
    ]),
    "bird": dict(dims=(0.45, 0.6), fly=True, parts=[
        part("body", (0, 19, 0), [(-2, -2, -3, 4, 4, 7, 1)]),
        part("head", (0, 17, -3), [(-2, -3, -3, 4, 3, 3, 1), (-1, -2, -5, 2, 1, 2, 2)], "head", face=True),
        part("wing_r", (-2, 17, -1), [(-1, 0, -2, 1, 4, 6, 2)], "wing", side=-1),
        part("wing_l", (2, 17, -1), [(0, 0, -2, 1, 4, 6, 2)], "wing", side=1),
        part("leg_r", (-1, 21, 0), [(-0.5, 0, -0.5, 1, 3, 1, 2)], "leg", ph=0),
        part("leg_l", (1, 21, 0), [(-0.5, 0, -0.5, 1, 3, 1, 2)], "leg", ph=1),
    ]),
    "moth": dict(dims=(0.9, 0.5), fly=True, parts=[
        part("body", (0, 16, 0), [(-2, -2, -3, 4, 4, 9, 1)]),
        part("head", (0, 16, -3), [(-2, -2, -3, 4, 4, 3, 1), (-2, -6, -3, 1, 4, 1, 2), (1, -6, -3, 1, 4, 1, 2)], "head", face=True),
        part("wing_r", (-2, 15, -1), [(-12, 0, -4, 12, 1, 10, 2)], "wing", side=-1),
        part("wing_l", (2, 15, -1), [(0, 0, -4, 12, 1, 10, 2)], "wing", side=1),
    ]),
    "spider": dict(dims=(1.4, 0.9), parts=[
        part("body", (0, 15, 3), [(-5, -4, 0, 10, 8, 12, 1)]),
        part("neck", (0, 15, 0), [(-3, -3, -3, 6, 6, 6, 2)]),
        part("head", (0, 15, -3), [(-4, -4, -8, 8, 8, 8, 1)], "head", face=True),
    ] + [part(f"sleg{i}", (-4 if i % 2 == 0 else 4, 15, 2 - (i // 2)),
              [(-15, -1, -1, 16, 2, 2, 2)] if i % 2 == 0 else [(-1, -1, -1, 16, 2, 2, 2)],
              "sleg", ph=i % 2, i=i // 2,
              rot=(0, (1 if i % 2 == 0 else -1) * (P / 4 - (i // 2) * P / 8), (-1 if i % 2 == 0 else 1) * (P / 4 - (0.2 if i // 2 in (1, 2) else 0))))
       for i in range(8)]),
    "serpent": dict(dims=(0.7, 0.45), parts=[
        part("head", (0, 21, -12), [(-3, -2.5, -6, 6, 5, 6, 1)], "head", face=True)] +
        [part(f"seg{i}", (0, 21, -12 + 5 * i), [(-2, -2, 0, 4, 4, 5, 1 if i % 2 == 0 else 2)], "seg", i=i) for i in range(6)]),
    "centipede": dict(dims=(0.7, 0.45), parts=[
        part("head", (0, 21, -16), [(-3, -2.5, -5, 6, 5, 5, 1), (-3, -1, -7, 1, 1, 2, 2), (2, -1, -7, 1, 1, 2, 2)], "head", face=True)] +
        [part(f"seg{i}", (0, 21, -16 + 4 * i), [(-2.5, -2, 0, 5, 4, 4, 1), (-5, 1, 1, 10, 1, 1, 2)], "seg", i=i) for i in range(8)]),
    # 一團
    "blob": dict(dims=(0.9, 0.9), parts=[
        part("core", (0, 18, 0), [(-6, -6, -6, 12, 12, 12, 1)], "float", face=True, amp=0.5),
        part("limb0", (-6, 15, -3), [(-1, -1, -1, 2, 9, 2, 2)], "flail", i=0, rot=(0, 0, 1.0)),
        part("limb1", (6, 15, 2), [(-1, -1, -1, 2, 9, 2, 2)], "flail", i=1, rot=(0, 0, -1.1)),
        part("limb2", (-2, 12, 6), [(-1, -1, -1, 2, 8, 2, 2)], "flail", i=2, rot=(-2.2, 0, 0)),
        part("limb3", (3, 12, -6), [(-1, -1, -1, 2, 8, 2, 2)], "flail", i=3, rot=(2.4, 0, 0)),
    ]),
    "floater": dict(dims=(0.6, 0.8), fly=True, parts=[
        part("core", (0, 10, 0), [(-4, -4, -4, 8, 8, 8, 1), (-3, 4, -3, 6, 4, 6, 2), (-2, 8, -2, 4, 3, 4, 2)], "float",
             face=True, amp=1.5),
    ]),
    "cube": dict(dims=(0.7, 0.7), fly=True, parts=[
        part("core", (0, 12, 0), [(-5, -5, -5, 10, 10, 10, 1)], "spin", face=True),
    ]),
    "kite": dict(dims=(0.8, 1.0), fly=True, parts=[
        part("core", (0, 8, 0), [(-5, -5, -0.5, 10, 10, 1, 1)], "float", rot=(0, 0, P / 4), face=True, amp=2),
        part("tail", (0, 15, 0), [(-0.5, 0, -0.5, 1, 9, 1, 2)], "sway"),
    ]),
    "fish": dict(dims=(0.8, 0.6), fly=True, parts=[
        part("body", (0, 16, 0), [(-3, -3, -9, 6, 6, 16, 1), (-0.5, -7, -2, 1, 4, 5, 2)], face=True),
        part("tail", (0, 16, 7), [(-0.5, -4, 0, 1, 8, 6, 2)], "tail"),
        part("fin_r", (-3, 18, -3), [(-4, 0, -1, 4, 1, 3, 2)], "wing", side=-1),
        part("fin_l", (3, 18, -3), [(0, 0, -1, 4, 1, 3, 2)], "wing", side=1),
    ]),
    # 物件類
    "cabinet": dict(dims=(0.9, 1.9), static=True, parts=[
        part("body", (0, 24, 0), [(-7, -30, -5, 14, 30, 10, 1), (-6, -28, -5.5, 12, 18, 1, 2)], face=True, facecube=1),
    ]),
    "panel": dict(dims=(0.9, 1.6), static=True, parts=[
        part("body", (0, 24, 0), [(-8, -26, -1, 16, 22, 2, 2), (-7, -25, -1.5, 14, 20, 1, 1)], face=True, facecube=1),
    ]),
    "car": dict(dims=(1.8, 1.2), parts=[
        part("body", (0, 21, 0), [(-8, -7, -16, 16, 7, 32, 1), (-7, -13, -7, 14, 6, 15, 2)], face=True),
    ] + [part(f"wheel{i}", (-8 if i % 2 == 0 else 8, 21, -10 if i < 2 else 10), [(-1 if i % 2 == 0 else -1, -3, -3, 2, 6, 6, 2)], "wheel")
         for i in range(4)]),
    "plant": dict(dims=(0.6, 1.4), static=True, parts=[
        part("stem", (0, 24, 0), [(-1, -14, -1, 2, 14, 2, 2)], "sway"),
        part("top", (0, 10, 0), [(-5, -6, -5, 10, 6, 10, 1), (-3, -10, -3, 6, 4, 6, 1)], "sway", face=True),
    ]),
    "tree": dict(dims=(1.0, 2.2), parts=[
        part("trunk", (0, 24, 0), [(-2, -6, -2, 4, 6, 4, 2)]),
        part("top", (0, 18, 0), [(-7, -5, -7, 14, 5, 14, 1), (-5, -11, -5, 10, 6, 10, 1), (-3, -17, -3, 6, 6, 6, 1),
                                 (-1, -20, -1, 2, 3, 2, 2)], "sway", face=True),
    ]),
}


def pack(arch):
    """自動排 UV：每個方塊的展開圖是 (2d+2w) × (d+h)。"""
    boxes = []
    for p in arch["parts"]:
        for c in p["cubes"]:
            w, h, d = (math.ceil(v) for v in c["s"])
            boxes.append((c, 2 * (d + w), d + h, (w, h, d)))
    tw = 64
    while True:
        order = sorted(boxes, key=lambda b: -b[2])
        x = y = row = 0
        ok = True
        for c, bw, bh, _ in order:
            if bw > tw:
                ok = False
                break
            if x + bw > tw:
                x, y, row = 0, y + row, 0
            c["uv"] = [x, y]
            x += bw
            row = max(row, bh)
        th = y + row
        if ok and th <= tw * 2:
            break
        tw *= 2
    th2 = 32
    while th2 < th:
        th2 *= 2
    arch["tex"] = [tw, max(th2, 32)]
    return arch


from entity_models2 import ARCH2  # noqa: E402  （專屬模型；放這裡是因為它要用 part）
import entity_bodies  # noqa: E402,F401  （其餘每一種自己的身體 x編號）
from entity_kit import ARCH3, PAINT3, SCALE  # noqa: E402
ARCH.update(ARCH2)
ARCH.update(ARCH3)

for a in ARCH.values():
    pack(a)
