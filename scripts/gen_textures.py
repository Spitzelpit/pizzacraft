#!/usr/bin/env python3
"""Generate 16x16 pixel-art item textures as PNG using only the Python stdlib.

Usage:  python3 scripts/gen_textures.py
Writes into src/main/resources/assets/pizzamod/textures/item/
"""
import os
import struct
import zlib

OUT = "src/main/resources/assets/pizzamod/textures/item"

TR = (0, 0, 0, 0)


def T(hex_color):
    """'#rrggbb' -> (r, g, b, 255)"""
    return tuple(int(hex_color[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


PAL = {
    ".": TR,
    # tomato
    "r": T("c62828"), "R": T("e53935"), "d": T("8e1f1f"),
    "g": T("2e7d32"), "G": T("43a047"), "s": T("a5d6a7"),
    # flour / dough
    "w": T("f5f0e0"), "W": T("ffffff"), "e": T("e0d5b8"), "E": T("c9b98f"), "b": T("b58900"),
    # sauce / cheese
    "o": T("d84315"), "O": T("ff7043"), "k": T("bf360c"),
    "y": T("fdd835"), "Y": T("fff176"), "K": T("f9a825"),
    # salami
    "S": T("8d3232"), "A": T("c05252"), "p": T("e8b4a0"), "P": T("f4d7cb"),
    "m": T("6b2020"),
    # mushroom
    "u": T("8d6e63"), "U": T("a1887f"), "n": T("efebe9"), "N": T("ffffff"), "q": T("6d4c41"),
    # raw pizza
    "C": T("d9a066"), "c": T("b07b45"), "z": T("e8c39e"),
    # sauce jar
    "L": T("9e9e9e"), "l": T("616161"), "V": T("9fbcd4"), "F": T("dcebf7"),
}

# --- Tomate: runde rote Frucht mit grünem Stiel ---
TOMATO = [
    "................",
    "......g.G.......",
    ".....gGGg.......",
    "..rrrsRRsrr.....",
    ".rRRRsWRsRRRr...",
    ".rRRRRRRRRRRdr..",
    "rRRRRRRRRRRRRdr.",
    "rRRRRRRRRRRRRdr.",
    "rRRRRRRRRRRRRdr.",
    "rRdRRRRRRRRRddr.",
    ".rdRRRRRRRRRdr..",
    ".rddRRRRRRRddr..",
    "..dddRRRRddd....",
    "...dddddddd.....",
    "................",
    "................",
]

# --- Mehl: kleiner Haufen weißes Pulver ---
FLOUR = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "........W.......",
    ".......WW.......",
    "....WWWWWWWW....",
    "...WWWWWWWWWW...",
    "..WWWWeWeWWWWW..",
    "..WWeWWWWWeWWW..",
    ".eWWWWWWeWWWWWWe",
    ".eeWeeWeeeeWeeee",
    "..eeeeeeeeeeee..",
    "................",
    "................",
]

# --- Teig: flacher heller Klumpen ---
DOUGH = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "....bbbbbbbb....",
    "..bbwwwwwwwwbb..",
    ".bwwwWwwwWwwwwb.",
    ".bwweewwweewwwb.",
    "bwwwWwwwwwwWwwwb",
    "bwwwwweewwwwwwEb",
    "bEeEwwwwwwwEEweb",
    ".bEEEeEEEEEEEEb.",
    "..bbbbbbbbbbb...",
    "................",
]

# --- Tomatensauce: Einweckglas mit Deckel, roter Sauce, Etikett ---
SAUCE = [
    "................",
    "................",
    ".....llllll.....",
    "....LLLLLLLL....",
    "....VVVVVVVV....",
    "....VooooooV....",
    "....VooooooV....",
    "....VoFFFFFoV...",
    "....VoFoooFoV...",
    "....VoFFFFFoV...",
    "....VooooooV....",
    "....VooooooV....",
    "....VVVVVVVV....",
    ".....llllll.....",
    "................",
    "................",
]

# --- Käse: Keil mit Löchern ---
CHEESE = [
    "................",
    "................",
    "................",
    "................",
    "..........y.....",
    "........yyyY....",
    "......yyyYYyy...",
    "....yyyYYyyyy...",
    "..yyyYYYYyyyyy..",
    ".yyYyYYyYyyyyyy.",
    ".yyYyYyyYYyyyyy.",
    ".yyyyyYyyyyYyyy.",
    ".yYyyyyYYyyyyKy.",
    ".KKKKKKKKKKKKKKK",
    "..KKKKKKKKKKKK..",
    "................",
]

# --- Salamischeibe: runde Scheibe mit Fettaugen ---
SALAMI = [
    "................",
    "................",
    "....mmmmmmmm....",
    "..mmAAAAAAAAmm..",
    ".mAAApAAAApAAAm.",
    ".mAppAAAppAAAAm.",
    "mAAppAAAApAAAAAm",
    "mAAAAAppAAAAAAAm",
    "mAApAAAppAApAAAm",
    "mAAAAAAAppAAAAAm",
    "mAppAAAAAApAAAm.",
    ".mAAAppAAAAAAm..",
    ".mmAAAAAAAAAm...",
    "..mmmmmmmmmmm...",
    "................",
    "................",
]

# --- Pilzscheiben: zwei Scheiben ---
MUSHROOM = [
    "................",
    "................",
    "................",
    "................",
    "...uuuu...uuuu..",
    "..uUUUUu.uUUUUu.",
    ".uUnnnnUuUnnnUu.",
    ".uUUnnnUuUUnnUu.",
    ".quUUUUUqqUUUUuq",
    ".qquuuuuqqquuuuq",
    "..qqq..qq.qqq...",
    "................",
    "................",
    "................",
    "................",
    "................",
]

# --- Rohe Pizza: runder Boden mit Rand, Sauce + Belag-Andeutung ---
RAW_PIZZA = [
    "................",
    "................",
    "....CCCCCCCC....",
    "..CCccccccccCC..",
    ".CcCCooooooCcCc.",
    ".CcCooorooCoCcC.",
    "CccCooorrooooCcC",
    "CccCoooorroooCcC",
    "CccCorrooooooCcC",
    "CccCoooroooooCcC",
    "CcccCoooooooCccC",
    ".CcCCooooooCcCc.",
    ".CcccCCCCCCccCC.",
    "..CCccccccccCC..",
    "....CCCCCCCC....",
    "................",
]

TEX = {
    "tomato": TOMATO,
    "flour": FLOUR,
    "dough": DOUGH,
    "tomato_sauce": SAUCE,
    "cheese": CHEESE,
    "salami_slice": SALAMI,
    "mushroom_slice": MUSHROOM,
    "raw_pizza": RAW_PIZZA,
}

# --- Tomaten-Crop: 4 Wachstumsstadien (Cross-Modelle) ---
# Zusätzliche Palette: helle/halbtransparente Sprösslinge, reine Stängel
PAL.update({
    "i": T("4c8b3f"),   # dunkler Stängel
    "I": T("66a052"),   # Stängel hell
    "t": (90, 170, 80, 255),    # zartes Blatt
    "T": (130, 195, 110, 255),  # helles Blatt
})

CROP_STAGE0 = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "......tt........",
    ".....tIt........",
    ".....tiit.......",
    "......ii........",
    "......ii........",
    "......II........",
    "................",
    "................",
    "................",
]

CROP_STAGE1 = [
    "................",
    "................",
    "................",
    "................",
    "....T...T.......",
    "...tIt.tIt......",
    "..t.I.t.I.t.....",
    "...tIitiIiit....",
    "....iItiIi......",
    ".....iii........",
    ".....iIi........",
    "....t.i.t.......",
    "...ti.Ii.it.....",
    "....III.........",
    "................",
    "................",
]

CROP_STAGE2 = [
    "................",
    "................",
    "..G.....G.......",
    ".gIg...gIg..T...",
    ".I.g.g.I.g.tIt..",
    "..g.Ig.g.I..t...",
    "...giIgiIig.....",
    "....iIGGIi......",
    "...GiIiiiIG.....",
    "..gI..iii..Ig...",
    ".I.g..iIi..g.I..",
    "....g.iIi.g.....",
    "...tg.IiI.gt....",
    "....IIItIII.....",
    ".....III........",
    "................",
]

CROP_STAGE3 = [
    "................",
    "..rR.rR.rR......",
    ".dRRdRRdRRd.T...",
    ".rRgrRgrRgrtIt..",
    ".g.R.g.R.g..t...",
    "..R.gR.g.R......",
    "...RgiRgiRg.....",
    "..rriIGGIirr....",
    ".rdRiIiiiIRdr...",
    "..rgR.iii.Rgr...",
    ".g.Rg.iIi.gR.g..",
    "....g.iIi.g.....",
    "...tg.IiI.gt....",
    "....IIItIII.....",
    ".....III........",
    "................",
]

TEX["tomato_crop_stage0"] = CROP_STAGE0
TEX["tomato_crop_stage1"] = CROP_STAGE1
TEX["tomato_crop_stage2"] = CROP_STAGE2
TEX["tomato_crop_stage3"] = CROP_STAGE3

# --- M3 Mühlstein: Stein-Texturen (prozedural, deterministisch) ---
PAL.update({
    "X": T("5c5c5c"),   # Kante / dunkel
    "x": T("8a8a8a"),   # Steinmittelton
    "v": T("767676"),   # Steindunkel
    "Q": T("adadad"),   # Steinhell
    "H": T("3a3a3a"),   # Fuge / Mahlloch
})

import math as _math


def _millstone_top():
    """Runder Mahlstein von oben: Rand, Rillen radial + Ringe, Mittelloch."""
    rows = []
    for y in range(16):
        row = ""
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row += "X"
                continue
            dx, dy = x - 7.5, y - 7.5
            r = _math.hypot(dx, dy)
            if r > 7.3:
                row += "X"
            elif r < 1.8:
                row += "H"
            else:
                seg = (((_math.atan2(dy, dx) + _math.pi) / (2 * _math.pi)) * 8)
                frac = seg - _math.floor(seg)
                ring = int(r) % 2
                if frac < 0.16:
                    row += "H"
                elif ring == 1 and r > 3.2:
                    row += "v"
                else:
                    row += "Q" if ring == 0 else "x"
        rows.append(row)
    return rows


def _millstone_side():
    """Steinbruch-Optik an den Seiten: Bänder mit versetzten Fugen."""
    rows = []
    mortar_rows = {0, 15}
    band_bounds = [(1, 5), (5, 10), (10, 15)]
    for y in range(16):
        row = ""
        band = next(i for i, (a, b) in enumerate(band_bounds) if a <= y < b) \
            if y not in mortar_rows else -1
        for x in range(16):
            if y in mortar_rows:
                row += "X"
            elif y in (5, 10):
                row += "H"
            else:
                off = band * 4
                if (x + off) % 8 == 0:
                    row += "H"
                elif (x * 3 + y * 7 + band * 2) % 11 == 0:
                    row += "v"
                elif (x + y * 3) % 13 == 0:
                    row += "Q"
                else:
                    row += "x"
        rows.append(row)
    return rows


def _millstone_bottom():
    """Unterseite: schlichtes Steinmuster."""
    rows = []
    for y in range(16):
        row = ""
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row += "X"
            elif (x * 5 + y * 3) % 9 == 0:
                row += "v"
            elif (x * 2 + y * 5) % 14 == 0:
                row += "Q"
            else:
                row += "x"
        rows.append(row)
    return rows


TEX["millstone_top"] = _millstone_top()
TEX["millstone_side"] = _millstone_side()
TEX["millstone_bottom"] = _millstone_bottom()

def _chunk(tag, data):
    c = tag + data
    return struct.pack(">I", len(data)) + c + struct.pack(">I", zlib.crc32(c) & 0xFFFFFFFF)


def save_png(path, rows):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    height, width = len(rows), len(rows[0])
    raw = b""
    for row in rows:
        assert len(row) == width, f"{path}: ragged row"
        raw += b"\x00" + b"".join(bytes(PAL[ch]) for ch in row)
    png = (
        b"\x89PNG\r\n\x1a\n"
        + _chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
        + _chunk(b"IDAT", zlib.compress(raw))
        + _chunk(b"IEND", b"")
    )
    with open(path, "wb") as f:
        f.write(png)
    print("geschrieben:", path)


if __name__ == "__main__":
    for name, rows in TEX.items():
        assert all(len(r) == 16 for r in rows) and len(rows) == 16, name
        # Crop-/Block-Texturen gehören ins block/-Verzeichnis
        out_dir = os.path.join(OUT.rsplit("/item", 1)[0], "block") \
            if name.startswith(("tomato_crop", "millstone")) else OUT
        save_png(os.path.join(out_dir, name + ".png"), rows)
    print(f"\n{len(TEX)} Texturen generiert.")

