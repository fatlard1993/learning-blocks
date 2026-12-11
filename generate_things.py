#!/usr/bin/env python3
"""
The things in the classroom that are not toys, and the picture cards.

The worn cap and wig (the toy cap's and wig's look on a head; the toys themselves are made by
generate_toys.py), the props to put down (a bin, a bathtub, a cardboard box and the rest: block
models over vanilla textures), and picture cards for words no item shows (the moon, a sad face).

Usage: python3 generate_things.py
"""

import json
import pathlib

from coplanar import settle
import icon_fit
from generate_textures import write_png

HERE = pathlib.Path(__file__).parent
NS = "learning-blocks-justfatlard"
ASSETS = HERE / "src/main/resources/assets" / NS
DATA = HERE / "src/main/resources/data" / NS


def rgb(h, a=0xFF):
    return ((h >> 16) & 0xFF, (h >> 8) & 0xFF, h & 0xFF, a)


CLEAR = (0, 0, 0, 0)
OUT = rgb(0x2B2222)

# Picture cards, for words no item shows: drawn on a panel by Pandorical.
CARDS = {
    "moon": ({"n": rgb(0x1E2A5A), "y": rgb(0xF6E27A), "o": rgb(0xD9C25A), "w": rgb(0xFFFFFF)}, [
        "nnnnnnnnnnnnnnnn",
        "nnwnnnnnnnnnnwnn",
        "nnnnnnyyyynnnnnn",
        "nnnnnyyyyyynnnnn",
        "nnnnyyyyynnnnnnn",
        "nnnyyyyynnnnnnwn",
        "nnnyyyyonnnnnnnn",
        "nnyyyyoonnnnnnnn",
        "nnyyyyoonnnnnnnn",
        "nnnyyyyonnnnnnnn",
        "nnnyyyyynnnnnnnn",
        "nnnnyyyyynnnnwnn",
        "nnnnnyyyyyynnnnn",
        "nnwnnnyyyynnnnnn",
        "nnnnnnnnnnnnnnnn",
        "nnnnnnnnnnwnnnnn",
    ]),
    "sad": ({"y": rgb(0xF6D146), "o": rgb(0xD9A82E), "k": rgb(0x2B2222), "b": rgb(0x5EB8F2)}, [
        "................",
        ".....######.....",
        "...##yyyyyy##...",
        "..#yyyyyyyyyy#..",
        ".#yyyyyyyyyyyy#.",
        ".#yyykyyyykyyy#.",
        "#yyyykyyyykyyyy#",
        "#yyyybyyyyyyyyy#",
        "#yyyybyyyyyyyyy#",
        "#yyyyyyyyyyyyyy#",
        "#yyyyykkkkyyyyy#",
        ".#yyykyyyykyyy#.",
        ".#yyyyyyyyyyyy#.",
        "..#yyyyyyyyyy#..",
        "...##oooooo##...",
        ".....######.....",
    ]),
    "glad": ({"y": rgb(0xF6D146), "o": rgb(0xD9A82E), "k": rgb(0x2B2222), "p": rgb(0xF29CB0), "r": rgb(0xC0392B)}, [
        "................",
        ".....######.....",
        "...##yyyyyy##...",
        "..#yyyyyyyyyy#..",
        ".#yyyyyyyyyyyy#.",
        ".#yyykyyyykyyy#.",
        "#yyyykyyyykyyyy#",
        "#yyyyyyyyyyyyyy#",
        "#ypyyyyyyyyyypy#",
        "#yykyyyyyyyykyy#",
        "#yyykkkkkkkkyyy#",
        ".#yyykrrrrkyyy#.",
        ".#yyyykkkkyyyy#.",
        "..#yyyyyyyyyy#..",
        "...##oooooo##...",
        ".....######.....",
    ]),
    "mouth": ({"r": rgb(0xD94A5A), "d": rgb(0xA8303E), "w": rgb(0xFFFFFF), "k": rgb(0x5A1E26), "p": rgb(0xF29CB0)}, [
        "................",
        "................",
        "................",
        "....rrr..rrr....",
        "..rrrrrrrrrrrr..",
        ".rrrrrrrrrrrrrr.",
        "rrdddddddddddrrr",
        "rdwwkwwkwwkwwkdr",
        "rdkkkkkkkkkkkkdr",
        "rdkkkkppppkkkkdr",
        "rdwwkwwkwwkwwkdr",
        "rrdddddddddddrrr",
        ".rrrrrrrrrrrrrr.",
        "..rrrrrrrrrrrr..",
        "....rrrrrrrr....",
        "................",
    ]),
    "town": ({"s": rgb(0x9ED4F2), "r": rgb(0xC0392B), "b": rgb(0x3A7BD5), "g": rgb(0x2FA844), "w": rgb(0xF2E8C9),
              "k": rgb(0x2B2222), "y": rgb(0xF6D146), "c": rgb(0x8A6A4A), "l": rgb(0x6CB43C)}, [
        "ssssssssssssssss",
        "ssssssssyyssssss",
        "ssssssssyysssbss",
        "ssssrsssssssbbbs",
        "sssrrrsssssbbbbb",
        "ssrrrrrsssssbwbs",
        "ssswwwsssgggbwbs",
        "ssswkwssgggggwbs",
        "ssswkwsgggggggbs",
        "sbbwwwssswwwssbs",
        "sbwwwwwssswkwsbs",
        "sbwkwkwssswkwsbs",
        "sbwwwwwssswwwsbs",
        "lllllllllllllllll"[:16],
        "cccccccccccccccc",
        "llllllllllllllll",
    ]),
    # Round H's big words.
    "sunset": ({"p": rgb(0xF29CB0), "o": rgb(0xF08A2C), "y": rgb(0xF6D146), "r": rgb(0xE8483C), "b": rgb(0x3A7BD5),
                "d": rgb(0x2A5AA8), "w": rgb(0xFFE9A8)}, [
        "pppppppppppppppp",
        "pppppppppppppppp",
        "oooooooooooooooo",
        "oooooyyyyyyooooo",
        "oooyyyyyyyyyyooo",
        "ooyyyyyyyyyyyyoo",
        "rryyyyyyyyyyyyrr",
        "ryyyyyyyyyyyyyyr",
        "bbbbbwwwwwwbbbbb",
        "bbbbbbbbbbbbbbbb",
        "bbbwwwwwwwwwwbbb",
        "dddddddddddddddd",
        "ddddddwwwwdddddd",
        "dddddddddddddddd",
        "dddddddddddddddd",
        "dddddddddddddddd",
    ]),
    "cupcake": ({"r": rgb(0xD8302E), "p": rgb(0xF29CB0), "w": rgb(0xFFF4F6), "c": rgb(0xB8743E), "d": rgb(0x8A5428),
                 "g": rgb(0x5EA84A)}, [
        "................",
        "........g.......",
        ".......rr.......",
        "......rrrr......",
        "......#rr#......",
        "....##pppp##....",
        "...#pppwpppp#...",
        "..#ppppppwppp#..",
        "..#pwppppppppp#.",
        "..#############.",
        "...#cdcdcdcdc#..",
        "...#cdcdcdcdc#..",
        "....#cdcdcdc#...",
        "....#cdcdcdc#...",
        ".....#######....",
        "................",
    ]),
    "popcorn": ({"w": rgb(0xFFFBEA), "y": rgb(0xF6E08A), "r": rgb(0xE8483C), "s": rgb(0xFFFFFF)}, [
        "................",
        "....ww.yww.w....",
        "..wwyww.wwywww..",
        ".wwwwwywwwwyww..",
        ".##############.",
        ".#rrsrrsrrsrrs#.",
        "..#rsrrsrrsrr#..",
        "..#rsrrsrrsrr#..",
        "..#rsrrsrrsrr#..",
        "..#rsrrsrrsrr#..",
        "..#rsrrsrrsrr#..",
        "...#srrsrrsr#...",
        "...#srrsrrsr#...",
        "...#srrsrrsr#...",
        "...##########...",
        "................",
    ]),
    "rainbow": ({"s": rgb(0x9ED4F2), "r": rgb(0xE8483C), "o": rgb(0xF08A2C), "y": rgb(0xF6D146), "g": rgb(0x5DB04A),
                 "b": rgb(0x3A7BD5), "v": rgb(0x9B6FD4), "w": rgb(0xFFFFFF)}, [
        "ssssssssssssssss",
        "ssssssssssssssss",
        "sssssrrrrrrsssss",
        "sssrrooooooorrss",
        "ssroooyyyyyoooss"[:16],
        "sroyyyggggyyyors",
        "royygggbbgggyyor",
        "roygbbbvvbbbgyor",
        "roygbvvssvvbgyor",
        "roygbvssssvbgyor",
        "roygbvssssvbgyor",
        "wwwgbvssssvbgwww",
        "wwwwwvsssssvwwww",
        "wwwwwwssssswwwww",
        "sssssssssssssss s".replace(" ", "")[:16],
        "ssssssssssssssss",
    ]),
    "snowman": ({"s": rgb(0x9ED4F2), "w": rgb(0xFFFFFF), "g": rgb(0xD8E4EE), "k": rgb(0x2B2222), "o": rgb(0xF08A2C),
                 "r": rgb(0xE8483C), "b": rgb(0x7A5430)}, [
        "ssssskkkkkksssss",
        "sssssskkkksssss s".replace(" ", "")[:16],
        "ssssskkkkkksssss",
        "sssswwwwwwwwssss",
        "sssswkwwwwkwssss",
        "sssswwwooowwssss",
        "ssssswwwwwwsssss",
        "sssrrrrrrrrrrsss",
        "bssswwwwwwwwsssb",
        "sbswwwkwwwwwwsbs",
        "ssbwwwwwwwwwwbss",
        "sswwwwkwwwwwwwss",
        "sswwwwwwwwwwwwss",
        "sswwwwkwwwwwwwss",
        "ggggwwwwwwwwgggg",
        "gggggggggggggggg",
    ]),
    "pancake": ({"t": rgb(0xE8B86A), "d": rgb(0xB8803A), "y": rgb(0xF6E07A), "s": rgb(0x9A4A1E), "p": rgb(0xF4F0E6)}, [
        "................",
        "................",
        "......yyyy......",
        "....ssyyyyss....",
        "..##ssssssss##..",
        ".#tttsttttsttt#.",
        ".#dddsddddsddd#.",
        ".#ttttttttsttt#.",
        ".#dddddddddddd#.",
        ".#tttttttttttt#.",
        ".#dddddddddddd#.",
        ".#tttttttttttt#.",
        ".##############.",
        "pppppppppppppppp",
        ".pppppppppppppp.",
        "................",
    ]),
    "sandbox": ({"s": rgb(0x9ED4F2), "y": rgb(0xEED69A), "o": rgb(0xD8BA76), "w": rgb(0xA8743E), "d": rgb(0x7A5430),
                 "r": rgb(0xE8483C), "b": rgb(0x3A7BD5), "g": rgb(0x6CB43C)}, [
        "ssssssssssssssss",
        "ssssssssssssssss",
        "ssssssssssssssss",
        "ssssssssssbsssss",
        "sssssssssbbbssss",
        "ssssrrsssssbssss",
        "sssrrrrssssbssss",
        "wwwwwwwwwwwbwwww",
        "wyyyyoyyyybbyyyw",
        "wyyoyyyyyyyyyoyw",
        "wyyyyyyoyyyyyyyw",
        "wyoyyyyyyyyoyyyw",
        "wwwwwwwwwwwwwwww",
        "dddddddddddddddd",
        "gggggggggggggggg",
        "gggggggggggggggg",
    ]),
}


# --- Round I's cards: the sky, feelings and doing words -----------------------------------------

class Grid:
    """A 16 by 16 card drawn with a few shapes, as rows of palette letters for CARDS."""

    def __init__(self, fill):
        self.rows = [[fill] * 16 for _ in range(16)]

    def dot(self, x, y, ch):
        if 0 <= x < 16 and 0 <= y < 16:
            self.rows[y][x] = ch

    def disc(self, cx, cy, r, ch, below=None):
        for y in range(16):
            for x in range(16):
                if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r and (below is None or y < below):
                    self.rows[y][x] = ch

    def band(self, y0, y1, ch):
        for y in range(y0, y1):
            self.rows[y] = [ch] * 16

    def done(self):
        return ["".join(row) for row in self.rows]


def night_card():
    g = Grid("n")
    for x, y in ((2, 1), (6, 3), (1, 5), (4, 8), (13, 9), (8, 10), (2, 11), (10, 5)):
        g.dot(x, y, "w")
    g.disc(11.5, 4.5, 3.3, "m")
    g.disc(13.2, 3.4, 2.7, "n")
    g.disc(8, 21, 9, "g")
    return {"n": rgb(0x1E2A5A), "w": rgb(0xFFFFFF), "m": rgb(0xF6E27A), "g": rgb(0x24402E)}, g.done()


def day_card():
    g = Grid("s")
    g.disc(4.5, 4.5, 2.7, "y")
    for x, y in ((4, 0), (4, 8), (0, 4), (8, 4), (1, 1), (7, 1), (1, 7), (7, 7)):
        g.dot(x, y, "o")
    for cx, cy, r in ((11, 5.5, 1.9), (13, 4.6, 2.0), (14.8, 5.8, 1.4)):
        g.disc(cx, cy, r, "c")
    g.disc(8, 22, 10.5, "g")
    return {"s": rgb(0x8CCBF2), "y": rgb(0xF6D146), "o": rgb(0xF0A830), "c": rgb(0xFFFFFF), "g": rgb(0x5DB04A)}, g.done()


def dark_card():
    g = Grid("k")
    for x in (4, 10):
        g.dot(x, 7, "w")
        g.dot(x + 1, 7, "w")
        g.dot(x, 8, "w")
        g.dot(x + 1, 8, "p")
    return {"k": rgb(0x14121A), "w": rgb(0xF4F0E6), "p": rgb(0x3A3550)}, g.done()


def dusk_card():
    g = Grid("a")
    g.band(4, 8, "b")
    g.band(8, 12, "c")
    g.disc(8, 12.4, 2.6, "y", below=12)
    g.band(12, 16, "g")
    for x, y in ((3, 1), (12, 2)):
        g.dot(x, y, "w")
    return {"a": rgb(0x3B2E6E), "b": rgb(0x8E5A9E), "c": rgb(0xF08A4C), "y": rgb(0xF6C24A), "g": rgb(0x2E4A3A), "w": rgb(0xFFFFFF)}, g.done()


def dawn_card():
    g = Grid("a")
    g.band(4, 8, "b")
    g.band(8, 12, "c")
    g.disc(8, 12.4, 3.4, "y", below=12)
    g.band(12, 16, "g")
    return {"a": rgb(0x9CC8F0), "b": rgb(0xF2A6B8), "c": rgb(0xF8E08A), "y": rgb(0xFFF2A0), "g": rgb(0x5DB04A)}, g.done()


def hide_card():
    """A bush, and two eyes peeking out of it."""
    g = Grid(".")
    for cx, cy, r in ((5, 10, 4.2), (11, 10, 4.2), (8, 7.5, 4.6), (8, 12, 4.0)):
        g.disc(cx, cy, r, "g")
    for cx, cy in ((4.5, 9), (11.5, 11.5), (8.5, 5.5)):
        g.disc(cx, cy, 1.2, "d")
    for x in (6, 9):
        g.dot(x, 9, "w")
        g.dot(x + 1, 9, "k")
    return {"g": rgb(0x5DB04A), "d": rgb(0x3E8A3A), "w": rgb(0xFFFFFF), "k": rgb(0x2B2222)}, g.done()


def emote_card(name, marks=()):
    """The face out of a feeling's bubble (generate_emotes.py), cropped to the card."""
    import generate_emotes
    pixels = getattr(generate_emotes, name)().pixels()
    letters, palette, rows = "abcdefghijklmnopqrstuvwxyz", {}, []
    for y in range(6, 22):
        row = ""
        for x in range(8, 24):
            px = tuple(pixels[y][x])
            # Only the face: the bubble round it is left out.
            if px[3] == 0 or (x + 0.5 - 16) ** 2 + (y + 0.5 - 14) ** 2 > 9.6 ** 2:
                row += "."
                continue
            if px not in palette:
                palette[px] = letters[len(palette)]
            row += palette[px]
        rows.append(row)
    rows = [list(row) for row in rows]
    for x, y, colour in marks:
        if colour not in palette:
            palette[colour] = letters[len(palette)]
        rows[y][x] = palette[colour]
    return {ch: px for px, ch in palette.items()}, ["".join(row) for row in rows]


def wave_card():
    """The waving hand, out of its bubble (generate_emotes.py), at full size: a card of 18."""
    import generate_emotes
    pixels = generate_emotes.hand().pixels()
    keep = {generate_emotes.rgb(h) for h in (0xF6D2B4, 0x8A5A44, 0xE8B896)}
    letters, palette, rows = "abcdefghijklmnopqrstuvwxyz", {}, []
    for y in range(3, 21):
        row = ""
        for x in range(6, 24):
            px = tuple(pixels[y][x])
            if px not in keep:
                row += "."
                continue
            if px not in palette:
                palette[px] = letters[len(palette)]
            row += palette[px]
        rows.append(row)
    return {ch: px for px, ch in palette.items()}, rows


def nod_card():
    """A happy face with its eyes shut, and arrows up and down either side of it: a nod."""
    g = Grid(".")
    g.disc(8, 8.5, 4.9, "#")
    g.disc(8, 8.5, 4.1, "y")
    for x, y in ((6, 7), (6, 8), (10, 7), (10, 8), (6, 10), (7, 11), (8, 11), (9, 11), (10, 10)):
        g.dot(x, y, "k")
    for x in (1, 14):
        for y in range(2, 15):
            g.dot(x, y, "b")
        for dx in (-1, 1):
            g.dot(x + dx, 3, "b")
            g.dot(x + dx, 13, "b")
    return {"y": rgb(0xF6D146), "k": rgb(0x2B2222), "b": rgb(0x3A7BD5)}, g.done()


CARDS.update({"night": night_card(), "day": day_card(), "dark": dark_card(), "dusk": dusk_card(), "dawn": dawn_card(),
              "hide": hide_card(), "mad": emote_card("mad"), "cold": emote_card("cold"), "wave": wave_card(), "nod": nod_card()})


# --- Words whose item named something else: nap was a bed, sat a saddle, hug a teddy, wet a sponge,
# tap a button, hot a fire charge. A child names what they see, so each gets a card of the word itself.

def nap_card():
    """A sleeping face, eyes shut, low on the card, and a small z and a big Z rising off it."""
    g = Grid(".")
    g.disc(6, 10.5, 5.2, "#")
    g.disc(6, 10.5, 4.4, "f")
    for x in (3, 4, 7, 8):
        g.dot(x, 10, "k")
    for x in (5, 6):
        g.dot(x, 13, "k")
    for x, y in ((12, 8), (13, 8), (14, 8), (15, 8), (14, 9), (13, 10), (12, 11), (13, 11), (14, 11), (15, 11)):
        g.dot(x, y, "z")
    for x, y in ((11, 1), (12, 1), (13, 1), (14, 1), (14, 2), (13, 3), (12, 4), (11, 5), (12, 5), (13, 5), (14, 5)):
        g.dot(x, y, "z")
    return {"f": rgb(0xC8B8F0), "k": rgb(0x2B2222), "z": rgb(0x3A7BD5)}, g.done()


def hug_card():
    """Two round friends side by side, arms round each other, a heart over them."""
    g = Grid(".")
    g.disc(5, 6.5, 2.6, "a")
    g.disc(11, 6.5, 2.6, "b")
    g.disc(5, 13, 3.4, "a", below=16)
    g.disc(11, 13, 3.4, "b", below=16)
    for x in range(3, 13):
        g.dot(x, 11, "a" if x >= 8 else "b")
    for x, y in ((4, 6), (6, 6), (10, 6), (12, 6)):
        g.dot(x, y, "k")
    for x, y in ((5, 8), (11, 8)):
        g.dot(x, y, "k")
    for x, y in ((7, 1), (9, 1), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (7, 3), (8, 3), (9, 3), (8, 4)):
        g.dot(x, y, "r")
    return {"a": rgb(0xF6D146), "b": rgb(0x8FC8F0), "k": rgb(0x2B2222), "r": rgb(0xE0405A)}, g.done()


def sat_card():
    """A cat sitting up on a red mat, tail curled round."""
    rows = [
        "................",
        "....#....#......",
        "....##..##......",
        "....#oooo#......",
        "....okokko......",
        "....oooooo......",
        ".....oppo.......",
        "....oooooo......",
        "...oooowooo.....",
        "...oooowoooo....",
        "...ooooooooo.oo.",
        "...oooooooooooo.",
        "..rrrrrrrrrrrrr.",
        ".rrdrrdrrdrrdrrr",
        ".rrrrrrrrrrrrrrr",
        "................",
    ]
    return {"o": rgb(0xE8A04A), "k": rgb(0x2B2222), "p": rgb(0xF29CB0), "w": rgb(0xF6E6C8), "r": rgb(0xC0392B), "d": rgb(0xF6D146)}, rows


def wet_card():
    """A little cloud raining on a face, drops running down it."""
    g = Grid(".")
    for cx, cy, r in ((5, 3, 2.3), (8, 2.5, 2.8), (11, 3, 2.3)):
        g.disc(cx, cy, r, "c")
    g.disc(8, 11, 4.6, "#")
    g.disc(8, 11, 3.8, "y")
    for x, y in ((6, 10), (10, 10), (7, 13), (8, 13), (9, 13)):
        g.dot(x, y, "k")
    for x, y in ((4, 6), (8, 6), (12, 6), (6, 7), (10, 7), (4, 8), (12, 8), (5, 12), (11, 11), (11, 12)):
        g.dot(x, y, "b")
    return {"c": rgb(0xD8E4EE), "y": rgb(0xF6D146), "k": rgb(0x2B2222), "b": rgb(0x3A7BD5)}, g.done()


def tap_card():
    """A finger coming down on a round red button, with taps flying off it."""
    rows = [
        "......#ss#......",
        "......#ss#......",
        "......#ss#......",
        "......#ss#......",
        "......#nn#......",
        "......#ss#......",
        "...b..####..b...",
        "....b......b....",
        "..b...rrrr...b..",
        ".....rrrrrr.....",
        "....rrwrrrrr....",
        "....rrrrrrrr....",
        "...gggggggggg...",
        "...gggggggggg...",
        "................",
        "................",
    ]
    return {"s": rgb(0xF6D2B4), "n": rgb(0xFFE8E0), "b": rgb(0x3A7BD5), "r": rgb(0xD0342C), "w": rgb(0xFF9A90), "g": rgb(0x8A8A8A)}, rows


CARDS.update({"nap": nap_card(), "hug": hug_card(), "sat": sat_card(), "wet": wet_card(), "tap": tap_card(), "hot": emote_card("hot")})


# --- Round II's words with no item to show (digraphs, -dge, vowel teams): a card each of the word itself.

def off_card():
    """A light bulb hanging in the dark, unlit and grey, and the switch beside it flicked down."""
    rows = [
        "nnnnnccnnnnnnnnn",
        "nnnnnccnnnnnnnnn",
        "nnnnnccnnnnnnnnn",
        "nnnnmmmmnnnnnnnn",
        "nnnnddddnnnnnnnn",
        "nnnnmmmmnnnnnnnn",
        "nnnggggggnnnnnnn",
        "nnggggggggnnnnnn",
        "ngwgkggkggnnnnnn",
        "ngwgkggkggnsssss",
        "ngggkkkkggnsqqqs",
        "nggggggggg nsqqqs",
        "nnggggggggnsqqqs",
        "nnnggggggnnsmmms",
        "nnnnnnnnnnnsmmms",
        "nnnnnnnnnnnsssss",
    ]
    rows[11] = "ngggggggggnsqqqs"
    return {"n": rgb(0x1E2A5A), "c": rgb(0x6A6A78), "m": rgb(0xA8A8B0), "d": rgb(0x70707A),
            "g": rgb(0x9A9AA6), "w": rgb(0xC8C8D0), "k": rgb(0x55556A), "s": rgb(0xF0EEE6), "q": rgb(0x55556A)}, rows


def huff_card():
    """A face with its cheeks puffed out, blowing a gust off to the side."""
    g = Grid(".")
    g.disc(6, 8, 5.6, "#")
    g.disc(6, 8, 4.8, "y")
    for x, y in ((4, 6), (7, 6), (4, 7), (7, 7)):
        g.dot(x, y, "k")
    for x, y in ((2, 9), (3, 9), (2, 10), (9, 9), (9, 10), (8, 10)):
        g.dot(x, y, "p")
    for x, y in ((5, 10), (6, 10), (5, 11), (6, 11)):
        g.dot(x, y, "k")
    for x in range(12, 16):
        g.dot(x, 6, "b")
    for x in range(11, 16):
        g.dot(x, 9, "b")
    for x in range(12, 16):
        g.dot(x, 12, "b")
    for x, y in ((11, 5), (10, 13), (14, 5), (14, 13)):
        g.dot(x, y, "b")
    return {"y": rgb(0xF6D146), "k": rgb(0x2B2222), "p": rgb(0xF29BAE), "b": rgb(0x3A7BD5)}, g.done()


def mess_card():
    """A bowl knocked over, its food splatted across the floor, paper and a stick strewn about."""
    rows = [
        "................",
        "..######........",
        "..#wwww#....##..",
        "..#kkkk#...#tt#.",
        "..#wwww#..#tt#..",
        "..######.#tt#...",
        ".........##.....",
        "...........ss...",
        ".###......ssss..",
        "#bbb#...s..ss.s.",
        "#bbbbiss.ss..sss",
        "#bbbbisssssss...",
        "#bbb#sssssss.s..",
        ".###...ssss..ss.",
        "......s.........",
        "gggggggggggggggg",
    ]
    return {"w": rgb(0xFFFFFF), "k": rgb(0xA0A8B8), "t": rgb(0x9A6A3A), "s": rgb(0xF08A30), "b": rgb(0x3A7BD5),
            "i": rgb(0x24508A), "g": rgb(0x8A7A6A)}, rows


def jazz_card():
    """A gold saxophone, and music notes coming out of it."""
    rows = [
        "................",
        "..kk............",
        "...kk#....######",
        "....#oo#..#oooo#",
        ".....#oo#.##oo##",
        ".....#ooo#.#oo#.",
        ".....#oyo#.#oo#.",
        ".....#ooo#.#oo#.",
        ".....#oyo#.#oo#.",
        ".....#ooo#.#oo#.",
        ".....#oyo#.#oo#.",
        ".....#ooo###oo#.",
        ".....#oooooooo#.",
        "......#oooooo#..",
        ".......######...",
        "................",
    ]
    rows = [list(r) for r in rows]
    for x, y in ((3, 5), (3, 6), (3, 7), (1, 8), (2, 8), (3, 8), (1, 9), (2, 9),
                 (2, 10), (2, 11), (0, 12), (1, 12), (2, 12), (0, 13), (1, 13), (4, 5), (4, 6)):
        rows[y][x] = "n"
    return {"k": rgb(0x2B2222), "o": rgb(0xF0B030), "y": rgb(0xFFE89A), "n": rgb(0x3A7BD5)}, ["".join(r) for r in rows]


def sniff_card():
    """A child's head side on, eyes shut, nose to a flower, the smell drifting up into it."""
    g = Grid(".")
    g.disc(6, 8.5, 5.9, "#")
    g.disc(6, 8.5, 5.1, "f")
    g.disc(5, 7.5, 5.9, "#", below=6)
    g.disc(5, 7.5, 5.1, "h", below=6)
    for x, y in ((1, 6), (2, 6), (1, 7), (2, 7), (1, 8), (2, 8), (3, 6), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6)):
        g.dot(x, y, "h")
    for x, y in ((0, 8), (0, 9)):
        g.dot(x, y, "#")
    # The nose sticking out to the right, the eye shut and the mouth.
    for x, y in ((12, 7), (13, 8), (13, 9), (12, 10)):
        g.dot(x, y, "#")
    for x, y in ((11, 7), (11, 8), (12, 8), (11, 9), (12, 9), (11, 10)):
        g.dot(x, y, "f")
    g.dot(11, 10, "k")
    for x, y in ((7, 8), (8, 8)):
        g.dot(x, y, "k")
    g.dot(9, 12, "k")
    g.dot(10, 12, "k")
    g.dot(4, 10, "e")
    # The flower under the nose, and the smell rising off it.
    for x, y in ((13, 13), (15, 13), (14, 12), (14, 14)):
        g.dot(x, y, "r")
    g.dot(14, 13, "c")
    g.dot(14, 15, "g")
    for x, y in ((13, 11), (15, 11), (14, 10), (15, 9)):
        g.dot(x, y, "s")
    return {"f": rgb(0xF6D2B4), "h": rgb(0x8A5A34), "k": rgb(0x2B2222), "e": rgb(0xE8B896), "r": rgb(0xE0405A),
            "c": rgb(0xF6E27A), "g": rgb(0x5DB04A), "s": rgb(0x9A6AD0)}, g.done()


def whizz_card():
    """A firework rocket shooting up, a fizzing flame and speed lines behind it."""
    rows = [
        ".......##.......",
        "......#rr#......",
        ".....#rrrr#.....",
        ".....#wwww#.....",
        "..b..#rrrr#..b..",
        "..b..#wwww#..b..",
        "..b..#rrrr#..b..",
        "....##wwww##....",
        "...#r#rrrr#r#...",
        "...##.####.##...",
        "......oyyo......",
        "......yooy......",
        ".....y.yy.y.....",
        ".......oo.......",
        "....y..y...y....",
        ".......o........",
    ]
    return {"r": rgb(0xD0342C), "w": rgb(0xFFFFFF), "b": rgb(0x3A7BD5), "o": rgb(0xF08A30), "y": rgb(0xF6D146)}, rows


def wheel_card():
    """A wheel: a black tyre, a grey rim and spokes out from the hub."""
    g = Grid(".")
    g.disc(8, 8, 7.6, "#")
    g.disc(8, 8, 6.8, "t")
    g.disc(8, 8, 4.9, "#")
    g.disc(8, 8, 4.1, "m")
    for i in range(-3, 4):
        g.dot(7 + (i > 0), 7 + i + (i > 0), "s")
    for i in range(-4, 5):
        g.dot(8 + i - (i < 0), 7, "s")
        g.dot(8 + i - (i < 0), 8, "s")
        g.dot(7, 8 + i - (i < 0), "s")
        g.dot(8, 8 + i - (i < 0), "s")
    for d in (2, 3):
        for sx, sy in ((1, 1), (-1, 1), (1, -1), (-1, -1)):
            g.dot(8 + sx * d - (sx < 0), 8 + sy * d - (sy < 0), "s")
    g.disc(8, 8, 1.6, "#")
    g.disc(8, 8, 0.8, "h")
    return {"t": rgb(0x3A3A42), "m": rgb(0xC8CCD4), "s": rgb(0x7A7E88), "h": rgb(0xE8ECF0)}, g.done()


def tie_card():
    """A neck tie: the knot at the top, a striped tie down to a point."""
    rows = [
        ".....######.....",
        ".....#rrrr#.....",
        "......#rr#......",
        "......#rr#......",
        ".....#rrrr#.....",
        ".....#yyrr#.....",
        "....#rryyrr#....",
        "....#rrrryy#....",
        "....#rrrrrr#....",
        "....#yyrrrr#....",
        "....#rryyrr#....",
        "....#rrrryy#....",
        "....#rrrrrr#....",
        ".....#yrrr#.....",
        "......#rr#......",
        ".......##.......",
    ]
    return {"r": rgb(0x3A7BD5), "y": rgb(0xF6D146)}, rows


def hedge_card():
    """A long garden hedge, leafy and bumpy on top, standing on the grass."""
    g = Grid(".")
    tops = (3, 8, 13)
    for cx in tops:
        g.disc(cx, 6, 3.0, "#")
    for y in range(7, 15):
        for x in range(16):
            g.dot(x, y, "#")
    for cx in tops:
        g.disc(cx, 6, 2.2, "g")
    for y in range(7, 14):
        for x in range(1, 15):
            g.dot(x, y, "g")
    for x, y in ((1, 5), (7, 4), (12, 5), (3, 9), (8, 10), (12, 8), (6, 12), (11, 12), (2, 12)):
        g.dot(x, y, "l")
        g.dot(x + 1, y, "l")
    for x, y in ((4, 7), (10, 6), (6, 9), (13, 10), (9, 12), (3, 11)):
        g.dot(x, y, "d")
        g.dot(x, y + 1, "d")
    g.band(15, 16, "a")
    return {"l": rgb(0x7CC85A), "g": rgb(0x4E9A3A), "d": rgb(0x2E6A2A), "a": rgb(0x8AC860)}, g.done()


def badge_card():
    """A round badge, a gold rim and a star in the middle."""
    g = Grid(".")
    g.disc(8, 8, 7.4, "#")
    g.disc(8, 8, 6.6, "o")
    g.disc(8, 8, 5.0, "#")
    g.disc(8, 8, 4.3, "b")
    star = ["...y...", "...y...", "yyyyyyy", ".yyyyy.", "..yyy..", ".yy.yy.", ".y...y."]
    for y, row in enumerate(star):
        for x, ch in enumerate(row):
            if ch == "y":
                g.dot(4 + x, 4 + y, "y")
    g.dot(4, 2, "w")
    g.dot(3, 3, "w")
    return {"o": rgb(0xE0A830), "b": rgb(0x3A7BD5), "y": rgb(0xFFF2A0), "w": rgb(0xFFF6D0)}, g.done()


def bridge_card():
    """A wooden bridge with a railing, arched over a river."""
    rows = [
        "................",
        "................",
        "................",
        "................",
        "#..#..#..#..#..#",
        "################",
        "#..#..#..#..#..#",
        "dddddddddddddddd",
        "################",
        "ddddd######ddddd",
        "dddd#......#dddd",
        "ddd#........#ddd",
        "dd#..........#dd",
        "dd#wwwwwwwwww#dd",
        "wwwwwwwwwwwwwwww",
        "wwlwwwwwwlwwwwww",
    ]
    return {"d": rgb(0xA8743E), "w": rgb(0x3A7BD5), "l": rgb(0x8FC8F0)}, rows


def quilt_card():
    """A patchwork quilt: squares of colours in a stitched border, one corner turned back."""
    a, b, c, d = "r", "y", "b", "g"
    patch = [[a, b, c, d], [c, d, a, b], [b, a, d, c], [d, c, b, a]]
    rows = [["p"] * 16 for _ in range(16)]
    for py in range(4):
        for px in range(4):
            for y in range(3):
                for x in range(3):
                    rows[2 + py * 3 + y][2 + px * 3 + x] = patch[py][px]
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            rows[y][x] = "#"
    for i in range(1, 15, 2):
        for x, y in ((i, 1), (i, 14), (1, i), (14, i)):
            rows[y][x] = "w"
    # The corner turned back: the white underside showing, the card behind it bare.
    for y in range(10, 16):
        for x in range(10, 16):
            if x + y > 25:
                rows[y][x] = "."
            elif x + y == 25:
                rows[y][x] = "#"
            elif x + y >= 21 and x >= 10 and y >= 10:
                rows[y][x] = "u" if (x == 10 or y == 10 or x + y == 21) is False else "#"
    return {"p": rgb(0xA87AD0), "w": rgb(0xF0E6FF), "r": rgb(0xE0405A), "y": rgb(0xF6D146),
            "b": rgb(0x3A7BD5), "g": rgb(0x5DB04A), "u": rgb(0xF4F0E6)}, ["".join(r) for r in rows]


def whisk_card():
    """A kitchen whisk: loops of wire swelling out above a handle."""
    rows = [
        "......####......",
        "....##.##.##....",
        "...#..#..#..#...",
        "..#..#....#..#..",
        "..#..#....#..#..",
        "..#..#....#..#..",
        "...#..#..#..#...",
        "...#..#..#..#...",
        "....#..##..#....",
        ".....#.##.#.....",
        "......####......",
        "......#hh#......",
        "......#hh#......",
        "......#hh#......",
        "......#hh#......",
        "......####......",
    ]
    rows = [r.replace("#", "s") for r in rows[:10]] + rows[10:]
    return {"s": rgb(0x6A6E78), "h": rgb(0xD0342C)}, rows


def shirt_card():
    """A T-shirt, laid flat."""
    rows = [
        "................",
        "....###..###....",
        "..##rrr##rrr##..",
        ".#rrrrrrrrrrrr#.",
        "#rrrrrrrrrrrrrr#",
        "#rrrrrrrrrrrrrr#",
        "#rrrrrrrrrrrrrr#",
        ".###rrrrrrrr###.",
        "...#rrrrrrrr#...",
        "...#rrrrrrrr#...",
        "...#rrrrrrrr#...",
        "...#rrrrrrrr#...",
        "...#rrrrrrrr#...",
        "...#rrrrrrrr#...",
        "...##########...",
        "................",
    ]
    return {"r": rgb(0xD0342C)}, rows


def stir_card():
    """A wooden spoon stirring a deep bowl of soup, a swirl going round in it."""
    rows = [
        "............##..",
        "...........#ww#.",
        "..........#ww#..",
        ".........#ww#...",
        "...######ww###..",
        ".##cccccwwccccc#",
        "#ccssssswcccccc#",
        "#csccccssssscsc#",
        "#cscsssccccscsc#",
        "#ccsccsssssccsc#",
        "#ccssccccccssc##",
        "#bbccsssssscc#b#",
        ".#bbbbbbbbbbbbb#",
        "..#bbbbbbbbbbb#.",
        "...#bbbbbbbbb#..",
        "....#########...",
    ]
    return {"w": rgb(0xA8743E), "c": rgb(0xF08A30), "s": rgb(0xFFE0A8), "b": rgb(0x3A7BD5)}, rows


FACE = {"f": rgb(0xF6D2B4), "k": rgb(0x2B2222), "p": rgb(0xF29BAE), "m": rgb(0xC0504A)}


def kid_face(g):
    g.disc(8, 9.5, 6.1, "#")
    g.disc(8, 9.5, 5.3, "f")
    for x, y in ((5, 9), (5, 10), (10, 9), (10, 10)):
        g.dot(x, y, "k")
    for x, y in ((4, 11), (11, 11)):
        g.dot(x, y, "p")
    for x, y in ((6, 12), (7, 13), (8, 13), (9, 12)):
        g.dot(x, y, "k")


def girl_card():
    """A smiling girl: a fringe, and two bunches of hair hanging down either side."""
    g = Grid(".")
    for cx in (2, 14):
        g.disc(cx, 11.5, 2.6, "#")
        g.disc(cx, 11.5, 1.8, "h")
    kid_face(g)
    g.disc(8, 8.2, 6.9, "#", below=8)
    g.disc(8, 8.2, 6.1, "h", below=8)
    for x in range(2, 14):
        g.dot(x, 7, "h")
    for x, y in ((3, 8), (12, 8), (3, 9), (12, 9), (2, 8), (13, 8)):
        g.dot(x, y, "h")
    for x, y in ((3, 10), (12, 10), (2, 9), (13, 9)):
        g.dot(x, y, "e")
    return dict(FACE, h=rgb(0xC0702A), e=rgb(0x8A4A1E)), g.done()


def boy_card():
    """A smiling boy: short hair with a spiky fringe and a tuft on top, his ears showing."""
    g = Grid(".")
    for cx in (2.5, 13.5):
        g.disc(cx, 10, 1.6, "#")
        g.disc(cx, 10, 0.8, "f")
    kid_face(g)
    g.disc(8, 8, 5.8, "#", below=7)
    g.disc(8, 8, 5.0, "h", below=7)
    for x in range(4, 12):
        g.dot(x, 7, "h")
    for x in (4, 6, 8, 10, 11):
        g.dot(x, 8, "h")
    for x, y in ((8, 1), (9, 1), (9, 0), (10, 0)):
        g.dot(x, y, "h")
    for x, y in ((8, 0), (11, 0), (10, 1)):
        g.dot(x, y, "#")
    return dict(FACE, h=rgb(0x3A2A22)), g.done()


def fur_card():
    """A fluffy ball of fur, tufts sticking out all round it, a little face peeping out."""
    import math
    rows = [["."] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - 8, y + 0.5 - 8.5
            r, t = math.hypot(dx, dy), math.atan2(dy, dx)
            edge = 5.6 + (1.2 if math.sin(t * 10) > 0.2 else 0)
            if r <= edge:
                rows[y][x] = "f"
            elif r <= edge + 1.0:
                rows[y][x] = "#"
    for x, y in ((4, 5), (11, 4), (3, 10), (12, 11), (7, 3), (9, 13), (5, 13), (13, 7)):
        rows[y][x] = "d"
        rows[y + 1][x + 1] = "d"
    for x, y in ((6, 8), (10, 8)):
        rows[y][x] = "k"
    rows[9][8] = "p"
    return {"f": rgb(0xF0E2C8), "d": rgb(0xC8B090), "k": rgb(0x2B2222), "p": rgb(0xF29BAE)}, ["".join(r) for r in rows]


def soil_card():
    """A heap of brown soil, crumbs and stones in it, a little shoot coming up."""
    g = Grid(".")
    g.disc(8, 17, 9.2, "#")
    g.disc(8, 17, 8.4, "s")
    for x, y in ((5, 11), (9, 10), (12, 13), (3, 14), (7, 14), (10, 12), (13, 10)):
        g.dot(x, y, "d")
    for x, y in ((6, 12), (11, 14), (2, 12)):
        g.dot(x, y, "p")
    for y in range(4, 9):
        g.dot(8, y, "g")
    for x, y in ((6, 4), (7, 5), (9, 3), (10, 3), (9, 4)):
        g.dot(x, y, "l")
    return {"s": rgb(0x7A4E2E), "d": rgb(0x5A3620), "p": rgb(0xA89A8A), "g": rgb(0x3E8A3A), "l": rgb(0x5DB04A)}, g.done()


def boil_card():
    """A pot of water bubbling over a flame, steam rising off it."""
    rows = [
        "..s....s....s...",
        "...s....s....s..",
        "..s....s....s...",
        "...s....s....s..",
        ".##w.ww..w.ww##.",
        ".#wbwwbwbwwbww#.",
        "##############.#",
        "#m#mmmmmmmmmm#m#",
        "..#mmmmmmmmmm#..",
        "..#mmmmmmmmmm#..",
        "..#mmmmmmmmmm#..",
        "...##########...",
        "....y.o.oy.o....",
        "...oyoyoyyoyo...",
        "...ooooooooooo..",
        "................",
    ]
    return {"s": rgb(0xD8E4EE), "w": rgb(0xFFFFFF), "b": rgb(0x3A7BD5), "m": rgb(0x8A8E98),
            "y": rgb(0xF6D146), "o": rgb(0xF08A30)}, rows


def paw_card():
    """A paw print: four toes and the big pad."""
    rows = [
        "................",
        "....###..###....",
        "...#ppp##ppp#...",
        "...#ppp##ppp#...",
        ".###ppp##ppp###.",
        "#ppp###..###ppp#",
        "#ppp#......#ppp#",
        "#ppp#.####.#ppp#",
        ".###.#pppp#.###.",
        "....#pppppp#....",
        "...#pppppppp#...",
        "...#pppppppp#...",
        "...#pppppppp#...",
        "....#ppp#pp#....",
        ".....###.##.....",
        "................",
    ]
    return {"p": rgb(0x6B4A36)}, rows


def yawn_card():
    """A sleepy face, eyes shut, its mouth stretched wide open in a big yawn."""
    g = Grid(".")
    g.disc(8, 8, 7.4, "#")
    g.disc(8, 8, 6.6, "f")
    for x, y in ((3, 5), (4, 6), (5, 6), (6, 5), (9, 5), (10, 6), (11, 6), (12, 5)):
        g.dot(x, y, "k")
    for y in range(8, 15):
        for x in range(5, 11):
            if not ((y in (8, 14)) and x in (5, 10)):
                g.dot(x, y, "k")
    for y in range(9, 14):
        for x in range(6, 10):
            if not ((y in (9, 13)) and x in (6, 9)):
                g.dot(x, y, "m")
    for x in (7, 8):
        g.dot(x, 12, "t")
        g.dot(x, 13, "t")
    return {"f": rgb(0xC8B8F0), "k": rgb(0x2B2222), "m": rgb(0x8A2A2A), "t": rgb(0xF29BAE)}, g.done()


CARDS.update({"off": off_card(), "huff": huff_card(), "mess": mess_card(), "jazz": jazz_card(), "sniff": sniff_card(),
              "whizz": whizz_card(), "wheel": wheel_card(), "tie": tie_card(), "hedge": hedge_card(),
              "badge": badge_card(), "bridge": bridge_card(), "quilt": quilt_card(), "whisk": whisk_card(),
              "shirt": shirt_card(), "stir": stir_card(), "girl": girl_card(), "fur": fur_card(), "boy": boy_card(),
              "soil": soil_card(), "boil": boil_card(), "paw": paw_card(), "yawn": yawn_card()})


# --- Round III's words (oo, air, ear, ue, ew, tch, ph, kn, wr, -y): a card each of the word itself, drawn
# apart from its neighbours: knot, knock and knee; catch, fetch, match, hatch and watch; wrist and wrap.

def foot_card():
    """A bare foot's print, the way a child draws round their own: a big toe, four little ones in a
    falling arc, each apart from the sole, which narrows at the arch and rounds at the heel."""
    rows = [
        "..###...........",
        ".#fff#.##.......",
        ".#fff##ff#.##...",
        "..###.#ff##ff#..",
        ".......###.#f#..",
        "..#####....##...",
        ".#fffff###......",
        "#ffffffffff#....",
        "#fffffffffff#...",
        ".#ffffffffff#...",
        "..#fffffffff#...",
        "...##fffffff#...",
        ".....#ffffff#...",
        "....#fffffff#...",
        "....#ffffff#....",
        ".....######.....",
    ]
    return {"f": rgb(0xF6D2B4)}, rows


def woof_card():
    """A dog's head side on, its mouth wide open in a bark, and the woof lines bursting out of it."""
    rows = [
        "................",
        "...#####........",
        "..#bbbbb#.......",
        ".#bbbbbbb#....l.",
        "#ddbbbbbbb#....l",
        "#ddbbkbbbbb###..",
        "#ddbbbbbbbbbbn#.",
        "#ddbbbbbbbbbbb#.",
        "#ddbbbbbb#####..",
        "#ddbbbbb#rrrr#ll",
        ".#dbbbbb#rrr#...",
        ".#dbbbbbb###....",
        "..#bbbbbbbb#..l.",
        "...#bbbbbb#....l",
        "....######......",
        "................",
    ]
    return {"b": rgb(0xC08A50), "d": rgb(0x6B4A36), "k": rgb(0x2B2222), "n": rgb(0x2B2222),
            "r": rgb(0xE0405A), "l": rgb(0x3A7BD5)}, rows


def hair_card():
    """A big mop of curly orange hair, the dress-up wig, round a little face peeping out from under it."""
    g = Grid(".")
    curls = ((8, 6, 5.6), (3.4, 9, 3.0), (12.6, 9, 3.0), (3, 13, 2.6), (13, 13, 2.6), (5, 3, 2.6), (11, 3, 2.6),
             (8, 2, 2.4))
    for cx, cy, r in curls:
        g.disc(cx, cy, r + 0.8, "#")
    for cx, cy, r in curls:
        g.disc(cx, cy, r, "h")
    g.disc(8, 10.6, 3.9, "#")
    g.disc(8, 10.6, 3.1, "f")
    for x in range(5, 11):
        g.dot(x, 8, "h")
    for x in (5, 7, 9, 10):
        g.dot(x, 9, "h")
    for x, y in ((6, 10), (9, 10), (7, 12), (8, 12)):
        g.dot(x, y, "k")
    for x, y in ((4, 5), (8, 3), (11, 6), (2, 11), (13, 12), (6, 1), (12, 2), (3, 14), (12, 15)):
        g.dot(x, y, "c")
    return dict(FACE, h=rgb(0xF08A30), c=rgb(0xFFB860)), g.done()


def chair_card():
    """A wooden chair side on: a tall back, the seat, four legs."""
    rows = [
        "...####.........",
        "...#ww#.........",
        "...#ww#.........",
        "...#dd#.........",
        "...#ww#.........",
        "...#dd#.........",
        "...#ww#.........",
        "...#ww#########.",
        "...#wwwwwwwwww#.",
        "...#dddddddddd#.",
        "...#ww######ww#.",
        "...#ww#....#ww#.",
        "...#ww#....#ww#.",
        "...#ww#....#ww#.",
        "...#ww#....#ww#.",
        "...####....####.",
    ]
    return {"w": rgb(0xC08A50), "d": rgb(0x8A5A34)}, rows


def ear_card():
    """A big ear side on: the rim round the top, the hollow inside, the dark hole and the lobe."""
    rows = [
        "....#######.....",
        "...#fffffff##...",
        "..#ffffffffff#..",
        "..#ffeeeeeeff#..",
        "..#feeeeeeeef#..",
        "..#feffffffef#..",
        "..#fefeeeefef#..",
        "..#ffeddeefef#..",
        "..#ffeddeefef#..",
        "...#feeeefeef#..",
        "...#fffffeeef#..",
        "....#ffeeeff#...",
        "....#fffffff#...",
        ".....#fffff#....",
        "......#####.....",
        "................",
    ]
    return {"f": rgb(0xF6D2B4), "e": rgb(0xE0A880), "d": rgb(0x8A4A3A)}, rows


def beard_card():
    """A smiling man's face, and a huge bushy beard under it right down to his chest, a moustache on top."""
    rows = [
        "....########....",
        "...#hhhhhhhh#...",
        "..#hhhhhhhhhh#..",
        "..#hffffffffh#..",
        "..#bfkffffkfb#..",
        "..#bffffffffb#..",
        "..#bppfeefppb#..",
        ".#bbbmmmmmmbbb#.",
        ".#bbmmbrrbmmbb#.",
        ".#bbbbbrrbbbbb#.",
        ".#bbbbbbbbbbbb#.",
        ".#bbdbbbbbbdbb#.",
        "..#bbbbbdbbbb#..",
        "...#bbbbbbbb#...",
        "....#bbdbbb#....",
        ".....######.....",
    ]
    return dict(FACE, h=rgb(0x5A3420), b=rgb(0x9A5A2A), m=rgb(0x5A3420), d=rgb(0x7A4420), r=rgb(0xC0504A),
                e=rgb(0xE8B896)), rows


def glue_card():
    """A tall white glue bottle, its orange cap oozing: a blob on the tip and glue running down the cap."""
    rows = [
        "......####......",
        ".....#gggg#.....",
        "......#og#......",
        "......#og#......",
        ".....#oogo#.....",
        ".....#oogo#.....",
        "....#ooggoo#....",
        "....########....",
        "....#wwwwww#....",
        "....#bbbbbb#....",
        "....#bwbbwb#....",
        "....#bbbbbb#....",
        "....#wwwwww#....",
        "....#wwwwww#....",
        "....#wwwwww#....",
        "....########....",
    ]
    return {"o": rgb(0xF08A30), "w": rgb(0xFFFFFF), "b": rgb(0x3A7BD5), "g": rgb(0xFFFFFF)}, rows


def chew_card():
    """A puppy with a big bone in its mouth, chomping on it, crumbs flying off."""
    rows = [
        "................",
        "..##.......##...",
        ".#dd#######dd#..",
        ".#ddbbbbbbbdd#..",
        ".#dbbbbbbbbbd#..",
        "..#bkbbbbbkb#...",
        "..#bbbbbbbbb#...",
        ".##bbbbnbbbb##..",
        "#ww#bbbbbbb#ww#.",
        ".#wwwwwwwwwww#..",
        "#ww#########ww#.",
        ".##bbbbbbbbb##..",
        "..#bbbbbbbbb#...",
        "..#bbb#b#bbb#...",
        "..#bb#.#.#bb#...",
        "..####...####...",
    ]
    rows = [list(r) for r in rows]
    for x, y in ((15, 7), (14, 6), (15, 11), (0, 6), (0, 12), (15, 9)):
        rows[y][x] = "c"
    return {"b": rgb(0xC08A50), "d": rgb(0x6B4A36), "k": rgb(0x2B2222), "n": rgb(0x2B2222),
            "w": rgb(0xF4F0E6), "c": rgb(0xF6D146)}, ["".join(r) for r in rows]


def grew_card():
    """A tiny sprout, an arrow going up, and the same plant grown tall with a flower on top."""
    rows = [
        "...........rrr..",
        "..........rryrr.",
        "...........rrr..",
        "............g...",
        "....a.....llg...",
        "...aaa....llg...",
        "..aaaaa.....gll.",
        "....a.......gll.",
        "....a.......g...",
        "....a.....llg...",
        "....a.....llg...",
        "....a.......gll.",
        ".....l.l....gll.",
        "......g.....g...",
        "......g.....g...",
        "ssssssssssssssss",
    ]
    return {"r": rgb(0xE0405A), "y": rgb(0xF6D146), "g": rgb(0x3E8A3A), "l": rgb(0x5DB04A),
            "a": rgb(0x3A7BD5), "s": rgb(0x7A4E2E)}, rows


def threw_card():
    """A child with an arm flung up and forward, the ball just let go sailing off along a dotted arc."""
    g = Grid(".")
    g.disc(4, 8.6, 2.9, "#")
    g.disc(4, 8.6, 2.1, "f")
    g.dot(5, 8, "k")
    for y in range(11, 16):
        for x in range(1, 8):
            g.dot(x, y, "#" if x in (1, 7) or y == 11 and x in (2, 6) else "s")
    for x, y in ((7, 11), (8, 10), (8, 9), (9, 8), (9, 7)):
        g.dot(x, y, "f")
        g.dot(x + 1, y, "#")
    for x, y in ((8, 11), (9, 9), (10, 7)):
        g.dot(x, y, "#")
    g.dot(9, 6, "f")
    g.dot(10, 6, "f")
    g.dot(9, 5, "#")
    g.dot(10, 5, "#")
    g.dot(11, 6, "#")
    for x, y in ((9, 3), (10, 2)):
        g.dot(x, y, "a")
    g.disc(13.2, 3.2, 2.6, "#")
    g.disc(13.2, 3.2, 1.8, "r")
    g.dot(12, 2, "w")
    return dict(FACE, s=rgb(0x3A7BD5), r=rgb(0xE0405A), w=rgb(0xFFFFFF), a=rgb(0x8A7A6A)), g.done()


def match_card():
    """A single matchstick standing up, its red head alight with a flame."""
    rows = [
        ".......y........",
        "......yy........",
        "......yoy.......",
        ".....yoooy......",
        ".....yoooy......",
        "......yoy.......",
        "......#rr#......",
        "......#rr#......",
        ".......ww.......",
        "......#ww#......",
        "......#ww#......",
        "......#ww#......",
        "......#ww#......",
        "......#ww#......",
        "......#ww#......",
        "......####......",
    ]
    return {"y": rgb(0xF6D146), "o": rgb(0xF08A30), "r": rgb(0xD0342C), "w": rgb(0xE8C890)}, rows


def catch_card():
    """Two open hands held up side by side, a ball dropping down into them, speed lines above it."""
    rows = [
        ".....a.a.a......",
        "......####......",
        ".....#rrrr#.....",
        ".....#rwrr#.....",
        ".....#rrrr#.....",
        "......####......",
        ".#.#.#....#.#.#.",
        "#f#f#f#..#f#f#f#",
        "#f#f#f#..#f#f#f#",
        "#fffff#..#fffff#",
        "#ffffff##ffffff#",
        "#ffffff##ffffff#",
        ".#fffff##fffff#.",
        "..#fff#..#fff#..",
        "..#sss#..#sss#..",
        "..#sss#..#sss#..",
    ]
    return {"f": rgb(0xF6D2B4), "s": rgb(0x3A7BD5), "r": rgb(0xE0405A), "w": rgb(0xFFFFFF),
            "a": rgb(0x8A7A6A)}, rows


def fetch_card():
    """A puppy running flat out with a stick across its mouth, legs stretched, speed lines behind it."""
    rows = [
        "................",
        "................",
        "..........####..",
        ".........#bbbb#.",
        "........#bbkbbb#",
        "........#ddbbbn#",
        "........#ddbbb#.",
        "#.....##tttttttt",
        ".##..#bbbbbbb#..",
        "aa.##bbbbbbbbb#.",
        "...#bbbbbbbbbb#.",
        "aa.#bbbbbbbbbb#.",
        "...#bb#####bbb#.",
        "..#bb#....#bb#..",
        ".#bb#......#bb#.",
        ".###........###.",
    ]
    return {"b": rgb(0xC08A50), "d": rgb(0x6B4A36), "k": rgb(0x2B2222), "n": rgb(0x2B2222),
            "t": rgb(0x6B3A1E), "a": rgb(0x8A7A6A)}, rows


def hatch_card():
    """An egg cracked in two, the top lifted off, a yellow chick popping its head out."""
    rows = [
        ".....######.....",
        "....#wwwwww#....",
        "...#w#v#v#w#....",
        "...##.#.#.##....",
        ".....####.......",
        "....#yyyy#......",
        "...#yykyyy#.....",
        "...#yyyyyoo#....",
        "..#y#yyyyy#.....",
        "..#wv#v#v#vw#...",
        ".#ww#w#w#w#ww#..",
        ".#wwwwwwwwwwww#.",
        ".#wwwwwwwwwwww#.",
        "..#wwwwwwwwww#..",
        "...#wwwwwwww#...",
        "....########....",
    ]
    return {"w": rgb(0xF4F0E6), "v": rgb(0xF4F0E6), "y": rgb(0xF6D146), "k": rgb(0x2B2222),
            "o": rgb(0xF08A30)}, rows


def watch_card():
    """A wristwatch: a strap top and bottom, a round face with two hands, the winding knob."""
    g = Grid(".")
    for y in range(16):
        for x in range(5, 11):
            g.dot(x, y, "#" if x in (5, 10) else "s")
    for y in (2, 13):
        for x in (6, 9):
            g.dot(x, y, "d")
    g.disc(8, 8, 5.4, "#")
    g.disc(8, 8, 4.6, "o")
    g.disc(8, 8, 3.6, "w")
    for y in range(5, 8):
        g.dot(7, y, "k")
    for x in range(8, 11):
        g.dot(x, 7, "k")
    g.dot(7, 8, "k")
    g.dot(14, 7, "#")
    g.dot(14, 8, "#")
    return {"s": rgb(0x3A7BD5), "d": rgb(0x24508A), "o": rgb(0xE0A830), "w": rgb(0xFFFFFF),
            "k": rgb(0x2B2222)}, g.done()


def phone_card():
    """A phone ringing: a screen with a green call button on it, and ring lines shaking off both sides."""
    rows = [
        "....########....",
        "...#kkkkkkkk#...",
        "...#kkk##kkk#...",
        "...#ssssssss#...",
        "l..#ssssssss#..l",
        ".l.#ssssssss#.l.",
        "l..#sssggsss#..l",
        ".l.#ssgggsss#.l.",
        "l..#ssgggsss#..l",
        "...#sssgggss#...",
        "...#ssssssss#...",
        "...#ssssssss#...",
        "...#kkkkkkkk#...",
        "...#kkkwwkkk#...",
        "...#kkkkkkkk#...",
        "....########....",
    ]
    return {"k": rgb(0x3A3A42), "s": rgb(0x8FC8F0), "g": rgb(0x5DB04A), "w": rgb(0xA8A8B0),
            "l": rgb(0x3A7BD5)}, rows


def knee_card():
    """A leg bent up side on, shorts on the thigh, a plaster on the round of the knee."""
    rows = [
        "................",
        "................",
        "######..........",
        "sssss######.....",
        "ssssssfffff##...",
        "sssssfffffffp#..",
        "ssssssfffffppp#.",
        "######fffffppp#.",
        ".....#######fp#.",
        "...........#ff#.",
        "...........#ff#.",
        "...........#ff#.",
        "...........#ff#.",
        "........####ff#.",
        ".......#fffffff#",
        "........########",
    ]
    return {"s": rgb(0x3A7BD5), "f": rgb(0xF6D2B4), "p": rgb(0xF0B080)}, rows


def _rope(g, pts, r, steps=10):
    """A thick rope along the points: its outline under it, then the twist of it striped along its length."""
    path = []
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        path += [(x0 + (x1 - x0) * i / steps, y0 + (y1 - y0) * i / steps) for i in range(steps)]
    path.append(pts[-1])
    for cx, cy in path:
        g.disc(cx, cy, r + 0.8, "#")
    for i, (cx, cy) in enumerate(path):
        g.disc(cx, cy, r, "d" if i % 7 == 3 else "r")


def knot_card():
    """A thick rope coming in from both sides and tied in the middle in one big loop that crosses itself."""
    g = Grid(".")
    _rope(g, ((-1, 12), (3, 12), (6, 10.5), (9.5, 8), (11, 5.5), (10, 2.8), (7.5, 2), (5, 3.2), (4.5, 6)), 1.0)
    _rope(g, ((4.5, 6), (6, 8.5), (9, 11), (12, 12), (17, 12)), 1.0)
    return {"r": rgb(0xE0BC7A), "d": rgb(0xC09A5A)}, g.done()


def knock_card():
    """A fist rapping on a wooden door, and knock lines bursting off it where it hits."""
    rows = [
        "########........",
        "#wwwwww#........",
        "#w####w#........",
        "#w#dd#w#........",
        "#w#dd#w#l.......",
        "#w####w#.l####..",
        "#wwwwww#.#ffff#.",
        "#wwwwwy#l#eeef##",
        "#wwwwww#.#ffffss",
        "#w####w#.l#eefss",
        "#w#dd#w#l..#ffss",
        "#w#dd#w#....####",
        "#w####w#........",
        "#wwwwww#........",
        "#wwwwww#........",
        "########........",
    ]
    return {"w": rgb(0xA8743E), "d": rgb(0x8A5A34), "y": rgb(0xF6D146), "f": rgb(0xF6D2B4),
            "e": rgb(0xD8A888), "s": rgb(0x3A7BD5), "l": rgb(0x2B2222)}, rows


def knight_card():
    """A knight's helmet: tall shining steel, a black slit to see through, a red plume flying off the top."""
    rows = [
        ".......rrrr.....",
        "......rrrrrr....",
        "......rr..rr....",
        ".....######.....",
        "....#mmmwmm#....",
        "...#mmmmwmmm#...",
        "..#mmmmmwmmmm#..",
        "..#mmmmmwmmmm#..",
        "..#kkkkkkkkkk#..",
        "..#mmmmmwmmmm#..",
        "..#mmhmhmhmhm#..",
        "..#mmmmmwmmmm#..",
        "..#mmhmhmhmhm#..",
        "..#mmmmmwmmmm#..",
        "...#mmmmmmmm#...",
        "....########....",
    ]
    return {"r": rgb(0xD0342C), "m": rgb(0xB8BCC6), "w": rgb(0xE4E8EE), "h": rgb(0x55586A),
            "k": rgb(0x14121A)}, rows


def wrist_card():
    """An open hand held up, a bright striped band round the wrist, an arrow pointing at it."""
    rows = [
        "....#.#.#.......",
        "...#f#f#f#......",
        "...#f#f#f##.....",
        "...#f#f#f#f#....",
        "...#fffffff#....",
        "#..#fffffff#....",
        "#f##fffffff#....",
        "#ff#ffffff#.....",
        ".#fffffffff#....",
        "..#ffffffff#....",
        "...#rrrrrr#..a..",
        "...#yyyyyy#.aaaa",
        "...#rrrrrr#..a..",
        "...#ffffff#.....",
        "...#ffffff#.....",
        "...#ffffff#.....",
    ]
    return {"f": rgb(0xF6D2B4), "r": rgb(0xE0405A), "y": rgb(0xFFFFFF), "a": rgb(0x2B2222)}, rows


def wrap_card():
    """A present done up in red paper, a yellow ribbon both ways round it and a big bow on top."""
    rows = [
        "....###..###....",
        "...#yyy##yyy#...",
        "...#y#yyyy#y#...",
        "....###yy###....",
        ".#############..",
        ".#rrrrryyrrrr#..",
        ".#############..",
        "..#rrrryyrrr#...",
        "..#rwrryyrwr#...",
        "..#rrrryyrrr#...",
        "..#yyyyyyyyy#...",
        "..#rrrryyrrr#...",
        "..#rrwryyrrw#...",
        "..#rrrryyrrr#...",
        "..###########...",
        "................",
    ]
    return {"r": rgb(0xD0342C), "y": rgb(0xF6D146), "w": rgb(0xF08A8A)}, rows


def sunny_card():
    """A big round smiling sun, its rays all round it."""
    g = Grid(".")
    for x, y in ((7, 0), (8, 0), (7, 15), (8, 15), (0, 7), (0, 8), (15, 7), (15, 8),
                 (2, 2), (3, 3), (13, 2), (12, 3), (2, 13), (3, 12), (13, 13), (12, 12)):
        g.dot(x, y, "o")
    g.disc(8, 8, 5.6, "#")
    g.disc(8, 8, 4.8, "y")
    for x, y in ((6, 6), (6, 7), (9, 6), (9, 7), (5, 9), (6, 10), (7, 10), (8, 10), (9, 10), (10, 9)):
        g.dot(x, y, "k")
    for x, y in ((4, 8), (11, 8)):
        g.dot(x, y, "p")
    return {"y": rgb(0xF6D146), "o": rgb(0xF08A30), "k": rgb(0x2B2222), "p": rgb(0xF29BAE)}, g.done()


def windy_card():
    """Gusts of wind curling across the card, and leaves tumbling along on them."""
    rows = [
        "................",
        "...........bb...",
        "..........b..b..",
        "bbbbbbbbbbb..b..",
        "...........bb...",
        "...ll...........",
        "..llg....pp.....",
        "...g....ppp.....",
        "..........bbb...",
        "bbbbbbbbbbb..b..",
        "...........b.b..",
        "............b...",
        "....pp..........",
        "...ppp..bbbbb...",
        "..bbbbbb.....b..",
        "........bbbbb...",
    ]
    return {"b": rgb(0x5A9AD8), "l": rgb(0x5DB04A), "g": rgb(0x3E8A3A), "p": rgb(0xF29BAE)}, rows


CARDS.update({"foot": foot_card(), "woof": woof_card(), "hair": hair_card(), "chair": chair_card(), "ear": ear_card(),
              "beard": beard_card(), "glue": glue_card(), "chew": chew_card(), "grew": grew_card(),
              "threw": threw_card(), "match": match_card(), "catch": catch_card(), "fetch": fetch_card(),
              "hatch": hatch_card(), "watch": watch_card(), "phone": phone_card(), "knee": knee_card(),
              "knot": knot_card(), "knock": knock_card(), "knight": knight_card(), "wrist": wrist_card(),
              "wrap": wrap_card(), "sunny": sunny_card(), "windy": windy_card()})


def card(name):
    palette, rows = CARDS[name]
    assert all(len(r) == len(rows) for r in rows), name
    return [[CLEAR if ch == "." else OUT if ch == "#" else palette[ch] for ch in row] for row in rows]


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n")


def cube(lo, hi, texture, uv_full=False):
    faces = {}
    for side in ("north", "south", "east", "west", "up", "down"):
        faces[side] = {"texture": texture}
    return {"from": list(lo), "to": list(hi), "faces": faces}


def turned(element, axis, angle, origin):
    element["rotation"] = {"origin": list(origin), "axis": axis, "angle": angle}
    return element


def ring(cx, cy, r, z0, z1, t, texture):
    """An open octagon standing up, facing north: eight bars round (cx, cy)."""
    k = r * 0.41
    bars = [cube((cx - k, cy + r - t, z0), (cx + k, cy + r, z1), texture),
            cube((cx - k, cy - r, z0), (cx + k, cy - r + t, z1), texture),
            cube((cx - r, cy - k, z0), (cx - r + t, cy + k, z1), texture),
            cube((cx + r - t, cy - k, z0), (cx + r, cy + k, z1), texture)]
    d = (r + k) / 2 - t * 0.354
    for sx in (-1, 1):
        for sy in (-1, 1):
            bar = cube((cx + sx * d - k - t / 4, cy + sy * d - t / 2, z0),
                       (cx + sx * d + k + t / 4, cy + sy * d + t / 2, z1), texture)
            bars.append(turned(bar, "z", -45 if sx == sy else 45, (cx + sx * d, cy + sy * d, (z0 + z1) / 2)))
    return bars


# Small things show bigger in the inventory.
GUI_SCALE = {"bin": 0.7, "fork": 0.8, "mug": 0.85, "jar": 0.8, "corn": 0.8}


def model(elements, textures, display=None):
    settle(elements)
    data = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    if display:
        data["display"] = display
    return data


# Worn on the head as a carved pumpkin is: model space with the head about 1.6 to 14.4 each way.
HEAD = {"gui": {"rotation": [25, 135, 0], "translation": [0, -7, 0], "scale": [0.9, 0.9, 0.9]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
        "fixed": {"rotation": [0, 0, 0], "scale": [1, 1, 1]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.6, 0.6, 0.6]}}

# Worn things: 3D, sized to a head (8 units) and drawn with vanilla wool.
WORN = {
    # A baseball cap: a red crown, a white button, a brim out over the eyes (north).
    "cap": ({"crown": "minecraft:block/red_wool", "button": "minecraft:block/white_wool"}, [
        cube((1.2, 13.4, 1.2), (14.8, 16.6, 14.8), "#crown"),
        cube((2.4, 16.6, 2.4), (13.6, 17.6, 13.6), "#crown"),
        cube((7.4, 17.6, 7.4), (8.6, 18.2, 8.6), "#button"),
        cube((2.4, 13.4, -4.2), (13.6, 14.0, 1.2), "#crown"),
    ]),
    # A wig: curly hair over the top, the back and the sides, open at the face.
    "wig": ({"hair": "minecraft:block/orange_wool"}, [
        cube((0.8, 14.2, 0.8), (15.2, 17.4, 15.2), "#hair"),
        cube((0.8, 2.5, 13.6), (15.2, 14.2, 15.2), "#hair"),
        cube((0.8, 4.5, 0.8), (2.2, 14.2, 13.6), "#hair"),
        cube((13.8, 4.5, 0.8), (15.2, 14.2, 13.6), "#hair"),
        cube((2.2, 12.2, 0.8), (13.8, 14.2, 2.0), "#hair"),
    ]),
}

# Blocks: placeable, facing whoever put them down (north is the front), over vanilla textures.
BLOCKS = {
    "bin": ({"side": "minecraft:block/light_gray_concrete", "lid": "minecraft:block/iron_block", "rim": "minecraft:block/gray_concrete"}, [
        cube((3.5, 0, 3.5), (12.5, 12, 12.5), "#side"),
        cube((3, 12, 3), (13, 13.2, 13), "#lid"),
        cube((6.5, 13.2, 7.5), (9.5, 14, 8.5), "#rim"),
    ], (3, 0, 3, 13, 14, 13), "minecraft:gray_concrete"),
    "tub": ({"tub": "minecraft:block/white_concrete", "water": "minecraft:block/light_blue_concrete", "foot": "minecraft:block/gold_block", "tap": "minecraft:block/iron_block"}, [
        cube((0.5, 1.5, 2), (15.5, 3, 14), "#tub"),
        cube((0.5, 3, 2), (15.5, 8, 3.2), "#tub"),
        cube((0.5, 3, 12.8), (15.5, 8, 14), "#tub"),
        cube((0.5, 3, 3.2), (1.7, 8, 12.8), "#tub"),
        cube((14.3, 3, 3.2), (15.5, 8, 12.8), "#tub"),
        cube((1.7, 3, 3.2), (14.3, 6.5, 12.8), "#water"),
        cube((1.5, 0, 3), (3, 1.5, 4.5), "#foot"),
        cube((13, 0, 3), (14.5, 1.5, 4.5), "#foot"),
        cube((1.5, 0, 11.5), (3, 1.5, 13), "#foot"),
        cube((13, 0, 11.5), (14.5, 1.5, 13), "#foot"),
        cube((14, 8, 7.4), (15, 10, 8.6), "#tap"),
        cube((13, 9, 7.4), (14, 10, 8.6), "#tap"),
    ], (0.5, 0, 2, 15.5, 10, 14), "minecraft:white_concrete"),
    # A cardboard box, open at the top, its four flaps folded out: something to put things in.
    "box": ({"side": "minecraft:block/sandstone_top", "inside": "minecraft:block/sandstone_bottom", "flap": "minecraft:block/sandstone_bottom"}, [
        cube((2, 0, 2), (14, 1, 14), "#inside"),
        cube((2, 0, 2), (14, 9, 2.8), "#side"),
        cube((2, 0, 13.2), (14, 9, 14), "#side"),
        cube((2, 0, 2.8), (2.8, 9, 13.2), "#side"),
        cube((13.2, 0, 2.8), (14, 9, 13.2), "#side"),
        turned(cube((2.2, 9, 2), (13.8, 13, 2.5), "#flap"), "x", -45, (8, 9, 2)),
        turned(cube((2.2, 9, 13.5), (13.8, 13, 14), "#flap"), "x", 45, (8, 9, 14)),
        turned(cube((2, 9, 2.6), (2.5, 12.4, 13.4), "#flap"), "z", 22.5, (2, 9, 8)),
        turned(cube((13.5, 9, 2.6), (14, 12.4, 13.4), "#flap"), "z", -22.5, (14, 9, 8)),
    ], (2, 0, 2, 14, 9, 14), "minecraft:sandstone"),
    # A glass jar, open, its screw thread at the neck: for putting things in.
    "jar": ({"glass": "learning-blocks-justfatlard:block/prop_jar", "rim": "minecraft:block/iron_block", "base": "learning-blocks-justfatlard:block/prop_jar_base"}, [
        cube((5, 0, 5), (11, 0.6, 11), "#base"),
        cube((5, 0.6, 5), (11, 8, 5.6), "#glass"),
        cube((5, 0.6, 10.4), (11, 8, 11), "#glass"),
        cube((5, 0.6, 5.6), (5.6, 8, 10.4), "#glass"),
        cube((10.4, 0.6, 5.6), (11, 8, 10.4), "#glass"),
        cube((5.6, 8, 5.6), (10.4, 9, 6.2), "#glass"),
        cube((5.6, 8, 9.8), (10.4, 9, 10.4), "#glass"),
        cube((5.6, 8, 6.2), (6.2, 9, 9.8), "#glass"),
        cube((9.8, 8, 6.2), (10.4, 9, 9.8), "#glass"),
        cube((5.8, 9, 5.8), (10.2, 10, 10.2), "#rim"),
    ], (5, 0, 5, 11, 10, 11), "minecraft:glass"),
    # A desk fan: a round guard, blades inside, a motor behind, on a stand.
    "fan": ({"body": "minecraft:block/white_concrete", "guard": "minecraft:block/light_gray_concrete", "blade": "minecraft:block/light_blue_concrete", "hub": "minecraft:block/blue_concrete"}, [
        cube((4.5, 0, 5), (11.5, 1, 11), "#body"),
        cube((7.4, 1, 8), (8.6, 6, 9.2), "#body"),
        cube((6.8, 8.4, 8.6), (9.2, 11.6, 11), "#body"),
        cube((7.2, 9.2, 7.6), (8.8, 10.8, 8.6), "#hub"),
        turned(cube((7.4, 10.8, 7.9), (8.6, 14, 8.3), "#blade"), "z", 22.5, (8, 10, 8)),
        turned(cube((7.4, 6, 7.9), (8.6, 9.2, 8.3), "#blade"), "z", 22.5, (8, 10, 8)),
        turned(cube((4, 9.4, 7.9), (7.2, 10.6, 8.3), "#blade"), "z", 22.5, (8, 10, 8)),
        turned(cube((8.8, 9.4, 7.9), (12, 10.6, 8.3), "#blade"), "z", 22.5, (8, 10, 8)),
    ] + ring(8, 10, 4.6, 7.4, 8.4, 0.6, "#guard") + [cube((7.6, 6, 7.6), (8.4, 10, 8.6), "#guard")],
        (4.5, 0, 5, 11.5, 15, 11), "minecraft:white_concrete"),
    # A mop standing on its head: a wooden handle, a band, a heap of white strings.
    "mop": ({"handle": "minecraft:block/stripped_birch_log", "band": "minecraft:block/blue_concrete", "strings": "minecraft:block/white_wool"}, [
        cube((7.5, 4, 7.5), (8.5, 16, 8.5), "#handle"),
        cube((7, 3.4, 7), (9, 4.8, 9), "#band"),
        cube((5.5, 1.4, 5.5), (10.5, 3.6, 10.5), "#strings"),
        turned(cube((4, 0.4, 6), (5.6, 3.2, 10), "#strings"), "z", 22.5, (5.6, 3.2, 8)),
        turned(cube((10.4, 0.4, 6), (12, 3.2, 10), "#strings"), "z", -22.5, (10.4, 3.2, 8)),
        turned(cube((6, 0.4, 4), (10, 3.2, 5.6), "#strings"), "x", -22.5, (8, 3.2, 5.6)),
        turned(cube((6, 0.4, 10.4), (10, 3.2, 12), "#strings"), "x", 22.5, (8, 3.2, 10.4)),
    ], (5, 0, 5, 11, 16, 11), "minecraft:white_wool"),
    # An ear of corn on its side, the husk peeled back at the stalk end.
    "corn": ({"cob": "learning-blocks-justfatlard:block/prop_corn", "husk": "minecraft:block/lime_terracotta", "stalk": "minecraft:block/green_terracotta"}, [
        cube((4, 0.6, 6), (12.6, 4.4, 10), "#cob"),
        cube((12.6, 1.2, 6.6), (13.6, 3.8, 9.4), "#cob"),
        cube((1, 1.6, 7.4), (3, 3.4, 8.6), "#stalk"),
        cube((3, 0, 5.6), (6.6, 0.6, 10.4), "#husk"),
        turned(cube((2.4, 0.4, 5.2), (6.4, 4.2, 5.8), "#husk"), "y", -22.5, (3.4, 2, 5.6)),
        turned(cube((2.4, 0.4, 10.2), (6.4, 4.2, 10.8), "#husk"), "y", 22.5, (3.4, 2, 10.4)),
        turned(cube((2.4, 4.4, 6.2), (6, 5, 9.8), "#husk"), "z", 22.5, (3, 4.4, 8)),
    ], (1, 0, 5, 13.6, 5, 11), "minecraft:hay_block"),
    # A mug: a drink inside, a handle at the side.
    "mug": ({"mug": "minecraft:block/white_concrete", "band": "minecraft:block/red_concrete", "drink": "minecraft:block/brown_concrete"}, [
        cube((5, 0, 5), (11, 6, 11), "#mug"),
        cube((5, 6, 5), (11, 7, 5.6), "#mug"),
        cube((5, 6, 10.4), (11, 7, 11), "#mug"),
        cube((5, 6, 5.6), (5.6, 7, 10.4), "#mug"),
        cube((10.4, 6, 5.6), (11, 7, 10.4), "#mug"),
        cube((5.6, 5.6, 5.6), (10.4, 6.2, 10.4), "#drink"),
        cube((4.9, 4.2, 4.9), (11.1, 5, 11.1), "#band"),
        cube((11, 1.4, 7.3), (12.8, 2.2, 8.7), "#mug"),
        cube((12, 2.2, 7.3), (12.8, 4.8, 8.7), "#mug"),
        cube((11, 4.8, 7.3), (12.8, 5.6, 8.7), "#mug"),
    ], (5, 0, 5, 13, 7, 11), "minecraft:white_concrete"),
    # A school desk: a wooden top on metal legs, a shelf under it for books.
    "desk": ({"top": "minecraft:block/oak_planks", "leg": "minecraft:block/gray_concrete", "shelf": "minecraft:block/light_gray_concrete"}, [
        cube((1, 10, 2.5), (15, 11, 13.5), "#top"),
        cube((1.5, 0, 3), (2.5, 10, 4), "#leg"),
        cube((13.5, 0, 3), (14.5, 10, 4), "#leg"),
        cube((1.5, 0, 12), (2.5, 10, 13), "#leg"),
        cube((13.5, 0, 12), (14.5, 10, 13), "#leg"),
        cube((2.5, 8, 4), (13.5, 8.6, 12.5), "#shelf"),
        cube((2.5, 8.6, 12), (13.5, 10, 12.5), "#shelf"),
    ], (1, 0, 2.5, 15, 11, 13.5), "minecraft:oak_planks"),
    # A big fork lying flat, corner to corner.
    "fork": ({"metal": "minecraft:block/iron_block"}, [
        turned(cube((7.1, 0, 0.6), (8.9, 1.2, 8.6), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((6.5, 0, 8.6), (9.5, 1.2, 10.2), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((5.4, 0, 10.2), (10.6, 1.2, 11.4), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((5.4, 0, 11.4), (6.4, 1.2, 15.4), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((6.8, 0, 11.4), (7.8, 1.2, 15.4), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((8.2, 0, 11.4), (9.2, 1.2, 15.4), "#metal"), "y", 45, (8, 0, 8)),
        turned(cube((9.6, 0, 11.4), (10.6, 1.2, 15.4), "#metal"), "y", 45, (8, 0, 8)),
    ], (2, 0, 2, 14, 1.2, 14), "minecraft:iron_block"),
}

NAMES = {"bin": "Bin", "tub": "Bathtub", "box": "Box", "jar": "Jar", "fan": "Fan", "mop": "Mop", "corn": "Corn",
         "mug": "Mug", "desk": "Desk", "fork": "Fork"}


def kernels():
    """An ear of corn's kernels: 64 square, four pixels a model unit, so each little kernel is a
    rounded two-by-two pixel bead in neat rows, a darker seam between them."""
    seam, kernel, shine, low = rgb(0xC98F1C), rgb(0xF5C842), rgb(0xFFE88A), rgb(0xE0AA2A)
    px = [[seam] * 64 for _ in range(64)]
    for row in range(0, 64, 3):
        offset = (row // 3) % 2
        for col in range(offset, 64, 3):
            for dy in range(2):
                for dx in range(2):
                    if row + dy < 64 and col + dx < 64:
                        px[row + dy][col + dx] = shine if (dx, dy) == (0, 0) else low if (dx, dy) == (1, 1) else kernel
    return px


def glass(base=False):
    """The jar's glass, opaque but pale and shiny: a blue-white pane with a bright streak."""
    pale, edge, shine = rgb(0xA9DDEB), rgb(0x6FB3C8), rgb(0xFFFFFF)
    px = [[pale] * 16 for _ in range(16)]
    for i in range(16):
        px[i][0] = px[i][15] = edge
        if base:
            px[0][i] = px[15][i] = edge
        else:
            px[i][3] = px[i][4] = shine
            px[i][11] = rgb(0xD4F0F7)
    return px

BLOCK_DISPLAY = {"gui": {"rotation": [30, 225, 0], "scale": [0.625, 0.625, 0.625]},
                 "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
                 "fixed": {"rotation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
                 "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
                 "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.4, 0.4, 0.4]}}


def main():
    # The cap and the wig as worn: the toy items (generate_toys.py) use these on the head.
    for name, (textures, elements) in WORN.items():
        textures = dict(textures)
        textures["particle"] = next(iter(textures.values()))
        write(ASSETS / f"models/item/{name}.json", model(elements, textures, HEAD))
    for name in CARDS:
        write_png(ASSETS / f"textures/card/{name}.png", card(name))
    write_png(ASSETS / "textures/block/prop_jar.png", glass())
    write_png(ASSETS / "textures/block/prop_corn.png", kernels())
    write_png(ASSETS / "textures/block/prop_jar_base.png", glass(base=True))
    turn = {"north": 0, "east": 90, "south": 180, "west": 270}
    for name, (textures, elements, shape, base) in BLOCKS.items():
        textures = dict(textures)
        textures["particle"] = next(iter(textures.values()))
        display = json.loads(json.dumps(BLOCK_DISPLAY))
        display["gui"] = icon_fit.gui(elements, [30, 225, 0], GUI_SCALE.get(name, 0.625))
        write(ASSETS / f"models/block/{name}.json", model(elements, textures, display))
        write(ASSETS / f"blockstates/{name}.json", {"variants": {f"facing={f}": {"model": f"{NS}:block/{name}", "y": y} for f, y in turn.items()}})
        write(ASSETS / f"items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{name}"}})
        write(DATA / f"loot_table/blocks/{name}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{name}"}],
                       "condition": {"type": "minecraft:survives_explosion"}}],
            "random_sequence": f"{NS}:blocks/{name}",
        })
    lang_path = ASSETS / "lang/en_us.json"
    lang = json.loads(lang_path.read_text()) if lang_path.exists() else {}
    for name in BLOCKS:
        lang[f"block.{NS}.{name}"] = NAMES[name]
    lang_path.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n")
    print(f"Wrote {len(WORN)} worn models, {len(CARDS)} picture cards and {len(BLOCKS)} prop blocks")

if __name__ == "__main__":
    main()
