import numpy as np, math, random, os, json
from PIL import Image

W = H = 32
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "out")
os.makedirs(OUT, exist_ok=True)


def C(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def new():
    return np.zeros((H, W, 4), np.uint8)


def px(img, x, y, c):
    x = int(math.floor(x + 0.5)); y = int(math.floor(y + 0.5))
    if 0 <= x < W and 0 <= y < H:
        img[y, x] = c


def rect(img, x0, y0, x1, y1, c):
    for y in range(int(round(y0)), int(round(y1)) + 1):
        for x in range(int(round(x0)), int(round(x1)) + 1):
            px(img, x, y, c)


def ellipse(img, cx, cy, rx, ry, c, cond=None):
    for y in range(H):
        for x in range(W):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
                if cond is None or cond(x, y):
                    img[y, x] = c


def line(img, x0, y0, x1, y1, c, w=1):
    n = int(max(abs(x1 - x0), abs(y1 - y0))) * 2 + 1
    for i in range(n + 1):
        t = i / n
        x = x0 + (x1 - x0) * t; y = y0 + (y1 - y0) * t
        for dx in range(w):
            px(img, x + dx, y, c)


def outline(img, c):
    a = img[:, :, 3] > 0
    out = img.copy()
    for y in range(H):
        for x in range(W):
            if not a[y, x]:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    xx, yy = x + dx, y + dy
                    if 0 <= xx < W and 0 <= yy < H and a[yy, xx]:
                        out[y, x] = c
                        break
    return out


def shadow(img, cx, cy, rx, ry=1.3, alpha=70):
    for y in range(H):
        for x in range(W):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0 and img[y, x, 3] == 0:
                img[y, x] = (20, 14, 28, alpha)
    return img


def walk_params(i, n=6, stride=2.5):
    t = 2 * math.pi * i / n
    s, c = math.sin(t), math.cos(t)
    near = round(stride * s)
    lift_near = 1 if c > 0.5 else 0
    lift_far = 1 if c < -0.5 else 0
    bob = 1 if abs(s) > 0.7 else 0
    return t, s, c, near, -near, lift_near, lift_far, bob


def leg(img, hx, hy, dx, lift, col, boot, foot_y=28, w=2, toe=True):
    fx = hx + dx
    fy = foot_y - lift
    line(img, hx, hy, fx, fy, col, w)
    rect(img, fx, fy - 1, fx + w - 1, fy, boot)
    if toe:
        px(img, fx + w, fy, boot)


# ───────────────────────── QUIDAM ─────────────────────────
Q = dict(skin=C('e2a97c'), skin_s=C('b97a52'), hair=C('5b3a24'), hair_h=C('7d5232'),
         tunic=C('3f6f8e'), tunic_s=C('2b4f68'), tunic_h=C('5c8fb0'), belt=C('6b4a2b'),
         buckle=C('ecc35a'), pants=C('51463c'), pants_s=C('3a3129'), boot=C('2f2420'),
         bag=C('8d5c33'), bag_s=C('6a4224'), eye=C('1b1322'), ol=C('1b1322'))


def quidam(kind, i):
    img = new(); q = Q
    if kind == 'walk':
        t, s, c, nd, fd, ln, lf, bob = walk_params(i, stride=3)
        arm = round(2.5 * s)
        blink = False
    else:
        bob = [0, 0, 1, 1][i]; nd, fd, ln, lf, arm = 1, -1, 0, 0, 0
        blink = i == 3
    hy = 21 + bob
    # far side
    leg(img, 16, hy, fd, lf, q['pants_s'], q['boot'])
    line(img, 15, 14 + bob, 15 + arm, 19 + bob, q['tunic_s'], 2)
    px(img, 15 + arm, 20 + bob, q['skin_s']); px(img, 16 + arm, 20 + bob, q['skin_s'])
    # satchel
    rect(img, 10, 17 + bob, 13, 20 + bob, q['bag']); rect(img, 10, 20 + bob, 13, 20 + bob, q['bag_s'])
    px(img, 11, 18 + bob, q['buckle'])
    # near leg
    leg(img, 16, hy, nd, ln, q['pants'], q['boot'])
    # torso
    rect(img, 13, 13 + bob, 19, 21 + bob, q['tunic'])
    rect(img, 13, 13 + bob, 14, 21 + bob, q['tunic_s'])
    rect(img, 18, 14 + bob, 18, 17 + bob, q['tunic_h'])
    rect(img, 13, 19 + bob, 19, 19 + bob, q['belt']); px(img, 18, 19 + bob, q['buckle'])
    line(img, 18, 13 + bob, 14, 18 + bob, q['belt'])
    # neck + head
    rect(img, 16, 12 + bob, 17, 13 + bob, q['skin_s'])
    ellipse(img, 16.5, 8.5 + bob, 4.1, 4.1, q['skin'])
    px(img, 21, 9 + bob, q['skin'])  # nose
    # hair: top and back
    ellipse(img, 16.5, 8.5 + bob, 4.1, 4.1, q['hair'], cond=lambda x, y: y <= 6 + bob or x <= 14 or (x == 15 and y <= 9 + bob))
    rect(img, 13, 5 + bob, 13, 11 + bob, q['hair'])
    px(img, 16, 5 + bob, q['hair_h']); px(img, 17, 5 + bob, q['hair_h']); px(img, 18, 6 + bob, q['hair_h'])
    px(img, 19, 8 + bob, q['skin_s'] if blink else q['eye'])
    if not blink: px(img, 19, 7 + bob, q['hair'])
    px(img, 19, 11 + bob, q['skin_s'])  # mouth hint
    px(img, 16, 9 + bob, q['skin_s'])   # ear
    # near arm
    line(img, 15, 14 + bob, 15 - arm, 19 + bob, q['tunic_s'], 1)
    line(img, 16, 14 + bob, 16 - arm, 19 + bob, q['tunic_h'], 2)
    px(img, 17, 14 + bob, q['tunic_h'])
    rect(img, 16 - arm, 20 + bob, 17 - arm, 20 + bob, q['skin'])
    img = outline(img, q['ol'])
    return shadow(img, 16.5, 30, 6)


# ───────────────────────── PYROPHORE ─────────────────────────
P = dict(rock=C('3a2f3f'), rock_s=C('241c29'), rock_h=C('54465a'), lava=C('ff7a1a'), lava_h=C('ffc23a'),
         eye=C('fff4a8'), f1=C('fff09a'), f2=C('ffb92e'), f3=C('ff6a1c'), f4=C('d2311c'), f5=C('7e1a24'),
         ol=C('140b12'))


def flame(img, x0, x1, ybase, heights, lean, rng):
    for x in range(x0, x1 + 1):
        h = heights[x - x0]
        for k in range(h):
            f = k / max(h, 1)
            col = P['f1'] if f < 0.3 else P['f2'] if f < 0.55 else P['f3'] if f < 0.8 else P['f4']
            xs = x + round(lean * (k / 7.0) ** 1.3)
            px(img, xs, ybase - k, col)


def pyrophore(kind, i):
    img = new(); p = P
    rng = random.Random(hash((kind, i)) & 0xffff)
    if kind == 'walk':
        t, s, c, nd, fd, ln, lf, bob = walk_params(i, stride=3)
        arm = round(2 * s); lean = -2
        pulse = i % 2
    else:
        bob = [0, 0, 1, 1][i]; nd, fd, ln, lf, arm = 1, -1, 0, 0, 0; lean = [0, -1, 0, 1][i]
        pulse = i in (1, 2)
    lava = p['lava_h'] if pulse else p['lava']
    hy = 21 + bob
    # flame crown (behind head)
    base = [3, 5, 7, 8, 9, 8, 6, 4]
    jit = [[0, 1, -1, 0, 1, -1, 0, 1], [1, -1, 0, 1, 0, 1, -1, 0], [-1, 0, 1, -1, 1, 0, 1, -1],
           [0, 1, 1, 0, -1, 1, 0, 0], [1, 0, -1, 1, 0, -1, 1, 0], [-1, 1, 0, 0, 1, 1, -1, 1]][i % 6]
    hts = [max(1, b + j) for b, j in zip(base, jit)]
    flame(img, 13, 20, 6 + bob, hts, lean, rng)
    # far leg + far arm
    leg(img, 16, hy, fd, lf, p['rock_s'], p['rock_s'])
    line(img, 15, 14 + bob, 14 + arm, 19 + bob, p['rock_s'], 3)
    rect(img, 14 + arm, 20 + bob, 15 + arm, 21 + bob, p['lava'])
    leg(img, 16, hy, nd, ln, p['rock'], p['rock_s'])
    px(img, 17 + round(nd * 0.5), 25 + bob, lava)
    # torso (broad, rocky)
    rect(img, 12, 13 + bob, 20, 21 + bob, p['rock'])
    rect(img, 12, 13 + bob, 13, 21 + bob, p['rock_s'])
    rect(img, 19, 14 + bob, 19, 16 + bob, p['rock_h'])
    px(img, 12, 13 + bob, (0, 0, 0, 0)); px(img, 20, 13 + bob, (0, 0, 0, 0))
    # lava cracks
    for (x, y) in [(16, 14), (17, 15), (17, 16), (16, 17), (18, 18), (15, 19), (16, 20), (14, 16)]:
        px(img, x, y + bob, lava)
    px(img, 17, 16 + bob, p['f1'] if pulse else p['lava_h'])
    # head: rocky skull
    ellipse(img, 16.5, 9 + bob, 3.8, 3.6, p['rock'])
    ellipse(img, 16.5, 9 + bob, 3.8, 3.6, p['rock_s'], cond=lambda x, y: x <= 14)
    px(img, 18, 7 + bob, p['rock_h'])
    rect(img, 18, 9 + bob, 20, 9 + bob, p['eye'])
    px(img, 21, 10 + bob, p['rock'])
    px(img, 19, 11 + bob, lava); px(img, 20, 11 + bob, lava)  # glowing mouth
    # near arm, molten fist
    line(img, 17, 14 + bob, 17 - arm, 19 + bob, p['rock'], 3)
    px(img, 18 - arm, 14 + bob, p['rock_h'])
    rect(img, 17 - arm, 20 + bob, 19 - arm, 21 + bob, lava)
    px(img, 18 - arm, 20 + bob, p['f1'])
    img = outline(img, p['ol'])
    # embers (no outline)
    for k in range(3):
        ex = 12 + (k * 5 + i * 3) % 10 + (lean if kind == 'walk' else 0)
        ey = 4 - ((i * 2 + k * 3) % 5) + bob
        if 0 <= ey < H and img[ey, ex, 3] == 0:
            img[ey, ex] = p['f2'] if (i + k) % 2 else p['f1']
    return shadow(img, 16.5, 30, 6.5)


# ───────────────────────── PLANTAGENÊT ─────────────────────────
L = dict(bark=C('7a5432'), bark_s=C('553820'), bark_h=C('9c7045'), face=C('c49a62'), face_s=C('a07a48'),
         leaf=C('4fae46'), leaf_s=C('2f7a35'), leaf_h=C('86d65e'), leaf_d=C('1f5a2c'), moss=C('6aa83c'),
         petal=C('f07aa8'), petal_s=C('c24f7f'), pollen=C('ffe066'), eye=C('241608'), ol=C('1a1408'))


def leafblob(img, cx, cy, rx, ry):
    ellipse(img, cx, cy, rx, ry, L['leaf'])
    ellipse(img, cx, cy, rx, ry, L['leaf_s'], cond=lambda x, y: y >= cy + ry * 0.35 or x <= cx - rx * 0.55)
    px(img, cx + rx * 0.3, cy - ry * 0.45, L['leaf_h'])


def plantagenet(kind, i):
    img = new(); l = L
    if kind == 'walk':
        t, s, c, nd, fd, ln, lf, bob = walk_params(i, stride=2)
        arm = round(1.5 * s); sway = -1 if abs(s) > 0.5 else 0
        sway2 = round(math.sin(t * 2))
    else:
        bob = [0, 0, 1, 1][i]; nd, fd, ln, lf, arm = 1, -1, 0, 0, 0
        sway = [0, 1, 0, -1][i]; sway2 = [0, 0, 1, 0][i]
    hy = 21 + bob
    # far root-leg, far branch-arm
    leg(img, 16, hy, fd, lf, l['bark_s'], l['bark_s'], toe=False)
    px(img, 15 + fd, 28 - lf, l['bark_s'])
    line(img, 14, 15 + bob, 12 + arm, 19 + bob, l['bark_s'])
    leafblob(img, 11 + arm + sway, 20 + bob, 1.6, 1.3)
    # near root-leg (splayed root toes)
    leg(img, 16, hy, nd, ln, l['bark'], l['bark_s'], toe=False)
    px(img, 15 + nd, 28 - ln, l['bark_s']); px(img, 18 + nd, 28 - ln, l['bark_s'])
    # trunk torso
    rect(img, 13, 13 + bob, 19, 22 + bob, l['bark'])
    rect(img, 13, 13 + bob, 14, 22 + bob, l['bark_s'])
    for y in (15, 18, 21):
        px(img, 16, y + bob, l['bark_s']); px(img, 17, y + 1 + bob, l['bark_s'])
    rect(img, 18, 14 + bob, 18, 20 + bob, l['bark_h'])
    px(img, 15, 13 + bob, l['moss']); px(img, 16, 13 + bob, l['moss']); px(img, 13, 17 + bob, l['moss'])
    # leaf crown behind face
    leafblob(img, 13 + sway, 6 + bob, 4, 3.5)
    leafblob(img, 17.5 + sway, 4.5 + bob + sway2 * 0, 4, 3.2)
    leafblob(img, 12 + sway, 10 + bob, 3, 3)
    # wooden face
    ellipse(img, 17, 10 + bob, 3.6, 3.6, l['face'])
    ellipse(img, 17, 10 + bob, 3.6, 3.6, l['face_s'], cond=lambda x, y: x <= 14 or y >= 13 + bob)
    px(img, 19, 9 + bob, l['eye']); px(img, 19, 10 + bob, l['eye'])
    px(img, 20, 12 + bob, l['face_s'])
    # front leaves over forehead
    leafblob(img, 16 + sway, 6.5 + bob, 3.2, 1.8)
    # flower
    fx, fy = 19 + sway, 2 + bob + sway2
    for (dx, dy) in ((0, -1), (-1, 0), (1, 0), (0, 1)):
        px(img, fx + dx, fy + dy, l['petal'])
    px(img, fx + 1, fy + 1, l['petal_s'])
    px(img, fx, fy, l['pollen'])
    # near branch-arm
    line(img, 17, 15 + bob, 18 - arm, 19 + bob, l['bark'], 2)
    leafblob(img, 19 - arm + sway, 20.5 + bob, 1.8, 1.4)
    img = outline(img, l['ol'])
    # drifting leaf in idle
    if kind == 'idle':
        lx, ly = 24 + [0, 1, 2, 1][i], 14 + i * 2
        px(img, lx, ly, l['leaf']); px(img, lx + 1, ly, l['leaf_s'])
    return shadow(img, 16.5, 30, 6)


# ───────────────────────── ONDIN ─────────────────────────
O = dict(w=C('3bb4e6', 235), w_s=C('1f78b4', 240), w_h=C('9be6ff', 245), foam=C('e8fbff'), deep=C('15508a'),
         eye=C('0b2240'), ol=C('0e3a66'), bub=C('bff1ff', 200))


def ondin(kind, i):
    img = new(); o = O
    if kind == 'walk':
        n = 6; t = 2 * math.pi * i / n
        fy = -3 + round(math.sin(t) * 1)
        trail = 1.0; tilt = 1; wave_ph = t
    else:
        n = 4; t = 2 * math.pi * i / n
        fy = [-2, -3, -4, -3][i]
        trail = 0.45; tilt = 0; wave_ph = t
    cx, cy = 16.5 + tilt, 11 + fy
    # tail segments (behind body)
    for k in range(10):
        r = 3.6 - k * 0.32
        if r < 0.6: break
        tx = cx - 0.5 - k * trail - (k * 0.15 if kind == 'walk' else 0) + math.sin(wave_ph + k * 0.9) * (0.4 + k * 0.12)
        ty = cy + 4 + k * (1.3 - (0.5 if kind == 'walk' else 0))
        ellipse(img, tx, ty, r, r * 0.9, o['w'])
        ellipse(img, tx, ty, r, r * 0.9, o['w_s'], cond=lambda x, y, tx=tx, ty=ty, r=r: y >= ty + r * 0.3)
    # tail fin tip
    k = 9
    tx = cx - 0.5 - k * trail + math.sin(wave_ph + k * 0.9) * 1.4
    ty = cy + 4 + k * (1.3 - (0.5 if kind == 'walk' else 0))
    line(img, tx, ty, tx - 2, ty - 2 + round(math.sin(wave_ph)), o['w_h'])
    line(img, tx, ty, tx - 2, ty + 1, o['w_s'])
    # head/body
    ellipse(img, cx, cy, 5.2, 5.0, o['w'])
    ellipse(img, cx, cy, 5.2, 5.0, o['w_s'], cond=lambda x, y: (x - cx) + (y - cy) * 0.6 < -3.5 or y >= cy + 3.5)
    # wave crest "hair" curling back
    for k in range(5):
        px(img, cx - 2 - k, cy - 4 + k * 0.4 + (math.sin(wave_ph + k) * 0.6), o['w_h'])
    px(img, cx - 7, cy - 1 + round(math.sin(wave_ph)), o['w_h'])
    # highlights
    px(img, cx + 1, cy - 3, o['foam']); px(img, cx + 2, cy - 3, o['w_h']); px(img, cx + 3, cy - 2, o['w_h'])
    # eyes
    blink = kind == 'idle' and i == 2
    for ex in (cx + 1.5, cx + 3.5):
        if blink:
            px(img, ex, cy + 0.5, o['eye'])
        else:
            px(img, ex, cy, o['eye']); px(img, ex, cy + 1, o['eye'])
    px(img, cx + 1.5, cy - 0.5, o['foam']) if not blink else None
    px(img, cx + 2.5, cy + 2.5, o['w_s'])  # mouth
    # little fin-arms
    fa = round(math.sin(t * (2 if kind == 'walk' else 1)))
    line(img, cx - 1, cy + 4, cx - 3, cy + 6 + fa, o['w_h'])
    line(img, cx + 3, cy + 4, cx + 5, cy + 5 - fa, o['w_h'])
    img = outline(img, o['ol'])
    # bubbles / droplets
    if kind == 'walk':
        for k in range(3):
            bx = cx - 6 - ((i + k * 2) % 6) * 1.5
            by = cy + 2 - ((i * 1 + k * 3) % 6)
            px(img, bx, by, o['bub'])
    else:
        bx, by = cx + 6, cy - 2 - i * 2
        if by >= 0:
            px(img, bx, by, o['bub'])
    # shadow shrinks with height
    rx = 5 - (-fy) * 0.4
    return shadow(img, 16, 30, rx, 1.2, 50)


# ───────────────────────── MENHIR ─────────────────────────
M = dict(st=C('8e939c'), st_s=C('62666f'), st_d=C('474a52'), st_h=C('b6bbc3'), moss=C('6b9a3e'), moss_h=C('95c25a'),
         r1=C('2f8fb8'), r2=C('5fd6ff'), r3=C('c4f4ff'), dust=C('c9b99a', 200), ol=C('17171d'))


def menhir(kind, i):
    img = new(); m = M
    if kind == 'walk':
        t = 2 * math.pi * i / 6; s, c = math.sin(t), math.cos(t)
        nd = round(2 * s); fd = -nd
        ln = 1 if c > 0.5 else 0; lf = 1 if c < -0.5 else 0
        bob = 2 if abs(s) > 0.7 else 0
        arm = round(1.5 * s)
        glow = [m['r1'], m['r2'], m['r3'], m['r2'], m['r1'], m['r2']][i]
        blink = False
        stomp = abs(s) > 0.7
    else:
        bob = [0, 0, 1, 0][i]; nd, fd, ln, lf, arm = 2, -2, 0, 0, 0
        glow = [m['r1'], m['r2'], m['r3'], m['r2']][i]
        blink = i == 3; stomp = False
    # stubby legs
    def slab(x, dx, lift, col):
        rect(img, x + dx, 24 + bob // 2 - lift, x + dx + 2, 28 - lift, col)
        rect(img, x + dx, 28 - lift, x + dx + 3, 28 - lift, m['st_d'])
    slab(14, fd, lf, m['st_d'])
    # far arm boulder
    rect(img, 10 + arm, 16 + bob, 11 + arm, 18 + bob, m['st_d'])
    ellipse(img, 10.5 + arm, 20.5 + bob, 1.8, 1.8, m['st_d'])
    slab(14, nd, ln, m['st_s'])
    # standing stone body (tall, tapered top)
    top = 2 + bob
    for y in range(top, 25 + bob):
        inset = 2 if y == top else 1 if y <= top + 1 else 0
        x0 = 11 + inset; x1 = 21 - inset - (1 if y < top + 6 else 0)
        rect(img, x0, y, x1, y, m['st'])
        rect(img, x0, y, x0 + 1, y, m['st_s'])
        if y > top + 2: px(img, x1, y, m['st_s'])
    for (x, y) in [(18, 4), (19, 5), (13, 9), (14, 15), (19, 19), (13, 22)]:
        px(img, x, y + bob, m['st_h'] if x > 15 else m['st_d'])
    line(img, 15, 18 + bob, 13, 21 + bob, m['st_d'])  # crack
    # moss cap
    for x in range(13, 20):
        px(img, x, top, m['moss'])
        if x % 2: px(img, x, top + 1, m['moss'])
    px(img, 15, top, m['moss_h']); px(img, 18, top, m['moss_h']); px(img, 13, top + 2, m['moss'])
    # eyes (glowing slits, facing right)
    if not blink:
        rect(img, 17, 8 + bob, 18, 8 + bob, m['r3']); px(img, 20, 8 + bob, m['r3'])
    else:
        rect(img, 17, 8 + bob, 18, 8 + bob, m['st_d']); px(img, 20, 8 + bob, m['st_d'])
    # runes
    rune = [(16, 12), (16, 13), (16, 14), (17, 13), (18, 12), (18, 14), (16, 17), (17, 16), (18, 17), (17, 18), (17, 19)]
    for (x, y) in rune:
        px(img, x, y + bob, glow)
    # near arm boulder
    rect(img, 19 - arm, 15 + bob, 20 - arm, 18 + bob, m['st_s'])
    ellipse(img, 20 - arm, 20.5 + bob, 2.2, 2.0, m['st'])
    px(img, 20 - arm, 19.5 + bob, m['st_h'])
    ellipse(img, 20 - arm, 20.5 + bob, 2.2, 2.0, m['st_s'], cond=lambda x, y: y >= 22 + bob)
    img = outline(img, m['ol'])
    if stomp:
        side = 14 + max(nd, fd)
        for (dx, dy) in ((-2, 0), (-3, -1), (5, 0), (6, -1), (-1, -1), (4, -1)):
            x, y = side + dx, 29 + dy
            if 0 <= x < W and img[y, x, 3] == 0:
                img[y, x] = m['dust']
    return shadow(img, 16, 30, 7.5, 1.4, 85)


SPECIES = [
    ('quidam', 'Quidam', quidam, 170, 120),
    ('pyrophore', 'Pyrophore', pyrophore, 140, 110),
    ('plantagenet', 'Plantagenêt', plantagenet, 220, 130),
    ('ondin', 'Ondin', ondin, 200, 120),
    ('menhir', 'Menhir', menhir, 240, 170),
]
FRAMES = {'idle': 4, 'walk': 6}

if __name__ == '__main__':
    meta = {"frame_size": [32, 32], "rows": {"idle": 0, "walk": 1}, "species": {}}
    for key, name, fn, idle_ms, walk_ms in SPECIES:
        sheet = Image.new('RGBA', (32 * 6, 64), (0, 0, 0, 0))
        frames = {}
        for row, kind in enumerate(('idle', 'walk')):
            frames[kind] = []
            for i in range(FRAMES[kind]):
                f = Image.fromarray(fn(kind, i), 'RGBA')
                frames[kind].append(f)
                sheet.paste(f, (i * 32, row * 32))
        sheet.save(f'{OUT}/{key}_sheet.png')
        sheet.resize((sheet.width * 4, sheet.height * 4), Image.NEAREST).save(f'{OUT}/{key}_sheet_x4.png')
        for kind in ('idle', 'walk'):
            ms = idle_ms if kind == 'idle' else walk_ms
            bg = (236, 230, 216, 255)
            imgs = []
            for f in frames[kind]:
                b = Image.new('RGBA', f.size, bg)
                b.alpha_composite(f)
                imgs.append(b.convert('RGB').resize((256, 256), Image.NEAREST))
            imgs[0].save(f'{OUT}/{key}_{kind}.gif', save_all=True, append_images=imgs[1:], duration=ms, loop=0, disposal=2)
        meta['species'][key] = {"name": name, "idle": {"frames": 4, "ms": idle_ms}, "walk": {"frames": 6, "ms": walk_ms}}
    json.dump(meta, open(f'{OUT}/sprites.json', 'w'), indent=2, ensure_ascii=False)

    # contact sheet for inspection
    rows = len(SPECIES) * 2
    cs = Image.new('RGBA', (6 * 32 * 6, rows * 32 * 6), (236, 230, 216, 255))
    for r, (key, *_rest) in enumerate(SPECIES):
        sh = Image.open(f'{OUT}/{key}_sheet.png').resize((192 * 6, 64 * 6), Image.NEAREST)
        cs.alpha_composite(sh, (0, r * 64 * 6))
    cs.save(f'{OUT}/_contact.png')
    print('ok')
