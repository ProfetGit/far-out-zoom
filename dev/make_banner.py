#!/usr/bin/env python3
"""Compose the Far Out Zoom description banner (1536x512, 3:1): banner_bg x8, the title and tagline, and the scope animation
from make_icon.frame() scaled x7 on the right. Writes dev/icon/out/banner.png (STILL_FRAME) and banner-animated.webp
(60 fps, lossless, stepped corners in real alpha). Copy it to docs/banner.webp."""
import sys
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parent))
import make_icon as mi  # noqa: E402

ROOT = mi.ROOT
W, H = 1536, 512
ART_SCALE = 7
ART_CENTRE = (1232, 256)
# FAR OUT (sunset) + ZOOM (sky) x8 on one line, a 4-cell word gap; the tagline x6 under it
LAYERS = (("banner_title", 8, (72, 152)), ("banner_title_zoom", 8, (72 + 67 * 8, 152)), ("banner_tagline", 6, (72, 304)))
GRID = 8
CORNER = (4, 2, 1, 1)


def sprite(name, scale):
    im = Image.open(mi.SPR / f"{name}.png").convert("RGBA")
    return im.resize((im.width * scale, im.height * scale), Image.NEAREST)


def scope(img, r_out):
    """The scope with its drop shadow and ink ring on transparency (compose() without the background)."""
    out = np.zeros((mi.N, mi.N, 4), np.uint8)
    yy, xx = np.mgrid[0:mi.N, 0:mi.N] + 0.5
    out[np.hypot(xx - mi.C[0] - 2, yy - mi.C[1] - 2) < r_out + 1] = mi.SHADOW + (255,)
    out[np.hypot(xx - mi.C[0], yy - mi.C[1]) < r_out + 1.2] = mi.INK + (255,)
    a = img[..., 3] > 0
    out[a] = img[a]
    s = mi.N * ART_SCALE
    return Image.fromarray(out).resize((s, s), Image.NEAREST)


def corner_mask():
    gw, gh = W // GRID, H // GRID
    m = np.ones((gh, gw), bool)
    for row, cut in enumerate(CORNER):
        m[row, :cut] = m[row, gw - cut:] = False
        m[gh - 1 - row, :cut] = m[gh - 1 - row, gw - cut:] = False
    return np.repeat(np.repeat(m, GRID, 0), GRID, 1)


def main():
    bg = sprite("banner_bg", 8)
    for n, s, (x, y) in LAYERS:
        bg.alpha_composite(sprite(n, s), (x, y))
    pos = (ART_CENTRE[0] - mi.N * ART_SCALE // 2, ART_CENTRE[1] - mi.N * ART_SCALE // 2)
    frames = []
    for f in range(mi.FRAMES):
        out = bg.copy()
        out.alpha_composite(scope(*mi.frame(f)), pos)
        frames.append(out.convert("RGB"))

    mask = corner_mask()
    mi.OUT.mkdir(parents=True, exist_ok=True)
    still = np.array(frames[mi.STILL_FRAME].convert("RGBA"))
    still[~mask, 3] = 0
    Image.fromarray(still).save(mi.OUT / "banner.png", optimize=True)

    # 60 fps lossless WebP with stepped corners in real alpha
    rgba = []
    for f in frames:
        q = np.array(f.convert("RGBA"))
        q[~mask] = 0
        rgba.append(Image.fromarray(q))
    out = mi.OUT / "banner-animated.webp"
    rgba[0].save(out, save_all=True, append_images=rgba[1:], duration=[17, 17, 16] * (len(rgba) // 3), loop=0, lossless=True, quality=100, method=4)
    print(out.name, round(out.stat().st_size / 1024), "KiB")


if __name__ == "__main__":
    main()
