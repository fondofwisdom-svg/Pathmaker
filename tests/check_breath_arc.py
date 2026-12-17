#!/usr/bin/env python3
"""Static damage fan clearance and mirrored Hunter mount alignment."""
import json
import math
from pathlib import Path
from shapely.geometry import Polygon, LineString, Point
from shapely.ops import unary_union
ROOT = Path(__file__).resolve().parents[1]
def hull(name):
    return json.loads((ROOT/'data/hulls'/ (name+'.ship')).read_text())
def breath(spec):
    return next(s for s in spec['weaponSlots'] if spec.get('builtInWeapons',{}).get(s['id'])=='pm_ludds_breath')
def main():
    names=('pm_assault','pm_port','pm_starboard','pm_transport','pm_transport_r')
    positions=dict(zip(names,[s['locations'] for s in hull('pm_pathmaker')['weaponSlots'] if s['type']=='STATION_MODULE']))
    positions['pm_pathmaker']=(0,0)
    outlines={n:Polygon([(a+x,b+y) for a,b in zip(hull(n)['bounds'][::2],hull(n)['bounds'][1::2])]) for n,(x,y) in positions.items()}
    offset=json.loads((ROOT/'data/weapons/pm_ludds_breath.wpn').read_text())['turretOffsets'][0]
    assert offset==30
    assert breath(hull('pm_port'))['arc']==breath(hull('pm_starboard'))['arc']
    assert breath(hull('pm_port'))['angle']==-breath(hull('pm_starboard'))['angle']
    for side,sign in [('port',1),('starboard',-1)]:
        name='pm_'+side; spec=hull(name); slot=breath(spec)
        for n,rotation in [(name,0),(name+'_released',-90*sign),('pm_trial_'+side+'_released',-90*sign)]:
            s=breath(hull(n)); assert s['arc']==slot['arc'] and s['angle']==slot['angle']+rotation
            missiles=[s for s in hull(n)['weaponSlots'] if s['type']=='MISSILE']; assert len(missiles)==2
            assert all(s['angle']==90*sign+rotation for s in missiles)
        x,y=[a+b for a,b in zip(positions[name],slot['locations'])]
        others=unary_union([p for n,p in outlines.items() if n!=name]); own=outlines[name]
        lo,hi=slot['angle']-slot['arc']/2,slot['angle']+slot['arc']/2
        count=0; max_local_overlap=0
        for i in range(round((hi-lo)*4)+1):
            aim=lo+i*.25; r=math.radians(aim); sx,sy=x+offset*math.cos(r),y+offset*math.sin(r)
            pts=[(sx+1000*math.cos(math.radians(aim+j)),sy+1000*math.sin(math.radians(aim+j))) for j in range(-10,11)]
            assert not Polygon([(sx,sy)]+pts).intersects(others),(side,aim)
            for end in pts:
                hit=LineString([(sx,sy),end]).intersection(own)
                if hit.length:
                    max_local_overlap=max(max_local_overlap,max(Point(sx,sy).distance(Point(p)) for part in (hit.geoms if hasattr(hit,'geoms') else [hit]) for p in part.coords))
                    assert max_local_overlap<=45,(side,aim,max_local_overlap)
            count+=1
        print(f'PASS {side}: {lo:g} to {hi:g}, {slot["arc"]} degrees; {count} sampled full damage fans clear adjacent hulls; own overlap within {max_local_overlap:.1f} units of muzzle; missile axes and released transforms match')
if __name__=='__main__':main()
