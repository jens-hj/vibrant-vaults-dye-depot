"""Draw the small in-game mod list icon."""
from pathlib import Path
from PIL import Image

palette = dict(k="#1a2433", d="#37465e", s="#8192a3", h="#d6e1d4", t="#15888b",
               a="#53e2c6", r="#cf5466", p="#ffa390", g="#f4b647", y="#fff59a")
rows = [
    "................",
    "..kkkkkkkkkkkk..",
    ".khhhhhhhhhhhsk.",
    ".kskddddddddksk.",
    ".kskaaaappyyksk.",
    ".kskatttrrggksk.",
    ".kskattkkrggksk.",
    ".kskathsshrgksk.",
    ".kskatskksrgksk.",
    ".kskatskksrgksk.",
    ".kskattssrggksk.",
    ".kskatttrrggksk.",
    ".kskddddddddksk.",
    ".kdssssssssssdk.",
    "..kkkkkkkkkkkk..",
    "................",
]
icon = Image.new("RGBA", (16, 16))
for y, row in enumerate(rows):
    for x, pixel in enumerate(row):
        if pixel in palette:
            icon.paste(palette[pixel], (x, y, x + 1, y + 1))
root = Path(__file__).resolve().parents[1]
icon.resize((128, 128), Image.Resampling.NEAREST).save(root / "src/main/resources/vault-dyes.png")
