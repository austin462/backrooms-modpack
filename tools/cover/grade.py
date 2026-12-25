import numpy as np, cv2
def grade(p, cx, cy, left):
    a = np.load(p).astype(np.float32); H, W = a.shape[:2]
    m = np.stack([cv2.medianBlur(a[..., i], 3) for i in range(3)], -1); a = np.where((a > m * 1.6 + .03), m, a)          # 去掉零星亮點
    big = cv2.GaussianBlur(np.clip(a - .55, 0, 2), (0, 0), H / 45) * .5 + cv2.GaussianBlur(np.clip(a - .55, 0, 2), (0, 0), H / 14) * .35; a = a + big   # 光暈
    yy, xx = np.mgrid[0:H, 0:W]; d = np.hypot((xx - cx * W) / H, (yy - cy * H) / H); v = np.clip(1.18 - np.clip(d - .3, 0, 9) * 1.15, .1, 1)
    if left: v = v * np.clip(.42 + (xx / W - .12) * 1.5, .3, 1)
    x = a * v[..., None] * .92; x = (x * (2.51 * x + .03)) / (x * (2.43 * x + .59) + .14); x = np.clip(x, 0, 1) ** (1 / 2.2)
    g = np.random.default_rng(1).normal(0, .012, (H, W, 1)); return (np.clip(x + g, 0, 1) * 255).astype(np.uint8)
