#!/usr/bin/env python3
"""Rasterize a TTF font into an AngelCode BMFont (.fnt + .png) that jMonkeyEngine can load.

Usage: python3 make_bitmap_font.py FONT.ttf SIZE OUT_DIR NAME [--weight N]
"""
import argparse
import math
import os

from PIL import Image, ImageDraw, ImageFont

CHARS = [chr(c) for c in range(32, 127)] + [chr(c) for c in range(160, 256)]
PAD = 2


def main():
    p = argparse.ArgumentParser()
    p.add_argument("font")
    p.add_argument("size", type=int)
    p.add_argument("out_dir")
    p.add_argument("name")
    p.add_argument("--weight", type=int, default=None)
    a = p.parse_args()

    font = ImageFont.truetype(a.font, a.size)
    if a.weight is not None:
        font.set_variation_by_axes([a.weight])
    ascent, descent = font.getmetrics()
    line_height = ascent + descent

    glyphs = []
    for ch in CHARS:
        if ch != " " and font.getmask(ch).getbbox() is None:
            continue
        left, top, right, bottom = font.getbbox(ch)
        w, h = max(0, right - left), max(0, bottom - top)
        glyphs.append((ch, left, top, w, h, round(font.getlength(ch))))

    # Pack row by row into a power-of-two atlas.
    width = 512 if a.size <= 40 else 1024
    x = y = row_h = 0
    places = []
    for ch, left, top, w, h, adv in sorted(glyphs, key=lambda g: -g[4]):
        if x + w + 2 * PAD > width:
            x, y, row_h = 0, y + row_h, 0
        places.append((ch, x + PAD, y + PAD, left, top, w, h, adv))
        x += w + 2 * PAD
        row_h = max(row_h, h + 2 * PAD)
    height = 2 ** math.ceil(math.log2(y + row_h))

    atlas = Image.new("RGBA", (width, height), (255, 255, 255, 0))
    draw = ImageDraw.Draw(atlas)
    for ch, gx, gy, left, top, w, h, adv in places:
        if w and h:
            draw.text((gx - left, gy - top), ch, font=font, fill=(255, 255, 255, 255))

    os.makedirs(a.out_dir, exist_ok=True)
    png = a.name + ".png"
    atlas.save(os.path.join(a.out_dir, png))

    lines = [
        f'info face="{a.name}" size={a.size} bold=0 italic=0 charset="" unicode=1 '
        f"stretchH=100 smooth=1 aa=1 padding=0,0,0,0 spacing={PAD},{PAD}",
        f"common lineHeight={line_height} base={ascent} scaleW={width} scaleH={height} pages=1 packed=0",
        f'page id=0 file="{png}"',
        f"chars count={len(places)}",
    ]
    for ch, gx, gy, left, top, w, h, adv in sorted(places, key=lambda g: ord(g[0])):
        lines.append(
            f"char id={ord(ch)} x={gx} y={gy} width={w} height={h} "
            f"xoffset={left} yoffset={top} xadvance={adv} page=0 chnl=0"
        )
    with open(os.path.join(a.out_dir, a.name + ".fnt"), "w") as f:
        f.write("\n".join(lines) + "\n")
    print(f"{a.name}: {len(places)} glyphs, atlas {width}x{height}, lineHeight {line_height}")


if __name__ == "__main__":
    main()
