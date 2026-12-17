#!/usr/bin/env python3
"""Check the annotated ownership map and all recoil-frame assemblies against 0.9.17."""
import argparse
import io
import json
from pathlib import Path
import zipfile

import numpy as np
from PIL import Image, ImageDraw
from check_visual_alignment import ROOT, PARTS, ORIGIN, CANVAS, get_hull, assemble


def current_sprite(path):
    return Image.open(ROOT / path).convert('RGBA')


def verify(baseline):
    reference = json.loads((ROOT / 'tests/seam_reference.json').read_text())
    polygons = reference['polygons']
    offset_x, offset_y = 121, 40
    core = get_hull(PARTS[0])
    positions = [[0, 0]] + [s['locations'] for s in core['weaponSlots'] if s['type'] == 'STATION_MODULE']
    actual_owner = np.zeros(CANVAS[::-1], dtype=np.uint8)
    for index, (name, position) in enumerate(zip(PARTS, positions), 1):
        hull = get_hull(name)
        sprite = current_sprite(hull['spriteName'])
        x = round(ORIGIN[0] - position[1] - hull['center'][0])
        y = round(ORIGIN[1] - position[0] - (hull['height'] - hull['center'][1]))
        region = actual_owner[y:y+sprite.height, x:x+sprite.width]
        occupied = np.asarray(sprite)[:, :, 3] > 0
        assert not np.any(region[occupied]), ('overlapping ownership', name)
        region[occupied] = index
    visible = actual_owner > 0
    expected_owner = np.zeros_like(actual_owner)
    expected_owner[visible] = 1
    for name, points in polygons.items():
        mask = Image.new('L', CANVAS)
        ImageDraw.Draw(mask).polygon([(x+offset_x, y+offset_y) for x,y in points], fill=1)
        expected_owner[np.asarray(mask, dtype=bool) & visible] = PARTS.index(name)+1
    assert np.array_equal(actual_owner, expected_owner), 'Sprite ownership diverges from annotated seam guide'
    print(f'PASS annotated seam ownership: {int(visible.sum())} nontransparent pixels assigned exactly once')
    with zipfile.ZipFile(baseline) as archive:
        prefix = next(n[:-len('mod_info.json')] for n in archive.namelist() if n.endswith('/mod_info.json'))
        def old_hull(name):
            return json.loads(archive.read(prefix+'data/hulls/'+name+'.ship'))
        def old_sprite(path):
            return Image.open(io.BytesIO(archive.read(prefix+path))).convert('RGBA')
        for frame in range(1, 7):
            def frame_path(path):
                return path.replace('pm2_front.png', f'pm2_front_recoil_{frame}.png')
            old, _ = assemble(old_hull, lambda path: old_sprite(frame_path(path)))
            new, coverage = assemble(get_hull, lambda path: current_sprite(frame_path(path)))
            assert coverage.max() == 1, ('overlapping recoil ownership', frame)
            assert np.array_equal(old[:,:,3],new[:,:,3]), ('recoil alpha changed', frame)
            mask = new[:,:,3] > 0
            assert np.array_equal(old[mask],new[mask]), ('visible recoil pixels changed', frame)
        print('PASS all six recoil-frame assemblies: identical visible pixels, no overlap')
        for p in (ROOT/'data/weapons').rglob('*'):
            if p.is_file():
                assert p.read_bytes() == archive.read(prefix+p.relative_to(ROOT).as_posix()), ('weapon file changed',p.name)
        print('PASS all weapon configuration files unchanged byte-for-byte')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--baseline', type=Path, required=True)
    verify(parser.parse_args().baseline)
