from PIL import Image, ImageDraw, ImageFont, ImageFilter
import os, math

OUT = os.path.dirname(os.path.abspath(__file__))
SS = os.path.join(OUT, "screenshots")
os.makedirs(SS, exist_ok=True)

W, H = 1080, 1920
FONT_B = "/system/fonts/DroidSans-Bold.ttf"
FONT_R = "/system/fonts/DroidSans.ttf"
FONT_M = "/system/fonts/DroidSansMono.ttf"

def font(size, bold=False, mono=False):
    return ImageFont.truetype(FONT_M if mono else (FONT_B if bold else FONT_R), size)

def vgrad(w, h, top, bottom):
    img = Image.new("RGB", (1, h))
    px = img.load()
    for y in range(h):
        t = y / max(1, h-1)
        px[0, y] = tuple(int(top[i] + (bottom[i]-top[i])*t) for i in range(3))
    return img.resize((w, h))

def rounded(draw, box, r, fill=None, outline=None, width=1):
    draw.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)

def text_center(draw, cx, y, txt, fnt, fill):
    w = draw.textlength(txt, font=fnt)
    draw.text((cx - w/2, y), txt, font=fnt, fill=fill)

def wrap(draw, txt, fnt, maxw):
    words = txt.split()
    lines, cur = [], ""
    for w in words:
        t = (cur + " " + w).strip()
        if draw.textlength(t, font=fnt) <= maxw:
            cur = t
        else:
            if cur: lines.append(cur)
            cur = w
    if cur: lines.append(cur)
    return lines

def phone_canvas(bg_top, bg_bottom, title, subtitle, accent=(80,170,255)):
    img = vgrad(W, H, bg_top, bg_bottom).convert("RGBA")
    # glow blobs
    gl = Image.new("RGBA", (W, H), (0,0,0,0))
    gd = ImageDraw.Draw(gl)
    gd.ellipse([-260, 200, 480, 940], fill=(0, 190, 255, 70))
    gd.ellipse([640, 980, 1400, 1740], fill=(140, 90, 255, 80))
    gl = gl.filter(ImageFilter.GaussianBlur(120))
    img.alpha_composite(gl)
    d = ImageDraw.Draw(img)
    # grid
    for x in range(0, W, 54):
        d.line([(x, 0), (x, H)], fill=(255,255,255,10), width=1)
    for y in range(0, H, 54):
        d.line([(0, y), (W, y)], fill=(255,255,255,10), width=1)
    d.text((70, 84), title, font=font(64, True), fill=(248, 251, 255, 255))
    d.text((72, 176), subtitle, font=font(34), fill=(185, 222, 255, 255))
    # accent underline
    rounded(d, (72, 236, 250, 246), 5, fill=(120, 225, 255, 255))
    # phone frame
    px0, py0, px1, py1 = 100, 310, 980, 1760
    sh = Image.new("RGBA", (W, H), (0,0,0,0))
    ImageDraw.Draw(sh).rounded_rectangle([px0+18, py0+30, px1+18, py1+30], radius=82, fill=(0, 0, 0, 130))
    img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(34)))
    d = ImageDraw.Draw(img)
    rounded(d, (px0, py0, px1, py1), 82, fill=(8, 14, 34, 255), outline=(125, 190, 255, 180), width=6)
    rounded(d, (px0+20, py0+20, px1-20, py1-20), 64, fill=(246, 248, 253, 255))
    # status bar
    d.text((px0+62, py0+52), "9:41", font=font(26, True), fill=(30, 45, 80, 255))
    rounded(d, (px1-118, py0+58, px1-62, py0+72), 7, fill=(30, 45, 80, 255))
    return img, d

def editor_topbar(d, x0, x1, y, title="Chettriz Smart AI Floor Planner", sub="2 floor(s) • 4 rooms • 86.4 m²"):
    rounded(d, (x0, y, x1, y+138), 0, fill=(232, 238, 255, 255))
    d.text((x0+36, y+26), title, font=font(34, True), fill=(18, 42, 102, 255))
    d.text((x0+36, y+78), sub, font=font(22), fill=(68, 85, 122, 255))
    # menu icon
    for i in range(3):
        d.line([(x1-70, y+52+i*12), (x1-38, y+52+i*12)], fill=(18, 42, 102, 255), width=5)

def editor_bottom(d, x0, x1, y, active="Select"):
    rounded(d, (x0, y, x1, y+190), 42, fill=(255, 255, 255, 255), outline=(215, 224, 240, 255), width=3)
    tools = [("☝", "Select"), ("✏", "Room"), ("🧱", "Wall"), ("🚪", "Door"), ("🪟", "Window"), ("🛋", "Catalog")]
    tw = (x1 - x0 - 40) / len(tools)
    for i, (emoji, name) in enumerate(tools):
        cx = x0 + 20 + tw * (i + 0.5)
        box = [cx - tw/2 + 6, y + 22, cx + tw/2 - 6, y + 150]
        if name == active:
            rounded(d, box, 22, fill=(59, 107, 255, 255))
            col = (255, 255, 255, 255)
        else:
            rounded(d, box, 22, fill=(240, 244, 255, 255))
            col = (43, 58, 85, 255)
        # simple glyph icons instead of emoji font
        cy = y + 72
        if name == "Select":
            d.polygon([(cx-10, cy-18), (cx-10, cy+14), (cx-1, cy+5), (cx+9, cy+18), (cx+16, cy+13), (cx+5, cy+0), (cx+17, cy-2)], fill=col)
        elif name == "Room":
            d.rectangle([cx-17, cy-13, cx+17, cy+14], outline=col, width=4)
        elif name == "Wall":
            for k in range(3):
                rounded(d, (cx-20, cy-15+k*11, cx+20, cy-7+k*11), 3, fill=col)
        elif name == "Door":
            d.rectangle([cx-15, cy-17, cx+11, cy+16], outline=col, width=4)
            d.arc([cx-2, cy-8, cx+24, cy+18], 180, 270, fill=col, width=4)
            d.ellipse([cx+1, cy, cx+7, cy+6], fill=col)
        elif name == "Window":
            d.rectangle([cx-17, cy-14, cx+17, cy+14], outline=col, width=4)
            d.line([(cx, cy-14), (cx, cy+14)], fill=col, width=3)
            d.line([(cx-17, cy), (cx+17, cy)], fill=col, width=3)
        else:
            d.rectangle([cx-17, cy-6, cx+17, cy+14], outline=col, width=4)
            d.rectangle([cx-17, cy-18, cx+17, cy-8], fill=col)
        text_center(d, cx, y + 112, name, font(20, True), col)

def draw_plan(d, x0, y0, scale, rooms, openings=None, selected=None, labels=True, dark=False):
    # outer walls & room rects
    for r in rooms:
        x1 = r["x"]; y1 = r["y"]; x2 = r["x"] + r["w"]; y2 = r["y"] + r["h"]
        box = [x0 + x1*scale, y0 + y1*scale, x0 + x2*scale, y0 + y2*scale]
        d.rectangle(box, fill=r["color"], outline=(255, 255, 255, 255), width=10)
        d.rectangle(box, outline=r.get("wall", (62, 76, 102, 255)), width=5)
        if r.get("name"):
            cx = (box[0]+box[2])/2
            cy = (box[1]+box[3])/2
            text_center(d, cx, cy-38, r["name"], font(int(max(20, min(32, r["w"]*scale/7))), True), (34, 48, 74, 255))
            text_center(d, cx, cy+2, r.get("dims", ""), font(20), (72, 86, 112, 255))
    # furniture simple rounded shapes
    if labels:
        for r in rooms:
            for f in r.get("furniture", []):
                fx = x0 + (r["x"] + f[0])*scale
                fy = y0 + (r["y"] + f[1])*scale
                fw = f[2]*scale; fh = f[3]*scale
                rounded(d, (fx, fy, fx+fw, fy+fh), 12, fill=f[4], outline=(255,255,255,190), width=2)
    # selected room handles
    if selected:
        r = selected
        x1 = x0 + r["x"]*scale; y1 = y0 + r["y"]*scale
        x2 = x0 + (r["x"]+r["w"])*scale; y2 = y0 + (r["y"]+r["h"])*scale
        d.rectangle([x1, y1, x2, y2], outline=(59, 107, 255, 255), width=8)
        pts = [((x1+x2)/2, y1), ((x1+x2)/2, y2), (x1, (y1+y2)/2), (x2, (y1+y2)/2),
               (x1, y1), (x2, y1), (x1, y2), (x2, y2)]
        for px, py in pts:
            d.ellipse([px-15, py-15, px+15, py+15], fill=(255,255,255,255), outline=(59,107,255,255), width=5)
        # dimension line
        d.line([(x1, y2+38), (x2, y2+38)], fill=(59, 107, 255, 255), width=4)
        d.line([(x1, y2+24), (x1, y2+52)], fill=(59, 107, 255, 255), width=4)
        d.line([(x2, y2+24), (x2, y2+52)], fill=(59, 107, 255, 255), width=4)
        text_center(d, (x1+x2)/2, y2+48, "4.60 m", font(24, True), (35, 65, 160, 255))

def screenshot_1():
    img, d = phone_canvas((7, 19, 58), (36, 22, 92), "AI floor plans in seconds", "Draw rooms • move walls • add doors & windows", (80,170,255))
    x0, x1 = 144, 936
    y = 390
    editor_topbar(d, x0, x1, y)
    # canvas area
    cy0, cy1 = y+138, 1440
    d.rectangle([x0, cy0, x1, cy1], fill=(247, 249, 255, 255))
    for gx in range(x0, x1, 44):
        d.line([(gx, cy0), (gx, cy1)], fill=(226, 233, 247, 255), width=1)
    for gy in range(cy0, cy1, 44):
        d.line([(x0, gy), (x1, gy)], fill=(226, 233, 247, 255), width=1)
    # chips top-left
    rounded(d, (x0+20, cy0+18, x0+146, cy0+66), 18, fill=(255,255,255,255), outline=(215,224,240,255), width=2)
    d.text((x0+38, cy0+27), "Unit: m", font=font(22, True), fill=(40, 55, 90, 255))
    rounded(d, (x0+160, cy0+18, x0+300, cy0+66), 18, fill=(221,230,255,255), outline=(160,185,255,255), width=2)
    d.text((x0+178, cy0+27), "Floor 1/2", font=font(22, True), fill=(15,42,102,255))
    scale = 0.335
    px, py = x0+155, cy0+250
    living = {"x":0,"y":0,"w":900,"h":720,"name":"Living Room","dims":"5.60 × 4.40 m","color":(243,231,214,255),
              "furniture":[(90,470,360,170,(125,150,210,255)),(520,70,260,170,(160,130,205,255)),(520,520,240,120,(120,190,170,255))]}
    kitchen = {"x":900,"y":0,"w":560,"h":560,"name":"Kitchen","dims":"3.20 × 3.20 m","color":(226,239,246,255),
               "furniture":[(60,60,180,160,(245,180,90,255)),(300,70,200,90,(150,170,190,255))]}
    bed = {"x":900,"y":560,"w":560,"h":680,"name":"Bedroom","dims":"3.20 × 4.00 m","color":(235,230,246,255),
           "furniture":[(100,180,340,300,(110,135,205,255)),(460,80,70,70,(250,205,110,255))]}
    bath = {"x":0,"y":720,"w":900,"h":520,"name":"Bathroom","dims":"5.60 × 2.80 m","color":(215,236,245,255),
            "furniture":[(80,80,180,130,(250,250,255,255)),(680,60,140,200,(200,225,245,255))]}
    # pass separate draw for fill not overlapping walls: draw each individually
    for r in [living, kitchen, bed, bath]:
        bb = [px+r["x"]*scale, py+r["y"]*scale, px+(r["x"]+r["w"])*scale, py+(r["y"]+r["h"])*scale]
        d.rectangle(bb, fill=r["color"], outline=(255,255,255,255), width=9)
    for r in [living, kitchen, bed, bath]:
        bb = [px+r["x"]*scale, py+r["y"]*scale, px+(r["x"]+r["w"])*scale, py+(r["y"]+r["h"])*scale]
        d.rectangle(bb, outline=(60, 74, 100, 255), width=5)
        for f in r["furniture"]:
            fx = px+(r["x"]+f[0])*scale; fy = py+(r["y"]+f[1])*scale
            rounded(d, (fx, fy, fx+f[2]*scale, fy+f[3]*scale), 12, fill=f[4])
        cx = (bb[0]+bb[2])/2; cy = (bb[1]+bb[3])/2
        text_center(d, cx, cy-30, r["name"], font(22, True), (34, 48, 74, 255))
        text_center(d, cx, cy+4, r["dims"], font(16), (72, 86, 112, 255))
    # door arcs on walls
    for (dx, dy, ang) in [(px+900*scale, py+260*scale, 0), (px+460*scale, py+720*scale, 90)]:
        d.ellipse([dx-46, dy-46, dx+46, dy+46], outline=(59,107,255,255), width=4)
        d.line([(dx, dy), (dx+46, dy)], fill=(59,107,255,255), width=4)
    # dimension lines bottom & right
    d.line([(px, py+1240*scale+18), (px+1460*scale, py+1240*scale+18)], fill=(110,125,155,255), width=3)
    text_center(d, px+730*scale, py+1250*scale+22, "8.20 m", font(20, True), (80, 95, 125, 255))
    # toast tip
    rounded(d, (x0+90, cy1-96, x1-90, cy1-30), 26, fill=(20, 36, 80, 235))
    text_center(d, (x0+x1)/2, cy1-80, "Drag blue handles to resize any room", font(23, True), (240, 248, 255, 255))
    editor_bottom(d, x0, x1, 1456, "Select")
    d.text((72, 1802), "• 2D plan  •  furniture  •  doors  •  windows  •  multi-floor", font=font(25), fill=(190, 224, 255, 255))
    img.convert("RGB").save(os.path.join(SS, "01_ai_floor_plans.png"))

def screenshot_2():
    img, d = phone_canvas((8, 26, 68), (20, 46, 118), "Resize everything", "Rooms • walls • doors • windows • catalog items", (120,225,255))
    x0, x1 = 144, 936
    y = 390
    editor_topbar(d, x0, x1, y, "Chettriz Smart AI Floor Planner", "1 floor(s) • 2 rooms • 20.0 m²")
    cy0, cy1 = y+138, 1440
    d.rectangle([x0, cy0, x1, cy1], fill=(247, 249, 255, 255))
    for gx in range(x0, x1, 44): d.line([(gx, cy0), (gx, cy1)], fill=(226, 233, 247, 255), width=1)
    for gy in range(cy0, cy1, 44): d.line([(x0, gy), (x1, gy)], fill=(226, 233, 247, 255), width=1)
    scale = 0.44
    px, py = x0+60, cy0+150
    r = {"x":0,"y":0,"w":820,"h":600,"name":"Master Bedroom","dims":"4.10 × 3.00 m","color":(238,232,248,255)}
    draw_plan(d, px, py, scale, [r], selected=r)
    # dimension top too
    d.line([(px, py-30), (px+820*scale, py-30)], fill=(59,107,255,255), width=4)
    d.line([(px, py-44), (px, py-16)], fill=(59,107,255,255), width=4)
    d.line([(px+820*scale, py-44), (px+820*scale, py-16)], fill=(59,107,255,255), width=4)
    text_center(d, px+820*scale/2, py-60, "4.10 m", font(24, True), (35,65,160,255))
    # door selected arc + handles
    dx, dy = px+180*scale, py+600*scale
    d.line([(dx-40, dy), (dx+40, dy)], fill=(255,255,255,255), width=12)
    d.arc([dx-40, dy-120, dx+60, dy-20], 200, 320, fill=(59,107,255,255), width=5)
    for hx in (dx-40, dx+40):
        d.rounded_rectangle([hx-12, dy-12, hx+12, dy+12], radius=5, fill=(255,255,255,255), outline=(59,107,255,255), width=4)
    # width tag
    rounded(d, (dx-52, dy+24, dx+52, dy+62), 10, fill=(255,255,255,240), outline=(200,212,235,255), width=2)
    text_center(d, dx, dy+32, "0.90 m", font(20, True), (38,50,56,255))
    # property bar
    rounded(d, (x0+16, cy1-320, x1-16, cy1-16), 30, fill=(255,255,255,255), outline=(212,224,246,255), width=3)
    d.text((x0+42, cy1-294), "Master Bedroom", font=font(28, True), fill=(28, 42, 70, 255))
    d.text((x0+42, cy1-252), "4.10 m × 3.00 m • 12.3 m² • 2 openings", font=font(21), fill=(92, 106, 132, 255))
    # wall/floor swatches
    d.text((x0+42, cy1-206), "Walls", font=font(20, True), fill=(92,106,132,255))
    cols = [(236,239,241),(255,205,210),(187,222,251),(200,230,201),(255,224,178),(225,190,231),(207,216,220),(255,249,196),(178,223,219),(255,171,145)]
    for i,c in enumerate(cols):
        cx = x0+120+i*58
        d.ellipse([cx-20, cy1-212, cx+20, cy1-172], fill=c, outline=(59,107,255,255) if i==2 else (210,218,232,255), width=4 if i==2 else 2)
    d.text((x0+42, cy1-148), "Floor", font=font(20, True), fill=(92,106,132,255))
    fcols = [(215,184,153),(222,196,168),(198,160,128),(244,228,205),(190,205,218),(224,214,196),(214,196,176),(205,170,125)]
    for i,c in enumerate(fcols):
        cx = x0+120+i*64
        d.ellipse([cx-20, cy1-154, cx+20, cy1-114], fill=c, outline=(59,107,255,255) if i==0 else (210,218,232,255), width=4 if i==0 else 2)
    d.text((x0+42, cy1-86), "Every catalog item has Size • Rotate • Resize handles", font=font(21, True), fill=(59, 107, 255, 255))
    editor_bottom(d, x0, x1, 1456, "Select")
    d.text((72, 1802), "• Room, wall, door, window & furniture resizing", font=font(25), fill=(190, 224, 255, 255))
    img.convert("RGB").save(os.path.join(SS, "02_resize_everything.png"))

def bubble(d, x0, x1, y, txt, user=False, h=120):
    if user:
        bx0, bx1 = x1-520, x1
        fill=(59,107,255,255); col=(255,255,255,255)
    else:
        bx0, bx1 = x0, x0+590
        fill=(255,255,255,255); col=(40,55,85,255)
    sh = Image.new("RGBA",(W,H),(0,0,0,0))
    ImageDraw.Draw(sh).rounded_rectangle([bx0+4, y+8, bx1+4, y+h+8], radius=28, fill=(20,40,90,28))
    rounded(d, (bx0, y, bx1, y+h), 28, fill=fill, outline=(210,222,245,255) if not user else None, width=2)
    f = font(23)
    lines = wrap(d, txt, f, bx1-bx0-42)
    ty = y + max(18, (h - len(lines)*30)/2)
    for ln in lines:
        d.text((bx0+22, ty), ln, font=f, fill=col)
        ty += 30

def screenshot_3():
    img, d = phone_canvas((18, 15, 70), (58, 20, 110), "Chettriz AI assistant", "Works offline free • optional OpenAI / cloud model", (185,140,255))
    x0, x1 = 144, 936
    y = 390
    # ai sheet header
    rounded(d, (x0, y, x1, 1660), 48, fill=(248, 250, 255, 255), outline=(120, 160, 255, 160), width=4)
    d.text((x0+40, y+42), "AI Assistant", font=font(40, True), fill=(23, 37, 78, 255))
    rounded(d, (x1-178, y+44, x1-40, y+96), 20, fill=(221, 232, 255, 255))
    d.text((x1-160, y+54), "Free", font=font(26, True), fill=(45, 72, 180, 255))
    d.text((x0+40, y+105), "Built-in designer • OpenAI optional in Settings", font=font(22), fill=(92, 106, 142, 255))
    cy = y+170
    bubble(d, x0+28, x1-28, cy, "Design my living room with a sofa and plant", True, 100); cy += 126
    bubble(d, x0+28, x1-28, cy, "Done! I added a sofa, coffee table, TV unit, rug, plant and warm lighting to your Living Room.", False, 160); cy += 182
    bubble(d, x0+28, x1-28, cy, "Add a corridor with a corridor door and flip doors outward", True, 130); cy += 156
    bubble(d, x0+28, x1-28, cy, "Added a Corridor & Hall (5.60 × 1.70 m) with openings. Flipped 2 doors to swing outward. The plan redraws the swing arcs instantly.", False, 195); cy += 218
    # suggestion chips
    chips = ["Add a bathroom", "Remove the sofa", "Make the room 5x4", "Paint walls blue"]
    cx = x0+36
    for c in chips:
        tw = d.textlength(c, font=font(21, True))
        rounded(d, (cx, cy+8, cx+tw+34, cy+62), 22, fill=(235, 241, 255, 255), outline=(170, 193, 255, 255), width=2)
        d.text((cx+17, cy+19), c, font=font(21, True), fill=(48, 73, 150, 255))
        cx += tw + 48
        if cx > x1-160:
            cx = x0+36; cy += 70
        if cy > 1450: break
    # input field bottom
    rounded(d, (x0+28, 1548, x1-28, 1624), 24, fill=(255,255,255,255), outline=(200,214,240,255), width=3)
    d.text((x0+54, 1568), "Ask or command…", font=font(25), fill=(130, 142, 166, 255))
    rounded(d, (x1-142, 1554, x1-42, 1620), 22, fill=(59,107,255,255))
    text_center(d, x1-92, 1568, "Send", font(23, True), (255,255,255,255))
    d.text((72, 1802), "• Offline commands + optional OpenAI / OpenRouter / Groq / Ollama", font=font(24), fill=(215, 200, 255, 255))
    img.convert("RGB").save(os.path.join(SS, "03_ai_assistant.png"))

def screenshot_4():
    img, d = phone_canvas((5, 28, 60), (12, 62, 104), "3D view + free PDF", "Render 3D • save & share PDF, PNG, OBJ, CSV", (90,230,210))
    x0, x1 = 144, 936
    y = 390
    # 3D scene card
    rounded(d, (x0, y, x1, 1060), 44, fill=(225, 238, 252, 255), outline=(160, 205, 245, 255), width=4)
    d.rectangle([x0+20, y+20, x1-20, y+150], fill=(185, 219, 248, 255))
    d.text((x0+42, y+46), "3D View — all floors", font=font(30, True), fill=(24, 54, 104, 255))
    # iso room: floor
    ox, oy = 500, 690
    def iso(x, yy, z=0):
        return (ox + (x - yy)*0.60, oy + (x + yy)*0.29 - z*0.85)
    floor = [iso(0,0), iso(520,0), iso(520,420), iso(0,420)]
    d.polygon(floor, fill=(212, 190, 160, 255), outline=(130, 112, 92, 255))
    # back walls
    wallh = 250
    wl = [iso(0,0), iso(0,420), iso(0,420,wallh), iso(0,0,wallh)]
    wr = [iso(0,0), iso(520,0), iso(520,0,wallh), iso(0,0,wallh)]
    d.polygon(wl, fill=(245, 236, 226, 255), outline=(150, 140, 130, 255))
    d.polygon(wr, fill=(226, 232, 242, 255), outline=(140, 150, 170, 255))
    # window on right wall
    win = [iso(150,0,120), iso(360,0,120), iso(360,0,210), iso(150,0,210)]
    d.polygon(win, fill=(150, 215, 250, 255), outline=(70, 95, 130, 255))
    # sofa box
    def box(cx, cy, w, dp, h, col_top, col_side):
        p = [iso(cx-w/2, cy-dp/2), iso(cx+w/2, cy-dp/2), iso(cx+w/2, cy+dp/2), iso(cx-w/2, cy+dp/2)]
        top = [iso(cx-w/2, cy-dp/2, h), iso(cx+w/2, cy-dp/2, h), iso(cx+w/2, cy+dp/2, h), iso(cx-w/2, cy+dp/2, h)]
        d.polygon([p[0], p[1], top[1], top[0]], fill=col_side)
        d.polygon([p[1], p[2], top[2], top[1]], fill=col_side)
        d.polygon(top, fill=col_top, outline=(90, 105, 130, 255))
    box(360, 140, 190, 75, 60, (112, 142, 214, 255), (78, 104, 172, 255))  # sofa
    box(130, 300, 120, 70, 48, (232, 180, 110, 255), (194, 142, 80, 255))  # table
    box(430, 330, 70, 70, 110, (100, 190, 150, 255), (70, 150, 115, 255))  # plant pot
    # PDF page card overlay right bottom
    px0, py0, px1, py1 = 520, 830, 900, 1335
    sh = Image.new("RGBA", (W, H), (0,0,0,0))
    ImageDraw.Draw(sh).rounded_rectangle([px0+10, py0+16, px1+10, py1+16], radius=18, fill=(0, 40, 80, 80))
    img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(20)))
    d = ImageDraw.Draw(img)
    rounded(d, (px0, py0, px1, py1), 18, fill=(255, 255, 255, 255), outline=(180, 205, 235, 255), width=3)
    d.text((px0+24, py0+22), "Chettriz Smart AI Floor Planner", font=font(22, True), fill=(24, 48, 100, 255))
    d.text((px0+24, py0+52), "Floor 1 of 2  •  PDF plan", font=font(17), fill=(104, 118, 144, 255))
    # mini plan on pdf
    mp = 0.19
    for (rx, ry, rw, rh, col, nm) in [(0,0,900,720,(243,231,214,255),"Living"),(900,0,560,560,(226,239,246,255),"Kitchen"),(900,560,560,680,(235,230,246,255),"Bedroom"),(0,720,900,520,(215,236,245,255),"Bath")]:
        bb = [px0+28+rx*mp, py0+105+ry*mp, px0+28+(rx+rw)*mp, py0+105+(ry+rh)*mp]
        d.rectangle(bb, fill=col, outline=(70, 84, 110, 255), width=3)
        text_center(d, (bb[0]+bb[2])/2, (bb[1]+bb[3])/2-8, nm, font(13, True), (50, 62, 88, 255))
    d.text((px0+24, py1-62), "Area 86.4 m²  •  4 rooms", font=font(17, True), fill=(50, 68, 110, 255))
    # feature pills
    feats = [("2D Plans", (59,107,255,255)), ("3D Render", (0,150,136,255)), ("PDF Export", (230,81,0,255)), ("100% Free", (123,77,255,255))]
    fx = x0
    for label, col in feats:
        tw = d.textlength(label, font=font(24, True))
        rounded(d, (fx, 1090, fx+tw+40, 1150), 26, fill=col)
        d.text((fx+20, 1104), label, font=font(24, True), fill=(255,255,255,255))
        fx += tw + 50
    # export rows
    rows = [("📄", "Save PDF — all floors", "Downloads/Chettriz Smart AI Floor Planner"), ("🖼", "Save plan PNG", "Pictures/Chettriz Smart AI Floor Planner"), ("🧊", "Export 3D model (.obj)", "Share with any 3D app"), ("📊", "Export CSV & project JSON", "Rooms, walls, openings, items")]
    ry = 1185
    for emoji, t1, t2 in rows:
        rounded(d, (x0, ry, x1, ry+96), 24, fill=(255,255,255,255), outline=(205, 226, 245, 255), width=3)
        rounded(d, (x0+20, ry+18, x0+80, ry+78), 18, fill=(230, 244, 255, 255))
        d.ellipse([x0+42, ry+40, x0+58, ry+56], fill=(24, 110, 170, 255))
        d.text((x0+102, ry+20), t1, font=font(25, True), fill=(25, 45, 82, 255))
        d.text((x0+102, ry+56), t2, font=font(19), fill=(100, 116, 142, 255))
        ry += 112
    d.text((72, 1802), "• 3D render  •  multi-page PDF  •  PNG  •  OBJ  •  CSV  •  JSON", font=font(24), fill=(180, 238, 255, 255))
    img.convert("RGB").save(os.path.join(SS, "04_3d_and_pdf_export.png"))

if __name__ == "__main__":
    screenshot_1()
    screenshot_2()
    screenshot_3()
    screenshot_4()
    print("screenshots generated", os.listdir(SS))
