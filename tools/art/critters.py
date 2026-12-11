"""Charge//Duel 非人形角色（像素小生物）產生器。
輸出：sprites/<id>.png  48x48 每格，7 列動作（Idle4 Charge4 Attack6 Defend4 Heal6 Hurt3 Dead4）→ 288x336
      portraits/<id>.png 同一隻放大 ×4 的待機動畫 4 格，每格 128x256 → 512x256
      preview.png / *.gif 預覽
"""
import math, os, sys
from PIL import Image

OUT_DIR = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.abspath(__file__))
F = 48
GROUND = 44
OUTL = (34, 22, 34, 255)
WHITE = (255, 255, 255, 255)
EYE = (30, 20, 40, 255)

def rgb(h, a=255):
    h = h.lstrip('#'); return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)
def mix(c, d, t):
    return tuple(int(c[i] + (d[i] - c[i]) * t) for i in range(3)) + (c[3],)

CHARS = {
    'hizuki':  dict(body=rgb('e0483c'), shade=rgb('a82c30'), light=rgb('ff8a66'), item='sword',  fx=rgb('ffb03a')),
    'yukirin': dict(body=rgb('8fb8e8'), shade=rgb('5a7fb8'), light=rgb('d4e8ff'), item='shield', fx=rgb('7fe0ff')),
    'wakaba':  dict(body=rgb('6cc46a'), shade=rgb('3e8a48'), light=rgb('b4ec8a'), item='staff',  fx=rgb('ff9ec8')),
}

class Canvas:
    def __init__(self):
        self.img = Image.new('RGBA', (F, F), (0, 0, 0, 0)); self.px = self.img.load()
    def p(self, x, y, c):
        x, y = int(round(x)), int(round(y))
        if 0 <= x < F and 0 <= y < F: self.px[x, y] = c
    def rect(self, x0, y0, x1, y1, c):
        for y in range(int(y0), int(y1) + 1):
            for x in range(int(x0), int(x1) + 1): self.p(x, y, c)
    def line(self, x0, y0, x1, y1, c, w=1):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
        for i in range(n + 1):
            t = i / max(n, 1); x = x0 + (x1 - x0) * t; y = y0 + (y1 - y0) * t
            for k in range(w): self.p(x + (k if abs(y1-y0) > abs(x1-x0) else 0), y + (0 if abs(y1-y0) > abs(x1-x0) else k), c)

def outline(img):
    px = img.load(); o = img.copy(); po = o.load()
    for y in range(F):
        for x in range(F):
            if px[x, y][3] == 0:
                for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
                    nx, ny = x+dx, y+dy
                    if 0 <= nx < F and 0 <= ny < F and px[nx, ny][3] > 0 and px[nx, ny] != OUTL and px[nx,ny][3]==255:
                        po[x, y] = OUTL; break
    return o

def draw_body(cv, ch, ox, oy, h, col, shade, light, eyes, lean=0):
    w = 22
    top = oy - h
    for row in range(h):
        y = top + row
        inset = 3 if row == 0 else 1 if row == 1 else 0
        if row == h - 1: inset = 1
        sx = int(lean * (h - row) / h)
        for x in range(ox + inset + sx, ox + w - inset + sx):
            c = col
            if x >= ox + w - 4 + sx or row >= h - 3: c = shade
            if row in (1, 2) and ox + 3 + sx <= x <= ox + 7 + sx: c = light
            cv.p(x, y, c)
    # 腳
    cv.rect(ox + 3, oy, ox + 7, oy + 1, shade); cv.rect(ox + 14, oy, ox + 18, oy + 1, shade)
    # 眼睛（面向右，偏右側）
    ex, ey = ox + 11 + lean // 2, top + max(4, h // 3)
    if eyes == 'open':
        for dx in (0, 6):
            cv.rect(ex + dx, ey, ex + dx + 1, ey + 3, EYE); cv.p(ex + dx, ey, WHITE)
        cv.p(ex - 1, ey + 5, mix(col, rgb('ff6080'), .6)); cv.p(ex + 8, ey + 5, mix(col, rgb('ff6080'), .6))
    elif eyes == 'hurt':   # > <
        for dx, s in ((0, 1), (6, -1)):
            b = ex + dx + (0 if s == 1 else 1)
            cv.p(b, ey, EYE); cv.p(b + s, ey + 1, EYE); cv.p(b, ey + 2, EYE)
    elif eyes == 'closed':
        for dx in (0, 6): cv.rect(ex + dx - 1, ey + 2, ex + dx + 2, ey + 2, EYE)
    elif eyes == 'x':
        for dx in (0, 6):
            for k in range(3): cv.p(ex+dx+k-1, ey+k, EYE); cv.p(ex+dx+1-k, ey+k, EYE)
    elif eyes == 'fierce':
        for dx in (0, 6):
            cv.rect(ex + dx, ey + 1, ex + dx + 1, ey + 3, EYE); cv.p(ex + dx, ey + 1, WHITE)
            cv.p(ex+dx-1+ (2 if dx else 0), ey - 1, EYE); cv.p(ex+dx + (0 if dx else 1), ey, EYE)
    return top

def draw_head_acc(cv, cid, ox, top, t, lean=0):
    x = ox + 9 + lean
    if cid == 'hizuki':   # 火焰呆毛
        f1, f2 = rgb('ffb03a'), rgb('ffe07a')
        flick = t % 2
        cv.rect(x, top - 3, x + 1, top - 1, f1); cv.rect(x + 3, top - 5 + flick, x + 4, top - 1, f1)
        cv.rect(x + 6, top - 3, x + 7, top - 1, f1); cv.p(x + 3, top - 2, f2); cv.p(x + 4, top - 3 + flick, f2)
    elif cid == 'yukirin':  # 小皇冠
        g, gem = rgb('f4d35e'), rgb('5ad1ff')
        cv.rect(x, top - 2, x + 7, top - 1, g)
        for dx in (0, 3, 4, 7): cv.p(x + dx, top - 3, g)
        cv.p(x + 3, top - 4, g); cv.p(x + 4, top - 4, g); cv.p(x + 3, top - 2, gem); cv.p(x + 4, top - 2, gem)
    elif cid == 'wakaba':   # 嫩芽 + 小花
        lf, lf2, fl, fc = rgb('4fae4a'), rgb('9be06a'), rgb('ff9ec8'), rgb('ffe07a')
        sway = (t % 4 in (1, 2))
        cv.rect(x + 3, top - 3, x + 3, top - 1, lf)
        cv.rect(x - 1 + sway, top - 5, x + 2 + sway, top - 4, lf2); cv.rect(x + 4 + sway, top - 6, x + 7 + sway, top - 5, lf)
        fx = x + 12
        cv.p(fx, top + 1, fl); cv.p(fx + 2, top + 1, fl); cv.p(fx + 1, top, fl); cv.p(fx + 1, top + 2, fl); cv.p(fx + 1, top + 1, fc)

def draw_item(cv, cid, hx, hy, ang, glow=False):
    """hx,hy=手的位置；ang=角度(度)，0 朝右、-90 朝上"""
    a = math.radians(ang); dx, dy = math.cos(a), math.sin(a)
    if cid == 'hizuki':
        blade, edge, hilt = rgb('d8dce8'), WHITE, rgb('f4c040')
        L = 16
        cv.line(hx - dx * 2, hy - dy * 2, hx, hy, rgb('7a4a2a'))
        cv.line(hx - dy * 2, hy + dx * 2, hx + dy * 2, hy - dx * 2, hilt)
        cv.line(hx + dx, hy + dy, hx + dx * L, hy + dy * L, blade, 2)
        cv.line(hx + dx * 2, hy + dy * 2, hx + dx * (L - 1), hy + dy * (L - 1), edge)
        if glow: cv.line(hx + dx * 3, hy + dy * 3, hx + dx * L, hy + dy * L, rgb('ff6a40'))
    elif cid == 'shield':
        pass
    elif cid == 'yukirin':
        face, rim, cross = (rgb('7fe0ff') if glow else rgb('3a6ad8')), rgb('e4ecf4'), (WHITE if glow else rgb('c8d4e4'))
        x0, y0 = int(hx - 2), int(hy - 8)
        cv.rect(x0, y0, x0 + 9, y0 + 13, rim)
        cv.rect(x0 + 1, y0 + 1, x0 + 8, y0 + 12, face)
        cv.rect(x0 + 4, y0 + 3, x0 + 5, y0 + 10, cross); cv.rect(x0 + 2, y0 + 5, x0 + 7, y0 + 6, cross)
        cv.rect(x0 + 2, y0 + 13, x0 + 7, y0 + 13, rim)
    elif cid == 'wakaba':
        wood, lf, lf2, fl = rgb('9a6a3a'), rgb('4fae4a'), rgb('9be06a'), rgb('ff9ec8')
        L = 18
        cv.line(hx - dx * 4, hy - dy * 4, hx + dx * L, hy + dy * L, wood)
        tx, ty = hx + dx * L, hy + dy * L
        cv.rect(tx - 3, ty - 1, tx - 1, ty, lf); cv.rect(tx + 1, ty - 2, tx + 3, ty - 1, lf2)
        cv.p(tx, ty - 2, fl); cv.p(tx, ty - 3, fl if glow else lf)
        if glow: cv.p(tx - 1, ty - 3, fl); cv.p(tx + 1, ty - 3, fl)

def sparkle(cv, x, y, c, big=False):
    cv.p(x, y, c); cv.p(x - 1, y, c); cv.p(x + 1, y, c); cv.p(x, y - 1, c); cv.p(x, y + 1, c)
    if big: cv.p(x - 2, y, c); cv.p(x + 2, y, c); cv.p(x, y - 2, c); cv.p(x, y + 2, c)

def frame(cid, action, i):
    ch = CHARS[cid]; cv = Canvas(); fx_cv = Canvas()
    col, shade, light = ch['body'], ch['shade'], ch['light']
    ox, oy = 11, GROUND - 2
    h, eyes, lean, dx = 16, 'open', 0, 0
    item_ang = {'hizuki': -60, 'yukirin': 0, 'wakaba': -80}[cid]
    hand = (ox + 21, oy - 6); glow = False
    def default_hand(): return (ox + dx + 21, oy - 6)

    if action == 'idle':
        h = [16, 16, 15, 15][i]
    elif action == 'charge':
        h = [15, 16, 16, 15][i]; eyes = 'fierce'
        col = mix(col, WHITE, [0, .15, .3, .2][i])
        r = [10, 14, 17, 19][i]; cxp, cyp = ox + 11, oy - 8
        for k in range(16):
            a = k * math.pi / 8 + i * .3
            if (k + i) % 2 == 0: fx_cv.p(cxp + math.cos(a) * r, cyp + math.sin(a) * r * .8, ch['fx'])
        for k in range(i + 1): sparkle(fx_cv, cxp - 12 + k * 7, oy - 22 - (k * 3 + i * 2) % 8, rgb('ffffff', 255))
        glow = i >= 2
    elif action == 'attack':
        dx = [0, -2, 3, 5, 3, 0][i]; lean = [0, -2, 3, 4, 2, 0][i]; eyes = 'fierce' if i in (1,2,3,4) else 'open'
        h = [16, 15, 16, 16, 16, 16][i]
        if cid == 'hizuki':
            item_ang = [-60, -120, -45, 20, 40, -60][i]
        elif cid == 'yukirin':
            item_ang = 0; hand_shift = [0, -3, 2, 6, 4, 0][i]
        else:
            item_ang = [-80, -110, -60, -10, 0, -80][i]
        if i in (2, 3):
            c = ch['fx'] if cid != 'hizuki' else rgb('ff5a3a')
            bx, by = ox + dx + 24, oy - 10
            for k in range(-6, 7):
                rr = 14 if i == 2 else 16
                a = math.radians(k * 9 - 20)
                fx_cv.p(bx + math.cos(a) * rr - 8, by + math.sin(a) * rr, c)
                if i == 3: fx_cv.p(bx + math.cos(a) * (rr - 1) - 8, by + math.sin(a) * (rr - 1), mix(c, WHITE, .5))
    elif action == 'defend':
        h = [16, 15, 15, 15][i]; eyes = 'fierce'; lean = [0, -1, -1, -1][i]
        if cid == 'hizuki': item_ang = [-60, -90, -95, -95][i]
        if cid == 'wakaba': item_ang = [-80, -95, -95, -95][i]
        glow = i >= 2
        if i >= 2:
            c = ch['fx'] if cid == 'yukirin' else rgb('bfe4ff')
            for k in range(-4, 5):
                if (k + i) % 2: fx_cv.p(ox + 30 + abs(k) // 2 * -1 + 2, oy - 10 + k * 2, c)
    elif action == 'heal':
        h = [16, 16, 15, 16, 16, 16][i]; eyes = 'closed' if i in (2, 3, 4) else 'open'
        item_ang = [-80, -95, -100, -100, -95, -80][i]; glow = 1 <= i <= 4
        g = rgb('8cff9a'); pk = rgb('ff9ec8')
        for k in range(3):
            yy = oy - 4 - ((i * 5 + k * 9) % 26)
            xx = ox + 2 + k * 9 + (i % 2)
            if i > 0:
                fx_cv.rect(xx, yy - 1, xx, yy + 1, g); fx_cv.rect(xx - 1, yy, xx + 1, yy, g)
        if cid == 'wakaba' and i > 0:
            for k in range(4):
                a = i * .9 + k * 1.6
                fx_cv.p(ox + 11 + math.cos(a) * 14, oy - 10 - k * 4 - i, pk)
        col = mix(col, rgb('b4ffb4'), [0, .1, .25, .3, .2, 0][i])
    elif action == 'hurt':
        dx = [-3, -2, 0][i]; lean = [-3, -1, 0][i]; eyes = 'hurt' if i < 2 else 'open'
        h = [14, 15, 16][i]
        if i == 0: col, shade, light = WHITE, rgb('dcdcdc'), WHITE
        item_ang = item_ang - [25, 10, 0][i]
        if i < 2:
            for k in range(3): fx_cv.p(ox + dx + 26 + k, oy - 18 + k * 3, rgb('ffffff')); fx_cv.p(ox + dx + 27 + k, oy - 18 + k * 3, rgb('ff5a5a'))
    elif action == 'dead':
        h = [15, 12, 9, 7][i]; eyes = 'hurt' if i == 0 else 'x'; lean = [-2, -1, 0, 0][i]
        g = rgb('8a8a9a'); t = [0, .3, .5, .6][i]
        col, shade, light = mix(col, g, t), mix(shade, g, t), mix(light, g, t)
        item_ang = [-40, 10, 0, 0][i]

    ox2 = ox + dx
    top = draw_body(cv, ch, ox2, oy, h, col, shade, light, eyes, lean)
    if action != 'dead' or i < 2: draw_head_acc(cv, cid, ox2, top, i, lean)
    hx, hy = ox2 + 21 + max(lean, 0), oy - h // 2
    if cid == 'yukirin':
        sx = hx + (hand_shift if action == 'attack' else (2 if action == 'defend' else 0))
        if action == 'dead': sx, hy = ox2 + 24, oy - 4 + [0, 2, 4, 6][i] // 2
        draw_item(cv, cid, sx, hy, 0, glow)
    elif action == 'dead' and i >= 2:
        draw_item(cv, cid, ox2 + 24, oy + 1, 0)
    else:
        draw_item(cv, cid, hx, hy, item_ang, glow)
    # 手（小圓點）
    if not (action == 'dead' and i >= 2): cv.rect(hx - 1, hy - 1, hx, hy, shade)
    img = outline(cv.img)
    img = Image.alpha_composite(img, fx_cv.img)
    return img

ACTIONS = [('idle', 4), ('charge', 4), ('attack', 6), ('defend', 4), ('heal', 6), ('hurt', 3), ('dead', 4)]

def build(cid):
    sheet = Image.new('RGBA', (F * 6, F * 7), (0, 0, 0, 0))
    frames = {}
    for r, (a, n) in enumerate(ACTIONS):
        frames[a] = []
        for i in range(n):
            f = frame(cid, a, i); frames[a].append(f); sheet.paste(f, (i * F, r * F))
    return sheet, frames

def portrait(frames):
    """立繪：同一隻放大 ×4 的待機動畫，4 格橫排，每格 128x256（置中）→ 512x256"""
    S = 4
    box = None
    for f in frames['idle']:
        b = f.getbbox()
        box = b if box is None else (min(box[0], b[0]), min(box[1], b[1]), max(box[2], b[2]), max(box[3], b[3]))
    bw, bh = (box[2] - box[0]) * S, (box[3] - box[1]) * S
    strip = Image.new('RGBA', (128 * 4, 256), (0, 0, 0, 0))
    for i, f in enumerate(frames['idle']):
        big = f.crop(box).resize((bw, bh), Image.NEAREST)
        strip.paste(big, (i * 128 + (128 - bw) // 2, (256 - bh) // 2 + 20), big)
    return strip

if __name__ == '__main__':
    os.makedirs(os.path.join(OUT_DIR, 'sprites'), exist_ok=True)
    os.makedirs(os.path.join(OUT_DIR, 'portraits'), exist_ok=True)
    os.makedirs(os.path.join(OUT_DIR, 'gif'), exist_ok=True)
    allf = {}
    for cid in CHARS:
        sheet, frames = build(cid); allf[cid] = frames
        sheet.save(os.path.join(OUT_DIR, 'sprites', cid + '.png'))
        portrait(frames).save(os.path.join(OUT_DIR, 'portraits', cid + '.png'))
    # 預覽：三隻每個動作做成 GIF（×4 放大，深色底）
    bg = (40, 36, 56, 255)
    for a, n in ACTIONS:
        gif = []
        for i in range(max(n, 1)):
            canvas = Image.new('RGBA', (F * 3 * 4, F * 4), bg)
            for k, cid in enumerate(CHARS):
                f = allf[cid][a][i].resize((F * 4, F * 4), Image.NEAREST)
                canvas.alpha_composite(f, (k * F * 4, 0))
            gif.append(canvas.convert('RGB'))
        gif[0].save(os.path.join(OUT_DIR, 'gif', a + '.gif'), save_all=True, append_images=gif[1:], duration=160 if a != 'dead' else 250, loop=0)
    # 靜態總覽圖
    prev = Image.new('RGBA', (F * 6 * 3 * 2 + 40, F * 7 * 2), bg)
    for k, cid in enumerate(CHARS):
        s, _ = build(cid)
        prev.alpha_composite(s.resize((F * 12, F * 14), Image.NEAREST), (k * (F * 12 + 20), 0))
    prev.convert('RGB').save(os.path.join(OUT_DIR, 'preview.png'))
    print('done')
