import os, random
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "jjkawait")
TEX = os.path.join(ROOT, "textures", "entity")
ITEM = os.path.join(ROOT, "textures", "item")
os.makedirs(TEX, exist_ok=True)
os.makedirs(ITEM, exist_ok=True)

CURSES = {
    "mire_crawler":  (64, 32, (38, 52, 34),  (24, 34, 22),  (220, 50, 50),  "spots"),
    "hollow_husk":   (64, 64, (200, 194, 180), (40, 36, 40), (20, 20, 24),  "cracks"),
    "skitter_grub":  (64, 32, (190, 170, 80), (110, 92, 40), (30, 24, 10),  "bands"),
    "rot_hound":     (64, 32, (96, 28, 36),   (60, 14, 22),  (214, 208, 190), "patches"),
    "dread_stalker": (64, 32, (12, 10, 18),   (40, 20, 60),  (230, 120, 255), "veins"),
    "rotmaw_brute":  (64, 64, (98, 84, 106),  (60, 48, 70),  (140, 16, 32), "patches"),
    "fume_wretch":   (64, 32, (40, 120, 110), (24, 78, 72),  (240, 220, 60), "spots"),
}


def clamp(v):
    return max(0, min(255, v))


def make(cid, w, h, base, accent, eye, pattern):
    rnd = random.Random(cid)
    img = Image.new("RGBA", (w, h), base + (255,))
    px = img.load()
    for y in range(h):
        for x in range(w):
            n = rnd.randint(-14, 14)
            px[x, y] = (clamp(base[0] + n), clamp(base[1] + n), clamp(base[2] + n), 255)
    d = ImageDraw.Draw(img)
    if pattern == "spots":
        for _ in range(60):
            x, y, r = rnd.randrange(w), rnd.randrange(h), rnd.randint(1, 3)
            d.ellipse((x - r, y - r, x + r, y + r), fill=accent + (255,))
    elif pattern == "cracks":
        for _ in range(26):
            x, y = rnd.randrange(w), rnd.randrange(h)
            for _ in range(rnd.randint(3, 7)):
                nx, ny = x + rnd.randint(-2, 2), y + rnd.randint(0, 3)
                d.line((x, y, nx, ny), fill=accent + (255,))
                x, y = nx, ny
    elif pattern == "bands":
        for y in range(0, h, 4):
            d.line((0, y, w, y), fill=accent + (255,))
    elif pattern == "patches":
        for _ in range(34):
            x, y = rnd.randrange(w), rnd.randrange(h)
            d.rectangle((x, y, x + rnd.randint(2, 5), y + rnd.randint(2, 4)), fill=accent + (255,))
    elif pattern == "veins":
        for _ in range(30):
            x, y = rnd.randrange(w), rnd.randrange(h)
            for _ in range(rnd.randint(4, 9)):
                nx, ny = x + rnd.randint(-1, 1), y + rnd.randint(-2, 2)
                d.line((x, y, nx, ny), fill=accent + (255,))
                x, y = nx, ny
    for ex, ey in ((8, 8), (10, 8), (16, 8), (18, 8), (9, 12), (17, 12)):
        if ex < w and ey < h:
            d.point((ex, ey), fill=eye + (255,))
    img.save(os.path.join(TEX, cid + ".png"))


for cid, (w, h, b, a, e, p) in CURSES.items():
    make(cid, w, h, b, a, e, p)

t = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(t)
d.rectangle((3, 1, 13, 14), fill=(40, 22, 70, 255), outline=(18, 8, 34, 255))
d.rectangle((4, 2, 12, 13), fill=(58, 34, 98, 255))
d.line((3, 1, 3, 14), fill=(124, 77, 255, 255))
d.rectangle((13, 3, 13, 12), fill=(236, 228, 210, 255))
d.ellipse((6, 5, 10, 9), outline=(224, 176, 255, 255))
d.point((8, 7), fill=(255, 255, 255, 255))
d.line((6, 11, 10, 11), fill=(124, 77, 255, 255))
t.save(os.path.join(ITEM, "origin_tome.png"))
print("textures generated")
