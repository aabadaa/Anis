"""Draws Anis's launcher icon (option C) and the ongoing-notification icon as Android vector drawables.

The name أنيس is shaped with HarfBuzz (hb-shape) in Reem Kufi at weight 600 and turned into outlines
with fontTools, so the icon needs no font at run time.
Reem Kufi is not bundled with the app: get it (SIL Open Font License 1.1) from
https://github.com/google/fonts/tree/main/ofl/reemkufi. Needs fontTools (pip install fonttools)
and hb-shape (HarfBuzz utilities).
Usage: python3 scripts/draw_icons.py <ReemKufi[wght].ttf> app/src/main/res
"""
import json
import math
import os
import subprocess
import sys
import tempfile

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

font_path, res_dir = sys.argv[1], sys.argv[2]
K = 0.7654  # inner radius of the khatam, cos 45 / cos 22.5


def pt(cx, cy, r, deg):
    a = math.radians(deg)
    return cx + r * math.cos(a), cy + r * math.sin(a)


def star_path(cx, cy, outer, inner, n, start=-90.0):
    pts = [pt(cx, cy, outer if i % 2 == 0 else inner, start + i * 180.0 / n) for i in range(2 * n)]
    return 'M' + ' L'.join('%.3f,%.3f' % p for p in pts) + ' Z'


def circle_path(cx, cy, r):
    return 'M%.3f,%.3f a%.3f,%.3f 0 1,0 %.3f,0 a%.3f,%.3f 0 1,0 %.3f,0 Z' % (cx - r, cy, r, r, 2 * r, r, r, -2 * r)


# --- The name, shaped and outlined -------------------------------------------------------------
var_font = TTFont(font_path)
static = instantiateVariableFont(var_font, {'wght': 600})
tmp = os.path.join(tempfile.mkdtemp(), 'reemkufi600.ttf')
static.save(tmp)
font = TTFont(tmp)
upm = font['head'].unitsPerEm
glyph_set = font.getGlyphSet()

shaped = json.loads(subprocess.check_output(
    ['hb-shape', '--font-file=' + tmp, '--output-format=json', '--no-glyph-names', '--text=أنيس'],
))
order = font.getGlyphOrder()
total_advance = sum(g['ax'] for g in shaped)

FONT_SIZE = 17.0  # in the icon's 108-unit space
BASELINE = 60.2
scale = FONT_SIZE / upm
start_x = 54.0 - total_advance * scale / 2

pen = SVGPathPen(glyph_set, ntos=lambda v: '%.3f' % v)
x = 0
for g in shaped:  # hb-shape gives glyphs in visual order, left to right
    name = order[g['g']]
    # font units -> icon units, with y flipped
    t = (scale, 0, 0, -scale, start_x + (x + g['dx']) * scale, BASELINE - g['dy'] * scale)
    glyph_set[name].draw(TransformPen(pen, t))
    x += g['ax']
name_path = pen.getCommands()

# --- The icon -----------------------------------------------------------------------------------
rim = ' '.join(circle_path(*pt(54, 54, 34.6, -90 + 15 * i), 0.75) for i in range(24))
tips = ' '.join(circle_path(*pt(54, 54, 31.5 - 3.2, -90 + 45 * i), 0.9) for i in range(8))
frame = star_path(54, 54, 31.5, 31.5 * K, 8)
frame_in = star_path(54, 54, 28.6, 28.6 * K, 8)

GOLD_V = '''<aapt:attr name="{attr}">
                <gradient android:type="linear" android:startX="54" android:startY="{y0}" android:endX="54" android:endY="{y1}">
                    <item android:offset="0" android:color="#FFF7E3A3" />
                    <item android:offset="0.55" android:color="#FFE6C77E" />
                    <item android:offset="1" android:color="#FFB8913F" />
                </gradient>
            </aapt:attr>'''

foreground = '''<?xml version="1.0" encoding="utf-8"?>
<!--
    Anis's launcher icon: the name أنيس in Kufic inside an 8-point star (the khatam), with a rim of
    gold dots. The name is Reem Kufi (SIL Open Font License 1.1) at weight 600, turned into outlines.
    Drawn by scripts/draw_icons.py; do not edit by hand.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:fillColor="#FFE6C77E" android:pathData="{rim}" />
    <path android:fillColor="#FF0B2A22" android:strokeWidth="1.1" android:strokeLineJoin="round" android:pathData="{frame}">
        {stroke}
    </path>
    <path android:fillColor="#00000000" android:strokeColor="#99E6C77E" android:strokeWidth="0.45" android:strokeLineJoin="round" android:pathData="{frame_in}" />
    <path android:fillColor="#FFF7E3A3" android:pathData="{tips}" />
    <path android:pathData="{name}">
        {fill}
    </path>
</vector>
'''.format(
    rim=rim,
    frame=frame,
    frame_in=frame_in,
    tips=tips,
    name=name_path,
    stroke=GOLD_V.format(attr='android:strokeColor', y0='22.5', y1='85.5'),
    fill=GOLD_V.format(attr='android:fillColor', y0='44', y1='64'),
)

background = '''<?xml version="1.0" encoding="utf-8"?>
<!-- The launcher icon's ground: deep emerald, lit a little from the upper left. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0 H108 V108 H0 Z">
        <aapt:attr name="android:fillColor">
            <gradient android:type="radial" android:centerX="47.2" android:centerY="44.6" android:gradientRadius="56">
                <item android:offset="0" android:color="#FF173F35" />
                <item android:offset="0.6" android:color="#FF0A231D" />
                <item android:offset="1" android:color="#FF030E0B" />
            </gradient>
        </aapt:attr>
    </path>
</vector>
'''

ongoing_star = star_path(12, 12, 11, 11 * K, 8)
ongoing_hole = star_path(12, 12, 8.6, 8.6 * K, 8)
ongoing = '''<?xml version="1.0" encoding="utf-8"?>
<!-- An 8-point star with a jewel at its heart: the monochrome icon of the ongoing counting notification. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path android:fillColor="#FFFFFFFF" android:fillType="evenOdd" android:pathData="{outer} {hole}" />
    <path android:fillColor="#FFFFFFFF" android:pathData="{dot}" />
</vector>
'''.format(outer=ongoing_star, hole=ongoing_hole, dot=star_path(12, 12, 4.4, 4.4 * K, 8))

os.makedirs(os.path.join(res_dir, 'drawable'), exist_ok=True)
for name, text in [('ic_launcher_foreground.xml', foreground), ('ic_launcher_background.xml', background), ('ic_ongoing.xml', ongoing)]:
    with open(os.path.join(res_dir, 'drawable', name), 'w', encoding='utf-8') as f:
        f.write(text)
print('glyphs:', [order[g['g']] for g in shaped], 'advance', total_advance, 'name path chars', len(name_path))
