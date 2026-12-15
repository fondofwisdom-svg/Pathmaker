#!/usr/bin/env python3
"""Check V0.9.26 campaign configuration and preserved combat assets."""
import csv, json, sys, zipfile
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rows = {r['id']: r for r in csv.DictReader((root/'data/hulls/ship_data.csv').open())}
assert len(rows) == 18
for name,row in rows.items():
    hull = json.loads((root/'data/hulls'/f'{name}.ship').read_text())
    mods = set(hull.get('builtInMods',[]))
    if name == 'pm_guardian':
        assert mods == {'pm_guardian_flux'} and row['shield type'] == 'OMNI'
        continue
    assert row['shield type'] == 'NONE'
    assert {'shield_shunt','targetingunit'} <= mods
    if 'pathmaker' in name:
        assert {'autorepair','operations_center','pm_faithful_flock'} <= mods
    elif 'assault' in name: assert 'heavyarmor' in mods
    elif 'transport' in name: assert 'missleracks' in mods
    else: assert 'unstable_injector' in mods
core = rows['pm_pathmaker']
assert tuple(core[k] for k in ('min crew','max crew','supplies/mo','fuel/ly')) == ('600','1000','40','15')
variant_dir = root/'data/variants/pathmaker'
standard = json.loads((variant_dir/'pm_pathmaker_Standard.variant').read_text())
assert standard['wings'] == []
assert json.loads((root/'data/hulls/pm_pathmaker.ship').read_text())['builtInWings'] == ['pm_guardian_wing']*2
assert len(standard['modules']) == 5
for name in ['pm_pathmaker','pm_assault','pm_port','pm_starboard','pm_transport','pm_transport_r']:
    variant = json.loads((variant_dir/f'{name}_Standard.variant').read_text())
    hull = json.loads((root/'data/hulls'/f'{name}.ship').read_text())
    slots = {s['id'] for s in hull['weaponSlots']}
    weapons = {slot:weapon for group in variant['weaponGroups'] for slot,weapon in group['weapons'].items()}
    assert set(weapons) <= slots and weapons
    assert all(weapons.get(k) == v for k,v in (hull.get('builtInWeapons') or {}).items())
start = json.loads((root/'data/config/exerelin/customStarts.json').read_text())['starts'][0]
assert start['factionId'] == 'luddic_path' and not start['configStartingResources']
assert json.loads((root/'mod_info.json').read_text())['dependencies'] == [{'id':'nexerelin','name':'Nexerelin'}]
with zipfile.ZipFile(sys.argv[1]) as archive:
    prefix = next(n[:-len('mod_info.json')] for n in archive.namelist() if n.endswith('/mod_info.json'))
    for name in rows:
        p = f'data/hulls/{name}.ship'
        previous = json.loads(archive.read(prefix+p)); current = json.loads((root/p).read_text())
        previous.pop('builtInMods',None); current.pop('builtInMods',None)
        assert previous == current, name
    for folder in ('graphics','sounds','data/weapons','data/missions','src/pathmaker/martyrdom','src/pathmaker/guardians','src/pathmaker/weapons'):
        for p in (root/folder).rglob('*'):
            if p.is_file(): assert p.read_bytes() == archive.read(prefix+p.relative_to(root).as_posix()), p
print('PASS all 18 hulls; intended built-ins; campaign base logistics; six equipped variants; Nex dependency/start definition')
print('PASS original hull geometry, combat mechanics, weapons, missions, artwork and sounds unchanged')
