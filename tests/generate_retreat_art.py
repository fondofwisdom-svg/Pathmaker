#!/usr/bin/env python3
"""Build exposed-core art from the approved assembled texture; do not change the original."""
import json
from pathlib import Path
import cv2
import numpy as np
from PIL import Image, ImageDraw
from shapely.geometry import Polygon

ROOT = Path(__file__).resolve().parents[1]
SPRITES = ROOT / 'graphics/ships/pathmaker'

def build():
    original = Image.open(SPRITES/'pm2_core.png').convert('RGBA')
    hull = json.loads((ROOT/'data/hulls/pm_pathmaker.ship').read_text())
    # Existing aft triple-engine bank, inverted and scaled to the six emergency exhaust anchors.
    engine_bank = original.crop((210,395,278,445)).transpose(Image.Transpose.ROTATE_180).resize((46,34), Image.Resampling.LANCZOS)
    front = original.copy()
    for x in (166,272):
        front.alpha_composite(engine_bank, (x,96))
    exposed = front.copy()
    trim = Image.new('L', original.size)
    draw = ImageDraw.Draw(trim)
    # Trim the thin pipes outside the armor shoulders only after the whole core is exposed.
    for polygon in ([(0,0),(100,0),(100,82),(58,82),(45,91),(0,91)], [(0,88),(47,88),(49,96),(47,103),(0,105)]):
        draw.polygon(polygon, fill=255)
        draw.polygon([(original.width-1-x,y) for x,y in polygon], fill=255)
    exposed.paste((0,0,0,0), mask=trim)
    front.save(SPRITES/'pm2_core_no_assault.png')
    exposed.save(SPRITES/'pm2_core_exposed.png')
    for name in ('pm2_core_retreat.png','pm2_core_retreat_v069.png'):
        exposed.transpose(Image.Transpose.ROTATE_180).save(SPRITES/name)
    arrays=[]
    for name,image in [('NO_ASSAULT',front),('BARE_CORE',exposed)]:
        contours,_=cv2.findContours((np.asarray(image)[:,:,3]>=128).astype(np.uint8),cv2.RETR_EXTERNAL,cv2.CHAIN_APPROX_SIMPLE)
        contour=max(contours,key=cv2.contourArea)
        xy=cv2.approxPolyDP(contour,2.0,True)[:,0,:]
        pts=[(round(hull['height']-hull['center'][1]-float(y),2),round(hull['center'][0]-float(x),2)) for x,y in xy]
        polygon=Polygon(pts)
        assert polygon.is_valid and max(np.hypot(*pt) for pt in pts)<=hull['collisionRadius']
        lines=['        '+', '.join(f'{a:.2f}f, {b:.2f}f' for a,b in pts[i:i+4])+',' for i in range(0,len(pts),4)]
        arrays.append(f'    static final float[] {name} = {{\n'+'\n'.join(lines)+'\n    };')
    (ROOT/'src/pathmaker/martyrdom/ExposedCoreBounds.java').write_text('package pathmaker.martyrdom;\n\n// Generated from the exposed sprite alpha by tests/generate_retreat_art.py.\nfinal class ExposedCoreBounds {\n    private ExposedCoreBounds() {}\n'+'\n\n'.join(arrays)+'\n}\n')

if __name__ == '__main__':
    build()
