#!/usr/bin/env python3
"""Check the actual exposed assets, runtime outline and untouched V0.9.18 combat data."""
import argparse
import io
import json
import math
from pathlib import Path
import re
import zipfile
import numpy as np
from PIL import Image, ImageDraw
from shapely.geometry import Polygon, Point
from check_visual_alignment import ROOT, get_hull, point

parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--baseline',type=Path,required=True)
parser.add_argument('--preview',type=Path)
args=parser.parse_args()
sprites=ROOT/'graphics/ships/pathmaker'
core=get_hull('pm_pathmaker')
original=Image.open(sprites/'pm2_core.png').convert('RGBA')
front=Image.open(sprites/'pm2_core_no_assault.png').convert('RGBA')
exposed=Image.open(sprites/'pm2_core_exposed.png').convert('RGBA')
retreat=Image.open(sprites/'pm2_core_retreat.png').convert('RGBA')
assert all(im.size==original.size for im in (front,exposed,retreat))
assert np.array_equal(np.asarray(retreat),np.asarray(exposed.transpose(Image.Transpose.ROTATE_180)))
print('PASS exposed and reversed sprite dimensions and exact rotation')
# Read the actual Java exhaust constants used to place particles, not a duplicate nominal specification.
source=(ROOT/'src/pathmaker/martyrdom/EmergencyRetreat.java').read_text()
forward=float(re.search(r'NOZZLE_FORWARD_OFFSET\s*=\s*([\d.]+)f',source).group(1))
lateral=[float(v) for v in re.findall(r'(-?[\d.]+)f',re.search(r'NOZZLE_LATERAL_OFFSETS\s*=\s*\{([^}]+)\}',source).group(1))]
assert len(lateral)==6
nozzle_pixels=[point(core,(forward,v)) for v in lateral]
for x,y in nozzle_pixels:
    for im in (front,exposed): assert im.getpixel((int(x),int(y)))[3]>=128,(x,y,'exhaust not on hardware')
    assert original.getpixel((int(x),int(y)))[3]==0,(x,y,'normal core already has visible nozzle')
    assert retreat.getpixel((retreat.width-1-int(x),retreat.height-1-int(y)))[3]>=128
print('PASS all six exhaust origins on physical engine artwork before and after reversal; absent from assembled core')
# Ensure the pipe-trim masks remove alpha only from exposed shoulders and leave the main body unchanged.
a=np.asarray(front);b=np.asarray(exposed);changed=np.any(a!=b,axis=2)
yy,xx=np.where(changed)
assert len(xx)>0 and np.all((xx<100)|(xx>=original.width-100)) and yy.max()<=105
assert np.all(b[changed,3]==0)
print(f'PASS {len(xx)} stray shoulder pixels removed only from fully exposed core')
# Mount anchors in original artwork coordinate system, then invert both local axes and mirror the sprite pivot.
mounts=[s for s in core['weaponSlots'] if s['type'] not in ('STATION_MODULE','LAUNCH_BAY') and s['id']!='WS 030']
for slot in mounts:
    x,y=point(core,slot['locations']);ix,iy=int(x),int(y)
    assert exposed.getpixel((ix,iy))[3]>=128,(slot['id'],'mount lost in trim')
    assert retreat.getpixel((retreat.width-1-ix,retreat.height-1-iy))[3]>=128
print(f'PASS {len(mounts)} core weapon anchors retained on exposed/reversed artwork (disabled off-hull Answer excluded)')
outline_source=(ROOT/'src/pathmaker/martyrdom/ExposedCoreBounds.java').read_text()
for field,im in [('NO_ASSAULT',front),('BARE_CORE',exposed)]:
    vals=[float(v) for v in re.findall(r'(-?[\d.]+)f',re.search(field+r'\s*=\s*\{([^}]+)\}',outline_source,re.S).group(1))]
    pairs=list(zip(vals[::2],vals[1::2]));poly=Polygon(pairs)
    assert poly.is_valid and poly.area>0 and max(math.hypot(*v) for v in pairs)<=core['collisionRadius']
    for x,y in pairs:
        px,py=point(core,(x,y));assert im.getpixel((round(px),round(py)))[3]>=128
    for v in lateral: assert poly.buffer(2.0).covers(Point(forward,v))
    reversed_poly=Polygon([(-x,-y) for x,y in pairs]);assert reversed_poly.is_valid and math.isclose(poly.area,reversed_poly.area)
    print(f'PASS {field} runtime outline ({len(pairs)} vertices), radius enclosure, nozzle coverage and reversed geometry')
# Preserve prior approved seam art, module configs, and native-flame mechanics. Only these sources/assets may differ.
allowed_source={'src/pathmaker/martyrdom/EmergencyRetreat.java','src/pathmaker/martyrdom/Martyrdom.java','src/pathmaker/housings/WeaponHousings.java','src/pathmaker/martyrdom/RetreatMounts.java','src/pathmaker/martyrdom/CoreArtwork.java','src/pathmaker/martyrdom/ExposedCoreBounds.java'}
allowed_source.update({'data/missions/pm_retreat_test/MissionDefinition.java','data/missions/pm_retreat_test/mission_text.txt'})
allowed_asset={'graphics/ships/pathmaker/pm2_core_no_assault.png','graphics/ships/pathmaker/pm2_core_exposed.png','graphics/ships/pathmaker/pm2_core_retreat.png','graphics/ships/pathmaker/pm2_core_retreat_v069.png'}
with zipfile.ZipFile(args.baseline) as z:
    prefix=next(n[:-len('mod_info.json')] for n in z.namelist() if n.endswith('/mod_info.json'))
    names={n[len(prefix):] for n in z.namelist() if n.startswith(prefix) and not n.endswith('/')}
    for folder in ('src','data','graphics','sounds'):
        for p in (ROOT/folder).rglob('*'):
            if not p.is_file(): continue
            rel=p.relative_to(ROOT).as_posix()
            if rel in allowed_source or rel in allowed_asset: continue
            assert rel in names and p.read_bytes()==z.read(prefix+rel),('unexpected change',rel)
    for name in names:
        if name.startswith(('src/','data/','graphics/','sounds/')) and name not in allowed_source and name not in allowed_asset:
            assert (ROOT/name).is_file(),('missing original file',name)
print('PASS original seam artwork, weapon code and data (including native Breath), other missions, variants, ship stats and audio unchanged')
if args.preview:
    # Both pre- and post-reversal artwork share the same physical world orientation at the instant of reversal.
    # Show the physical sprite and an explicit overlay of live anchor and exhaust locations.
    bg=(23,34,43,255); canvas=Image.new('RGBA',(1110,620),bg);draw=ImageDraw.Draw(canvas)
    from PIL import ImageFont
    fontpath='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
    font=ImageFont.truetype(fontpath,21);small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
    draw.text((24,14),'PATHMAKER  /  EXPOSED CORE & EMERGENCY PROPULSION',fill='white',font=font)
    draw.text((24,53),'Exposed core: corrected hardware and clean shoulders',fill=(225,233,241),font=small)
    draw.text((580,53),'Reversal: world-space mount/exhaust alignment',fill=(225,233,241),font=small)
    canvas.alpha_composite(exposed,(24,82));canvas.alpha_composite(retreat.transpose(Image.Transpose.ROTATE_180),(580,82))
    d=ImageDraw.Draw(canvas)
    for slot in mounts:
        x,y=point(core,slot['locations']); color=(255,215,105) if slot['type']=='BUILT_IN' else (120,222,236)
        d.ellipse((580+x-3,82+y-3,580+x+3,82+y+3),outline=color,width=2)
    for x,y in nozzle_pixels:
        d.line((580+x,82+y,580+x,82+y-18),fill=(255,150,52),width=2)
        d.ellipse((580+x-3,82+y-3,580+x+3,82+y+3),fill=(255,150,52))
    d.text((24,577),'Static preview; native rendering still requires an in-game test.',fill=(200,212,224),font=small)
    d.text((580,577),'Cyan: conventional • Gold: Stare • Orange: exhaust',fill=(200,212,224),font=small)
    canvas.convert('RGB').save(args.preview)
