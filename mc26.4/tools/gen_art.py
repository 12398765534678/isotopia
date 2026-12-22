#!/usr/bin/env python3
"""Isotopia doku + ses üreticisi (tamamen orijinal, prosedürel / el çizimi ASCII piksel sanatı).

Çalıştır:  python3 tools/gen_art.py   (proje kökünden; Pillow, numpy ve ffmpeg gerekir)
"""
import math
import os
import random
import subprocess
import tempfile
import wave

import numpy as np
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "isotopia")
TEX = os.path.join(ROOT, "textures")
rng = random.Random(1945)


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def save(img, *path):
    p = os.path.join(TEX, *path)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    img.save(p)


def from_grid(rows, palette, size=16):
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row.ljust(size, ".")[:size]):
            if ch != ".":
                img.putpixel((x, y), palette[ch])
    return img


def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c[:3]) + (c[3],)


def trefoil_mask(n, ss=8):
    """n x n piksellik radyasyon işareti maskesi (True = siyah). Standart ☢: göbek + iki kanat yukarıda, biri aşağıda.
    Her piksel ss x ss alt örnekle ölçülür, %45'ten fazlası kaplıysa siyah sayılır (keskin ama dengeli piksel art)."""
    mask = [[False] * n for _ in range(n)]
    c = n / 2
    for py in range(n):
        for px in range(n):
            hit = 0
            for sy in range(ss):
                for sx in range(ss):
                    x = (px + (sx + 0.5) / ss - c) / c
                    y = (py + (sy + 0.5) / ss - c) / c
                    r = math.hypot(x, y)
                    ang = (math.degrees(math.atan2(y, x)) + 90) % 360
                    if r < 0.2 or (0.32 < r < 0.98 and ((ang - 30) % 120) < 60):
                        hit += 1
            mask[py][px] = hit / (ss * ss) > 0.45
    return mask


# Küçük boyutlarda hesaplanan şekil okunmuyor: 9x9 ve 7x7 elle tasarlandı (K = siyah).
TREFOIL_PIXELS = {
    9: [
        ".K.....K.",
        "KKK...KKK",
        "KKKK.KKKK",
        "KK.....KK",
        "....K....",
        ".........",
        "....K....",
        "...KKK...",
        "..KKKKK..",
    ],
    "7x8": [
        "K.....K",
        "KK...KK",
        "KKK.KKK",
        "...K...",
        ".......",
        "...K...",
        "..KKK..",
        ".KKKKK.",
    ],
}


def stamp_trefoil(img, x0, y0, n, fg, bg):
    rows = [[ch == "K" for ch in r] for r in TREFOIL_PIXELS[n]] if n in TREFOIL_PIXELS else trefoil_mask(n)
    for j, row in enumerate(rows):
        for i, black in enumerate(row):
            img.putpixel((x0 + i, y0 + j), fg if black else bg)


# ------------------------------------------------------------------ palettes
U = {  # uranyum: floresan sarı-yeşil
    "o": hexc("1E2A10"), "d": hexc("3F6B1C"), "m": hexc("6FB52B"), "h": hexc("A8E84A"), "w": hexc("E4FF8A"),
}
PU = {  # plütonyum: bozunma ısısıyla kızıl-turuncu
    "o": hexc("2A0C07"), "d": hexc("7A2410"), "m": hexc("C9471E"), "h": hexc("F2843A"), "w": hexc("FFD08A"),
}
PB = {  # kurşun: soğuk mavi-gri
    "o": hexc("23262E"), "d": hexc("454B59"), "m": hexc("697185"), "h": hexc("929AAF"), "w": hexc("C4CADB"),
}

# ------------------------------------------------------------------ items
INGOT = [
    "................",
    "................",
    "................",
    "..........oooo..",
    "........oohhwho.",
    "......oohhhhhmo.",
    "....oohhhwhhmdo.",
    "..oohhhhhhhmddo.",
    ".ohhwhhhhhmddo..",
    ".ommmmmmmmddo...",
    ".ommmmmmmddo....",
    ".odddddddddo....",
    "..ooooooooo.....",
    "................",
    "................",
    "................",
]
RAW = [
    "................",
    "................",
    "......ooo.......",
    ".....ohhmo.oo...",
    "....ohwhmmohmo..",
    "...ohhmmmmmmmo..",
    "...ohmmmmmmdmo..",
    "..ohmmmdmmmmdo..",
    "..ommmmmmhmddo..",
    "..ommdmmmmdddo..",
    "...ommmmmdddo...",
    "...oommdddddo...",
    ".....ooddddo....",
    ".......oooo.....",
    "................",
    "................",
]
save(from_grid(INGOT, U), "item", "uranium_ingot.png")
save(from_grid(RAW, U), "item", "raw_uranium.png")
save(from_grid(INGOT, PB), "item", "lead_ingot.png")
save(from_grid(INGOT, PU), "item", "plutonium_ingot.png")
save(from_grid([  # ham plütonyum: daha yoğun, köşeli parça
    "................",
    "................",
    "................",
    "......oooo......",
    ".....ohhwmo.....",
    "....ohmmmmmo....",
    "...ohmmhmmmdo...",
    "...ohmmmmmddo...",
    "..ohmmmmmmmddo..",
    "..ommdmmmhmddo..",
    "..ommmmmmmdddo..",
    "...ommmmmdddo...",
    "....oodddddo....",
    "......ooooo.....",
    "................",
    "................",
], PU), "item", "raw_plutonium.png")

HANDBOOK = {
    "o": hexc("1A1408"), "c": hexc("2F3640"), "C": hexc("454E5C"), "p": hexc("EFE6CF"), "P": hexc("C9BFA3"),
    "y": hexc("F2C41A"), "k": hexc("151515"), "r": hexc("8C2A1E"),
}
save(from_grid([
    "................",
    "..ooooooooooo...",
    ".oCCCCCCCCCCCo..",
    ".oCcccccccccCop.",
    ".oCcyyyyyyycCop.",
    ".oCcykyyykycCop.",
    ".oCcyykkkyycCop.",
    ".oCcyyykyyycCop.",
    ".oCcyykykyycCop.",
    ".oCcyyyyyyycCop.",
    ".oCcccccccccCop.",
    ".oCcccccccccCop.",
    ".orrrrrrrrrrrop.",
    ".oCCCCCCCCCCCoP.",
    "..ooooooooooooP.",
    "................",
], HANDBOOK), "item", "handbook.png")
_hb_path = os.path.join(TEX, "item", "handbook.png")
_hb = Image.open(_hb_path).convert("RGBA")
stamp_trefoil(_hb, 3, 3, 9, hexc("151515"), hexc("F2C41A"))  # kapak: düzgün ☢
_hb.save(_hb_path)
save(from_grid(RAW, PB), "item", "raw_lead.png")

GEIGER = {
    "o": hexc("2A2112"), "Y": hexc("E3B23C"), "y": hexc("B9862A"), "c": hexc("F2EBD0"), "k": hexc("1A1A1A"),
    "r": hexc("D23B2B"), "g": hexc("5DE04A"), "p": hexc("7C8088"), "P": hexc("4C5058"),
}
save(from_grid([
    "................",
    "...........oo...",
    "..........o..o..",
    ".........o....o.",
    ".ooooooooo....o.",
    ".oYYYYYYYYo...o.",
    ".oYccccccYo...o.",
    ".oYckcccrYo..oPo",
    ".oYcckcccYo..oPo",
    ".oYcccccccYo.oPo",
    ".oYYYYYYYYYo.opo",
    ".oYgYYYYYkYo.opo",
    ".oyyyyyyyyyo.opo",
    ".oyyyyyyyyyo..o.",
    "..oooooooooo....",
    "................",
], GEIGER), "item", "geiger_counter.png")

PRUSSIAN = {
    "o": hexc("141A2E"), "L": hexc("8A8F99"), "l": hexc("5C616B"), "g": hexc("C9E3F0", 200), "B": hexc("1F3F9E"),
    "b": hexc("3E66D6"), "w": hexc("EDEDED"), "t": hexc("C8C8C8"),
}
save(from_grid([
    "................",
    ".....oooooo.....",
    ".....oLLLLo.....",
    ".....olllll.....",
    "....oggggggo....",
    "...ogBBBBBBgo...",
    "...ogBbBBBBgo...",
    "...ogBBBBbBgo...",
    "...ogwwwwwwgo...",
    "...ogwtwttwgo...",
    "...ogwwwwwwgo...",
    "...ogBBbBBBgo...",
    "...ogBBBBBBgo...",
    "....oggggggo....",
    ".....oooooo.....",
    "................",
], PRUSSIAN), "item", "prussian_blue.png")

ARMOR = dict(PB)
ARMOR["y"] = hexc("F2C41A")
ARMOR["k"] = hexc("1B1B1B")
save(from_grid([
    "................",
    "................",
    "................",
    "....oooooooo....",
    "...ohhwhhhhho...",
    "..ohhmmmmmmmho..",
    "..ohmmmyymmmdo..",
    "..ohmmmmmmmmdo..",
    "..ommooooooddo..",
    "..omo......odo..",
    "..omo......odo..",
    "..ooo......ooo..",
    "................",
], ARMOR), "item", "lead_helmet.png")
save(from_grid([
    "................",
    "..ooo......ooo..",
    ".ohhoo....oohdo.",
    ".ohmmhooooomddo.",
    ".ohmmmhhhhmmddo.",
    ".ooommmmmmmdooo.",
    "...ohmmyymmdo...",
    "...ohmykkymdo...",
    "...ohmyyyymdo...",
    "...ohmmmmmmdo...",
    "...ohmmmmmmdo...",
    "...ommmmmmmdo...",
    "...oddddddddo...",
    "...oooooooooo...",
    "................",
    "................",
], ARMOR), "item", "lead_chestplate.png")
save(from_grid([
    "................",
    "................",
    "...oooooooooo...",
    "...ohhhyyhhdo...",
    "...ommmmmmmdo...",
    "...ommmoommdo...",
    "...ohmo..ohdo...",
    "...ohmo..ohdo...",
    "...ohmo..ohdo...",
    "...ohmo..ohdo...",
    "...ommo..omdo...",
    "...ommo..omdo...",
    "...oooo..oooo...",
    "................",
    "................",
    "................",
], ARMOR), "item", "lead_leggings.png")
save(from_grid([
    "................",
    "................",
    "................",
    "................",
    "................",
    "...ooo....ooo...",
    "...oho....oho...",
    "...ohmo...ohmo..",
    "...ohmo...ohmo..",
    "..ohmmo..ohmmo..",
    ".ohhmmo.ohhmmo..",
    ".ommmdo.ommmdo..",
    ".oyyddo.oyyddo..",
    ".oooooo.oooooo..",
    "................",
    "................",
], ARMOR), "item", "lead_boots.png")

# ------------------------------------------------------------------ blocks


def noise_tile(base, spread, seed):
    r = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            f = 1.0 + r.uniform(-spread, spread)
            img.putpixel((x, y), shade(base, f))
    return img


def metal_block(base, seed, accent=None):
    img = noise_tile(base, 0.05, seed)
    for i in range(16):
        img.putpixel((i, 0), shade(base, 1.35))
        img.putpixel((0, i), shade(base, 1.25))
        img.putpixel((i, 15), shade(base, 0.55))
        img.putpixel((15, i), shade(base, 0.65))
    for i in range(2, 14):  # iç levha çerçevesi
        img.putpixel((i, 2), shade(base, 0.8))
        img.putpixel((2, i), shade(base, 0.8))
        img.putpixel((i, 13), shade(base, 1.15))
        img.putpixel((13, i), shade(base, 1.15))
    for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14)]:  # perçinler
        img.putpixel((x, y), shade(base, 1.5))
    if accent:
        for (x, y) in accent:
            img.putpixel((x, y), shade(base, 1.45))
    return img


save(metal_block(hexc("5FA82A"), 7, accent=[(7, 6), (8, 6), (6, 7), (9, 7), (7, 9), (8, 9), (5, 9), (10, 9)]),
     "block", "uranium_block.png")
save(metal_block(hexc("646B7C"), 11), "block", "lead_block.png")
save(metal_block(hexc("C24A1E"), 13, accent=[(7, 7), (8, 7), (7, 8), (8, 8), (6, 6), (9, 9), (6, 9), (9, 6)]),
     "block", "plutonium_block.png")


def overlay(specks, palette):
    return from_grid(specks, palette)


URANIUM_SPECKS = [
    "................",
    "..hm............",
    ".hwmd.......dm..",
    "..md.......mhwd.",
    "...........dmd..",
    "......mh........",
    ".....mwhd.......",
    "......dd....hm..",
    "...........mwd..",
    "..dm........d...",
    ".mhwd...........",
    "..dmd.....mhm...",
    "..........dwhd..",
    "....hm.....dd...",
    "...mwd..........",
    "....d...........",
]
LEAD_SPECKS = [
    "................",
    "...hm.......mh..",
    "..mwhd.....mwhd.",
    "..dmmd.....dmd..",
    "...dd...........",
    "........hmm.....",
    ".......mwhmd....",
    ".......dmmdd....",
    "..hm.....dd.....",
    ".mwhd........m..",
    ".dmmd.......mhd.",
    "..dd........dd..",
    "......hm........",
    ".....mwhd...hm..",
    ".....ddmd..mwd..",
    "................",
]
save(overlay(URANIUM_SPECKS, U), "block", "uranium_ore_overlay.png")
save(overlay(URANIUM_SPECKS, U), "block", "deepslate_uranium_ore_overlay.png")
save(overlay(LEAD_SPECKS, PB), "block", "lead_ore_overlay.png")
PLUTONIUM_SPECKS = [
    "................",
    "...........hm...",
    "..mh......mwhd..",
    ".mwhd......dd...",
    "..dd............",
    ".......mhm......",
    "......mwwhd.....",
    ".......dhd......",
    "........d.......",
    ".hm.........mh..",
    "mwd........mwhd.",
    ".d..........dd..",
    ".....mh.........",
    "....mwhd....hm..",
    ".....dd....mwd..",
    "............d...",
]
save(overlay(PLUTONIUM_SPECKS, PU), "block", "deepslate_plutonium_ore_overlay.png")
save(overlay(LEAD_SPECKS, PB), "block", "deepslate_lead_ore_overlay.png")

# RTG: koyu kurşun gövde, dikey soğutma kanatçıkları, sarı tehlike plakası
CASE = hexc("3B3F47")


def rtg_side(active):
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            fin = x % 3 == 0
            c = shade(CASE, 1.25 if fin else 0.85)
            if y in (0, 15):
                c = shade(CASE, 0.6)
            img.putpixel((x, y), c)
    # tehlike plakası 9x9 (3..11, 1..9) + koyu çerçeve
    Y, K = hexc("F2C41A"), hexc("151515")
    for i in range(2, 13):
        for j in range(0, 11):
            img.putpixel((i, j), shade(CASE, 0.45))
    stamp_trefoil(img, 3, 1, 9, K, Y)
    if active:
        G = hexc("B6FF5A")
        for y in range(11, 14):
            for x in range(16):
                if x % 3 != 0:
                    img.putpixel((x, y), shade(G, 0.75 + 0.1 * (y - 11)))
        for x in range(1, 15):
            if x % 3 != 0:
                img.putpixel((x, 1), shade(G, 0.65))
    return img


save(rtg_side(False), "block", "rtg_side.png")
save(rtg_side(True), "block", "rtg_side_active.png")

top = noise_tile(shade(CASE, 0.95), 0.04, 3)
cx = cy = 7.5
for y in range(16):
    for x in range(16):
        r = math.hypot(x - cx, y - cy)
        if 4.5 < r < 6.0:
            top.putpixel((x, y), shade(CASE, 1.35))
        elif r <= 4.5:
            top.putpixel((x, y), shade(CASE, 0.7))
        if r < 1.6:
            top.putpixel((x, y), hexc("F2C41A"))
for (x, y) in [(1, 1), (14, 1), (1, 14), (14, 14)]:
    top.putpixel((x, y), shade(CASE, 1.6))
save(top, "block", "rtg_top.png")
save(noise_tile(shade(CASE, 0.75), 0.05, 5), "block", "rtg_bottom.png")

# ------------------------------------------------------------------ armor equipment (64x32 humanoid UV)


def box_faces(u, v, w, h, dd):
    """Minecraft kutu UV yerleşimi -> yüz adı: (x0, y0, w, h)."""
    return {
        "top": (u + dd, v, w, dd), "bottom": (u + dd + w, v, w, dd),
        "right": (u, v + dd, dd, h), "front": (u + dd, v + dd, w, h),
        "left": (u + dd + w, v + dd, dd, h), "back": (u + 2 * dd + w, v + dd, w, h),
    }


def paint(img, rect, rows=None, seed=0, base=hexc("646B7C")):
    x0, y0, w, h = rect
    r = random.Random(seed)
    for y in range(h):
        if rows is not None and y not in rows:
            continue
        for x in range(w):
            f = 1.0 + r.uniform(-0.06, 0.06)
            if y == 0 or (rows is not None and y == min(rows)):
                f += 0.25
            if y == h - 1 or (rows is not None and y == max(rows)):
                f -= 0.3
            if x == 0 or x == w - 1:
                f -= 0.12
            img.putpixel((x0 + x, y0 + y), shade(base, f))


layer1 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
head = box_faces(0, 0, 8, 8, 8)
for face in ["top", "right", "left", "back"]:
    paint(layer1, head[face], seed=1)
fx, fy, _, _ = head["front"]
paint(layer1, (fx, fy, 8, 3), seed=2)  # alın
for y in range(3, 7):  # yanaklıklar
    layer1.putpixel((fx, fy + y), shade(hexc("646B7C"), 0.8))
    layer1.putpixel((fx + 7, fy + y), shade(hexc("646B7C"), 0.8))
layer1.putpixel((fx + 3, fy + 1), hexc("F2C41A"))
layer1.putpixel((fx + 4, fy + 1), hexc("F2C41A"))

body = box_faces(16, 16, 8, 12, 4)
for face in ["top", "front", "back", "left", "right"]:
    paint(layer1, body[face], seed=3)
bx, by, _, _ = body["front"]
for (x, y) in [(3, 3), (4, 3), (2, 4), (5, 4), (3, 5), (4, 5)]:
    layer1.putpixel((bx + x, by + y), hexc("F2C41A"))
for (x, y) in [(3, 4), (4, 4)]:
    layer1.putpixel((bx + x, by + y), hexc("151515"))

arm = box_faces(40, 16, 4, 12, 4)
paint(layer1, arm["top"], seed=4)
for face in ["front", "back", "left", "right"]:
    paint(layer1, arm[face], rows=range(0, 7), seed=5)

leg = box_faces(0, 16, 4, 12, 4)
paint(layer1, leg["bottom"], seed=6)
for face in ["front", "back", "left", "right"]:
    paint(layer1, leg[face], rows=range(8, 12), seed=7)
LEAD = hexc("646B7C")
RIVET = shade(LEAD, 1.6)


def rivets(img, rect, rows=None):
    x0, y0, w, h = rect
    r0 = min(rows) if rows is not None else 0
    r1 = max(rows) if rows is not None else h - 1
    for (x, y) in [(1, r0 + 1), (w - 2, r0 + 1), (1, r1 - 1), (w - 2, r1 - 1)]:
        if 0 <= x < w and r0 < y < r1:
            img.putpixel((x0 + x, y0 + y), RIVET)


# miğfer: alın bandına perçin, yanlara perçin
for face in ["right", "left", "back"]:
    rivets(layer1, head[face])
# göğüs: 6x6 tehlike plakası, kemer, omuz plakaları
for i in range(0, 8):
    for j in range(0, 10):
        layer1.putpixel((bx + i, by + j), shade(LEAD, 0.55))
stamp_trefoil(layer1, bx + 1, by + 1, "7x8", hexc("151515"), hexc("F2C41A"))
for face in ["front", "back", "left", "right"]:
    fx0, fy0, fw, fh = body[face]
    for x in range(fw):
        layer1.putpixel((fx0 + x, fy0 + 10), shade(LEAD, 0.6))  # kemer
    rivets(layer1, body[face]) if face != "front" else None
for face in ["front", "back", "left", "right"]:
    ax0, ay0, aw, ah = arm[face]
    for x in range(aw):
        layer1.putpixel((ax0 + x, ay0 + 3), shade(LEAD, 1.35))  # omuz plakası kenarı
# çizme: burun ve taban
lx0, ly0, lw, lh = leg["front"]
for x in range(lw):
    layer1.putpixel((lx0 + x, ly0 + 9), shade(LEAD, 1.3))
for face in ["front", "back", "left", "right"]:
    gx0, gy0, gw, gh = leg[face]
    for x in range(gw):
        layer1.putpixel((gx0 + x, gy0 + 11), shade(LEAD, 0.45))
save(layer1, "entity", "equipment", "humanoid", "lead.png")

layer2 = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
for face in ["front", "back", "left", "right"]:
    paint(layer2, body[face], rows=range(7, 12), seed=8)
paint(layer2, leg["top"], seed=9)
for face in ["front", "back", "left", "right"]:
    paint(layer2, leg[face], rows=range(0, 9), seed=10)
# tozluk: kemer + sarı toka, diz plakaları
for face in ["front", "back", "left", "right"]:
    fx0, fy0, fw, fh = body[face]
    for x in range(fw):
        layer2.putpixel((fx0 + x, fy0 + 8), shade(LEAD, 0.55))
bx2, by2, _, _ = body["front"]
for x in (3, 4):
    layer2.putpixel((bx2 + x, by2 + 8), hexc("F2C41A"))
for face in ["front", "back"]:
    gx0, gy0, gw, gh = leg[face]
    for x in range(gw):
        layer2.putpixel((gx0 + x, gy0 + 5), shade(LEAD, 1.4))
        layer2.putpixel((gx0 + x, gy0 + 6), shade(LEAD, 1.15))
save(layer2, "entity", "equipment", "humanoid_leggings", "lead.png")

# ------------------------------------------------------------------ mod ikonu (128x128 trefoil)
S = 128
icon = Image.new("RGBA", (S, S), (0, 0, 0, 0))
c = S / 2
for y in range(S):
    for x in range(S):
        dx, dy = x + 0.5 - c, y + 0.5 - c
        r = math.hypot(dx, dy)
        ang = (math.degrees(math.atan2(dy, dx)) + 90) % 360
        if r < 62:
            col = hexc("F2C41A")
            if r > 58:
                col = hexc("151515")
            elif r < 9:
                col = hexc("151515")
            elif 14 < r < 50 and (ang % 120) < 60:
                col = hexc("151515")
            icon.putpixel((x, y), col)
icon_path = os.path.join(ROOT, "icon.png")
icon.save(icon_path)

# ------------------------------------------------------------------ sesler: Geiger-Müller tıkları
SR = 44100


def click(seed):
    r = np.random.default_rng(seed)
    n = int(SR * 0.025)
    t = np.arange(n) / SR
    burst = r.standard_normal(n) * np.exp(-t / 0.0009)  # ~1 ms gaz deşarjı
    ring_f = 3200 + 600 * r.random()
    ring = 0.35 * np.sin(2 * np.pi * ring_f * t) * np.exp(-t / 0.004)  # hoparlör/kasa rezonansı
    body = 0.15 * np.sin(2 * np.pi * 900 * t) * np.exp(-t / 0.006)
    sig = burst + ring + body
    sig /= np.max(np.abs(sig))
    return (sig * 0.9 * 32767).astype(np.int16)


snd_dir = os.path.join(ROOT, "sounds", "geiger")
os.makedirs(snd_dir, exist_ok=True)
for i in (1, 2, 3):
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wav_path = tmp.name
    with wave.open(wav_path, "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(click(100 + i).tobytes())
    out = os.path.join(snd_dir, f"click{i}.ogg")
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav_path, "-c:a", "libvorbis", "-q:a", "5", out], check=True)
    os.unlink(wav_path)

print("art ok")
