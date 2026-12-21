"""Erzeugt die Vektor-Ebenen des DSA-Reise-Launcher-Icons (Kompass auf Holz).

Alle Koordinaten im 108x108-Raster der Adaptive Icons; die sichere Zone ist ein
Kreis mit Radius 33 um (54, 54).
"""
import math
import os
import sys

C = 54.0  # Mittelpunkt


def f(v):
    return f"{v:.2f}".rstrip("0").rstrip(".")


def pt(r, deg):
    a = math.radians(deg)
    return C + r * math.sin(a), C - r * math.cos(a)


def poly(points):
    return "M" + " L".join(f"{f(x)},{f(y)}" for x, y in points) + " Z"


def circle(r, cx=C, cy=C):
    return (f"M{f(cx - r)},{f(cy)} a{f(r)},{f(r)} 0 1,0 {f(2 * r)},0 "
            f"a{f(r)},{f(r)} 0 1,0 {f(-2 * r)},0 Z")


def linear(x1, y1, x2, y2, stops):
    items = "".join(f'\n                <item android:offset="{o}" android:color="{c}"/>' for o, c in stops)
    return (f'\n        <aapt:attr name="android:fillColor">'
            f'\n            <gradient android:type="linear" android:startX="{f(x1)}" android:startY="{f(y1)}"'
            f' android:endX="{f(x2)}" android:endY="{f(y2)}">{items}'
            f'\n            </gradient>\n        </aapt:attr>')


def radial(cx, cy, r, stops):
    items = "".join(f'\n                <item android:offset="{o}" android:color="{c}"/>' for o, c in stops)
    return (f'\n        <aapt:attr name="android:fillColor">'
            f'\n            <gradient android:type="radial" android:centerX="{f(cx)}" android:centerY="{f(cy)}"'
            f' android:gradientRadius="{f(r)}">{items}'
            f'\n            </gradient>\n        </aapt:attr>')


def path(d, fill=None, gradient=None, stroke=None, width=None, even_odd=False):
    attrs = [f'android:pathData="{d}"']
    if fill:
        attrs.append(f'android:fillColor="{fill}"')
    if stroke:
        attrs.append(f'android:strokeColor="{stroke}"')
        attrs.append(f'android:strokeWidth="{f(width)}"')
        attrs.append('android:strokeLineCap="round"')
    if even_odd:
        attrs.append('android:fillType="evenOdd"')
    a = "\n        ".join(attrs)
    if gradient:
        return f"    <path\n        {a}>{gradient}\n    </path>\n"
    return f"    <path\n        {a} />\n"


# ---------------------------------------------------------------- Geometrie

BEZEL_OUT, BEZEL_IN = 31.0, 27.0


def tick_paths():
    ticks = []
    for i in range(36):
        deg = i * 10
        inner = 22.6 if deg % 90 == 0 else 23.8
        w = 0.45 if deg % 90 else 0.6
        ticks.append(poly([pt(inner, deg - w * 2.2), pt(25.9, deg - w * 2),
                           pt(25.9, deg + w * 2), pt(inner, deg + w * 2.2)]))
    return " ".join(ticks)


def rose_point(deg, length, half_width):
    tip = pt(length, deg)
    left = pt(half_width, deg - 90)
    right = pt(half_width, deg + 90)
    center = (C, C)
    return poly([center, tip, left]), poly([center, tip, right])


def rose(single_color=None):
    out = []
    for deg in (45, 135, 225, 315):
        l, r = rose_point(deg, 13.5, 2.4)
        out.append(path(l, fill=single_color or "#FFB09A8E"))
        out.append(path(r, fill=single_color or "#FFDCCFC6"))
    for deg in (90, 180, 270, 0):
        l, r = rose_point(deg, 20.0, 3.6)
        if deg == 0 and not single_color:
            out.append(path(l, fill="#FFB71C1C"))
            out.append(path(r, fill="#FFE53935"))
        else:
            out.append(path(l, fill=single_color or "#FF3E2723"))
            out.append(path(r, fill=single_color or "#FF8D6E63"))
    return "".join(out)


def compass(mono=False):
    if mono:
        c = "#FFFFFFFF"
        return (path(circle(BEZEL_OUT) + " " + circle(BEZEL_IN), fill=c, even_odd=True)
                + path(tick_paths(), fill=c)
                + rose(single_color=c)
                + path(circle(3.4), fill=c))
    return (
        # weicher Schatten
        path(circle(BEZEL_OUT + 0.9, C, C + 1.2), fill="#33000000")
        # Silberring
        + path(circle(BEZEL_OUT) + " " + circle(BEZEL_IN), even_odd=True,
               gradient=linear(28, 23, 80, 85, [(0, "#FFFFFFFF"), (0.45, "#FFC9C9C9"), (1, "#FF7E7E7E")]))
        + path(circle(BEZEL_IN), gradient=radial(49, 47, 32, [(0, "#FFFCF9F1"), (1, "#FFE6DAC2")]))
        + path(circle(BEZEL_IN - 0.4), stroke="#55000000", width=0.8)
        + path(tick_paths(), fill="#FF6D4C41")
        + path(circle(20.6), stroke="#FFA8A8A8", width=0.7)
        + rose()
        + path(circle(3.4), fill="#FF3E2723")
        + path(circle(1.3, C - 0.9, C - 0.9), fill="#FFBCAAA4")
    )


def wood(clip=None):
    body = path("M0,0 H108 V108 H0 Z",
                gradient=linear(0, 0, 108, 108, [(0, "#FF94562A"), (0.5, "#FF6E3A17"), (1, "#FF45220B")]))
    grain = []
    for i in range(12):
        y = 4 + i * 9.2
        amp = 2.2 + (i % 3) * 0.9
        ph = (i * 37) % 20
        d = (f"M-4,{f(y)} C{f(20 + ph)},{f(y - amp)} {f(40 + ph)},{f(y + amp)} 60,{f(y)} "
             f"S{f(96 - ph)},{f(y - amp)} 112,{f(y + 0.6)}")
        dark = i % 2 == 0
        grain.append(path(d, stroke="#40200E04" if dark else "#26FFCC99", width=1.4 if dark else 0.9))
    inner = body + "".join(grain)
    if clip:
        return f'    <group>\n        <clip-path android:pathData="{clip}" />\n{indent(inner)}    </group>\n'
    return inner


def indent(s, n=4):
    return "".join(" " * n + line + "\n" if line else "\n" for line in s.splitlines())


def vector(body, size_dp=108, gradients=True):
    ns = '\n    xmlns:aapt="http://schemas.android.com/aapt"' if gradients else ""
    return (f'<?xml version="1.0" encoding="utf-8"?>\n'
            f'<!-- Generiert: DSA-Reise-Launcher-Icon (Kompass auf Holz). -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"{ns}\n'
            f'    android:width="{size_dp}dp"\n    android:height="{size_dp}dp"\n'
            f'    android:viewportWidth="108"\n    android:viewportHeight="108">\n'
            f'{body}</vector>\n')


def scaled(body, s):
    return (f'    <group\n        android:pivotX="54"\n        android:pivotY="54"\n'
            f'        android:scaleX="{s}"\n        android:scaleY="{s}">\n{indent(body)}    </group>\n')


ROUND_SQUARE = "M24,6 H84 A18,18 0 0 1 102,24 V84 A18,18 0 0 1 84,102 H24 A18,18 0 0 1 6,84 V24 A18,18 0 0 1 24,6 Z"


def main(res_dir, extra_dir):
    files = {
        os.path.join(res_dir, "drawable", "ic_launcher_background.xml"): vector(wood()),
        os.path.join(res_dir, "drawable", "ic_launcher_foreground.xml"): vector(compass()),
        os.path.join(res_dir, "drawable", "ic_launcher_monochrome.xml"): vector(compass(mono=True), gradients=False),
        # Vorlagen für die PNG-Erzeugung (nicht Teil der App-Ressourcen)
        os.path.join(extra_dir, "ic_launcher_legacy.xml"): vector(
            f'    <group android:translateY="1.5">\n{indent(path(ROUND_SQUARE, fill="#40000000"))}    </group>\n'
            + wood(clip=ROUND_SQUARE)
            + scaled(compass(), 1.3), size_dp=48),
        os.path.join(extra_dir, "ic_launcher_playstore.xml"): vector(
            wood() + scaled(compass(), 1.35), size_dp=512),
    }
    for p, content in files.items():
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "w", encoding="utf-8") as fh:
            fh.write(content)
        print("geschrieben:", p)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
