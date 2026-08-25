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
            if name.startswith(("tomato_crop",)) else OUT
        save_png(os.path.join(out_dir, name + ".png"), rows)
    print(f"\n{len(TEX)} Texturen generiert.")

