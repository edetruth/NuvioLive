"""Builds the nuviolive in-app logo PNGs from the TV banner art (variant/res/mipmap-xhdpi/banner.png).
Run: python -I make_brand_art.py   (needs Pillow). Output: variant/res/drawable-nodpi/app_logo_*.png (transparent)."""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "variant", "res", "mipmap-xhdpi", "banner.png")
OUT = os.path.join(HERE, "variant", "res", "drawable-nodpi")


def keyed(img):
    """Banner pixels -> RGBA: alpha from the distance to each row's background colour, colour un-premultiplied."""
    img = img.convert("RGB")
    w, h = img.size
    px = img.load()
    out = Image.new("RGBA", (w, h))
    po = out.load()
    for y in range(h):
        bg = px[1, y]
        for x in range(w):
            p = px[x, y]
            d = max(abs(p[i] - bg[i]) for i in range(3))
            a = min(1.0, max(0.0, (d - 28) / 40.0))
            if a <= 0:
                po[x, y] = (0, 0, 0, 0)
                continue
            c = tuple(max(0, min(255, round((p[i] - (1 - a) * bg[i]) / a))) for i in range(3))
            po[x, y] = c + (round(a * 255),)
    return out


def main():
    os.makedirs(OUT, exist_ok=True)
    banner = Image.open(SRC)
    # Work at 4x so the edges stay clean when drawn large.
    big = banner.resize((banner.width * 4, banner.height * 4), Image.LANCZOS)
    # Content rows only: below them the banner has a soft glow that is not part of the logo.
    big = big.crop((0, round(big.height * 0.20), big.width, round(big.height * 0.78)))
    art = keyed(big)
    box = art.getbbox()
    art = art.crop(box)
    # Wordmark: art pasted on a transparent 1085x344 canvas (same size as the old files), centred.
    cw, ch = 1085, 344
    scale = min((cw - 40) / art.width, (ch - 40) / art.height)
    wm = art.resize((round(art.width * scale), round(art.height * scale)), Image.LANCZOS)
    canvas = Image.new("RGBA", (cw, ch), (0, 0, 0, 0))
    canvas.alpha_composite(wm, ((cw - wm.width) // 2, (ch - wm.height) // 2))
    for name in ("app_logo_wordmark", "app_logo_wordmark_gold", "app_logo_wordmark_jade",
                 "app_logo_wordmark_rose_gold", "app_logo_wordmark_arctic_blue", "app_logo_wordmark_graphite"):
        canvas.save(os.path.join(OUT, name + ".png"), optimize=True)
    # Mark: the play-button + live dot only (left part of the banner art), square with padding for the splash circle.
    alpha = art.getchannel("A")
    x = 0
    while alpha.crop((x, 0, x + 1, art.height)).getbbox() is not None:
        x += 1  # first fully empty column = the gap between the mark and the word
    mark = art.crop((0, 0, x, art.height))
    mb = mark.getbbox()
    mark = mark.crop(mb)
    side = 1080
    inner = round(side * 0.56)  # splash icon is masked to a circle: keep the art in the middle 2/3
    s = min(inner / mark.width, inner / mark.height)
    mark = mark.resize((round(mark.width * s), round(mark.height * s)), Image.LANCZOS)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    sq.alpha_composite(mark, ((side - mark.width) // 2, (side - mark.height) // 2))
    sq.save(os.path.join(OUT, "app_logo_mark.png"), optimize=True)


if __name__ == "__main__":
    main()
