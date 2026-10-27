"""Pixel-art interior of L'Auberge du Carrefour.
Outputs (in ./inn/): background.png, props/*.png, fire.png (6 frames), layout.json
Native resolution 384x216; species sprites are 32x32 with feet at (16,30).
"""
import numpy as np, math, random, os, json
from PIL import Image, ImageDraw

W, H = 384, 216
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'inn')
os.makedirs(os.path.join(OUT, 'props'), exist_ok=True)
rng = random.Random(7)


def C(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


INK = C('140c0a')
PAL = dict(
    beam=C('3a2418'), beam_m=C('573522'), beam_l=C('77492e'), beam_d=C('24150e'),
    pl=[C('3e3f2f'), C('45473a'), C('383929'), C('4b4c3c')],
    pl_side=[C('2f3024'), C('35362a'), C('2a2b20')],
    wain=[C('4e3122'), C('583826'), C('462c1f')], wain_line=C('2a190f'), wain_rail=C('6a432b'),
    st=[C('6f6a64'), C('7b756e'), C('65605a'), C('847d74')], st_m=C('34302d'), st_h=C('9c958a'), st_s=C('4f4b46'),
    fl=[C('5c4130'), C('664835'), C('553b2b'), C('6d4d38')], fl_m=C('2c1e16'), fl_h=C('80593f'),
    win=C('ffe39a'), win_h=C('fff5d2'), win_s=C('e8b866'),
    bar=[C('6b4126'), C('7d4e2d'), C('5a3520'), C('8f5c36')], hoop=C('3a3533'), hoop_h=C('77716b'),
    tab_top=C('83532f'), tab_top2=C('76492a'), tab_line=C('5a361f'), tab_edge=C('4e2e1b'), tab_leg=C('3d2414'), tab_h=C('9c6a3e'),
    amber=C('d98a28'), amber_h=C('f6be55'), foam=C('f3eddc'), glass=C('b7a98f'),
    bread=C('d6a058'), bread_h=C('ecc27e'), bread_s=C('a8702f'), basket=C('9a733a'), basket_s=C('6e4f24'),
)
DIMS = [C('e9e4da'), C('c2412d'), C('4f8f3a'), C('8fc7e0'), C('6a4aa0'), C('8b8f99')]  # Salaria..Tesselle


def canvas(w, h):
    return np.zeros((h, w, 4), np.uint8)


def put(a, x, y, c):
    x = int(math.floor(x + .5)); y = int(math.floor(y + .5))
    if 0 <= y < a.shape[0] and 0 <= x < a.shape[1]:
        a[y, x] = c


def rect(a, x0, y0, x1, y1, c):
    x0, y0, x1, y1 = [int(round(v)) for v in (x0, y0, x1, y1)]
    x0 = max(0, x0); y0 = max(0, y0); x1 = min(a.shape[1] - 1, x1); y1 = min(a.shape[0] - 1, y1)
    if x1 >= x0 and y1 >= y0:
        a[y0:y1 + 1, x0:x1 + 1] = c


def ell(a, cx, cy, rx, ry, c, cond=None):
    for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
        for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
            if 0 <= y < a.shape[0] and 0 <= x < a.shape[1]:
                if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1 and (cond is None or cond(x, y)):
                    a[y, x] = c


def line(a, x0, y0, x1, y1, c):
    n = int(max(abs(x1 - x0), abs(y1 - y0))) * 2 + 1
    for i in range(n + 1):
        t = i / n
        put(a, x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, c)


def outline(a, c=INK):
    m = a[:, :, 3] > 0
    o = a.copy()
    nb = np.zeros_like(m)
    nb[1:, :] |= m[:-1, :]; nb[:-1, :] |= m[1:, :]; nb[:, 1:] |= m[:, :-1]; nb[:, :-1] |= m[:, 1:]
    o[nb & ~m] = c
    return o


def poly_mask(pts):
    im = Image.new('L', (W, H), 0)
    ImageDraw.Draw(im).polygon(pts, fill=255)
    return np.array(im) > 0


# ───────────────────────── geometry ─────────────────────────
BW_L, BW_R = 40, 344          # back wall left/right x
BW_T, BW_B = 10, 98           # back wall top/bottom y
SIDE_B = 152                  # side wall bottom at screen edge
FLOOR = [(BW_L, BW_B), (BW_R, BW_B), (W, SIDE_B), (W, H), (0, H), (0, SIDE_B)]

bg = canvas(W, H)

# ── back wall plaster
for y in range(BW_T, BW_B):
    for x in range(BW_L, BW_R):
        n = (hash((x // 2, y // 2)) % 100)
        bg[y, x] = PAL['pl'][0] if n < 55 else PAL['pl'][1] if n < 75 else PAL['pl'][2] if n < 93 else PAL['pl'][3]
# exposed stones in plaster
for _ in range(26):
    sx = rng.randint(BW_L + 6, BW_R - 8); sy = rng.randint(BW_T + 14, 66)
    if 146 < sx < 240: continue
    rx, ry = rng.choice([(3, 2), (4, 2), (3, 1.6)])
    ell(bg, sx, sy, rx + 1.5, ry + 1, PAL['pl'][2])
    ell(bg, sx, sy, rx + .5, ry, C('55513f'))
    put(bg, sx - 1, sy - ry + .4, C('6a6450'))

# ── wainscot (back)
WY = 72
for x in range(BW_L, BW_R):
    plank = (x - BW_L) // 7
    col = PAL['wain'][plank % 3]
    rect(bg, x, WY, x, BW_B - 1, col)
    if (x - BW_L) % 7 == 0:
        rect(bg, x, WY, x, BW_B - 1, PAL['wain_line'])
rect(bg, BW_L, WY - 2, BW_R - 1, WY - 1, PAL['wain_rail'])
rect(bg, BW_L, WY, BW_R - 1, WY, PAL['wain_line'])
rect(bg, BW_L, BW_B - 2, BW_R - 1, BW_B - 1, PAL['beam_d'])  # skirting shadow


# ── side walls (perspective)
def side_wall(left=True):
    for i in range(BW_L):
        x = i if left else W - 1 - i
        f = i / BW_L                    # 0 at screen edge, 1 at back corner
        top = BW_T * f
        bot = SIDE_B + (BW_B - SIDE_B) * f
        wy = top + (bot - top) * ((WY - BW_T) / (BW_B - BW_T))
        for y in range(int(top), int(bot) + 2):
            if y < wy:
                n = hash((x // 2, y // 2, 'side')) % 100
                bg[y, x] = PAL['pl_side'][0] if n < 60 else PAL['pl_side'][1] if n < 85 else PAL['pl_side'][2]
            else:
                bg[y, x] = PAL['wain'][2] if (i // 6) % 2 else PAL['wain'][0]
                if i % 6 == 0: bg[y, x] = PAL['wain_line']
        put(bg, x, wy - 1, PAL['wain_rail']); put(bg, x, wy - 2, PAL['wain_rail'])
        # side window
        if 9 <= i <= 29:
            h = bot - top
            y0 = top + h * 0.22; y1 = top + h * 0.48
            for y in range(int(y0), int(y1) + 1):
                edge = y in (int(y0), int(y1)) or i in (9, 29) or i == 19 or abs(y - (y0 + y1) / 2) < .6
                bg[y, x] = PAL['beam_m'] if edge else (PAL['win_h'] if (y - y0) < (y1 - y0) * 0.35 and i < 22 else PAL['win'])
            put(bg, x, y1 + 1, PAL['beam_l']); put(bg, x, y1 + 2, PAL['beam_d'])


side_wall(True); side_wall(False)

# ── floor flagstones
fmask = poly_mask(FLOOR)
y = BW_B
row = 0
while y < H:
    rh = 5 + (y - BW_B) // 22
    off = rng.randint(0, 14)
    x = -off
    while x < W:
        sw = int(rng.randint(10, 17) * (1 + (y - BW_B) / 160))
        col = rng.choice(PAL['fl'])
        for yy in range(y, min(H, y + rh)):
            for xx in range(max(0, x), min(W, x + sw)):
                if not fmask[yy, xx]: continue
                if yy == y + rh - 1 or xx == x + sw - 1:
                    bg[yy, xx] = PAL['fl_m']
                elif yy == y and xx < x + sw - 2:
                    bg[yy, xx] = PAL['fl_h']
                else:
                    bg[yy, xx] = col
                    if hash((xx, yy, 'f')) % 31 == 0: bg[yy, xx] = PAL['fl'][2]
        x += sw
    y += rh; row += 1
# shadow along base of walls
for x in range(W):
    for y in range(H):
        if fmask[y, x] and (y > 0 and not fmask[y - 1, x]):
            bg[y, x] = PAL['fl_m']
            if y + 1 < H: bg[y + 1, x] = tuple(int(v * .75) for v in bg[y + 1, x][:3]) + (255,)

# ── ceiling beams and posts
rect(bg, 0, 0, W - 1, BW_T - 1, PAL['beam_d'])
rect(bg, BW_L - 2, BW_T - 4, BW_R + 1, BW_T - 1, PAL['beam'])
rect(bg, BW_L - 2, BW_T - 4, BW_R + 1, BW_T - 4, PAL['beam_l'])
for k in range(0, BW_L + 4):  # rafters on slants
    put(bg, k, BW_T * k / BW_L - 1, PAL['beam_m']); put(bg, W - 1 - k, BW_T * k / BW_L - 1, PAL['beam_m'])
for px_ in (BW_L - 3, BW_R - 2, 122, 258):
    rect(bg, px_, BW_T - 4, px_ + 4, BW_B - 1, PAL['beam'])
    rect(bg, px_, BW_T - 4, px_, BW_B - 1, PAL['beam_l'])
    rect(bg, px_ + 4, BW_T - 4, px_ + 4, BW_B - 1, PAL['beam_d'])
# diagonal knee braces from posts
for px_, d in ((122, -1), (126, 1), (258, -1), (262, 1)):
    for k in range(10):
        put(bg, px_ + d * k, BW_T + 10 - k, PAL['beam_m']); put(bg, px_ + d * k, BW_T + 11 - k, PAL['beam_d'])

# ── six-dimension bunting
x0, x1 = BW_L + 4, BW_R - 4
pts = []
for x in range(x0, x1 + 1):
    t = (x - x0) / (x1 - x0)
    y_ = BW_T + 3 + 9 * 4 * t * (1 - t)
    pts.append((x, y_)); put(bg, x, y_, PAL['beam_d'])
k = 0
for x in range(x0 + 4, x1 - 4, 11):
    t = (x - x0) / (x1 - x0); y_ = BW_T + 3 + 9 * 4 * t * (1 - t)
    col = DIMS[k % 6]; k += 1
    if 150 < x < 232: continue
    shade = tuple(int(v * .78) for v in col[:3]) + (255,)
    for r in range(7):
        half = 3.5 - r * 0.5
        for dx in range(int(-half), int(half) + 1):
            put(bg, x + dx, y_ + 1 + r, shade if dx > 0 else col)

# ── back windows
def window(x, y, w=30, h=26):
    rect(bg, x - 1, y - 1, x + w, y + h, INK)
    rect(bg, x, y, x + w - 1, y + h - 1, PAL['beam_m'])
    for yy in range(y + 2, y + h - 2):
        for xx in range(x + 2, x + w - 2):
            bg[yy, xx] = PAL['win_h'] if (xx - x) + (yy - y) < 18 else PAL['win']
    rect(bg, x + w // 2 - 1, y + 2, x + w // 2, y + h - 3, PAL['beam_m'])
    rect(bg, x + 2, y + h // 2 - 1, x + w - 3, y + h // 2, PAL['beam_m'])
    rect(bg, x - 3, y + h, x + w + 2, y + h + 2, PAL['beam_l']); rect(bg, x - 3, y + h + 3, x + w + 2, y + h + 3, PAL['beam_d'])
    # bottles on sill
    for bx, col, hh in ((x + 3, C('3f6e4a'), 6), (x + 8, C('7a3a2a'), 4), (x + w - 6, C('c9c2b0'), 5)):
        rect(bg, bx, y + h - hh, bx + 2, y + h - 1, col); put(bg, bx + 1, y + h - hh - 1, col); put(bg, bx, y + h - hh + 1, PAL['win_h'])


window(64, 24); window(290, 24)

# ── wall shelves
def shelf(x, w, y):
    rect(bg, x, y, x + w, y + 2, PAL['beam_l']); rect(bg, x, y + 3, x + w, y + 3, PAL['beam_d'])
    for bx in (x + 3, x + w - 4):
        rect(bg, bx, y + 4, bx + 1, y + 8, PAL['beam'])


shelf(52, 52, 58); shelf(282, 52, 58)
for (x, col, h) in ((56, C('a07a4a'), 7), (62, C('8c5a3a'), 5), (69, C('6f8f9a'), 6), (86, C('b9b0a0'), 4), (93, C('a07a4a'), 7)):
    rect(bg, x, 58 - h, x + 4, 57, col); rect(bg, x, 58 - h, x + 4, 58 - h, PAL['beam_d']); put(bg, x + 1, 59 - h, C('d8cfbe'))
for (x, col, h) in ((286, C('3f6e4a'), 8), (291, C('7a2a3a'), 9), (297, C('c9c2b0'), 6), (310, C('8c5a3a'), 5), (318, C('a07a4a'), 8), (325, C('3f6e4a'), 6)):
    rect(bg, x, 58 - h, x + 2, 57, col); put(bg, x + 1, 57 - h, col); put(bg, x, 59 - h, PAL['win_h'])

# ── sconces on posts (glow added at runtime)
SCONCES = []
for px_ in (124, 260):
    cx, cy = px_ + 2, 42
    rect(bg, cx - 1, cy + 6, cx + 1, cy + 7, PAL['hoop'])
    rect(bg, cx - 3, cy - 4, cx + 3, cy + 5, INK)
    rect(bg, cx - 2, cy - 3, cx + 2, cy + 4, C('ffb347'))
    rect(bg, cx - 1, cy - 1, cx + 1, cy + 2, C('fff2b0'))
    rect(bg, cx - 3, cy - 6, cx + 3, cy - 5, PAL['hoop'])
    SCONCES.append([cx, cy])

# ── fireplace
FX0, FX1 = 150, 234
CH0, CH1 = 166, 218
def stones(x0, y0, x1, y1, bw=9, bh=5, seed=1):
    r = random.Random(seed)
    yy = y0; rowi = 0
    while yy <= y1:
        xx = x0 - (bw // 2 if rowi % 2 else 0)
        while xx <= x1:
            w_ = bw + r.randint(-2, 2)
            col = r.choice(PAL['st'])
            for y in range(yy, min(yy + bh, y1 + 1)):
                for x in range(max(xx, x0), min(xx + w_, x1 + 1)):
                    if y == yy + bh - 1 or x == xx + w_ - 1: bg[y, x] = PAL['st_m']
                    elif y == yy: bg[y, x] = PAL['st_h']
                    elif x == xx: bg[y, x] = PAL['st'][3]
                    else: bg[y, x] = col
            xx += w_
        yy += bh; rowi += 1


rect(bg, CH0 - 1, 0, CH1 + 1, 60, INK)
stones(CH0, 0, CH1, 60, seed=3)
rect(bg, CH0, 0, CH0 + 1, 60, PAL['st_s'])
rect(bg, FX0 - 1, 55, FX1 + 1, BW_B + 1, INK)
stones(FX0, 56, FX1, BW_B, bw=11, bh=6, seed=5)
rect(bg, FX0, 56, FX0 + 1, BW_B, PAL['st_s']); rect(bg, FX1 - 1, 56, FX1, BW_B, PAL['st_s'])
# mantel beam
rect(bg, FX0 - 5, 52, FX1 + 5, 57, INK)
rect(bg, FX0 - 4, 53, FX1 + 4, 56, PAL['beam_m']); rect(bg, FX0 - 4, 53, FX1 + 4, 53, PAL['beam_l']); rect(bg, FX0 - 4, 56, FX1 + 4, 56, PAL['beam_d'])
# firebox opening (arched)
OX0, OX1, OY0, OY1 = 170, 214, 68, BW_B
for y in range(OY0 - 2, OY1 + 1):
    for x in range(OX0 - 2, OX1 + 3):
        cx = (OX0 + OX1) / 2
        arch = OY0 + 6 - math.sqrt(max(0, 1 - ((x - cx) / ((OX1 - OX0) / 2 + 2)) ** 2)) * 8
        if y >= arch - 2:
            bg[y, x] = PAL['st_m'] if y < arch else (C('140a08') if y < OY1 - 6 else C('2a120a'))
for y in range(OY0, OY1):  # inner side bricks glow
    put(bg, OX0, y, C('3a1d12')); put(bg, OX1, y, C('3a1d12'))
# logs + embers
for (x0_, y0_, x1_, y1_) in ((176, 95, 206, 91), (180, 91, 210, 95)):
    for t in range(3):
        line(bg, x0_, y0_ - t, x1_, y1_ - t, [C('4a2a16'), C('6a3e20'), C('2a160c')][t])
for (x, y_) in ((184, 96), (190, 95), (199, 96), (203, 95), (194, 96)):
    put(bg, x, y_, C('ff8a2a'))
# tally board of nights on chimney
rect(bg, 178, 18, 206, 38, INK)
rect(bg, 179, 19, 205, 37, PAL['beam_m'])
rect(bg, 179, 19, 205, 19, PAL['beam_l'])
for gx in (182, 191):
    for k in range(4): rect(bg, gx + k * 2, 23, gx + k * 2, 30, C('e8dcc0'))
    line(bg, gx - 1, 29, gx + 7, 24, C('e8dcc0'))
for k in range(3): rect(bg, 200 + k * 2, 23, 200 + k * 2, 30, C('e8dcc0'))
rect(bg, 181, 33, 203, 34, PAL['beam_d'])
# mantel objects: kettle, jars, candle
ell(bg, 160, 48, 5, 4, C('8a8d92')); ell(bg, 160, 47, 4, 3, C('a9acb1'))
rect(bg, 159, 43, 161, 44, C('5d6064')); line(bg, 165, 47, 168, 45, C('8a8d92'))
for (x, col, h) in ((214, C('9c6a3e'), 7), (220, C('b07a45'), 9), (226, C('8c5a3a'), 6)):
    rect(bg, x - 1, 52 - h - 1, x + 4, 51, INK); rect(bg, x, 52 - h, x + 3, 51, col); rect(bg, x, 52 - h, x + 3, 52 - h, PAL['beam_d'])
rect(bg, 176, 46, 177, 51, C('efe6d0')); put(bg, 176, 45, C('ffd060'))
# hearth slab on floor
HEARTH = (144, BW_B, 240, 110)
for y in range(BW_B, 111):
    for x in range(144 - (y - BW_B) // 3, 241 + (y - BW_B) // 3):
        bg[y, x] = PAL['st_s'] if y == 110 else (PAL['st'][1] if ((x // 12) + (y // 6)) % 2 else PAL['st'][0])
        if (x - 144) % 12 == 0 or y in (BW_B + 5,): bg[y, x] = PAL['st_m']
for x in range(140, 245):
    put(bg, x, 111, INK)
# firewood stack + poker by hearth (background, against wall)
for k in range(4):
    for j in range(3 - k // 2):
        ell(bg, 142 + j * 5 + (k % 2) * 2, 94 - k * 3, 2.6, 1.6, C('6a3e20'))
        put(bg, 142 + j * 5 + (k % 2) * 2, 94 - k * 3, C('a26a3a'))
line(bg, 241, 96, 245, 74, C('4d4d52')); put(bg, 245, 73, C('8a8d92'))

# woven rug in front of the hearth, border in the six dimension colours
RUG = (150, 132, 234, 176)
for y in range(RUG[1], RUG[3] + 1):
    for x in range(RUG[0], RUG[2] + 1):
        e = min(x - RUG[0], RUG[2] - x, y - RUG[1], RUG[3] - y)
        if e == 0: col = C('3a1a14')
        elif e <= 3: col = DIMS[((x + y) // 4) % 6]
        elif e == 4: col = C('e8d6a8')
        else:
            d = abs((x - 192) / 42) + abs((y - 154) / 22)
            col = C('8e2a22') if (int(d * 6) % 2) else C('a63a2a')
            if abs(d - 0.5) < 0.04 or abs(d - 0.25) < 0.05: col = C('e2b45a')
        bg[y, x] = col
for x in range(RUG[0] + 2, RUG[2] - 1, 3):  # fringe
    put(bg, x, RUG[1] - 1, C('e8d6a8')); put(bg, x, RUG[3] + 1, C('e8d6a8'))
Image.fromarray(bg, 'RGBA').save(f'{OUT}/background.png')


# ───────────────────────── props ─────────────────────────
def barrel(w, h, lid=True):
    a = canvas(w + 2, h + 2)
    cx = (w + 1) / 2
    for y in range(3, h + 1):
        t = (y - 3) / max(1, h - 3)
        hw = (w / 2) * (0.86 + 0.14 * math.sin(math.pi * t))
        for x in range(w + 2):
            f = (x - cx) / hw
            if abs(f) <= 1:
                col = PAL['bar'][2] if f < -0.55 else PAL['bar'][0] if f < 0.05 else PAL['bar'][1] if f < 0.55 else PAL['bar'][3] if f < 0.75 else PAL['bar'][0]
                if int((x - cx) + 100) % 4 == 0: col = PAL['bar'][2]
                a[y, x] = col
    for hy in (int(h * 0.25), int(h * 0.78)):
        for y in (hy, hy + 1):
            for x in range(w + 2):
                if a[y, x, 3]:
                    a[y, x] = PAL['hoop_h'] if (y == hy and (x - cx) > 0) else PAL['hoop']
    if lid:
        ell(a, cx, 3.5, w / 2 * 0.86, 2.6, PAL['bar'][3])
        ell(a, cx, 3.5, w / 2 * 0.86 - 1.5, 1.6, PAL['bar'][1])
        line(a, cx - 3, 3, cx + 3, 4, PAL['bar'][0])
    return outline(a)


def mug(a, x, y):
    rect(a, x, y + 2, x + 3, y + 6, PAL['amber']); rect(a, x + 2, y + 3, x + 2, y + 5, PAL['amber_h'])
    rect(a, x - 1, y, x + 4, y + 1, PAL['foam']); put(a, x + 1, y - 1, PAL['foam']); put(a, x + 3, y - 1, PAL['foam'])
    put(a, x + 4, y + 3, PAL['glass']); put(a, x + 5, y + 4, PAL['glass']); put(a, x + 4, y + 5, PAL['glass'])
    rect(a, x, y + 7, x + 3, y + 7, PAL['glass'])


def table(w=84, top=16):
    a = canvas(w + 2, top + 16)
    rect(a, 1, 1, w, top, PAL['tab_top'])
    for yy in range(1, top + 1):
        if yy % 4 == 0: rect(a, 1, yy, w, yy, PAL['tab_line'])
        elif yy % 4 == 2: rect(a, 1, yy, w, yy, PAL['tab_top2'])
    rect(a, 1, 1, w, 1, PAL['tab_h'])
    rect(a, 1, top + 1, w, top + 4, PAL['tab_edge'])
    rect(a, 1, top + 1, w, top + 1, PAL['tab_line'])
    for lx in (3, w - 5, w // 2 - 1):
        rect(a, lx, top + 5, lx + 2, top + 13, PAL['tab_leg'])
    return a


def stool():
    a = canvas(14, 12)
    for lx, ly in ((3, 4), (10, 4), (6, 5)):
        rect(a, lx, ly, lx + 1, 10, PAL['tab_leg'])
    ell(a, 7, 3, 6, 2.4, PAL['tab_top']); ell(a, 7, 2.6, 4.5, 1.5, PAL['tab_h'])
    rect(a, 2, 4, 12, 5, PAL['tab_edge'])
    return outline(a)


props = []


def add(name, img, x, y, base, foot):
    """foot = collision rect (x0,y0,x1,y1) in scene coords"""
    Image.fromarray(img, 'RGBA').save(f'{OUT}/props/{name}.png')
    props.append(dict(name=name, x=x, y=y, base=base, foot=foot))


# barrels by the left wall
b1 = barrel(22, 28); add('barrel_a', b1, 50, 74, 103, [50, 96, 74, 104])
b2 = barrel(24, 24); add('barrel_b', b2, 74, 82, 107, [74, 100, 100, 108])
b3 = barrel(26, 30); add('barrel_c', b3, 246, 76, 107, [246, 99, 274, 108])
# sack of grain next to barrel_c
sack = canvas(16, 14)
ell(sack, 8, 8, 7, 5.5, C('b59a6a')); ell(sack, 8, 6, 5, 3.5, C('cbb283')); rect(sack, 6, 1, 10, 3, C('9a7f52')); put(sack, 8, 0, C('7a5a32'))
sack = outline(sack); add('sack', sack, 276, 94, 108, [277, 102, 291, 108])

# long tables with mugs, plate, candle
def dressed_table(seed, food):
    a = table()
    mug(a, 10, 2); mug(a, 26, 6); mug(a, 62, 3)
    if food:
        ell(a, 46, 9, 6, 2.6, C('cfc8b8')); ell(a, 46, 8.6, 4, 1.6, C('8a3a24')); put(a, 44, 8, C('c4612e')); put(a, 48, 9, C('6a2a1a'))
    else:
        ell(a, 46, 9, 4, 2, C('bfa77a')); rect(a, 43, 7, 49, 8, PAL['bread']); rect(a, 44, 7, 48, 7, PAL['bread_h'])
    rect(a, 74, 5, 75, 10, C('efe6d0')); put(a, 74, 4, C('ffd060')); put(a, 74, 3, C('fff2b0'))
    put(a, 36, 12, C('6f8f4a')); put(a, 37, 12, C('4f6f3a'))
    return outline(a)


T1 = dressed_table(1, True); add('table_left', T1, 52, 124, 152, [52, 127, 138, 154])
T2 = dressed_table(2, False); add('table_right', T2, 248, 124, 152, [248, 127, 334, 154])
STOOLS = [(60, 113), (82, 113), (112, 113), (256, 113), (290, 113), (316, 113),
          (66, 158), (98, 158), (124, 158), (262, 158), (284, 158), (318, 158)]
for i, (sx, sy) in enumerate(STOOLS):
    s = stool(); add(f'stool_{i}', s, sx, sy, sy + 11, [sx + 1, sy + 4, sx + 13, sy + 11])

# foreground: bread basket bottom-left, bread barrel bottom-right
bk = canvas(40, 26)
ell(bk, 20, 16, 18, 9, PAL['basket']);
for x in range(2, 39, 3):
    for y in range(9, 25):
        if bk[y, x, 3]: bk[y, x] = PAL['basket_s']
for (bx, by) in ((10, 10), (17, 8), (24, 9), (31, 11), (14, 13), (23, 13), (29, 14)):
    ell(bk, bx, by, 4, 2.6, PAL['bread']); ell(bk, bx - .5, by - .8, 2.5, 1.2, PAL['bread_h']); put(bk, bx + 1, by + 1, PAL['bread_s'])
bk = outline(bk); add('basket', bk, 4, 192, 216, [4, 202, 44, 216])
fb = barrel(30, 30, lid=False)
fb2 = canvas(32, 40); fb2[8:8 + fb.shape[0], 0:fb.shape[1]] = fb
for (bx, by, ang) in ((8, 7, 1), (14, 4, 0), (20, 6, -1), (24, 9, 0)):
    for k in range(9):
        put(fb2, bx + ang * k * .3, by + k - 2, PAL['bread'] if k % 3 else PAL['bread_s'])
        put(fb2, bx + 1 + ang * k * .3, by + k - 2, PAL['bread_h'])
fb2 = outline(fb2); add('bread_barrel', fb2, 346, 176, 216, [346, 206, 378, 216])

# ───────────────────────── fire frames ─────────────────────────
FW, FH = 44, 30
fire = canvas(FW * 6, FH)
for f in range(6):
    r = random.Random(100 + f)
    for x in range(FW):
        cx = FW / 2
        base = 22 * math.exp(-((x - cx) / 10.5) ** 2)
        tongue = 5 * math.sin(x * 0.7 + f * 1.05) + 3 * math.sin(x * 1.9 - f * 2.1)
        h = max(0, int(base + tongue * math.exp(-((x - cx) / 14) ** 2) + r.randint(-1, 1)))
        for k in range(h):
            fr = k / max(h, 1)
            core = abs(x - cx) < 6 - k * 0.2
            col = C('fff6c0') if (core and fr < .5) else C('ffd04a') if fr < .45 else C('ff8a24') if fr < .75 else C('d8401c') if fr < .92 else C('7a1c14')
            put(fire, f * FW + x, FH - 1 - k, col)
    for _ in range(3):  # sparks
        sx = r.randint(10, FW - 10); sy = r.randint(0, 6)
        put(fire, f * FW + sx, sy, C('ffd04a'))
Image.fromarray(fire, 'RGBA').save(f'{OUT}/fire.png')

layout = dict(
    size=[W, H], floor=FLOOR, hearth=[140, BW_B, 244, 113], fire=dict(x=170, y=68, w=FW, h=FH, frames=6),
    sconces=SCONCES, rug=list(RUG), windows=[[64, 24, 30, 26], [290, 24, 30, 26]], props=props,
    sprite=dict(w=32, h=32, foot=[16, 30]),
)
json.dump(layout, open(f'{OUT}/layout.json', 'w'), indent=1)

# composite preview
pv = Image.fromarray(bg, 'RGBA')
for p in sorted(props, key=lambda p: p['base']):
    pv.alpha_composite(Image.open(f'{OUT}/props/{p["name"]}.png'), (p['x'], p['y']))
pv.alpha_composite(Image.fromarray(fire[:, :FW], 'RGBA'), (170, 68))
pv.resize((W * 3, H * 3), Image.NEAREST).save(f'{HERE}/_inn_preview.png')
print('ok', len(props), 'props')
