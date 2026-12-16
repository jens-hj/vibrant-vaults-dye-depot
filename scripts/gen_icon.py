#!/usr/bin/env python3
"""Vibrant Vaults × Dye Depot. Badge geometry adapted from Create Induction (jens-hj, MIT)."""
from pathlib import Path
from PIL import Image, ImageChops, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
ICON = ROOT / "src/main/resources/vault-dyes.png"
DOCS_ICON = ROOT / "docs/icon.png"
SIZE = 2048

FRAME = ("#647182", "#40475b", "#2b3044")
IRON = ("#a2abb2", "#677180", "#4c5165")
SHADOW = ("#40475b", "#232838", "#1a1d30")
BRASS = ("#fff1ac", "#efb653", "#a86031")
TEAL = ("#69e7cd", "#26acaa", "#186d83")
PIGMENTS = [
    ("#ffce68", "#d69431", "#d9862f"),
    ("#ff9463", "#dc693f", "#cb5439"),
    ("#f96782", "#c94467", "#b4315f"),
    ("#ad86de", "#824bbe", "#694391"),
    ("#69a4f6", "#417ada", "#3258ab"),
    TEAL,
]


def artwork():
    art = Image.new("RGBA", (SIZE, SIZE))
    draw = ImageDraw.Draw(art)
    unit = SIZE / 46

    def point(x, y, z):
        return SIZE / 2 + (x - z) * .866 * unit, SIZE / 2 + ((x + z) * .50 - y) * unit

    def box(x, y, z, w, h, d, colors):
        a, b, c = x + w, y + h, z + d
        draw.polygon([point(x,b,z), point(a,b,z), point(a,b,c), point(x,b,c)], colors[0])
        draw.polygon([point(x,y,c), point(a,y,c), point(a,b,c), point(x,b,c)], colors[1])
        draw.polygon([point(a,y,z), point(a,y,c), point(a,b,c), point(a,b,z)], colors[2])

    # Inset panels, with a continuous enamel stripe over each side of the casing.
    box(-8,-8,-8, 16,16,16, SHADOW)
    box(-8,-8,-8, 16,2,16, FRAME)
    for i, pigment in enumerate(PIGMENTS):
        z = -6 + 2*i
        box(8,-6,z, .03,12,2.01, pigment)
    box(-6,-6,8, 12,12,.04, TEAL)
    box(-6,4.7,8.05, 12,1.3,.01, ("#174356", "#1b888e", "#1b888e"))
    box(-6,-6,8.05, 12,1.2,.01, ("#174356", "#16808a", "#16808a"))
    # Recessed door and brass latches.
    box(-3,-6,8.1, 6,12,.02, SHADOW)
    box(-2.2,-4.9,8.13, 4.4,9.8,.05, ("#174356", "#287083", "#287083"))
    box(-8,6,-8, 16,2,16, FRAME)
    for z in (-8,6):
        box(6,-6,z, 2,12,2, FRAME)
    box(-8,-6,6, 2,12,2, FRAME)
    # The upper ring frames the six bands on the lid.
    for i, pigment in enumerate(PIGMENTS):
        box(-6,8.05,-6 + 2*i, 12,.03,2.01, pigment)
    for x,z in [(-8,-8), (5,-8), (-8,5), (5,5)]:
        draw.polygon([point(x,8.2,z), point(x+3,8.2,z), point(x+3,8.2,z+3), point(x,8.2,z+3)], IRON[0])
        box(x+.85,8.2,z+.85, 1.3,.08,1.3, FRAME)
        if z==5:
            box(x,5,8, 3,3.2,.03, IRON)
            box(x+.85,5.9,8, 1.3,1.3,.1, SHADOW)
        if x==5:
            box(8,5,z, .03,3.2,3, IRON)
            box(8,5.9,z+.85, .1,1.3,1.3, SHADOW)
    for x in (-3.35,2.05):
        for y in (-5.8,4.4):
            box(x-.35,y,8.1, 2,1.5,.9, IRON)
        box(x,-5.7,9, 1.3,11.4,.75, BRASS)
    return art.rotate(-10, resample=Image.BICUBIC, center=(SIZE / 2, SIZE / 2))


def grow(mask, radius):
    return mask.filter(ImageFilter.GaussianBlur(radius / 2)).point(lambda v: 255 if v > 24 else 0).filter(ImageFilter.GaussianBlur(3))


def badge():
    centre = SIZE / 2
    radius = SIZE * 0.47
    ring = SIZE * 0.035
    # Blue blueprint grid.
    top, bottom = (113, 197, 243), (39, 90, 163)
    gradient = Image.new("RGBA", (SIZE, SIZE))
    pixels = ImageDraw.Draw(gradient)
    for y in range(SIZE):
        t = y / SIZE
        pixels.line([(0, y), (SIZE, y)], fill=tuple(int(a + (b - a) * t) for a, b in zip(top, bottom)) + (255,))
    grid = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    lines = ImageDraw.Draw(grid)
    step = SIZE / 6.5
    for i in range(-2, 9):
        offset = i * step + step * 0.3
        lines.line([(offset, 0), (offset + SIZE * 0.12, SIZE)], fill=(255, 255, 255, 46), width=int(SIZE * 0.008))
        lines.line([(0, offset), (SIZE, offset - SIZE * 0.12)], fill=(255, 255, 255, 46), width=int(SIZE * 0.008))
    gradient.alpha_composite(grid)
    # Soft light from the top left.
    glow = Image.new("L", (SIZE, SIZE), 0)
    ImageDraw.Draw(glow).ellipse([SIZE * 0.05, SIZE * 0.02, SIZE * 0.7, SIZE * 0.6], fill=70)
    glow = glow.filter(ImageFilter.GaussianBlur(SIZE * 0.1))
    gradient.alpha_composite(Image.merge("RGBA", [Image.new("L", (SIZE, SIZE), 255)] * 3 + [glow]))

    disc = Image.new("L", (SIZE, SIZE), 0)
    ImageDraw.Draw(disc).ellipse([centre - radius + ring, centre - radius + ring, centre + radius - ring, centre + radius - ring], fill=255)
    out = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    ImageDraw.Draw(out).ellipse([centre - radius, centre - radius, centre + radius, centre + radius], fill=(255, 255, 255, 255))
    out.paste(gradient, (0, 0), disc)

    art = artwork()
    alpha = art.getchannel("A")
    sticker = grow(alpha, SIZE * 0.031)
    shadow = ImageChops.offset(grow(alpha, SIZE * 0.04), int(SIZE * 0.012), int(SIZE * 0.022)).filter(ImageFilter.GaussianBlur(SIZE * 0.012))
    out.alpha_composite(Image.merge("RGBA", [Image.new("L", (SIZE, SIZE), v) for v in (14, 30, 75)] + [shadow.point(lambda v: v * 0.45)]))
    out.alpha_composite(Image.merge("RGBA", [Image.new("L", (SIZE, SIZE), 255)] * 3 + [sticker]))
    out.alpha_composite(art)
    return out


def main():
    image = badge()
    image.resize((256, 256), Image.LANCZOS).save(ICON)
    image.resize((512, 512), Image.LANCZOS).save(DOCS_ICON)
    print("wrote the icon")


if __name__ == "__main__":
    main()
