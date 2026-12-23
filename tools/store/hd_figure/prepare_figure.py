"""Turns the owner's generated figure into the asset drawn behind the Human Design bodygraph.

    python3.11 tools/store/hd_figure/prepare_figure.py

Reads hd_figure_source.png (940x1672, the image as generated), writes
app/src/main/res/drawable-nodpi/hd_figure.webp. Three things happen:
  - the empty bottom of the picture is cut off (the figure has faded out by row ~1100);
  - the generator's off-white background (253-254, slightly noisy) is lifted to pure white, so no
    rectangle shows against the view's white; the figure itself is far darker and is untouched;
  - the last rows fade to white, so the cut edge never shows.
If the image is replaced, BodygraphView's FIGURE_LEFT / FIGURE_TOP / FIGURE_WIDTH place it, and the
crop does not move the image: they are measured from its top-left corner and its width.
"""
from pathlib import Path
from PIL import Image

HERE = Path(__file__).resolve().parent
OUT = HERE.parents[2] / "app/src/main/res/drawable-nodpi/hd_figure.webp"
CROP_ROWS = 1130
FADE_ROWS = 80


def lift(v: int) -> int:
    t = min(max((v - 236) / 16.0, 0.0), 1.0)
    return round(v + (255 - v) * t)


im = Image.open(HERE / "hd_figure_source.png").convert("RGB")
im = im.crop((0, 0, im.width, CROP_ROWS)).point([lift(v) for v in range(256)] * 3)
px = im.load()
for y in range(CROP_ROWS - FADE_ROWS, CROP_ROWS):
    a = (y - (CROP_ROWS - FADE_ROWS)) / (FADE_ROWS - 1)
    for x in range(im.width):
        px[x, y] = tuple(round(c + (255 - c) * a) for c in px[x, y])
im.save(OUT, "WEBP", quality=88, method=6)
print(OUT, im.size, OUT.stat().st_size, "bytes")
