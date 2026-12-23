#!/usr/bin/env python3
"""Far Out Zoom icon: the view through a brass scope (polished 2026-12-23 on the user's word: "Just use the original but
polish it more"; the first version is in dev/icon/v2/).

Every frame is rasterised from world coordinates on a 64 x 64 canvas, so the zoom stays pixel-crisp at any magnification:
a layer with depth p shows the world point TW + (pixel - tc) / m^p, with m on the mod's own log-space spring.
The gag (3.2 s, 60 fps, 192 frames): a tiny creeper on a far hill; the scope breathes and springs in, the creeper fills the
glass, notices ("!"), hisses (two flashes), the view panics back out, far away it goes off as a harmless boom, a new one pops up.

  python3 dev/make_icon.py            icon-animated.webp (512 px, CurseForge wants 400 or more), icon-512.png, the jar icon, sheet.png
  python3 dev/make_icon.py --still    only the two key stills (still.png), for a quick look

Sprites: dev/icon/draw_sprites.lua, draw_polish.lua. Outputs in dev/icon/out/."""
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ICON = ROOT / "dev" / "icon"
SPR = ICON / "sprites"
OUT = ICON / "out"
MOD_ICON = ROOT / "src/main/resources/assets/far_out_zoom/icon.png"
N, FPS, FRAMES = 64, 60, 192
LEN = FRAMES / FPS
STILL_FRAME = 86                          # settled on the creeper, before the "!"
H = lambda s: tuple(int(s[i:i + 2], 16) for i in (1, 3, 5))
BG, SHADOW, INK = H("#5F2C62"), H("#46204A"), H("#16060F")

C = np.array([32.0, 32.0])                # the exact middle of the canvas: the ring is symmetric to the pixel
R_OUT, R_IN = 28.0, 22.5
M = 8.0
T = dict(breath=0.48, zin=0.64, alert=1.56, hiss1=1.84, hiss2=1.98, zout=2.12, boom=2.34, respawn=2.84)

SKY = [H(c) for c in ("#3C9DF0", "#5BB4F7", "#85CCFC", "#B2E2FF", "#DDF3FF")]
MOUNT = [H(c) for c in ("#FFFFFF", "#8FA8E8", "#6F86D6")]                      # snow, lit, shade
BACK = [H(c) for c in ("#E2F98A", "#B4E562", "#97D452")]
HILL = [H(c) for c in ("#C6F77E", "#86DE5C", "#62C84C", "#4DB244")]
NEAR = [H(c) for c in ("#7ED957", "#43A845", "#348F3E", "#287636")]
BRASS = [H(c) for c in ("#5A2A10", "#94501A", "#CC8226", "#F2B33C", "#FFDC6A", "#FFF6C2")]
WHITE = (255, 255, 255)

YY, XX = np.mgrid[0:N, 0:N] + 0.5
RR = np.hypot(XX - C[0], YY - C[1])
ANG = np.arctan2(YY - C[1], XX - C[0])
load = lambda n: np.array(Image.open(SPR / f"{n}.png").convert("RGBA"))
SPRITES = {n: load(n) for n in ("creeper_hd", "creeper_hd_flash", "fx_alert", "boom", "fx_puff")}
SPRITES["fx_alert_ink"] = SPRITES["fx_alert"].copy()
SPRITES["fx_alert_ink"][..., :3] = INK

# ---- the world (1x = canvas pixels) ----
far_h = lambda x: 37.5 + 2.0 * np.cos(0.17 * (x - 39)) + 0.5 * np.sin(0.8 * x)
near_h = lambda x: 46.5 + 2.0 * np.sin(0.15 * x + 0.4) + 0.6 * np.sin(0.45 * x)
back_h = lambda x: 39.6 + 1.0 * np.sin(0.42 * x + 1.0) + 0.4 * np.sin(1.1 * x)
PEAKS = [(20.5, 28.0, 0.9), (54.0, 27.0, 0.9), (31.0, 25.5, 1.0), (45.5, 26.5, 1.05)]
CLOUDS = [(22.5, 21.5, 1.5), (44.5, 18.5, 1.25)]
FLOWERS = [(17.5, "#FFE14D"), (23.5, "#FF7A9A"), (31.0, "#FFFFFF"), (38.5, "#FFE14D"), (45.0, "#FF7A9A")]
CH, CW = 52 / M, 16 / M
FEET = np.array([39.0, float(far_h(39.0)) + 0.4])
TW = FEET - np.array([0, CH - 8 / M])     # zoom target: between the creeper's eyes
FOCUS = np.array([32.0, 29.0])


def smooth(u):
    u = min(1.0, max(0.0, u))
    return u * u * (3 - 2 * u)


def keys(t, ks):
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, v0), (t1, v1) in zip(ks, ks[1:]):
        if t <= t1:
            return v0 + (v1 - v0) * smooth((t - t0) / (t1 - t0))
    return ks[-1][1]


def spring_track():
    """ln(magnification) per frame: in with the mod's own feel (zeta 0.7), panic out fast and nearly critical."""
    u = v = 0.0
    out, n = [], 16
    h = 1 / FPS / n
    for f in range(FRAMES + 1):
        out.append(u)
        for i in range(n):
            t = f / FPS + i * h
            target, w, z = (0.0, 26.0, 0.9) if t >= T["zout"] else (math.log(M), 13.0, 0.7) if t >= T["zin"] else (0.0, 13.0, 1.0)
            v += (w * w * (target - u) - 2 * z * w * v) * h
            u += v * h
            if t >= T["zout"] and u < 0:
                u = v = 0.0
    out[-1] = out[0]
    return out


LNM = spring_track()


def blit(img, spr, x0, y0, sx, sy, clip):
    """A sprite scaled (nearest) with its top left at canvas (x0, y0), only where clip is true."""
    if sx <= 0.01 or sy <= 0.01:
        return
    h, w = spr.shape[:2]
    u, v = np.floor((XX - x0) / sx + 1e-6), np.floor((YY - y0) / sy + 1e-6)
    ok = clip & (u >= 0) & (u < w) & (v >= 0) & (v < h)
    c = spr[np.clip(v, 0, h - 1).astype(int), np.clip(u, 0, w - 1).astype(int)]
    ok &= c[..., 3] > 0
    img[ok] = c[ok]


def frame(f):
    t, m = f / FPS, math.exp(LNM[f])
    k = min(1.05, max(0.0, (1 - 1 / m) / (1 - 1 / M)))
    tc = TW + (FOCUS - TW) * k
    breath = keys(t, [(0, 1.0), (T["breath"], 1.0), (T["breath"] + 0.08, 0.955), (T["zin"] + 0.05, 1.03), (T["zin"] + 0.2, 1.0),
                      (T["zout"], 1.0), (T["zout"] + 0.05, 1.035), (T["zout"] + 0.2, 1.0), (LEN, 1.0)])
    r_out, r_in = R_OUT * breath, R_IN * breath
    hiss = any(t0 <= t < t0 + 0.08 for t0 in (T["hiss1"], T["hiss2"]))
    img = np.zeros((N, N, 4), np.uint8)
    glass = RR < r_in

    def put(mask, col):
        img[mask & glass] = col + (255,)

    def world(p):
        s = m ** p
        return TW[0] + (XX - tc[0]) / s, TW[1] + (YY - tc[1]) / s, s

    # sky, clouds, snowy mountains, the hills behind
    for i, c in enumerate(SKY):
        put(YY >= (0, 17, 25, 32, 38)[i], c)
    wx, wy, s = world(0.25)
    for cx, cy, q in CLOUDS:
        cx = cx + 0.8 * math.sin(2 * math.pi * t / LEN)
        px, py = (wx - cx) / q, (wy - cy) / q
        lump = (np.abs(px) < 3.4) & (np.abs(py) < 0.62) | (np.abs(px - 0.5) < 1.9) & (py > -1.5) & (py < 0) | (np.abs(px + 1.5) < 1.0) & (py > -1.05) & (py < 0)
        put(lump, WHITE)
        put(lump & (py > 0.2), H("#CDE7FB"))
    wx, wy, s = world(0.1)
    for x, y, q in PEAKS:
        d = wy - y - np.abs(wx - x) * q
        put(d >= 0, MOUNT[1])
        put((d >= 0) & (wx > x + 0.25 * np.sin(1.9 * wy)), MOUNT[2])
        put((d >= 0) & (wy < y + 2.3 + 0.55 * np.sign(np.sin(2.6 * (wx - x)))), MOUNT[0])
    wx, wy, s = world(0.5)
    d = (wy - back_h(wx)) * s
    put(d >= 0, BACK[1])
    put((d >= 0) & (d < 1), BACK[0])
    put(d >= 5, BACK[2])

    # the creeper's hill: a lit edge with tufts, then darker steps
    wx, wy, s = world(1.0)
    tuft = (np.floor(wx * 1.0) % 5 == 1) * 1.0 + (np.floor(wx) % 7 == 3) * 1.0
    d = (wy - far_h(wx)) * s
    for lim, c in zip((-tuft, 1, 4, 8), HILL):
        put(d >= lim, c)

    if t < T["boom"] or t >= T["respawn"]:
        pop = keys(t, [(T["respawn"], 0.0), (T["respawn"] + 0.08, 1.3), (T["respawn"] + 0.13, 0.88), (T["respawn"] + 0.2, 1.0)]) if t >= T["respawn"] else 1.0
        sc = m / M * (1.07 if hiss else 1.0)
        feet = tc + (FEET - TW) * m
        put((np.abs(XX - feet[0]) < 9.5 * sc) & (np.abs(YY - feet[1]) < max(0.6, 1.5 * sc)), HILL[3])
        blit(img, SPRITES["creeper_hd_flash" if hiss else "creeper_hd"], feet[0] - 8 * sc, feet[1] - 52 * sc * pop, sc, sc * pop, glass)
        if T["alert"] <= t < T["zout"]:
            a = keys(t, [(T["alert"], 0.4), (T["alert"] + 0.05, 1.4), (T["alert"] + 0.09, 0.9), (T["alert"] + 0.13, 1.0)])
            x0, y0 = feet[0] + 12 - 2 * a, feet[1] - 52 * sc + 3 - 4.5 * a
            for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                blit(img, SPRITES["fx_alert_ink"], x0 + dx, y0 + dy, a, a, glass)
            blit(img, SPRITES["fx_alert"], x0, y0, a, a, glass)
    if T["boom"] <= t < T["boom"] + 0.24:
        b = keys(t, [(T["boom"], 0.5), (T["boom"] + 0.05, 1.7), (T["boom"] + 0.1, 1.3), (T["boom"] + 0.17, 1.0), (T["boom"] + 0.24, 0.0)])
        blit(img, SPRITES["boom"], FEET[0] - 3.5 * b, FEET[1] - 4 - 3.5 * b, b, b, glass)
    if T["boom"] + 0.12 <= t < T["boom"] + 0.5:
        u = (t - T["boom"] - 0.12) / 0.38
        p = 0.6 * (1 - u) + 0.12
        blit(img, SPRITES["fx_puff"], FEET[0] - 8 * p, FEET[1] - 5 - 6 * u - 8 * p, p, p, glass)

    # the meadow in front, with flowers
    wx, wy, s = world(1.25)
    tuft = (np.floor(wx) % 6 == 2) * 1.0 + (np.floor(wx) % 9 == 5) * 1.0
    d = (wy - near_h(wx)) * s
    for lim, c in zip((-tuft, 1, 3, 7), NEAR):
        put(d >= lim, c)
    for fx, c in FLOWERS:
        fy = float(near_h(fx)) + 2.6
        put((np.abs(wx - fx) < 1.01) & (np.abs(wy - fy) < 0.51) | (np.abs(wx - fx) < 0.51) & (np.abs(wy - fy) < 1.01), H(c))

    # speed lines: outward while zooming in, inward in the panic
    for t0, outward in ((T["zin"], True), (T["zout"], False)):
        u = (t - t0) / 0.22
        if 0 <= u < 1:
            u = u if outward else 1 - u
            r0 = 7 + 13 * u
            ray = np.abs(((ANG / (2 * math.pi) * 16) % 1) - 0.5) * 2 * math.pi / 16 * RR < 0.55
            put(ray & (RR > r0) & (RR < r0 + 7 * (1 - abs(0.5 - u))), WHITE)

    # the glass: a darker lip at the top left, two clean glare bars, sight marks
    lip = glass & (np.hypot(XX - C[0] - 1.2, YY - C[1] - 1.2) > r_in - 0.4) & (XX + YY < N)
    img[lip, :3] = (img[lip, :3] * 0.78).astype(np.uint8)
    diag, along = (XX + YY) - N, XX - YY
    put((diag > -42) & (diag <= -38) & (np.abs(along) < 11) & (RR < r_in - 2), WHITE)
    put((diag > -35) & (diag <= -33) & (np.abs(along) < 6) & (RR < r_in - 2), WHITE)
    axis = np.minimum(np.abs(XX - C[0]), np.abs(YY - C[1])) < 1
    if m > M / 3:
        axis = axis & (YY < 32)          # the lower mark sat on the creeper's feet
    img[axis & glass & (RR > r_in - 3)] = INK + (255,)

    # brass ring: dark lip, broad face, bright outer bevel; eight studs that turn with the zoom and rest on the grid
    ring = (RR >= r_in) & (RR < r_out)
    q = (RR - r_in) / (r_out - r_in)
    lit = -((XX - C[0]) + (YY - C[1])) / (RR * math.sqrt(2) + 1e-9)
    face = 3 + (lit > 0.45).astype(int) - (lit < -0.45)
    tone = np.where(q < 0.2, 1, np.where(q > 0.8, np.clip(face + np.where(lit > -0.1, 1, -1), 1, 5), face))
    tone = np.where((q >= 0.2) & (q < 0.38), np.clip(face - 1, 1, 5), tone)
    turn = math.pi / 2 * LNM[f] / math.log(M)
    near = np.abs(((ANG - turn - math.pi / 8 + math.pi / 8) % (math.pi / 4)) - math.pi / 8) * RR
    tone = np.where((near < 1.15) & (q > 0.38), 1, tone)
    img[ring] = np.concatenate([np.array(BRASS)[tone], np.full((N, N, 1), 255)], -1)[ring]
    return img, r_out


def compose(img, r_out, size, bg=None):
    """Background, drop shadow, ink ring, then the scope, scaled nearest to size."""
    bgc, shc = bg or (BG, SHADOW)
    out = np.empty((N, N, 3), np.uint8)
    out[:] = bgc
    out[np.hypot(XX - C[0] - 2, YY - C[1] - 2) < r_out + 1] = shc
    out[RR < r_out + 1.2] = INK
    a = img[..., 3] > 0
    out[a] = img[..., :3][a]
    return Image.fromarray(out).resize((size, size), Image.NEAREST)


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    if "--still" in sys.argv:
        pics = [compose(*frame(f), 512) for f in (0, STILL_FRAME, 104, 143)]
        sheet = Image.new("RGB", (4 * 390 + 20, 510), (24, 24, 24))
        for i, p in enumerate(pics):
            sheet.paste(p.resize((384, 384), Image.LANCZOS), (i * 390, 0))
        for i, (p, s) in enumerate([(pics[1], 96), (pics[1], 54), (pics[1], 32), (pics[0], 96), (pics[0], 54)]):
            sheet.paste(p.resize((s, s), Image.LANCZOS), (20 + i * 120, 395))
        sheet.save(OUT / "still.png")
        return
    frames = [compose(*frame(f), 512) for f in range(FRAMES)]
    seam = compose(*frame(FRAMES), 512) if len(LNM) > FRAMES else frames[0]
    print("seam", "clean" if np.array_equal(np.array(seam), np.array(frames[0])) else "differs")
    frames[0].save(OUT / "icon-animated.webp", save_all=True, append_images=frames[1:], duration=[17, 17, 16] * (FRAMES // 3), loop=0, lossless=True, quality=100, method=4)
    big = compose(*frame(STILL_FRAME), 512)
    big.save(OUT / "icon-512.png", optimize=True)
    big.save(MOD_ICON, optimize=True)
    print(round((OUT / "icon-animated.webp").stat().st_size / 1024), "KiB webp")


if __name__ == "__main__":
    main()
