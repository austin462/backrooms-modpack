"""LIMINAL DESCENT 的方塊立體字標。DESCENT 七個字母＝洞裡七層，每個字母用那一層的方塊蓋。logo.py out.png 寬 spp"""
import numpy as np, cv2, os, subprocess, sys, struct
HERE = os.path.dirname(os.path.abspath(__file__)); TX = HERE + "/../../mod/src/main/resources/assets/backrooms/textures/block/"; TMP = os.environ.get("COVER_TMP", "/tmp")
F = {"L": "##....|##....|##....|##....|##....|##....|##....|######|######", "I": "##|##|##|##|##|##|##|##|##", "M": "##.....##|###...###|####.####|#########|##.###.##|##..#..##|##.....##|##.....##|##.....##",
     "N": "##...##|###..##|###..##|####.##|#######|##.####|##..###|##..###|##...##", "A": ".#####.|#######|##...##|##...##|#######|#######|##...##|##...##|##...##", "D": "#####..|######.|##..###|##...##|##...##|##...##|##..###|######.|#####..",
     "E": "######|######|##....|#####.|#####.|##....|##....|######|######", "S": ".#####.|#######|##...##|##.....|######.|.######|.....##|#######|######.", "C": ".#####.|#######|##...##|##.....|##.....|##.....|##...##|#######|.#####.", "T": "########|########|...##...|...##...|...##...|...##...|...##...|...##...|...##..."}
tex, mats = [], [([0] * 3, [0] * 3, 0)]
def mat(n, gain=1, tint=(1, 1, 1), em=(0, 0, 0)):
    a = np.ones((16, 16, 3)) if n is None else cv2.resize(cv2.imread(TX + n + ".png")[:16, :16, ::-1], (16, 16)) / 255.0
    tex.append(np.clip((a ** 2.2) * gain * np.array(tint), 0, .95).astype(np.float32)); mats.append(([len(tex) - 1] * 3, em, 0)); return len(mats) - 1
wall = mat("yellow_wallpaper", 1.12, (1.1, .95, .55)); tube = mat(None, em=(15, 13.6, 10))
lay = [mat("yellow_wallpaper", 1.12, (1.1, .95, .55)), mat("wet_concrete", 3), mat("pool_tile", .9, (.42, .95, 1.05)), mat("hotel_carpet", 3.6, (1.1, .75, .4)), mat("green_tile", 1.1, (.55, 1.1, .5)), mat("rot_flesh", 2, (1.5, .5, .45)), mat(None, em=(9.5, 9.2, 8.2))]
D, GAP, STEP = 4, 1, 2; P = 7
w1 = sum(len(F[c].split("|")[0]) + GAP for c in "LIMINAL"); w2 = sum(len(F[c].split("|")[0]) + GAP for c in "DESCENT"); X = max(w1, w2) + 2 * P; Y = 9 * 2 + 2 + STEP * 6 + 2 * P; A = np.zeros((Y, D + 2, X), np.uint8)
def put(word, top, step, mt):
    x = P
    for k, c in enumerate(word):
        g = F[c].split("|")
        for r, row in enumerate(g):
            for i, ch in enumerate(row):
                if ch == "#": A[top - k * step - r, 1:1 + D, x + i] = mt(k, c)
        x += len(g[0]) + GAP
put("LIMINAL", Y - 1 - P, 0, lambda k, c: tube if c == "I" else wall); put("DESCENT", Y - 1 - P - 11, STEP, lambda k, c: lay[k])
W = int(sys.argv[2]); H = round(W * (Y + 1) / (X + 1)); fov = 16; dist = (Y + 1) / 2 / np.tan(np.radians(fov / 2)) + D
cam = [X / 2 - 7, Y / 2 - 40, D + 1 + dist, X / 2 - .4, Y / 2 - .4, D, fov * 1.02, 0]                      # 從左下往上看，露出一點側面和底面
with open(TMP + "/logo.bin", "wb") as f:
    f.write(struct.pack("8i", X, Y, D + 2, len(mats), len(tex), 0, 10, 4)); f.write(A.tobytes())
    for t, e, m in mats: f.write(struct.pack("3i4f", *t, *e, m))
    for t in tex: f.write(t.tobytes())
    f.write(struct.pack("8f", *cam)); f.write(struct.pack("4f", 0, 0, 0, 0))
subprocess.run(["g++", "-O3", "-march=native", "-ffast-math", "-fopenmp", HERE + "/trace.cpp", "-o", TMP + "/tracel"], check=True)
subprocess.run([TMP + "/tracel", TMP + "/logo.bin", TMP + "/logo.out", str(W), str(H), sys.argv[3]], check=True)
o = np.fromfile(TMP + "/logo.out", np.float32).reshape(H, W, 4); a, al = o[..., :3], np.clip(o[..., 3:], 0, 1)
m = np.stack([cv2.medianBlur(a[..., i], 3) for i in range(3)], -1); a = np.where(a > m * 1.6 + .03, m, a)
glow = cv2.GaussianBlur(np.clip(a - 1.1, 0, 2), (0, 0), W / 60) * .5 + cv2.GaussianBlur(np.clip(a - 1.1, 0, 2), (0, 0), W / 22) * .4
x = a * .95; x = (x * (2.51 * x + .03)) / (x * (2.43 * x + .59) + .14); rgb = np.clip(x, 0, 1) ** (1 / 2.2); g = np.clip(glow, 0, 1) ** (1 / 1.6); ga = g.max(-1, keepdims=True); out_a = al + ga * (1 - al)
c = np.where(out_a > 1e-4, (rgb + glow * .25 + g / np.maximum(ga, 1e-4) * ga * (1 - al)) / np.maximum(out_a, 1e-4), 0)   # rgb 已預乘透明度
cv2.imwrite(sys.argv[1], (np.clip(np.dstack([c[..., ::-1], out_a]), 0, 1) * 255).astype(np.uint8))
