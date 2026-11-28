"""Genera iconos, banners y logo de barra de las dos ediciones.
full: fondo negro, logo y letras en dorado.  lite: fondo blanco, logo y letras negros, con el texto "VMS LITE"."""
import os
from PIL import Image, ImageDraw
import make_icon as mi

BLACK = (0, 0, 0)
WHITE = (255, 255, 255)

def fit_text(size, text, max_w, start_px, xy, anchor, weight=800, spacing=0):
    px = start_px
    big = (size[0] * 3, size[1])  # lienzo ancho para medir sin recortar
    while px >= 10:
        bb = mi.text_mask(big, text, px, (xy[0] + size[0], xy[1]), anchor=anchor, weight=weight, spacing=spacing).getbbox()
        if bb is None or (bb[2] - bb[0]) <= max_w:
            break
        px = int(px * 0.96)
    return mi.text_mask(size, text, px, xy, anchor=anchor, weight=weight, spacing=spacing)

def paint(img, mask, lite):
    if lite:
        img.paste(BLACK, (0, 0), mask)
    else:
        mi.gold_paste(img, mask)

def square(lite, S=1024):
    ss = 2
    N = S * ss
    bg = WHITE if lite else BLACK
    img = Image.new("RGB", (N, N), bg)
    cx, cy, r = N // 2, int(N * 0.37), int(N * 0.235)
    paint(img, mi.emblem_mask((N, N), cx, cy, r), lite)
    d = ImageDraw.Draw(img)
    hr = r * 0.11
    hx, hy = cx - r * 0.17, cy - r * 0.19
    d.ellipse((hx - hr, hy - hr, hx + hr, hy + hr), fill=bg)
    text = "VMS LITE" if lite else "VMS"
    tm = fit_text((N, N), text, int(N * 0.80), int(N * 0.30), (N // 2, int(N * 0.80)), "mm", spacing=int(N * 0.012))
    paint(img, tm, lite)
    return img.resize((S, S), Image.LANCZOS)

def banner(lite, W=640, H=360):
    ss = 3
    w, h = W * ss, H * ss
    bg = WHITE if lite else BLACK
    img = Image.new("RGB", (w, h), bg)
    cx, cy, r = int(w * 0.22), h // 2, int(h * 0.29)
    paint(img, mi.emblem_mask((w, h), cx, cy, r), lite)
    d = ImageDraw.Draw(img)
    hr = r * 0.11
    hx, hy = cx - r * 0.17, cy - r * 0.19
    d.ellipse((hx - hr, hy - hr, hx + hr, hy + hr), fill=bg)
    text = "VMS LITE" if lite else "VMS"
    tm = fit_text((w, h), text, int(w * 0.93) - int(w * 0.43), int(h * 0.36), (int(w * 0.43), h // 2), "lm", spacing=int(h * 0.02))
    paint(img, tm, lite)
    return img.resize((W, H), Image.LANCZOS)

def bar_logo_lite():
    ss = 3
    W, H = 1000 * ss, 320 * ss
    mask = Image.new("L", (W, H), 0)
    cx, cy, r = 160 * ss, H // 2, 140 * ss
    mask.paste(255, (0, 0), mi.emblem_mask((W, H), cx, cy, r))
    d = ImageDraw.Draw(mask)
    hr = r * 0.11
    hx, hy = cx - r * 0.17, cy - r * 0.19
    d.ellipse((hx - hr, hy - hr, hx + hr, hy + hr), fill=0)
    tm = fit_text((W, H), "VMS LITE", int(W * 0.96) - int(W * 0.36), int(H * 0.62), (int(W * 0.36), H // 2), "lm", spacing=int(H * 0.035))
    mask.paste(255, (0, 0), tm)
    bb = mask.getbbox()
    pad = 6 * ss
    mask = mask.crop((max(bb[0] - pad, 0), max(bb[1] - pad, 0), min(bb[2] + pad, W), min(bb[3] + pad, H)))
    out = Image.new("RGBA", mask.size, (232, 235, 239, 255))  # claro: la barra de la app es oscura
    out.putalpha(mask)
    ow = 600
    return out.resize((ow, round(ow * out.size[1] / out.size[0])), Image.LANCZOS)

SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src")
for ed, lite in (("full", False), ("lite", True)):
    sq = square(lite)
    sq.save(os.path.join(os.path.dirname(os.path.abspath(__file__)), "icon_%s_1024.png" % ed))
    for dens, px in SIZES.items():
        d = os.path.join(root, ed, "res", "mipmap-" + dens)
        os.makedirs(d, exist_ok=True)
        sq.resize((px, px), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
    d = os.path.join(root, ed, "res", "drawable-xhdpi")
    os.makedirs(d, exist_ok=True)
    banner(lite).save(os.path.join(d, "banner.png"))
d = os.path.join(root, "lite", "res", "drawable-nodpi")
os.makedirs(d, exist_ok=True)
bar_logo_lite().save(os.path.join(d, "logo_bar.png"))
print("ok")
