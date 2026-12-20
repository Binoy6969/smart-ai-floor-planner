from PIL import Image, ImageDraw, ImageFilter, ImageFont
import math, os

OUT = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(os.path.dirname(OUT), "app", "src", "main", "res")
S = 2048
K = S / 1024.0

def P(x, y):
    return (x * K, y * K)

def line(draw, pts, fill, width):
    draw.line([P(x, y) for x, y in pts], fill=fill, width=max(1, int(width * K)), joint="curve")

def rounded(draw, box, radius, fill=None, outline=None, width=1):
    b = [box[0]*K, box[1]*K, box[2]*K, box[3]*K]
    draw.rounded_rectangle(b, radius=radius*K, fill=fill, outline=outline, width=max(1, int(width*K)))

def ellipse(draw, box, fill=None, outline=None, width=1):
    b = [box[0]*K, box[1]*K, box[2]*K, box[3]*K]
    draw.ellipse(b, fill=fill, outline=outline, width=max(1, int(width*K)))

def circle(draw, cx, cy, r, fill=None, outline=None, width=1):
    ellipse(draw, (cx-r, cy-r, cx+r, cy+r), fill=fill, outline=outline, width=width)

def make_bg():
    # diagonal gradient blue -> indigo -> violet
    small = Image.new("RGB", (256, 256))
    px = small.load()
    c0 = (6, 16, 43)
    c1 = (20, 39, 110)
    c2 = (62, 28, 132)
    for y in range(256):
        for x in range(256):
            t = max(0.0, min(1.0, (x * 0.55 + y * 0.85) / (256 * 1.4)))
            if t < 0.52:
                f = t / 0.52
                c = [int(c0[i] + (c1[i]-c0[i])*f) for i in range(3)]
            else:
                f = (t - 0.52) / 0.48
                c = [int(c1[i] + (c2[i]-c1[i])*f) for i in range(3)]
            px[x, y] = tuple(c)
    bg = small.resize((S, S), Image.Resampling.BICUBIC).convert("RGBA")
    # soft cyan radial glow behind house
    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    circle(gd, 512, 500, 330, fill=(33, 150, 255, 95))
    circle(gd, 512, 500, 220, fill=(80, 110, 255, 85))
    glow = glow.filter(ImageFilter.GaussianBlur(110 * K))
    bg.alpha_composite(glow)
    # blueprint grid
    grid = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    g = ImageDraw.Draw(grid)
    for i in range(0, 1025, 32):
        col = (120, 210, 255, 26 if i % 128 else 42)
        g.line([P(i, 0), P(i, 1024)], fill=col, width=int(1.2 * K))
        g.line([P(0, i), P(1024, i)], fill=col, width=int(1.2 * K))
    bg.alpha_composite(grid)
    # vignette
    vig = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    vd = ImageDraw.Draw(vig)
    vd.rectangle([0, 0, S, S], outline=(2, 6, 24, 180), width=int(90 * K))
    vig = vig.filter(ImageFilter.GaussianBlur(70 * K))
    bg.alpha_composite(vig)
    return bg

def draw_motif():
    layer = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    d = ImageDraw.Draw(layer)

    # House body fill (soft glass)
    house_fill = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    hf = ImageDraw.Draw(house_fill)
    hf.polygon([P(512, 176), P(166, 422), P(166, 816), P(858, 816), P(858, 422)], fill=(70, 170, 255, 42))
    hf.rectangle([0, 0, S, S], fill=None)
    # clip glow-ish: just composite; okay
    layer.alpha_composite(house_fill)

    # room color glows inside
    room_glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    rg = ImageDraw.Draw(room_glow)
    rounded(rg, (196, 478, 440, 640), 12, fill=(0, 220, 255, 75))
    rounded(rg, (462, 478, 826, 610), 12, fill=(150, 90, 255, 85))
    rounded(rg, (196, 662, 520, 786), 12, fill=(255, 175, 60, 65))
    rounded(rg, (542, 632, 826, 786), 12, fill=(0, 230, 170, 60))
    room_glow = room_glow.filter(ImageFilter.GaussianBlur(24 * K))
    layer.alpha_composite(room_glow)

    # crisp translucent room fills
    rd = ImageDraw.Draw(layer)
    rounded(rd, (196, 478, 440, 640), 12, fill=(0, 210, 255, 36))
    rounded(rd, (462, 478, 826, 610), 12, fill=(150, 90, 255, 40))
    rounded(rd, (196, 662, 520, 786), 12, fill=(255, 175, 60, 30))
    rounded(rd, (542, 632, 826, 786), 12, fill=(0, 230, 170, 28))

    # House walls (glow layer + crisp)
    house_pts = [(512, 176), (166, 422), (166, 816), (858, 816), (858, 422), (512, 176)]
    line(gd, house_pts, (0, 200, 255, 220), 30)
    line(gd, house_pts, (170, 120, 255, 150), 46)
    # interior partitions
    parts = [
        [(440, 478), (440, 786)],
        [(196, 478), (826, 478)],
        [(440, 640), (196, 640)],
        [(440, 640), (826, 640)],
        [(520, 640), (520, 786)],
        [(440, 610), (826, 610)],
    ]
    for pts in parts:
        line(gd, pts, (80, 200, 255, 180), 16)
    # door arc hints
    for pts in [[(360, 640), (360, 700), (410, 670)], [(520, 700), (520, 760), (570, 730)]]:
        line(gd, pts, (255, 255, 255, 130), 7)
    # roof ridge / blueprint accent
    line(gd, [(512, 214), (512, 470)], (120, 100, 255, 120), 12)

    blur = glow.filter(ImageFilter.GaussianBlur(28 * K))
    layer.alpha_composite(blur)
    glow2 = glow.filter(ImageFilter.GaussianBlur(10 * K))
    layer.alpha_composite(glow2)

    # crisp walls
    d = ImageDraw.Draw(layer)
    house_crisp = [(512, 176), (166, 422), (166, 816), (858, 816), (858, 422), (512, 176)]
    line(d, house_crisp, (225, 248, 255, 255), 13)
    for pts in parts:
        line(d, pts, (185, 235, 255, 235), 7)
    for pts in [[(360, 640), (360, 700), (410, 670)], [(520, 700), (520, 760), (570, 730)]]:
        line(d, pts, (255, 255, 255, 205), 4)

    # neural network nodes + lines drawn over house (on top)
    nn_glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    ng = ImageDraw.Draw(nn_glow)
    nodes = [
        (512, 205, 17),   # roof peak
        (300, 410, 16),
        (735, 398, 16),
        (512, 535, 26),   # core
        (292, 712, 15),
        (760, 705, 15),
        (512, 795, 15),   # base
    ]
    edges = [(0, 1), (0, 2), (1, 3), (2, 3), (1, 4), (3, 4), (3, 5), (2, 5), (4, 6), (5, 6), (3, 6), (1, 2)]
    for a, b in edges:
        ax, ay, _ = nodes[a]; bx, by, _ = nodes[b]
        line(ng, [(ax, ay), (bx, by)], (110, 190, 255, 170), 6)
    for x, y, r in nodes:
        circle(ng, x, y, r + 12, fill=(80, 170, 255, 120))
    nn_glow = nn_glow.filter(ImageFilter.GaussianBlur(20 * K))
    layer.alpha_composite(nn_glow)
    nn_crisp = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    nc = ImageDraw.Draw(nn_crisp)
    for i, (a, b) in enumerate(edges):
        ax, ay, _ = nodes[a]; bx, by, _ = nodes[b]
        col = (255, 255, 255, 220) if i % 2 == 0 else (130, 225, 255, 220)
        line(nc, [(ax, ay), (bx, by)], col, 4)
    for i, (x, y, r) in enumerate(nodes):
        if i == 3:
            circle(nc, x, y, r + 15, fill=(12, 28, 75, 245), outline=(120, 230, 255, 255), width=6)
            circle(nc, x, y, r + 4, fill=(60, 150, 255, 255))
            circle(nc, x, y, r - 8, fill=(235, 250, 255, 255))
            # glowing core ring
            circle(nc, x, y, r + 28, outline=(150, 110, 255, 170), width=4)
        else:
            circle(nc, x, y, r + 5, fill=(10, 24, 68, 245), outline=(160, 235, 255, 255), width=5)
            circle(nc, x, y, r - 4, fill=(110, 220, 255, 255))
    layer.alpha_composite(nn_crisp)

    # AI chip badge bottom-right with text AI
    badge_glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    bgd = ImageDraw.Draw(badge_glow)
    rounded(bgd, (688, 688, 884, 884), 38, fill=(120, 90, 255, 180), outline=(0, 220, 255, 180), width=14)
    badge_glow = badge_glow.filter(ImageFilter.GaussianBlur(18 * K))
    layer.alpha_composite(badge_glow)
    bd = ImageDraw.Draw(layer)
    rounded(bd, (688, 688, 884, 884), 38, fill=(10, 22, 68, 250), outline=(120, 225, 255, 255), width=8)
    rounded(bd, (706, 706, 866, 866), 26, outline=(130, 100, 255, 200), width=4)
    # chip pins
    for i in range(4):
        off = 730 + i * 38
        line(bd, [(670, off), (688, off)], (150, 230, 255, 220), 5)
        line(bd, [(884, off), (902, off)], (150, 230, 255, 220), 5)
        line(bd, [(off, 670), (off, 688)], (150, 230, 255, 220), 5)
        line(bd, [(off, 884), (off, 902)], (150, 230, 255, 220), 5)
    font_path = "/system/fonts/DroidSans-Bold.ttf"
    font = ImageFont.truetype(font_path, int(98 * K))
    txt = "AI"
    tb = bd.textbbox((0, 0), txt, font=font)
    tw, th = tb[2]-tb[0], tb[3]-tb[1]
    bd.text((786*K - tw/2 - tb[0], 786*K - th/2 - tb[1]), txt, font=font, fill=(235, 250, 255, 255))

    # circuit traces from house to outer nodes
    traces = [
        [(166, 520), (102, 520), (78, 496), (58, 496)],
        [(858, 520), (922, 520), (946, 496), (966, 496)],
        [(300, 816), (300, 870), (276, 894), (276, 930)],
        [(858, 700), (902, 700), (930, 728)],
        [(166, 300), (116, 300), (92, 324)],
        [(720, 210), (770, 160), (820, 160)],
    ]
    tg = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    td = ImageDraw.Draw(tg)
    for pts in traces:
        line(td, pts, (0, 220, 255, 170), 12)
        x, y = pts[-1]
        circle(td, x, y, 16, fill=(160, 240, 255, 190))
    layer.alpha_composite(tg.filter(ImageFilter.GaussianBlur(10 * K)))
    tc = ImageDraw.Draw(layer)
    for pts in traces:
        line(tc, pts, (190, 240, 255, 220), 4)
        x, y = pts[-1]
        circle(tc, x, y, 9, fill=(10, 24, 70, 255), outline=(180, 240, 255, 255), width=4)
    return layer

def rounded_mask(size, radius):
    m = Image.new("L", (size, size), 0)
    md = ImageDraw.Draw(m)
    md.rounded_rectangle([0, 0, size-1, size-1], radius=radius, fill=255)
    return m

def main():
    bg = make_bg()
    motif = draw_motif()

    # Full icon master
    master = bg.copy()
    master.alpha_composite(motif)
    master_1024 = master.resize((1024, 1024), Image.Resampling.LANCZOS)
    master_1024.save(os.path.join(OUT, "app-icon-1024.png"))
    master_512 = master.resize((512, 512), Image.Resampling.LANCZOS)
    master_512.save(os.path.join(OUT, "play-icon-512.png"))

    # Legacy launcher icons with rounded corners (transparent outside)
    legacy = master.resize((512, 512), Image.Resampling.LANCZOS)
    mask = rounded_mask(512, 112)
    legacy.putalpha(mask)
    legacy_dens = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for dpi, sz in legacy_dens.items():
        d = os.path.join(RES, "mipmap-" + dpi)
        os.makedirs(d, exist_ok=True)
        legacy.resize((sz, sz), Image.Resampling.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
        # round icon
        rnd = master.resize((512, 512), Image.Resampling.LANCZOS)
        cm = Image.new("L", (512, 512), 0)
        ImageDraw.Draw(cm).ellipse([0, 0, 511, 511], fill=255)
        rnd.putalpha(cm)
        rnd.resize((sz, sz), Image.Resampling.LANCZOS).save(os.path.join(d, "ic_launcher_round.png"))

    # Adaptive foreground: transparent motif placed inside safe zone of 108dp canvas
    fg_canvas = Image.new("RGBA", (1024, 1024), (0, 0, 0, 0))
    # crop motif visible bounds roughly central; scale whole 1024 motif to ~640 px centered
    art = motif.resize((640, 640), Image.Resampling.LANCZOS)
    # motif was designed around center (512, ~500); shift tiny up
    fg_canvas.alpha_composite(art, (192, 182))
    fg_canvas.save(os.path.join(OUT, "adaptive-foreground-1024.png"))
    fg_dens = {"mdpi": 108, "hdpi": 162, "xhdpi": 216, "xxhdpi": 324, "xxxhdpi": 432}
    # Monochrome (themed icon) version: white silhouette from visible alpha
    alpha_mask = fg_canvas.split()[3].point(lambda a: 255 if a > 105 else 0)
    mono = Image.new("RGBA", (1024, 1024), (255, 255, 255, 255))
    mono.putalpha(alpha_mask)
    for dpi, sz in fg_dens.items():
        d = os.path.join(RES, "mipmap-" + dpi)
        fg_canvas.resize((sz, sz), Image.Resampling.LANCZOS).save(os.path.join(d, "ic_launcher_foreground.png"))
        mono.resize((sz, sz), Image.Resampling.LANCZOS).save(os.path.join(d, "ic_launcher_monochrome.png"))

    # Adaptive XML
    anydpi = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(anydpi, exist_ok=True)
    adaptive = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
'''
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        open(os.path.join(anydpi, name), "w").write(adaptive)
    dr = os.path.join(RES, "drawable")
    os.makedirs(dr, exist_ok=True)
    with open(os.path.join(dr, "ic_launcher_background.xml"), "w") as f:
        f.write('''<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <gradient
        android:angle="315"
        android:startColor="#06102B"
        android:centerColor="#14276E"
        android:endColor="#3E1C84"
        android:type="linear" />
</shape>
''')
    # remove old vector launcher icon if present
    old = os.path.join(dr, "ic_launcher.xml")
    if os.path.exists(old):
        os.remove(old)

    # Feature graphic 1024x500
    fw, fh = 1024, 500
    fg = Image.new("RGBA", (fw, fh), (7, 16, 42, 255))
    # gradient bg using master bg resized/cropped
    bgsmall = bg.resize((fw, fw), Image.Resampling.LANCZOS).crop((0, 0, fw, fh))
    fg.alpha_composite(bgsmall)
    # soft glows
    g = Image.new("RGBA", (fw, fh), (0, 0, 0, 0))
    gd = ImageDraw.Draw(g)
    gd.ellipse([-160, 60, 420, 640], fill=(0, 200, 255, 75))
    gd.ellipse([520, -180, 1200, 500], fill=(130, 90, 255, 85))
    fg.alpha_composite(g.filter(ImageFilter.GaussianBlur(80)))
    # icon tile on left
    tile = master.resize((310, 310), Image.Resampling.LANCZOS)
    tm = rounded_mask(310, 70)
    tile.putalpha(tm)
    fg.alpha_composite(tile, (62, 95))
    # text
    fd = ImageDraw.Draw(fg)
    try:
        f_title = ImageFont.truetype("/system/fonts/DroidSans-Bold.ttf", 58)
        f_sub = ImageFont.truetype("/system/fonts/DroidSans.ttf", 24)
        f_tag = ImageFont.truetype("/system/fonts/DroidSans-Bold.ttf", 20)
    except Exception:
        f_title = f_sub = f_tag = ImageFont.load_default()
    fd.text((408, 135), "Chettriz", font=f_title, fill=(245, 250, 255, 255))
    fd.text((408, 198), "Smart AI Floor Planner", font=f_sub, fill=(145, 225, 255, 255))
    fd.text((410, 278), "Design with AI • 2D & 3D • Free PDF export", font=f_sub, fill=(205, 220, 250, 255))
    # chips
    chips = ["AI Assistant", "3D View", "PDF Export", "100% Free"]
    x = 410
    for c in chips:
        tw = fd.textlength(c, font=f_tag)
        fd.rounded_rectangle([x, 340, x + tw + 26, 382], radius=21, fill=(20, 46, 110, 210), outline=(90, 200, 255, 190), width=2)
        fd.text((x + 13, 349), c, font=f_tag, fill=(230, 248, 255, 255))
        x += tw + 34
    fg.convert("RGB").save(os.path.join(OUT, "feature-graphic-1024x500.png"))

    print("assets generated")
    for root, _, files in os.walk(RES):
        for f in files:
            if f.startswith("ic_launcher"):
                print(os.path.relpath(os.path.join(root, f), RES))

if __name__ == "__main__":
    main()
