"""Create the UniFlow maple-leaf asset from the exact 🍁 emoji silhouette.

The earlier polygon-based Matplotlib version was editable, but its mirrored
straight-line outline looked too much like a star. This version rasterizes the
actual color emoji at high resolution, preserving its familiar five-lobed
maple shape, serrated edges, stem and original red/orange/yellow coloring.
The generated PNG is committed in this folder, so the React app does not need
Python or Pillow at runtime.
"""
from PIL import Image, ImageDraw, ImageFont

FONT_PATH = "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf"
OUTPUT_PATH = "/mnt/data/worksrc/src/assets/autumn-maple-leaf.png"

font = ImageFont.truetype(FONT_PATH, 109)
canvas = Image.new("RGBA", (180, 150), (0, 0, 0, 0))
draw = ImageDraw.Draw(canvas)
draw.text((4, 0), "🍁", font=font, embedded_color=True)

bbox = canvas.getbbox()
leaf = canvas.crop(bbox)

# Add transparent padding, then upscale with Lanczos for smooth browser display.
padding = 12
padded = Image.new(
    "RGBA",
    (leaf.width + padding * 2, leaf.height + padding * 2),
    (0, 0, 0, 0),
)
padded.alpha_composite(leaf, (padding, padding))
scale = 4
high_res = padded.resize(
    (padded.width * scale, padded.height * scale),
    Image.Resampling.LANCZOS,
)
high_res.save(OUTPUT_PATH, optimize=True)
print(f"Saved {OUTPUT_PATH} ({high_res.width}x{high_res.height})")
