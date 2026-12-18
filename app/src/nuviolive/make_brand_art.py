"""Builds the nuviolive in-app logo PNGs from our SVG masters in art/ (sharp at any size).
Run: NUNITO_TTF=<path to Nunito[wght].ttf, OFL> python -I make_brand_art.py   (needs Pillow and resvg_py).
Output: variant/res/drawable-nodpi/app_logo_*.png (transparent, same pixel sizes as the old Nuvio files).
Sources: art/live-dot-banner.svg (mark + wordmark; its background rects are dropped here),
art/live-dot-foreground.svg (mark). Masters come from docs/design/icon (notes repo)."""
import os
import re

import resvg_py
from PIL import Image
import io

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "variant", "res", "drawable-nodpi")
FONT = os.environ["NUNITO_TTF"]


def render(svg, width):
    png = resvg_py.svg_to_bytes(svg_string=svg, width=width, font_files=[FONT],
                                skip_system_fonts=True, font_family="Nunito")
    return Image.open(io.BytesIO(bytes(png))).convert("RGBA")


def read(name):
    with open(os.path.join(HERE, "art", name), encoding="utf-8") as f:
        return f.read()


def fit(art, cw, ch, pad):
    art = art.crop(art.getbbox())
    s = min((cw - 2 * pad) / art.width, (ch - 2 * pad) / art.height)
    art = art.resize((round(art.width * s), round(art.height * s)), Image.LANCZOS)
    canvas = Image.new("RGBA", (cw, ch), (0, 0, 0, 0))
    canvas.alpha_composite(art, ((cw - art.width) // 2, (ch - art.height) // 2))
    return canvas


def main():
    os.makedirs(OUT, exist_ok=True)
    banner = re.sub(r'<rect width="320" height="180" fill="[^"]+"/>', "", read("live-dot-banner.svg"))
    wordmark = fit(render(banner, 3840), 1085, 344, 20)
    for name in ("app_logo_wordmark", "app_logo_wordmark_gold", "app_logo_wordmark_jade",
                 "app_logo_wordmark_rose_gold", "app_logo_wordmark_arctic_blue", "app_logo_wordmark_graphite"):
        wordmark.save(os.path.join(OUT, name + ".png"), optimize=True)
    # Mark: the splash icon is masked to a circle, keep the art within the middle ~56%.
    side = 1080
    mark = fit(render(read("live-dot-foreground.svg"), 2160), side, side, round(side * 0.22))
    mark.save(os.path.join(OUT, "app_logo_mark.png"), optimize=True)


if __name__ == "__main__":
    main()
