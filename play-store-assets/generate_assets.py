"""Draws the Anime Schedule mascot: Android vector drawables and Play Store graphics.

The mascot is a calendar page with cat ears and anime eyes. Every output comes from the same paths
(a 108 x 108 adaptive-icon viewport). Run from anywhere:

    python3 play-store-assets/generate_assets.py
"""

import re
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFont


OUT = Path(__file__).parent
RES = OUT.parent / "app/src/main/res/drawable"
K = 0.5522847498

BG = ("#7C86FF", "#3D2BB8", (20, 0), (88, 108))
CORAL = ("#FF8A5C", "#FF5F7E", (28, 24), (80, 52))
INK = "#2A1F66"
WHITE = "#FFFFFF"

def ellipse(cx, cy, rx, ry=None):
    ry = rx if ry is None else ry
    ox, oy = rx*K, ry*K
    f = lambda *v: ",".join(f"{n:.2f}" for n in v)
    return (f"M{f(cx-rx,cy)}C{f(cx-rx,cy-oy,cx-ox,cy-ry,cx,cy-ry)}C{f(cx+ox,cy-ry,cx+rx,cy-oy,cx+rx,cy)}"
            f"C{f(cx+rx,cy+oy,cx+ox,cy+ry,cx,cy+ry)}C{f(cx-ox,cy+ry,cx-rx,cy+oy,cx-rx,cy)}Z")

def rrect(x0, y0, x1, y1, r):
    o = r*(1-K)
    f = lambda *v: ",".join(f"{n:.2f}" for n in v)
    return (f"M{f(x0+r,y0)}L{f(x1-r,y0)}C{f(x1-o,y0,x1,y0+o,x1,y0+r)}L{f(x1,y1-r)}C{f(x1,y1-o,x1-o,y1,x1-r,y1)}"
            f"L{f(x0+r,y1)}C{f(x0+o,y1,x0,y1-o,x0,y1-r)}L{f(x0,y0+r)}C{f(x0,y0+o,x0+o,y0,x0+r,y0)}Z")

def subpaths(d, steps=40):
    tokens = re.findall(r"[MLCQZ]|-?\d*\.?\d+", d)
    out, cur, i, cmd = [], [], 0, None
    def pt():
        nonlocal i
        p = (float(tokens[i]), float(tokens[i+1])); i += 2; return p
    while i < len(tokens):
        if tokens[i] in "MLCQZ": cmd = tokens[i]; i += 1
        if cmd == "M":
            if cur: out.append(cur)
            cur = [pt()]; cmd = "L"
        elif cmd == "L": cur.append(pt())
        elif cmd in "CQ":
            p0 = cur[-1]; ctrl = [pt() for _ in range(3 if cmd == "C" else 2)]
            for s in range(1, steps+1):
                t = s/steps; pts = [p0, *ctrl]
                while len(pts) > 1:
                    pts = [(a[0]+(b[0]-a[0])*t, a[1]+(b[1]-a[1])*t) for a, b in zip(pts, pts[1:])]
                cur.append(pts[0])
        elif cmd == "Z":
            if cur: cur.append(cur[0]); out.append(cur); cur = []
            cmd = None
    if cur: out.append(cur)
    return out

def rgb(h): return tuple(int(h[i:i+2], 16) for i in (1, 3, 5))

class Canvas:
    def __init__(self, px, view=(0, 0, 108, 108)):
        self.x, self.y, w, _ = view
        self.s = px / w
        self.img = Image.new("RGBA", (px, px), (0, 0, 0, 0))
    def _p(self, p): return ((p[0]-self.x)*self.s, (p[1]-self.y)*self.s)
    def paint(self, mask, fill, alpha=1.0):
        size = self.img.size
        if isinstance(fill, str):
            layer = Image.new("RGBA", size, rgb(fill)+(255,))
        else:  # (start, end, (x0,y0), (x1,y1))
            c0, c1, a, b = fill
            n = 256
            (ax, ay), (bx, by) = self._p(a), self._p(b)
            dx, dy = bx-ax, by-ay; L = dx*dx+dy*dy
            small = Image.new("L", (n, n))
            k = size[0]/n
            small.putdata([max(0, min(255, round(255*(((x*k-ax)*dx+(y*k-ay)*dy)/L)))) for y in range(n) for x in range(n)])
            t = small.resize(size, Image.BILINEAR)
            layer = Image.composite(Image.new("RGBA", size, rgb(c1)+(255,)), Image.new("RGBA", size, rgb(c0)+(255,)), t)
        if alpha < 1: mask = mask.point(lambda v: round(v*alpha))
        self.img.paste(layer, (0, 0), mask) if self.img.getextrema()[3] == (0, 0) and alpha == 1 else \
            self.img.alpha_composite(Image.merge("RGBA", (*layer.split()[:3], mask)))
    def fill(self, d, fill, alpha=1.0):
        mask = Image.new("L", self.img.size, 0)
        for sp in subpaths(d):
            one = Image.new("L", self.img.size, 0)
            ImageDraw.Draw(one).polygon([self._p(p) for p in sp], fill=255)
            mask = ImageChops.difference(mask, one)  # even-odd
        self.paint(mask, fill, alpha)
    def stroke(self, d, color, width, alpha=1.0):
        mask = Image.new("L", self.img.size, 0); draw = ImageDraw.Draw(mask)
        r = width*self.s/2
        for sp in subpaths(d, 80):
            pts = [self._p(p) for p in sp]
            for a, b in zip(pts, pts[1:]):
                draw.line((a, b), fill=255, width=max(1, round(2*r)))
            for x, y in pts:
                draw.ellipse((x-r, y-r, x+r, y+r), fill=255)
        self.paint(mask, color, alpha)


# --- The mascot ------------------------------------------------------------
# Layers are (path, paint, alpha) for fills and (path, color, width) for strokes.


def fill(path, paint, alpha=1.0):
    return ("fill", path, paint, alpha)


def stroke(path, color, width):
    return ("stroke", path, color, width)


def mascot() -> list:
    layers = []
    for d in ("M28,52L29.5,28Q30.3,22.5 34.8,25.8L52,40Z", "M80,52L78.5,28Q77.7,22.5 73.2,25.8L56,40Z"):
        layers.append(fill(d, CORAL))
    for d in ("M33,40L33.6,31.5Q34,29.6 35.6,30.8L43,37.5Z", "M75,40L74.4,31.5Q74,29.6 72.4,30.8L65,37.5Z"):
        layers.append(fill(d, "#FFD2C4"))
    layers.append(fill(rrect(27.5, 39.5, 81.5, 85, 15), "#000000", 0.18))
    layers.append(fill(rrect(27, 37, 81, 82, 15), WHITE))
    layers.append(fill("M27,53L27,52C27,43.7 33.7,37 42,37L66,37C74.3,37 81,43.7 81,52L81,53Z", CORAL))
    for x in (47, 61):  # binder rings
        layers.append(fill(rrect(x - 2.6, 31.5, x + 2.6, 45.5, 2.6), INK, 0.16))
        layers.append(fill(rrect(x - 2.4, 30, x + 2.4, 43.5, 2.4), WHITE))
    for x in (43, 65):
        layers.append(fill(ellipse(x, 64.5, 6, 7.8), (INK, "#6D4DF2", (x, 57), (x, 72))))
        layers.append(fill(ellipse(x + 2.1, 61.4, 2.5), WHITE))
        layers.append(fill(ellipse(x - 2.3, 68, 1.2), WHITE))
    for x in (33.8, 74.2):
        layers.append(fill(ellipse(x, 72.5, 3.4, 2.1), "#FF8FA8", 0.75))
    layers.append(stroke("M50,73Q52,76 54,73.4Q56,76 58,73", INK, 1.7))
    return layers


def silhouette() -> list:
    """One-colour version for themed icons and the status bar; eyes and rings are cut out."""
    header = "M27,51L29.5,28Q30.3,22.5 34.8,25.8L49,37L59,37L73.2,25.8Q77.7,22.5 78.5,28L81,51Z"
    header += rrect(44.6, 39, 49.4, 46.5, 2.4) + rrect(58.6, 39, 63.4, 46.5, 2.4)
    face = "M27,55L81,55L81,67C81,75.3 74.3,82 66,82L42,82C33.7,82 27,75.3 27,67Z"
    face += ellipse(43, 66, 5.4, 6.8) + ellipse(65, 66, 5.4, 6.8)
    return [fill(header, WHITE), fill(face, WHITE)]


# Adaptive icons are masked down to a 66-unit safe circle, so the mascot is drawn a little smaller.
SAFE = (0.86, 1.5)  # scale around (54, 52.5), then move down


# --- Android vectors -------------------------------------------------------

HEADER = '<?xml version="1.0" encoding="utf-8"?>\n'
NAMESPACES = 'xmlns:aapt="http://schemas.android.com/aapt" xmlns:android="http://schemas.android.com/apk/res/android"'


def argb(color: str, alpha: float = 1.0) -> str:
    return f"#{round(alpha * 255):02X}{color[1:]}"


def gradient_attr(name: str, paint: tuple) -> str:
    start, end, (x0, y0), (x1, y1) = paint
    return (
        f'        <aapt:attr name="android:{name}">\n'
        f'            <gradient android:type="linear" android:startX="{x0}" android:startY="{y0}" '
        f'android:endX="{x1}" android:endY="{y1}">\n'
        f'                <item android:offset="0" android:color="{argb(start)}" />\n'
        f'                <item android:offset="1" android:color="{argb(end)}" />\n'
        "            </gradient>\n"
        "        </aapt:attr>\n"
    )


def path_xml(layer: tuple) -> str:
    if layer[0] == "stroke":
        _, d, color, width = layer
        return (
            f'    <path android:pathData="{d}" android:strokeColor="{argb(color)}" android:strokeWidth="{width}" '
            'android:strokeLineCap="round" android:strokeLineJoin="round" />\n'
        )
    _, d, paint, alpha = layer
    start = f'    <path android:pathData="{d}" android:fillType="evenOdd"'
    if isinstance(paint, str):
        return f'{start} android:fillColor="{argb(paint, alpha)}" />\n'
    return f"{start}>\n" + gradient_attr("fillColor", paint) + "    </path>\n"


def paths(layers: list, safe: bool = False) -> str:
    body = "".join(path_xml(layer) for layer in layers)
    if not safe:
        return body
    scale, down = SAFE
    return (
        f'    <group android:pivotX="54" android:pivotY="52.5" android:scaleX="{scale}" '
        f'android:scaleY="{scale}" android:translateY="{down}">\n' + body + "    </group>\n"
    )


def vector(body: str, size: int = 108, viewport: int = 108) -> str:
    return (
        f"{HEADER}<vector {NAMESPACES}\n"
        f'    android:width="{size}dp" android:height="{size}dp" '
        f'android:viewportWidth="{viewport}" android:viewportHeight="{viewport}">\n'
        f"{body}</vector>\n"
    )


def write_vectors() -> None:
    square = "M0,0H108V108H0Z".replace("H108", "L108,0").replace("V108", "L108,108").replace("H0", "L0,108")
    rounded = rrect(8, 8, 100, 100, 22)
    drawables = {
        "ic_launcher_background": vector(paths([fill(square, BG)])),
        "ic_launcher_foreground": vector(paths(mascot(), safe=True)),
        "ic_launcher_monochrome": vector(paths(silhouette(), safe=True)),
        "ic_app_icon": vector(paths([fill(rounded, BG)]) + paths(mascot(), safe=True)),
        # Status bar icons are 24 dp: crop the viewport to the silhouette itself.
        "ic_notification": vector(
            '    <group android:translateX="-23" android:translateY="-22">\n' + paths(silhouette()) + "    </group>\n",
            size=24,
            viewport=62,
        ),
    }
    for name, content in drawables.items():
        (RES / f"{name}.xml").write_text(content, encoding="utf-8")


# --- Play Store graphics ---------------------------------------------------


def render(canvas: "Canvas", layers: list) -> None:
    for layer in layers:
        if layer[0] == "stroke":
            canvas.stroke(*layer[1:])
        else:
            canvas.fill(*layer[1:])


def create_icon() -> None:
    canvas = Canvas(1440, (18, 18, 72, 72))
    canvas.fill(rrect(0, 0, 108, 108, 0.01), BG)
    render(canvas, mascot())
    canvas.img.resize((512, 512), Image.LANCZOS).convert("RGB").save(OUT / "animeschedule-icon-512.png", optimize=True)


def font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype("NotoSans-Bold.ttf" if bold else "NotoSans-Regular.ttf", size=size)


def create_feature_graphic() -> None:
    size = 2048
    canvas = Canvas(size, (0, 0, 108, 108))
    canvas.fill(rrect(0, 0, 108, 108, 0.01), (BG[0], BG[1], (0, 20), (108, 60)))
    image = canvas.img.resize((1024, 1024), Image.LANCZOS).crop((0, 262, 1024, 762))
    mark = Canvas(1440, (18, 18, 72, 72))
    render(mark, mascot())
    image.alpha_composite(mark.img.resize((400, 400), Image.LANCZOS), (20, 48))

    draw = ImageDraw.Draw(image)
    draw.text((430, 168), "Anime Schedule", font=font(64, bold=True), fill=WHITE)
    draw.text((434, 266), "Airing times, countdowns and your list.", font=font(27), fill="#E3E1FF")
    image.convert("RGB").save(OUT / "animeschedule-feature-1024x500.png", optimize=True)


if __name__ == "__main__":
    write_vectors()
    create_icon()
    create_feature_graphic()
