#!/usr/bin/env python3
"""用數學合成所有音效（不需要任何外部音檔，沒有授權問題）。需要 ffmpeg。"""
import os
import subprocess
import tempfile
import wave

import numpy as np

SR = 44100
OUT = os.path.join(os.path.dirname(__file__), "..", "mod", "src", "main", "resources", "assets", "backrooms", "sounds")
os.makedirs(os.path.join(OUT, "ambient"), exist_ok=True)
rng = np.random.default_rng(37)


def t(sec):
    return np.arange(int(SR * sec)) / SR


def lowpass(x, alpha):
    y = np.empty_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc += alpha * (v - acc)
        y[i] = acc
    return y


def loopable(x, fade=0.5):
    """頭尾交叉淡化，讓循環播放時沒有接縫。"""
    n = int(SR * fade)
    head, tail = x[:n].copy(), x[-n:].copy()
    w = np.linspace(0, 1, n)
    x = x[:-n].copy()
    x[:n] = head * w + tail * (1 - w)
    return x


def write_ogg(x, name, gain=0.8):
    x = x / (np.max(np.abs(x)) + 1e-9) * gain
    pcm = (x * 32767).astype(np.int16)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        tmp = f.name
    with wave.open(tmp, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", tmp, "-c:a", "libvorbis", "-q:a", "4",
                    os.path.join(OUT, name + ".ogg")], check=True)
    os.unlink(tmp)


def level0_hum():
    """日光燈的嗡嗡聲：120Hz 基頻 + 諧波 + 鎮流器的嘶嘶聲 + 緩慢起伏。"""
    tt = t(12.5)
    x = np.zeros_like(tt)
    for k, amp in [(1, 1.0), (2, 0.55), (3, 0.35), (4, 0.22), (6, 0.12), (8, 0.06)]:
        x += amp * np.sin(2 * np.pi * 120 * k * tt + rng.random() * 6)
    x = np.tanh(x * 1.4)  # 有點失真的嗡嗡
    x += 0.08 * lowpass(rng.normal(0, 1, tt.size), 0.3)
    x *= 0.85 + 0.15 * np.sin(2 * np.pi * 0.25 * tt)
    write_ogg(loopable(x), "ambient/level_0", 0.55)


def level1_rumble():
    tt = t(14.5)
    x = 0.8 * np.sin(2 * np.pi * 48 * tt) + 0.4 * np.sin(2 * np.pi * 96.5 * tt)
    x += 0.9 * lowpass(rng.normal(0, 1, tt.size), 0.02)
    x *= 0.8 + 0.2 * np.sin(2 * np.pi * 0.11 * tt)
    write_ogg(loopable(x), "ambient/level_1", 0.5)


def level2_pipes():
    tt = t(13.0)
    x = 0.7 * np.sin(2 * np.pi * 37 * tt) + 0.3 * np.sin(2 * np.pi * 74.3 * tt)
    hiss = rng.normal(0, 1, tt.size) - lowpass(rng.normal(0, 1, tt.size), 0.2)
    x += 0.25 * hiss * (0.6 + 0.4 * np.sin(2 * np.pi * 0.07 * tt))
    # 偶爾的管線敲擊
    for _ in range(5):
        s = rng.integers(SR, tt.size - SR)
        n = int(SR * 0.4)
        env = np.exp(-np.arange(n) / (SR * 0.06))
        x[s:s + n] += 1.4 * env * np.sin(2 * np.pi * rng.uniform(180, 320) * np.arange(n) / SR)
    write_ogg(loopable(x), "ambient/level_2", 0.6)


def level37_water():
    tt = t(15.0)
    x = lowpass(rng.normal(0, 1, tt.size), 0.05)
    x *= 0.6 + 0.4 * np.sin(2 * np.pi * 0.31 * tt) * np.sin(2 * np.pi * 0.13 * tt)
    # 很遠、很空的水滴
    for _ in range(9):
        s = rng.integers(SR, tt.size - SR)
        n = int(SR * 0.8)
        f0 = rng.uniform(900, 1600)
        nn = np.arange(n) / SR
        drop = np.exp(-nn / 0.12) * np.sin(2 * np.pi * (f0 + 1500 * nn) * nn)
        x[s:s + n] += 0.5 * drop
    write_ogg(loopable(x), "ambient/level_37", 0.45)


def noclip():
    tt = t(1.4)
    x = rng.normal(0, 1, tt.size)
    # 位元壓縮的故障聲
    step = 40
    x = np.repeat(x[::step], step)[:tt.size]
    sweep = np.sin(2 * np.pi * (60 + 900 * tt ** 2) * tt)
    x = 0.6 * x + 0.8 * sweep
    gate = (np.sin(2 * np.pi * 23 * tt) > -0.2).astype(float)
    x *= gate * np.exp(-tt * 1.6)
    write_ogg(x, "noclip", 0.8)


def buzz():
    tt = t(0.45)
    x = np.sign(np.sin(2 * np.pi * 120 * tt)) * 0.6 + rng.normal(0, 0.4, tt.size)
    x *= np.exp(-tt * 6) * (rng.random(tt.size) > 0.3)
    write_ogg(x, "light_buzz", 0.7)


def level0_voices():
    """聽起來像人聲，但不是任何語言：聲帶脈衝＋幾個隨機共振峰。"""
    tt = t(4.0)
    x = np.zeros_like(tt)
    pos = 0.2
    while pos < 3.4:
        d = rng.uniform(0.12, 0.3)
        n = int(SR * d)
        s = int(SR * pos)
        nn = np.arange(n) / SR
        f0 = rng.uniform(95, 135)
        src = sum(np.sin(2 * np.pi * f0 * k * nn) * sum(np.exp(-((f0 * k - f) / 110) ** 2) for f in rng.uniform((300, 900, 2200), (800, 1900, 2900)))
                  for k in range(1, 26))
        x[s:s + n] += src * np.sin(np.pi * nn / d) ** 0.6
        pos += d + rng.choice([0.02, 0.05, 0.25])
    y = lowpass(x, 0.18)  # 隔著牆
    e = int(SR * 0.11)
    y[e:] += 0.4 * y[:-e]
    write_ogg(y, "level0/voices", 0.5)


def level0_scratching():
    tt = t(2.6)
    x = np.zeros_like(tt)
    for s0 in (0.1, 0.55, 0.95, 1.6, 1.95):
        n = int(SR * rng.uniform(0.2, 0.34))
        s = int(SR * s0)
        nn = np.arange(n) / SR
        grain = rng.normal(0, 1, n) * (np.sin(2 * np.pi * rng.uniform(38, 60) * nn) > 0.2)
        x[s:s + n] += grain * np.sin(np.pi * nn * SR / n)
    write_ogg(lowpass(x, 0.3), "level0/scratching", 0.6)


def level0_insects():
    tt = t(2.2)
    x = np.sin(2 * np.pi * 4300 * tt) * (np.sin(2 * np.pi * 31 * tt) > 0.3) * (np.sin(2 * np.pi * 1.7 * tt) > 0)
    write_ogg(x * np.sin(np.pi * tt / 2.2), "level0/insects", 0.35)


if __name__ == "__main__":
    os.makedirs(os.path.join(OUT, "level0"), exist_ok=True)
    level0_voices()
    level0_scratching()
    level0_insects()
    level0_hum()
    level1_rumble()
    level2_pipes()
    level37_water()
    noclip()
    buzz()
    print("sounds ok")
