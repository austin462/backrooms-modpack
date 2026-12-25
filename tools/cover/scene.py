"""封面場景：Level 0 的地板開了一個方形的洞，往下每一層都是另一個層級。scene.py out.png W H spp [square]"""
import numpy as np, cv2, os, subprocess, sys, struct
HERE = os.path.dirname(os.path.abspath(__file__)); TX = HERE + "/../../mod/src/main/resources/assets/backrooms/textures/block/"; TMP = os.environ.get("COVER_TMP", "/tmp")
out, W, H, spp = sys.argv[1], *map(int, sys.argv[2:5]); SQ = "square" in sys.argv; PANO = [int(a[4:]) for a in sys.argv if a[:4] == "pano"]
SH, NS, R = 10, 6 if SQ else 9, 15; C = R + 1; N = 2 * C + 1; HOLE = 5            # 層高、層數、房間半徑、洞的半徑
LIT = [(-7, -4), (7, -11), (0, -11), (7, 4)]                          # Level 0 只剩幾盞燈亮著
tex, mats, names = [], [dict(tex=[0, 0, 0], em=[0, 0, 0], mir=0)], {}
def T(n):
    if isinstance(n, tuple): a = np.full((16, 16, 3), n, float)
    else:
        a = cv2.imread(TX + n + ".png", cv2.IMREAD_COLOR)[:, :, ::-1]; a = cv2.resize(a[:a.shape[1]], (16, 16), interpolation=cv2.INTER_AREA) / 255.0
    tex.append((a ** 2.2).astype(np.float32)); return len(tex) - 1
def mat(side, top=None, bot=None, em=(0, 0, 0), mir=0):
    k = (str(side), str(top), str(bot), tuple(em), mir)
    if k not in names:
        s = T(side); mats.append(dict(tex=[s, T(top) if top else s, T(bot) if bot else s], em=em, mir=mir)); names[k] = len(mats) - 1
    return names[k]
A = np.zeros((SH * NS + 7, N, N), np.uint8); boxes = []
def fill(x0, y0, z0, x1, y1, z1, m): A[y0:y1 + 1, z0 + C:z1 + C + 1, x0 + C:x1 + C + 1] = m
#        地板            牆               天花板            燈色                 特別
LV = [("damp_carpet", "yellow_wallpaper", "ceiling_tile", (44, 35, 17)), ("warehouse_concrete", "wet_concrete", "warehouse_concrete", (7, 8.6, 10.5)),
      ("pool_tile", "pool_tile", "pool_tile", (3.4, 15, 18)), ("hotel_carpet", "hotel_wallpaper", "clean_ceiling", (26, 12, 3.4)),
      ("green_tile", "grimy_tile", "ceiling_tile", (5, 15, 5)), ("rot_flesh", "rot_flesh", "flesh", (30, 2.4, 1.2)), ("wet_concrete", "wet_concrete", "wet_concrete", (2.2, .3, .3)), ("wet_concrete",) * 3 + ((0, 0, 0),), ("wet_concrete",) * 3 + ((0, 0, 0),)]
if SQ: LV = [LV[0], LV[2], LV[5], LV[7], LV[7], LV[7]]                          # 圖示縮小也要看得懂：層數少、笑臉大
POOL = 1 if SQ else 2
for s, (fl, wa, ce, em) in enumerate(LV):
    SH = 16 if s == 0 else 10                                        # Level 0 挑高
    y = 10 * (NS - 1 - s); f, w, c = mat(fl), mat(wa), mat(ce)                    # y 是這層地板
    fill(-C, y, -C, C, y, C, f); 
    if y: A[y - 1] = 0
    fill(-C, y + 1, -C, C, y + SH - 1, C, w); fill(-R, y + 1, -R, R, y + SH - 2, R, 0); fill(-R, y + SH - 1, -R, R, y + SH - 1, R, c)
    if sum(em):
        l = mat("fluorescent_light", em=em)
        for i in (-12, -7, 0, 7, 12):
            for j in (-11, -4, 4, 11):
                if s and max(abs(i), abs(j)) <= HOLE + 1 or s == 0 and (i, j) not in LIT: continue
                fill(i, y + SH - 1, j, i + 1, y + SH - 1, j, l)
    if s == 0:                                                                # Level 0：沒有盡頭的隔間
        for x0, z0, x1, z1 in ((-15, -11, -9, -11), (9, -9, 15, -9), (10, 1, 10, 15), (-15, -4, -12, -4)): fill(x0, y + 1, z0, x1, y + SH - 2, z1, w)
        rail = mat("yellow_wallpaper_rail"); A[y + 1][A[y + 1] == w] = rail
        fill(2, y + 1, -C, 7, y + 7, -C, 0); fill(2, y + 1, -C, 7, y + 7, -C, mat((.02, .018, .01)))
    if s == 1 and not SQ:
        for x in (-9, 9): 
            for z in (-9, 9): fill(x, y + 1, z, x + 1, y + SH - 2, z + 1, mat("concrete_face"))
        for x, z, h in ((-7, -8, 2), (-6, -8, 1), (6, -7, 1), (7, 4, 2), (-8, 5, 1)): fill(x, y + 1, z, x, y + h, z, mat("cardboard"))
    if s == POOL: fill(-R, y, -R, R, y, R, mat("pool_tile", mir=.25))
    if s == 3 and not SQ:
        for x in (-8, 8):
            for z in range(-12, 13, 6): fill(x, y + 1, z, x, y + SH - 2, z, mat("hotel_wallpaper"))
    if s == (2 if SQ else 5):
        for x, z in ((-7, -6), (6, -7), (7, 5), (-6, 6)): fill(x, y + 1, z, x + 1, y + SH - 2, z, mat("hive_comb"))
SH = 10
for s in range(NS - 1):                                                        # 打穿的洞：邊緣參差，越往下越整齊
    y = SH * (NS - 1 - s); rng = np.random.default_rng(s + 3); fill(-HOLE, y - 1, -HOLE, HOLE, y, HOLE, 0) if not SQ or s < 3 else None
    if s < 2:
        for k in range(-HOLE, HOLE + 1):
            for x, z in ((k, -HOLE - 1), (k, HOLE + 1), (-HOLE - 1, k), (HOLE + 1, k)):
                if rng.random() < .22: fill(x, y - 1, z, x, y, z, 0)
Y0 = SH * (NS - 1) + 1
def box(x, y, z, w, h, d, m): boxes.append((x + C + .5 - w / 2, y, z + C + .5 - d / 2, x + C + .5 + w / 2, y + h, z + C + .5 + d / 2, m))
def person(px, pz):                                                           # 站在洞邊往下看的人
    u = 1 / 16 * 1.05; suit, dark, skin, hair, lamp = mat((.3, .42, .52)), mat((.2, .2, .25)), mat((.92, .74, .6)), mat((.13, .08, .05)), mat((1, 1, 1), em=(5, 5, 4.4))
    for s in (-1, 1): box(px + s * 2 * u, Y0, pz, 3.7 * u, 12 * u, 4 * u, dark); box(px + s * 6 * u, Y0 + 12 * u, pz + (.12 if s > 0 else 0), 3.7 * u, 12 * u, 4 * u, suit)
    box(px, Y0 + 12 * u, pz, 8 * u, 12 * u, 4 * u, suit); box(px, Y0 + 13 * u, pz - 4 * u, 7 * u, 10 * u, 4 * u, mat((.32, .12, .07))); box(px, Y0 + 24 * u, pz + 1.5 * u, 8 * u, 8 * u, 8 * u, skin); box(px, Y0 + 29 * u, pz + .9 * u, 8.6 * u, 3.6 * u, 8.6 * u, hair)
if not SQ and not PANO: person(-3.4, -HOLE - 1.45)
# 最底下的笑魘：只有眼睛和牙齒是亮的
g = mat((1, 1, 1), em=(15, 15, 13)); yb = SH * (2 if SQ else 1) + (1.2 if SQ else .2)
q = 1.5 if SQ else 1
for sx in (-1, 1):
    box(sx * 1.55 * q, yb, -1.5 * q, .55 * q, .05, .42 * q, g); box(sx * 1.95 * q, yb, -1.75 * q, .4 * q, .05, .22 * q, g)
    for k in range(6): box(sx * (.24 + k * .46) * q, yb, (1.5 - k * k * .062) * q, .36 * q, .05, (.62 - k * .06) * q, g)
cam = [C + .5, Y0 + 11.6, C + 3.6, C + .5, Y0 - 6, C - 1.5, 69, .82]                  # 最後一個是鏡頭平移：橫幅把洞放右邊
if SQ: cam = [C + .5, Y0 + 11.4, C + 2.4, C + .5, Y0 - 9, C - .5, 59, 0]
if PANO:                                                                      # 選單全景：六面，照原版 CubeMap 的方向
    d = [(0, 0, -1), (1, 0, 0), (0, 0, 1), (-1, 0, 0), (0, 1, -1e-4), (0, -1, -1e-4)][PANO[0]]
    p = (C + .5, Y0 + 5, C + .5); cam = [*p, *(a + b for a, b in zip(p, d)), 90, 0]
with open(TMP + "/scene%d.bin" % SQ, "wb") as f:
    f.write(struct.pack("8i", N, A.shape[0], N, len(mats), len(tex), len(boxes), SH, 0)); f.write(A.tobytes())
    for m in mats: f.write(struct.pack("3i4f", *m["tex"], *m["em"], m["mir"]))
    for t in tex: f.write(t.tobytes())
    for b in boxes: f.write(struct.pack("6fi", *b[:6], b[6]))
    f.write(struct.pack("8f", *cam)); f.write(struct.pack("4f", .004, .004, .005, .006))
exe = TMP + "/trace%d" % SQ
subprocess.run(["g++", "-O3", "-march=native", "-ffast-math", "-fopenmp", HERE + "/trace.cpp", "-o", exe], check=True)
subprocess.run([exe, TMP + "/scene%d.bin" % SQ, TMP + "/out%d.bin" % SQ, str(W), str(H), str(spp)], check=True)
a = np.fromfile(TMP + "/out%d.bin" % SQ, np.float32).reshape(H, W, 4)[:, :, :3]; np.save(out + ".npy", a)
x = a * .95; x = (x * (2.51 * x + .03)) / (x * (2.43 * x + .59) + .14); cv2.imwrite(out, (np.clip(x, 0, 1) ** (1 / 2.2) * 255).astype(np.uint8)[:, :, ::-1])
