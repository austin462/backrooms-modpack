"""Level 301–400 的材質。draw(T, base, rng) 由 gen_textures.py 呼叫。"""
import json
import os
import numpy as np
from blocks_300 import BLOCKS_300

yy, xx = np.mgrid[0:16, 0:16]
dist = np.hypot(yy - 7.5, xx - 7.5)


def draw(T, base, rng, block_dir):
    r = rng(3001)
    A = lambda c: np.array(c, float)  # noqa: E731

    def cut(): return np.zeros((16, 16, 4))

    def pat(n, c, d, seed):
        a = base(c, 5, seed); q = rng(seed + 1); d = A(d)
        if n == "boards": a[::4] = d; [a.__setitem__((slice(k * 4 + 1, k * 4 + 4), int(q.integers(0, 16))), d) for k in range(4)]
        elif n == "char": a[:, ::4] = d; a[(yy // 2 + xx * 3) % 7 == 0] = d; a[q.random((16, 16)) < .06] = A(c) * 1.7
        elif n == "cracks":
            x, y = 0., 8.
            for k in range(3):
                x, y = 0., float(q.integers(2, 14))
                while x < 16: a[int(y) % 16, int(x)] = d; a[(int(y) + 1) % 16, int(x)] = (d + a[(int(y) + 1) % 16, int(x)]) / 2; x += .7; y += q.uniform(-1, 1)
        elif n == "waves": w = np.sin(xx / 16 * 6.283 + np.sin(yy / 16 * 6.283 * 2)) + np.sin(yy / 16 * 6.283 * 3); a += ((np.clip(w, 0, 2) / 2) ** 1.6)[..., None] * (d - A(c))
        elif n == "grid8": a[::8] = d; a[:, ::8] = d
        elif n == "grid4": a[::4] = d; a[:, ::4] = d
        elif n == "bark": m = (xx + (np.sin(yy / 16 * 6.283 + q.random() * 6) * 1.4).round().astype(int)) % 5 == 0; a[m] = d; a[q.random((16, 16)) < .08] *= .8
        elif n in ("blot", "speck"):
            f = np.zeros((16, 16))
            for _ in range(9 if n == "blot" else 60):
                cy, cx, s = q.uniform(0, 16), q.uniform(0, 16), (q.uniform(1.4, 3.4) if n == "blot" else .8)
                dy, dx = np.abs(yy - cy), np.abs(xx - cx); f = np.maximum(f, np.hypot(np.minimum(dy, 16 - dy), np.minimum(dx, 16 - dx)) < s)
            a[f > 0] += d - A(c)
        elif n == "stripes": a[:, xx[0] % 4 == 3] = d; a[:, xx[0] % 4 == 2] = (A(c) + d) / 2
        elif n == "slats": a[yy[:, 0] % 4 == 3] = d; a[yy[:, 0] % 4 == 0] *= 1.08
        elif n == "chev": a[((xx + np.abs(yy % 8 - 4)) % 8) < 2] = d; a[:, ::8] = (A(c) + d) / 2
        elif n == "smear": [a.__setitem__((int(y), slice(int(x), int(x) + int(q.integers(4, 10)))), d) for y, x in zip(q.integers(1, 15, 9), q.integers(0, 9, 9))]
        elif n == "core": a += np.clip(1 - dist / 9, 0, 1)[..., None] * (d - A(c)) * 1.3
        elif n == "led": k = q.random((4, 4)); m = np.kron(k, np.ones((4, 4))); a = a * (.45 + .75 * m[..., None]); a[m > .72] = d; a[::4] *= .4; a[:, ::4] *= .4
        elif n == "gloss": a[(xx + yy) % 16 == 3] = d; a[(xx + yy) % 16 == 5] = (A(c) + d) / 2
        elif n == "quilt": a[(xx + yy) % 8 == 0] = d; a[(xx - yy) % 8 == 0] = d; a[[0, 15]] = d
        elif n == "leafy": m = q.random((16, 16)); a[m < .3] = A(c) * .55; a[m > .74] = d
        elif n == "crayon": m = (xx * 2 + yy + q.integers(0, 3, (16, 16))) % 7 < 2; a[m] = d
        elif n == "frame": a[1:15, 1:15] = d; a[8, 1:15] = c; a[1:15, 8] = c
        return a

    for i, b in enumerate(BLOCKS_300):
        t = b[6]
        if t is None: continue
        T(b[0], base(t[1], t[2], 3100 + i) if t[0] == "plain" else pat(t[1], t[2], t[3], 3100 + i * 2))

    # 貼地的薄片
    for n, c, k in (("wood_chips", (120, 84, 50), 26), ("scattered_paper", (236, 234, 224), 5), ("green_slick", (70, 170, 50), 0), ("floor_puddle", (120, 160, 176), 0), ("billiard_balls", (0, 0, 0), 0)):
        a = cut()
        if n == "wood_chips":
            for _ in range(k): y, x = r.integers(0, 15, 2); a[y, x:x + 2] = (*(A(c) * r.uniform(.7, 1.3)), 255)
        elif n == "scattered_paper":
            for y, x, h, w in ((1, 2, 6, 5), (6, 9, 6, 5), (9, 1, 6, 6)): a[y:y + h, x:x + w] = (*c, 255); a[y + 1:y + h - 1:2, x + 1:x + w - 1] = (120, 120, 130, 255)
        elif n == "billiard_balls":
            for y, x, cc in ((2, 7, (250, 200, 30)), (6, 5, (30, 60, 200)), (6, 9, (210, 30, 30)), (10, 3, (90, 30, 130)), (10, 7, (20, 20, 20)), (10, 11, (20, 120, 60))): m = np.hypot(yy - y - .5, xx - x - .5) < 1.9; a[m] = (*cc, 255); a[y, x] = 255
        else:
            m = np.ones((16, 16), bool) if n == "floor_puddle" else dist < 7.6 + r.normal(0, .8, (16, 16)); a[m] = (*c, 170); a[m & ((yy * 2 + xx) % 11 == 0)] = (*(A(c) * 1.25).clip(0, 255), 210)
        T(n, a)
    # 會搖的火：四格動畫
    f = np.zeros((64, 16, 4))
    for k in range(4):
        for x in range(1, 15):
            h = int(6 + 7 * abs(np.sin(x * .9 + k * 1.7)) * (1 - abs(x - 7.5) / 11)); t = k * 16
            for y in range(h): v = y / max(1, h); f[t + 15 - y, x] = (255, int(236 - 170 * v), int(110 * (1 - v)), 255)
    T("cold_fire", f)
    json.dump({"animation": {"frametime": 5}}, open(os.path.join(block_dir, "cold_fire.png.mcmeta"), "w"))
    # 巴黎的窗（2 × 2 塊）
    a = np.zeros((32, 32, 3)); Y, X = np.mgrid[0:32, 0:32]; a[:] = (150, 196, 232); a += (Y / 32 * 50)[..., None]; a[26:] = (96, 132, 74); cx = 15.5
    hw = np.where(Y < 26, .6 + ((Y - 3) / 23.).clip(0) ** 2.6 * 8, 0); m = (np.abs(X - cx) < hw) & (Y > 2); a[m] = (110, 82, 58); a[m & ((X + Y) % 3 == 0)] = (76, 56, 40); a[(Y > 20) & (Y < 27) & (np.abs(X - cx) < 3.4) & (Y > 21 + np.abs(X - cx) * .4)] = (170, 200, 220); a[[13, 14, 20], 11:21] = (90, 66, 46); a[24:26, :10] = a[24:26, 22:] = (196, 188, 176)
    a[[0, 31]] = (92, 88, 84); a[:, [0, 31]] = (92, 88, 84)
    for i, (y, x) in enumerate(((0, 0), (0, 16), (16, 0), (16, 16))): T(f"eiffel_{i}", a[y:y + 16, x:x + 16].copy())
    # 麵包
    for n, c, d in (("pan_dulce", (222, 164, 96), (244, 150, 190)), ("cursed_pan_a", (206, 146, 70), (236, 130, 130)), ("cursed_pan_b", (214, 160, 80), (250, 216, 80)), ("cursed_pan_c", (150, 100, 60), (90, 60, 90))):
        a = cut(); m = (np.hypot((yy - 12) * 1.7, xx - 7.5) < 6.4) & (yy < 16); a[m] = (*c, 255); a[m & (yy < 11)] = (*d, 255); a[m & ((xx + yy) % 5 == 0)] = (*(A(c) * .75), 255); T(n, a)
    a = cut(); a[1, :] = (240, 240, 230, 255)
    for i, c in enumerate(((236, 70, 140), (250, 170, 40), (120, 70, 190), (60, 180, 120))): a[2:9, i * 4:i * 4 + 3] = (*c, 255); a[4, i * 4 + 1] = a[6, i * 4 + 1] = 0; a[9, i * 4 + 1] = (*c, 255)
    T("papel_picado", a)
    a = base((92, 64, 50), 6, 3300); a[3:13, 3:13] = (30, 24, 22); a[4:11, 4:12] = (190, 84, 26); a[6:9, 6:10] = (250, 190, 70); a[1, 4:12] = (150, 146, 140); T("hut_oven", a)
    # 蘑菇、花、草
    def shroom(n, cap, stem, flip=False, big=False):
        a = cut(); a[8:, 7:9] = (*stem, 255); m = (np.hypot((yy - 8) * 1.15, xx - 7.5) < (6.6 if big else 5)) & (yy <= 8); a[m] = (*cap, 255); a[m & ((xx * 3 + yy * 5) % 11 == 0)] = (*(A(cap) * .3 + 178), 255); T(n, a[::-1].copy() if flip else a)
    shroom("frenzy_fungus", (236, 200, 40), (214, 200, 150), big=True); shroom("ceiling_shroom_blue", (50, 130, 250), (150, 190, 230), True); shroom("ceiling_shroom_purple", (160, 70, 230), (200, 170, 230), True)
    a = cut(); a[7:, 7] = (130, 130, 130, 255); m = np.hypot(yy - 4.5, xx - 7) < 3.4; a[m] = (244, 244, 244, 255); a[4:6, 6:8] = (90, 90, 90, 255); a[11, 5:10] = (110, 110, 110, 255); T("white_flower", a)
    a = cut()
    for x in range(1, 16, 2): h = int(r.integers(5, 13)); a[16 - h:, x] = (150, 150, 150, 255); a[16 - h:17 - h, min(15, x + 1)] = (190, 190, 190, 255)
    T("grey_blades", a)
    a = cut(); m = (dist < 7.6) & (r.random((16, 16)) < .6) & (yy > 2); a[m] = (34, 62, 40, 255)
    for _ in range(13): y, x = r.integers(4, 14), r.integers(2, 13); a[y:y + 2, x:x + 2] = (120, 255, 120, 255)
    a[13:, 7:9] = (54, 44, 36, 255); T("green_glow_bush", a)
    a = cut()
    for x in (2, 6, 7, 11, 14): a[:, x] = (52, 104, 44, 255)
    for _ in range(26): y, x = r.integers(0, 15), r.integers(0, 15); a[y:y + 2, x] = (86, 146, 62, 255)
    T("tunnel_vine", a)
    a = cut()
    for x in (3, 7, 8, 12): a[:, x] = (16, 14, 20, 255)
    for _ in range(14): y, x = r.integers(0, 15), r.integers(1, 15); a[y:y + 2, x] = (40, 34, 50, 255)
    T("black_vine", a)
    a = pat("bark", (64, 58, 60), (10, 8, 14), 3301); v = (np.abs(xx - 7.5 - np.sin(yy / 16 * 6.283) * 3) < 1.1) | (np.abs(xx - 4 - np.cos(yy / 16 * 6.283) * 2) < .6); a[v] = (12, 6, 20); a[v & (yy % 5 == 1)] = (74, 34, 96)
    T("vein_bark", a)
    a = base((104, 146, 156), 2, 3302)
    for k in range(16): a[k, (15 - k) % 16] = (128, 170, 178)
    T("faint_mirror", a)
    # 告示、海報
    glyph = {"人": "...#...,...#...,...#...,..#.#..,..#.#..,.#...#.,#.....#", "類": "#.#.###,.#...#.,###.###,.#..#.#,###.###,.#..#.#,#.#.#.#", "必": "..#....,...#..#,.#..#..,.#.#..#,#.#..#.,.#...#.,#..##..", "將": "#.#.##.,#.##..#,###.#.#,..#..#.,#######,#.#.#.#,#.#..##", "勝": "##.#.#.,#.#####,##..#..,#.#####,##.#..#,#..####,#.##..#", "利": "..##..#,##..#.#,..#.#.#,#####.#,..#.#.#,.###..#,#.#..##"}
    for k, pr in enumerate(("人類", "必將", "勝利")):
        a = base((222, 214, 196), 3, 3310 + k); a[[2, 13]] = (150, 30, 30)
        for j, ch in enumerate(pr):
            for y, l in enumerate(glyph[ch].split(",")):
                for x, c in enumerate(l):
                    if c == "#": a[4 + y, 1 + j * 7 + x] = (150, 24, 24)
        T(f"human_banner_{k}", a)
    a = base((206, 214, 216), 3, 3320); a[[5, 10, 15]] = (120, 130, 134)
    for y0 in (1, 6, 11):
        for x in range(1, 15, 3): h = int(r.integers(2, 5)); c = ((90, 170, 210), (220, 190, 80), (110, 190, 120), (240, 244, 248))[int(r.integers(0, 4))]; a[y0 + 4 - h:y0 + 4, x:x + 2] = c
    T("glassware_shelf", a)
    a = base((10, 16, 34), 2, 3321); a[6:10, 2:14] = (40, 140, 255); a[2:14, 6:10] = (40, 140, 255); a[7:9, 7:9] = (220, 240, 255); T("neon_dpad", a)
    a = base((176, 200, 208), 4, 3322); a[np.abs(dist - 6) < .7] = (170, 20, 20)
    pts = [(7.5 + 6 * np.cos(k * 4 * np.pi / 5), 7.5 + 6 * np.sin(k * 4 * np.pi / 5)) for k in range(6)]
    for (y0, x0), (y1, x1) in zip(pts, pts[1:]):
        for t in np.linspace(0, 1, 30): a[int(round(y0 + (y1 - y0) * t)).__index__() % 16, int(round(x0 + (x1 - x0) * t)) % 16] = (170, 20, 20)
    T("pentagram_mirror", a)
    for k, (bg, c) in enumerate((((236, 206, 120), (200, 50, 40)), ((150, 196, 206), (40, 70, 150)), ((230, 160, 130), (60, 120, 70)))):
        a = base(bg, 3, 3330 + k); a[[0, 15]] = 40; a[:, [0, 15]] = 40; a[1:3, 2:14] = c; m = np.hypot(yy - 7.5, xx - 7.5) < 3; a[m] = (250, 246, 232); a[np.hypot(yy - 4, xx - 5) < 1.6] = 24; a[np.hypot(yy - 4, xx - 10) < 1.6] = 24; a[7, 6] = a[7, 9] = 20; a[9, 6:10] = 20; a[10:14, 6:10] = c; a[13, 4:12] = 24; T(f"toon_poster_{k}", a)
    a = cut(); a[1:10, 3:13] = (244, 240, 228, 255); a[2:9, 4:12] = (150, 196, 220, 255); a[6:9, 4:12] = (96, 160, 80, 255); a[3:5, 9:11] = (250, 220, 70, 255); a[10, 2:14] = (130, 90, 50, 255)
    for y in range(11, 16): a[y, 7 - (y - 9) // 2 - 1] = a[y, 8 + (y - 9) // 2 + 1] = (130, 90, 50, 255); a[y, 7] = (110, 74, 40, 255)
    T("art_easel", a)
    a = base((250, 240, 236), 2, 3340); a[2:9, 2:14] = (250, 170, 200); a[3:6, 5:8] = (255, 250, 240); a[6:9, 6] = (206, 150, 90); a[3:6, 9:12] = (150, 90, 60); a[6:9, 10] = (206, 150, 90); a[11:13] = (90, 180, 220); T("icecream_truck", a)
    a = base((30, 66, 140), 3, 3341); a[::4] = a[:, ::4] = (44, 84, 160); a[2:14, 7:9] = (220, 232, 250); a[13, 4:12] = (220, 232, 250); a[4, 6:10] = a[8, 5:11] = (220, 232, 250); a[2:4, 11:15] = (170, 196, 236); T("blueprint", a)
    a = base((226, 226, 222), 2, 3342); a[5:11, 3:13] = (54, 56, 60); a[np.hypot(yy - 7.5, xx - 9) < 2] = (12, 12, 14); a[6, 4] = (90, 20, 20); T("dead_camera", a)
    a = base((250, 246, 236), 2, 3343); a[np.hypot(yy - 4, xx - 7.5) < 3] = (250, 206, 160); a[3, 6] = a[3, 9] = 20; a[5, 6:10] = (200, 40, 40); a[7:12, 5:11] = (230, 60, 60); a[8, 2:14] = (250, 206, 160); a[12:16, 5:7] = a[12:16, 9:11] = (40, 70, 200); T("paper_person", a)
    a = base((246, 246, 246), 1, 3344); a[2:14, 2:14] = (222, 222, 224); a[4:12, 4:12] = (246, 246, 246); a[6:10, 6:10] = (200, 200, 204); a[7:9, 7:9] = (255, 255, 255); T("tiny_room", a)
    a = base((40, 116, 206), 3, 3345); a[:, [0, 15]] = (24, 80, 156); a[0] = (230, 236, 240); a[2:5, 3:13] = (240, 244, 248); a[3, 5:11] = (40, 116, 206); a[8, 12:14] = (220, 60, 50); T("prank_toilet", a)
    for n, wallc in (("small_vent", (238, 238, 236)), ("skirting_vent", (158, 172, 186))):
        a = base(wallc, 3, 3346); a[6:15, 3:13] = (120, 124, 128); a[7:14:2, 4:12] = (20, 20, 22); T(n, a)
    a = base((250, 250, 244), 2, 3347); a[[0, 15]] = a[:, [0, 15]] = 0; a = base((250, 250, 244), 2, 3347); a[1:3, 2:14] = (40, 130, 180)
    for y in range(5, 14, 2): a[y, 2:2 + int(r.integers(7, 12))] = (90, 96, 100)
    a[[0, 15]] = (120, 90, 60); T("rules_board", a)
    a = base((92, 50, 32), 4, 3348); a[:, [0, 15]] = (56, 30, 20); a[2:14, 3:13] = (110, 62, 40); a[4, 6:10] = (220, 190, 90); a[9, 12] = (230, 200, 90); T("hotel_door_fake", a)
    a = base((20, 28, 66), 3, 3349)
    for _ in range(9): y, x = r.integers(0, 16, 2); a[y, x] = (226, 220, 170)
    a[4, 3:6] = a[3:6, 4] = (240, 230, 160); T("starry_wall", a)
    a = base((14, 14, 16), 1, 3350); a[5:14] = (244, 242, 234); a[5:14, ::3] = (140, 138, 132); a[5:10, [2, 5, 11, 14]] = 16; T("piano_keys", a)
    a = cut(); a[4:15, 2:14] = (244, 240, 224, 255)
    for y in (6, 9, 12): a[y, 3:13] = (80, 80, 80, 255); a[y - 1, [4, 7, 11]] = 20; a[y - 1, [4, 7, 11], 3] = 255
    T("sheet_music", a)
    for n in ("tree_window", "suburb_window"):
        a = base((160, 206, 236), 3, 3351); a[10:] = (96, 160, 76)
        if n == "tree_window": [a.__setitem__(np.hypot(yy - 7, xx - c) < 3.2, (44, 112, 48)) for c in (3, 8, 13)]; a[10:12, [3, 8, 13]] = (90, 60, 36)
        else: a[7:11, 2:7] = (240, 236, 226); a[5:7, 1:8] = (150, 60, 50); a[8:11, 9:14] = (236, 210, 160); a[6:8, 8:15] = (70, 80, 100); a[13:15] = (90, 90, 94)
        a[[0, 15]] = (240, 238, 230); a[:, [0, 7, 15]] = (240, 238, 230); T(n, a)
    a = base((72, 38, 24), 4, 3352); a[dist < 5.4] = (8, 8, 9); T("billiard_pocket", a)
    a = base((96, 60, 34), 4, 3353)
    for y0 in (1, 6, 11):
        for x in range(1, 15): a[y0:y0 + 4, x] = ((150, 40, 36), (40, 70, 120), (190, 160, 90), (50, 100, 60), (90, 50, 90))[int(r.integers(0, 5))]
    T("island_bookcase", a); a = base((20, 18, 34), 2, 3354); a[[1, 7, 14], 1:15] = (60, 240, 230); a[1:15, [1, 14]] = (250, 70, 190); a[9:13, 7:9] = (250, 220, 80); T("neon_cabinet", a)
    a = base((240, 240, 236), 2, 3355); a[np.abs(dist - 5.6) < 1.3] = (206, 30, 30); a[(np.abs(xx - yy) < 1.6) & (dist < 6)] = (206, 30, 30); a[5:12, 7:9] = 30; a[3:5, 7:9] = 30; a[8, 5:11] = 30; T("crossing_sign", a)
    a = base((246, 226, 196), 3, 3356); a[[0, 15]] = (206, 120, 90); a[:, [0, 15]] = (206, 120, 90); m = ((np.hypot(yy - 6, xx - 5.4) < 2.7) | (np.hypot(yy - 6, xx - 9.6) < 2.7) | ((yy >= 6) & (np.abs(xx - 7.5) < 12.5 - yy))); a[m & (yy < 13)] = (220, 70, 80); T("cozy_poster", a)
    a = base((255, 232, 160), 3, 3357); a[:, [0, 15]] = (96, 66, 40); a[7:9] = (96, 66, 40); a[:, 7:9] = (110, 78, 48); a[9:11, 12] = (60, 60, 60); T("bright_locked_door", a)
    a = base((142, 98, 56), 5, 3358); a[[1, 14]] = a[:, [1, 14]] = (84, 54, 30)
    for y, x0, x1 in ((4, 4, 12), (6, 3, 9), (8, 5, 13), (11, 4, 11)): a[y, x0:x1] = (62, 38, 20)
    T("carved_sign", a)
    a = base((70, 104, 52), 6, 3359); a[(xx // 2 + yy // 2) % 2 == 0] *= .8; a[4:7, 3:6] = (236, 220, 90); a[5, 4] = 10; a[11, 2:15] = (240, 240, 230); a[12, 2:15:2] = (30, 50, 24); T("croc_head", a)
    a = cut(); a[2:10, 2:14] = (246, 240, 220, 255); a[4, 4:12] = (180, 40, 30, 255); a[6, 3:11] = (60, 60, 60, 255); a[8, 4:9] = (60, 60, 60, 255); a[10:, 7:9] = (130, 90, 50, 255); T("croc_sign", a)
    for k, (c, d) in enumerate((((120, 74, 40), (80, 46, 24)), ((244, 150, 180), (130, 10, 16)), ((150, 150, 154), (96, 96, 100)), ((236, 232, 222), (210, 40, 40)), ((30, 30, 34), (240, 238, 226)), ((90, 14, 28), (56, 6, 16)))):
        a = base(c, 4, 3360 + k)
        if k == 0: a[:, ::4] = d
        elif k == 1: [a.__setitem__((slice(0, int(h)), x), d) for x, h in zip(range(1, 16, 2), r.integers(2, 12, 8))]
        elif k == 2: a[np.abs(xx - yy) < 2] = d; a[np.abs(xx + yy - 15) < 2] = d
        elif k == 3: [a.__setitem__(np.hypot(yy - y, xx - x) < 1.6, d) for y, x in ((3, 4), (6, 11), (11, 5), (13, 12))]
        elif k == 4: a[3:13, 4:12] = d; a[2, 6:10] = (160, 160, 166); a[5:12:2, 5:11] = 90
        else: a[:, xx[0] % 4 < 2] = d
        a[9, 13] = (220, 190, 90); T(f"game_door_{k}", a)
    for k in range(3):
        a = base((30, 24, 22), 2, 3370 + k); y = 15; cols = ((200, 50, 44), (50, 90, 180), (230, 190, 60), (60, 140, 80), (240, 236, 224), (130, 60, 140))
        while y > 0: h = int(r.integers(2, 4)); x0 = int(r.integers(0, 3)); c = cols[int(r.integers(0, 6))]; a[max(0, y - h):y, x0:16 - int(r.integers(0, 3))] = c; a[max(0, y - h), x0:14] = A(c) * .7; a[y - 1, 4:9] = 240; y -= h
        T(f"board_game_{k}", a)
    a = base((8, 7, 9), 2, 3380); a[:7] = (226, 196, 70); a[1:3, 2:14] = (246, 226, 140); a[7] = (110, 90, 60); a[7:, [0, 1, 14, 15]] = (110, 90, 60); T("yellow_bed_gap", a)
    a = base((60, 62, 68), 3, 3390); a[2:11, 2:14] = (8, 20, 14)
    for y in range(3, 10, 2): a[y, 3:3 + int(r.integers(4, 10))] = (90, 255, 150)
    a[13, 3:13] = (30, 30, 34); T("brain_terminal", a)
