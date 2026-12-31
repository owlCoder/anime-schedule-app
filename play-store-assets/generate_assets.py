"""Draws the Anime Schedule mark: Android vector drawables and Play Store graphics.

The mark is a countdown ring around a play triangle; the dot in the open quarter is the next episode.
Both outputs come from the same geometry (a 108 x 108 adaptive-icon viewport). Run from anywhere:

    python3 play-store-assets/generate_assets.py
"""

import math
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


OUT = Path(__file__).parent
RES = OUT.parent / "app/src/main/res/drawable"

BG_START, BG_END = "#2E2268", "#110D26"
RING_START, RING_END = "#FF6F61", "#FFC857"
WHITE = "#FFFFFF"

RADIUS = 26  # ring centre line
STROKE = 7
DOT_RADIUS = 4.6
DOT = (54 - RADIUS * math.cos(math.pi / 4), 54 - RADIUS * math.sin(math.pi / 4))
PLAY = [(47, 42), (47, 66), (67, 54)]
PLAY_STROKE = 5  # round join gives the triangle its soft corners


def rgb(value: str) -> tuple[int, int, int]:
    return tuple(int(value[i : i + 2], 16) for i in (1, 3, 5))


# --- Android vectors -------------------------------------------------------

RING_PATH = f"M54,{54 - RADIUS}A{RADIUS},{RADIUS} 0,1 1,{54 - RADIUS},54"
DOT_PATH = (
    f"M{DOT[0] - DOT_RADIUS:.2f},{DOT[1]:.2f}"
    f"a{DOT_RADIUS},{DOT_RADIUS} 0,1 0,{2 * DOT_RADIUS} 0"
    f"a{DOT_RADIUS},{DOT_RADIUS} 0,1 0,-{2 * DOT_RADIUS} 0Z"
)
PLAY_PATH = "M" + "L".join(f"{x},{y}" for x, y in PLAY) + "Z"

HEADER = '<?xml version="1.0" encoding="utf-8"?>\n'
NAMESPACES = 'xmlns:aapt="http://schemas.android.com/aapt" xmlns:android="http://schemas.android.com/apk/res/android"'


def gradient_attr(name: str, start: str, end: str, lo: int, hi: int) -> str:
    return (
        f'        <aapt:attr name="android:{name}">\n'
        f'            <gradient android:type="linear" android:startX="{lo}" android:startY="{lo}" '
        f'android:endX="{hi}" android:endY="{hi}">\n'
        f'                <item android:offset="0" android:color="#FF{start[1:]}" />\n'
        f'                <item android:offset="1" android:color="#FF{end[1:]}" />\n'
        "            </gradient>\n"
        "        </aapt:attr>\n"
    )


def mark(colored: bool) -> str:
    ring = (
        f'    <path android:pathData="{RING_PATH}" android:strokeWidth="{STROKE}" android:strokeLineCap="round"'
    )
    if colored:
        ring += ">\n" + gradient_attr("strokeColor", RING_START, RING_END, 28, 80) + "    </path>\n"
    else:
        ring += f' android:strokeColor="{WHITE}" />\n'
    dot_color = RING_START if colored else WHITE
    return (
        ring
        + f'    <path android:pathData="{DOT_PATH}" android:fillColor="{dot_color}" />\n'
        + f'    <path android:pathData="{PLAY_PATH}" android:fillColor="{WHITE}" android:strokeColor="{WHITE}" '
        + f'android:strokeWidth="{PLAY_STROKE}" android:strokeLineJoin="round" />\n'
    )


def vector(body: str, size: int = 108, viewport: int = 108) -> str:
    return (
        f"{HEADER}<vector {NAMESPACES}\n"
        f'    android:width="{size}dp" android:height="{size}dp" '
        f'android:viewportWidth="{viewport}" android:viewportHeight="{viewport}">\n'
        f"{body}</vector>\n"
    )


def background(path: str, lo: int, hi: int) -> str:
    return (
        f'    <path android:pathData="{path}">\n'
        + gradient_attr("fillColor", BG_START, BG_END, lo, hi)
        + "    </path>\n"
    )


def write_vectors() -> None:
    rounded = "M30,8H78C90.2,8 100,17.8 100,30V78C100,90.2 90.2,100 78,100H30C17.8,100 8,90.2 8,78V30C8,17.8 17.8,8 30,8Z"
    drawables = {
        "ic_launcher_background": vector(background("M0,0H108V108H0Z", 0, 108)),
        "ic_launcher_foreground": vector(mark(colored=True)),
        "ic_launcher_monochrome": vector(mark(colored=False)),
        "ic_app_icon": vector(background(rounded, 8, 100) + mark(colored=True)),
        # Status bar icons are 24 dp: crop the viewport to the mark itself.
        "ic_notification": vector(
            '    <group android:translateX="-22" android:translateY="-22">\n' + mark(colored=False) + "    </group>\n",
            size=24,
            viewport=64,
        ),
    }
    for name, content in drawables.items():
        (RES / f"{name}.xml").write_text(content, encoding="utf-8")


# --- Play Store graphics ---------------------------------------------------

SUPERSAMPLE = 4


def gradient(size: tuple[int, int], start: str, end: str) -> Image.Image:
    width, height = size
    ramp = Image.new("L", (width, height))
    ramp.putdata([round(255 * (x + y) / (width + height - 2)) for y in range(height) for x in range(width)])
    return Image.composite(Image.new("RGB", size, rgb(end)), Image.new("RGB", size, rgb(start)), ramp)


def draw_mark(image: Image.Image, center: tuple[float, float], scale: float) -> None:
    """Paints the mark onto `image`; `scale` is pixels per viewport unit."""

    def pt(x: float, y: float) -> tuple[float, float]:
        return center[0] + (x - 54) * scale, center[1] + (y - 54) * scale

    def disc(draw: ImageDraw.ImageDraw, point: tuple[float, float], radius: float, fill) -> None:
        x, y = pt(*point)
        r = radius * scale
        draw.ellipse((x - r, y - r, x + r, y + r), fill=fill)

    ring = Image.new("L", image.size, 0)
    ring_draw = ImageDraw.Draw(ring)
    outer = RADIUS + STROKE / 2
    ring_draw.arc((*pt(54 - outer, 54 - outer), *pt(54 + outer, 54 + outer)), -90, 180, 255, round(STROKE * scale))
    disc(ring_draw, (54, 54 - RADIUS), STROKE / 2, 255)
    disc(ring_draw, (54 - RADIUS, 54), STROKE / 2, 255)

    edge = outer + 1
    box = tuple(round(v) for v in (*pt(54 - edge, 54 - edge), *pt(54 + edge, 54 + edge)))
    colors = Image.new("RGB", image.size)
    colors.paste(gradient((box[2] - box[0], box[3] - box[1]), RING_START, RING_END), box[:2])
    image.paste(colors, (0, 0), ring)

    draw = ImageDraw.Draw(image)
    disc(draw, DOT, DOT_RADIUS, rgb(RING_START))
    points = [pt(*p) for p in PLAY]
    width = 2 * round(PLAY_STROKE * scale / 2)
    draw.polygon(points, fill=WHITE)
    for start, end in zip(points, points[1:] + points[:1]):
        draw.line((start, end), fill=WHITE, width=width)
    for point in PLAY:
        disc(draw, point, width / 2 / scale - 0.1, WHITE)


def create_icon() -> None:
    size = 512 * SUPERSAMPLE
    icon = gradient((size, size), BG_START, BG_END)
    draw_mark(icon, (size / 2, size / 2), size / 82)
    icon.resize((512, 512), Image.LANCZOS).save(OUT / "animeschedule-icon-512.png", optimize=True)


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    name = "NotoSans-Bold.ttf" if bold else "NotoSans-Regular.ttf"
    return ImageFont.truetype(name, size=size)


def create_feature_graphic() -> None:
    size = (1024 * SUPERSAMPLE, 500 * SUPERSAMPLE)
    image = gradient(size, BG_START, BG_END)
    draw_mark(image, (210 * SUPERSAMPLE, 250 * SUPERSAMPLE), 4.2 * SUPERSAMPLE)
    image = image.resize((1024, 500), Image.LANCZOS)

    draw = ImageDraw.Draw(image)
    draw.text((390, 172), "Anime Schedule", font=font(68, bold=True), fill=WHITE)
    draw.text((394, 274), "Airing times, countdowns and your list.", font=font(29), fill="#C9C2EC")
    image.save(OUT / "animeschedule-feature-1024x500.png", optimize=True)


if __name__ == "__main__":
    write_vectors()
    create_icon()
    create_feature_graphic()
