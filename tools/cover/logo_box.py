import cv2, numpy as np
def box(p):
    """讀字標，回傳圖和字本身（不含光暈）的範圍"""
    a = cv2.imread(p, -1); ys, xs = np.where(a[:, :, 3] > 235); return a, (xs.min(), ys.min(), xs.max() + 1, ys.max() + 1)
