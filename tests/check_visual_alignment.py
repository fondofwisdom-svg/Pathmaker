#!/usr/bin/env python3
"""Validate actual sprite/config assets without starting the Starsector engine."""
import argparse
import io
import json
import math
from pathlib import Path
import zipfile
import numpy as np
from PIL import Image
from shapely.geometry import Polygon

ROOT = Path(__file__).resolve().parents[1]
PARTS = ('pm_pathmaker', 'pm_assault', 'pm_port', 'pm_starboard', 'pm_transport', 'pm_transport_r')
ORIGIN = (425, 425)
CANVAS = (850, 850)

def get_hull(name):
    return json.loads((ROOT / 'data/hulls' / (name + '.ship')).read_text())

def image(name):
    return Image.open(ROOT / get_hull(name)['spriteName']).convert('RGBA')

def point(hull, coordinates):
    forward, left = coordinates
    return hull['center'][0] - left, hull['height'] - hull['center'][1] - forward

def slot(hull, name):
    return next(s for s in hull['weaponSlots'] if s['id'] == name)

def near(a, b, tolerance=0.025):
    return math.hypot(a[0] - b[0], a[1] - b[1]) <= tolerance

def assemble(read_hull, read_sprite):
    core = read_hull(PARTS[0]); poses = [[0,0]] + [s['locations'] for s in core['weaponSlots'] if s['type'] == 'STATION_MODULE']
    assert len(poses) == 6
    out = Image.new('RGBA', CANVAS); coverage = np.zeros(CANVAS[::-1], dtype=np.uint8)
    for name, position in zip(PARTS, poses):
        hull = read_hull(name); sprite = read_sprite(hull['spriteName'])
        x = round(ORIGIN[0] - position[1] - hull['center'][0]); y = round(ORIGIN[1] - position[0] - (hull['height'] - hull['center'][1]))
        coverage[y:y+sprite.height, x:x+sprite.width] += (np.asarray(sprite)[:,:,3] > 0).astype(np.uint8)
        out.alpha_composite(sprite, (x,y))
    return np.asarray(out), coverage

def run():
    hull_paths = sorted((ROOT/'data/hulls').glob('*.ship'))
    mount_count = engine_count = 0
    for path in hull_paths:
        d = json.loads(path.read_text()); sprite = Image.open(ROOT/d['spriteName']).convert('RGBA'); alpha = np.asarray(sprite)[:,:,3]
        assert sprite.size == (d['width'],d['height']), path.name
        polygon = Polygon(list(zip(d['bounds'][::2],d['bounds'][1::2])))
        assert polygon.is_valid and polygon.area > 0, ('invalid collision bounds',path.name)
        assert max(math.hypot(x,y) for x,y in polygon.exterior.coords) <= d['collisionRadius']+0.01, ('collision radius',path.name)
        yy,xx = np.where(alpha >= 128)
        for s in d['weaponSlots']:
            if s['type'] in ('STATION_MODULE','LAUNCH_BAY') or s['id']=='WS 030':continue
            x,y=point(d,s['locations']); ix,iy=int(x),int(y)
            assert 0 <= ix < sprite.width and 0 <= iy < sprite.height and alpha[iy,ix]>=128, ('mount off hull',path.name,s['id'])
            mount_count+=1
        for e in d.get('engineSlots',[]):
            x,y=point(d,e['location']);distance=np.sqrt(((xx+.5-x)**2+(yy+.5-y)**2).min())
            assert distance<=3, ('engine disconnected from hull',path.name,e['location'],distance)
            engine_count+=1
    print(f'PASS {len(hull_paths)} hull definitions: sprite dimensions, simple collision polygons, collision radius')
    print(f'PASS {mount_count} non-module weapon anchors over opaque artwork, {engine_count} exhaust anchors within 3px of opaque artwork')
    for name,rotation in [('pm_port',Image.Transpose.ROTATE_270),('pm_starboard',Image.Transpose.ROTATE_90)]:
        attached=get_hull(name); released=get_hull(name+'_released'); trial=get_hull('pm_trial_'+name[3:]+'_released')
        assert np.array_equal(np.asarray(image(name).transpose(rotation)),np.asarray(image(name+'_released'))),name
        for s in attached['weaponSlots']:
            x,y=point(attached,s['locations']);expected=(attached['height']-y,x) if name=='pm_port' else (y,attached['width']-x)
            for d in [released,trial]:
                actual=point(d,slot(d,s['id'])['locations']);assert near(expected,actual),(name,s['id'],expected,actual)
                assert slot(d,s['id'])['arc']==s['arc']
        for id in ['WS 050','WS 070']:
            assert near(point(released,slot(released,id)['locations']),point(trial,slot(trial,id)['locations']))
    print('PASS both Hunter sprite rotations and all 20 released/trial slot transforms; firing arcs preserved')
    for family in ('assault','port','starboard','transport','transport_r'):
        released=get_hull('pm_'+family+'_released');trial=get_hull('pm_trial_'+family+'_released')
        for key in ('spriteName','width','height','center','bounds','weaponSlots','engineSlots'):
            assert released[key]==trial[key],(family,key)
    print('PASS five released/trial hull pairs have matching visual geometry')
    sprite_dir=ROOT/'graphics/ships/pathmaker';core=image('pm_pathmaker')
    exposed_path=sprite_dir/'pm2_core_exposed.png'
    retreat_source=Image.open(exposed_path).convert('RGBA') if exposed_path.exists() else core
    for name in ('pm2_core_retreat.png','pm2_core_retreat_v069.png'):
        assert np.array_equal(np.asarray(retreat_source.transpose(Image.Transpose.ROTATE_180)),np.asarray(Image.open(sprite_dir/name).convert('RGBA')))
    front=image('pm_assault')
    for n in range(1,7):
        assert Image.open(sprite_dir/f'pm2_front_recoil_{n}.png').size==front.size
    print('PASS both retreat sprites exactly rotate the appropriate core artwork; all six recoil frames have correct canvas')
    assembly,coverage=assemble(get_hull,lambda s:Image.open(ROOT/s).convert('RGBA'))
    assert coverage.max()==1,'overlapping sprite ownership'
    cannon=slot(get_hull('pm_pathmaker'),'WS 030');px=round(ORIGIN[0]-cannon['locations'][1]);py=round(ORIGIN[1]-cannon['locations'][0]);yy,xx=np.where(assembly[:,:,3]>=128)
    assert np.sqrt(((xx+.5-px)**2+(yy+.5-py)**2).min())<=4,'cannon muzzle detached from assembly'
    print('PASS assembled six-part sprite has no duplicate alpha pixels and cannon muzzle lies within 4px of visible art')
    if args.baseline:
        with zipfile.ZipFile(args.baseline) as z:
            prefix=next(s[:-len('mod_info.json')] for s in z.namelist() if s.endswith('/mod_info.json'))
            old,_=assemble(lambda n:json.loads(z.read(prefix+'data/hulls/'+n+'.ship')),lambda s:Image.open(io.BytesIO(z.read(prefix+s))).convert('RGBA'))
            assert np.array_equal(old[assembly[:,:,3]>0],assembly[assembly[:,:,3]>0]) and np.array_equal(old[:,:,3],assembly[:,:,3]),'assembly visible pixels changed'
            for p in ROOT.glob('src/**/*.java'):
                assert p.read_bytes()==z.read(prefix+p.relative_to(ROOT).as_posix()),('gameplay Java changed',p.name)
            for folder in ('data/missions','data/variants','data/hullmods'):
                for p in (ROOT/folder).rglob('*'):
                    if p.is_file():assert p.read_bytes()==z.read(prefix+p.relative_to(ROOT).as_posix()),('gameplay config changed',p.name)
            for p in (ROOT/'data/weapons').rglob('*'):
                if not p.is_file():continue
                old_bytes=z.read(prefix+p.relative_to(ROOT).as_posix())
                if p.name=='pm_ludds_breath.wpn':
                    current=json.loads(p.read_text());previous=json.loads(old_bytes)
                    for key in ('turretOffsets','hardpointOffsets'):current.pop(key);previous.pop(key)
                    assert current==previous
                else:assert p.read_bytes()==old_bytes,('weapon config changed',p.name)
            assert (ROOT/'data/hulls/ship_data.csv').read_bytes()==z.read(prefix+'data/hulls/ship_data.csv')
        print('PASS visible assembled RGBA pixels unchanged at integer attachment positions; Java, missions, variants, ship stats and weapon mechanics unchanged (Breath muzzle offset excepted)')
    print('VISUAL CHECKS PASSED (static geometry, not native rendering)')

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--baseline',type=Path,help='Compare against the verified 0.9.16 archive');args=parser.parse_args();run()
