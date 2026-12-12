"""
(Earlier hand-drawn icon; replaced in 0.1.2 by an image the owner made, art/icon.png.)
Draw the Lures icon: a two-high lure (post and head, frames on the head) on a grass patch under a sky, sound waves
ringing out from its head, and a few mobs (a pig and a creeper) stepping towards it. Minecraft-style isometric voxels;
all original pixel art.
Usage: uv run --with pillow python -I tools/draw_icon.py <out.png>   (writes <out>.png at 1024 px and <out>-512.png)
"""
import random
import sys
from PIL import Image, ImageDraw, ImageFilter, ImageChops

S = 12  # half the width of a voxel's top diamond (drawn at full size: no upscaling)
W = H = 1024
vox = {}  # (x, y, z) -> (r, g, b)

def rng(*k):
    return random.Random(hash(k) & 0xffffffff)

def cartoon(c, k=1.25):
    # More saturated and a touch brighter (cartoon look).
    m = sum(c) / 3
    return tuple(max(0, min(255, int(m + (v - m) * k + 10))) for v in c)

def fill(x0, y0, z0, x1, y1, z1, pal, noise=True):
    pal = [cartoon(c) for c in pal[:2]]  # two tones only: flatter, cleaner surfaces
    for x in range(x0, x1):
        for y in range(y0, y1):
            for z in range(z0, z1):
                vox[(x, y, z)] = (pal[0] if rng(x, y, z).random() < 0.8 else pal[1]) if noise else pal[0]

def paint(x, y, z, c):
    vox[(x, y, z)] = c

GRASS = [(96, 152, 60), (86, 140, 52), (106, 164, 68), (78, 128, 48)]
DIRT = [(134, 96, 67), (121, 85, 58), (145, 106, 75), (108, 76, 52)]
LOG = [(74, 54, 34), (66, 47, 29), (82, 60, 38)]
PLANK = [(122, 86, 52), (112, 78, 46), (131, 94, 58)]

# Ground: 3 px of dirt, grass on top; the lure stands at the centre.
fill(0, 0, 0, 44, 2, 44, DIRT)
fill(0, 2, 0, 44, 3, 44, GRASS)
G = 3
cx, cz = 26, 26  # lure (front, middle)

# Lure: a 4x4 post, 24 px, then an 8x8x8 head.
fill(cx - 2, G, cz - 2, cx + 2, G + 24, cz + 2, LOG)
fill(cx - 4, G + 24, cz - 4, cx + 4, G + 32, cz + 4, PLANK)
# Frames on the head's two visible faces (+x and +z): birch border, leather back, an item in each.
BIRCH, LEATHER = (216, 196, 146), (150, 92, 58)
def frame(face, item):
    for a in range(-3, 3):
        for b in range(1, 7):
            border = a in (-3, 2) or b in (1, 6)
            c = BIRCH if border else LEATHER
            if not border and item(a, b):
                c = item(a, b)
            if face == "x":
                paint(cx + 4, G + 24 + b, cz + a, c)
            else:
                paint(cx + a, G + 24 + b, cz + 4, c)
wheat = lambda a, b: (226, 190, 82) if (a + b) % 2 == 0 and b in (2, 3, 4) else ((120, 150, 50) if b == 5 and a == 0 else None)
gunpowder = lambda a, b: (110, 110, 110) if b in (3, 4) and a in (-1, 0, 1) and (a, b) != (1, 4) else ((70, 70, 70) if (a, b) == (0, 2) else None)
frame("x", wheat)
frame("z", gunpowder)

# Mobs behind the lure, turned to face it (their faces on the +x / +z sides, towards the viewer and the lure).
def creeper(x, z, face="x"):
    GREEN = [(74, 170, 64), (58, 148, 52), (92, 190, 80), (44, 120, 40)]
    if face == "z":  # stepping towards +z: front feet forward (one lifted), back feet behind
        fill(x, G + 1, z + 4, x + 2, G + 6, z + 7, GREEN)   # front left, lifted
        fill(x + 2, G, z + 3, x + 4, G + 6, z + 6, GREEN)   # front right
        fill(x, G, z - 2, x + 2, G + 6, z + 1, GREEN)       # back left
        fill(x + 2, G, z - 1, x + 4, G + 6, z + 2, GREEN)   # back right
    else:
        fill(x, G, z, x + 4, G + 6, z + 4, GREEN)
    fill(x, G + 6, z, x + 4, G + 18, z + 4, GREEN)       # body
    tilt = (lambda zz: (zz - (z - 2)) // 2) if face == "z" else (lambda zz: 0)
    pal = [cartoon(c) for c in GREEN[:2]]
    for xx in range(x - 2, x + 6):                        # head, tilted up towards the lure
        for zz in range(z - 2, z + 6):
            for yy in range(G + 18, G + 26):
                vox[(xx, yy + tilt(zz), zz)] = pal[0] if rng(xx, yy, zz).random() < 0.8 else pal[1]
    BLACK = (24, 24, 24)
    for (a, b) in [(-1, 4), (0, 4), (3, 4), (4, 4), (-1, 5), (0, 5), (3, 5), (4, 5), (1, 2), (2, 2), (1, 3), (2, 3),
                   (0, 1), (3, 1), (0, 0), (3, 0), (1, 1), (2, 1)]:
        if face == "x":
            paint(x + 6 - 1, G + 18 + 1 + b, z + a, BLACK)  # face on +x
        else:
            paint(x + a, G + 18 + 1 + b + tilt(z + 5), z + 6 - 1, BLACK)  # face on +z

def pig(x, z):
    PINK = [(240, 166, 168), (228, 150, 154), (246, 180, 180)]
    # Legs mid-stride towards +x: one front leg reaching forward and lifted, one back leg pushing off behind.
    fill(x + 7, G + 1, z, x + 9, G + 4, z + 2, PINK)        # front, lifted forward
    fill(x + 5, G, z + 6, x + 7, G + 3, z + 8, PINK)        # front
    fill(x + 1, G, z, x + 3, G + 3, z + 2, PINK)            # back
    fill(x - 1, G, z + 6, x + 1, G + 3, z + 8, PINK)        # back, pushing off
    fill(x, G + 3, z, x + 8, G + 9, z + 8, PINK)                 # body (facing +x: head at the +x end)
    tilt = lambda xx: (xx - (x + 8)) // 2                        # head tilted up towards the lure
    pal = [cartoon(c) for c in PINK[:2]]
    for xx in range(x + 8, x + 13):
        for zz in range(z + 1, z + 7):
            for yy in range(G + 5, G + 11):
                vox[(xx, yy + tilt(xx), zz)] = pal[0] if rng(xx, yy, zz).random() < 0.8 else pal[1]
    t = tilt(x + 12)
    for a in range(3, 5):
        for b in range(6, 8):
            paint(x + 13, G + b + t, z + a, (214, 120, 128))      # snout
    paint(x + 13, G + 6 + t, z + 3, (120, 60, 70)); paint(x + 13, G + 6 + t, z + 4, (120, 60, 70))
    for a in (1, 6):                                              # big round eyes, looking up
        o = 1 if a == 1 else -1
        for b in (8, 9):
            paint(x + 12, G + b + t, z + a, (24, 24, 24))
            paint(x + 12, G + b + t, z + a + o, (250, 250, 250))
        paint(x + 12, G + 9 + t, z + a, (250, 250, 250))          # catchlight

def sheep(x, z):
    WOOL = [(236, 236, 230), (222, 222, 216), (246, 246, 240)]
    GREY = [(150, 132, 120), (138, 120, 108)]
    for (a, c) in [(0, 0), (6, 0), (0, 6), (6, 6)]:
        fill(x + a, G, z + c, x + a + 2, G + 4, z + c + 2, GREY)
    fill(x - 1, G + 4, z - 1, x + 9, G + 11, z + 9, WOOL)         # fleece (facing +x: head at the +x end)
    fill(x + 9, G + 7, z + 1, x + 13, G + 13, z + 7, WOOL)
    fill(x + 13, G + 7, z + 2, x + 14, G + 12, z + 6, GREY)        # face
    for zz, o in ((2, 1), (5, -1)):                              # big round eyes
        for b in (9, 10):
            paint(x + 13, G + b, z + zz, (24, 24, 24))
            paint(x + 13, G + b, z + zz + o, (250, 250, 250))
        paint(x + 13, G + 10, z + zz, (250, 250, 250))

creeper(33, 9, "z")  # right, stepping towards the lure (+z)
pig(1, 20)           # left, stepping towards the lure (+x)

def render(only=None):
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    ox, oy = W // 2 + 8, 448
    def pt(x, y, z):
        return (ox + (x - z) * S, oy + (x + z) * S // 2 - y * S)
    shade = {"top": 1.0, "left": 0.8, "right": 0.64}
    for (x, y, z) in sorted(vox, key=lambda v: (v[0] + v[2], v[1])):
        if only is not None and only((x, y, z)) is False:
            continue
        c = vox[(x, y, z)]
        def f(k):
            return tuple(int(v * shade[k]) for v in c)
        if (x, y + 1, z) not in vox:
            d.polygon([pt(x, y + 1, z), pt(x + 1, y + 1, z), pt(x + 1, y + 1, z + 1), pt(x, y + 1, z + 1)], fill=f("top"))
        if (x, y, z + 1) not in vox:
            d.polygon([pt(x, y + 1, z + 1), pt(x + 1, y + 1, z + 1), pt(x + 1, y, z + 1), pt(x, y, z + 1)], fill=f("left"))
        if (x + 1, y, z) not in vox:
            d.polygon([pt(x + 1, y + 1, z), pt(x + 1, y + 1, z + 1), pt(x + 1, y, z + 1), pt(x + 1, y, z)], fill=f("right"))
    return img, pt

ground = lambda v: v[1] < G
ground_img, pt = render(lambda v: ground(v))
things_img, _ = render(lambda v: not ground(v))

INK = (34, 26, 22, 255)

def outlined(layer, width):
    # A bold dark outline round everything drawn on this layer (cartoon style).
    a = layer.split()[3].point(lambda v: 255 if v else 0)
    grown = a.filter(ImageFilter.MaxFilter(width * 2 + 1))
    out = Image.new("RGBA", layer.size, (0, 0, 0, 0))
    out.paste(Image.new("RGBA", layer.size, INK), (0, 0), grown)
    out.alpha_composite(layer)
    return out
# Sound waves: pixel arcs either side of the head, like a bell ringing.
waves = Image.new("RGBA", (W, H), (0, 0, 0, 0))
dw = ImageDraw.Draw(waves)
hx, hy = pt(cx, G + 28, cz)
for i, (r, a) in enumerate([(110, 255), (150, 200), (190, 140)]):
    box = [hx - r, hy - r, hx + r, hy + r]
    col = (255, 236, 120, a)
    ink = (34, 26, 22, a)
    # PIL grows an arc's width inwards from its box: widen the box for the outline so it shows on both edges.
    for grow, wdt, cc in ((5, 26, ink), (0, 16, col)):
        bx = [box[0] - grow, box[1] - grow, box[2] + grow, box[3] + grow]
        dw.arc(bx, 144, 216, fill=cc, width=wdt)
        dw.arc(bx, -36, 36, fill=cc, width=wdt)
sky = Image.new("RGBA", (W, H))
for yy in range(H):
    t = yy / H
    sky.paste((int(92 + 80 * t), int(156 + 60 * t), int(214 + 25 * t), 255), (0, yy, W, yy + 1))
sky.alpha_composite(outlined(ground_img, 6))
sky.alpha_composite(outlined(things_img, 7))
sky.alpha_composite(waves)
out = sky.convert("RGB")
out.save(sys.argv[1])  # 1024 px master
out.resize((512, 512), Image.LANCZOS).save(sys.argv[1].replace(".png", "-512.png"))
print("ok")
