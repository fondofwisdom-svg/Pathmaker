#!/usr/bin/env python3
"""Verify approved base stats, native hull sizes and the limited V0.9.23 diff."""
import csv, json, sys, zipfile
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
expected = {
    'pathmaker': ('CRUISER', 10000, 1500, 8000, 600, 160),
    'port': ('FRIGATE', 3000, 750, 2000, 120, 40),
    'starboard': ('FRIGATE', 3000, 750, 2000, 120, 40),
    'assault': ('DESTROYER', 8000, 2000, 4000, 200, 100),
    'transport': ('DESTROYER', 6000, 1000, 3000, 150, 80),
    'transport_r': ('DESTROYER', 6000, 1000, 3000, 150, 80),
    'guardian': ('FIGHTER', 500, 300, 800, 65, 0),
}
fields = ('hitpoints', 'armor rating', 'max flux', 'flux dissipation', 'ordnance points')
with (ROOT/'data/hulls/ship_data.csv').open(newline='') as f:
    rows = list(csv.DictReader(f))
assert len(rows) == 18
with zipfile.ZipFile(sys.argv[1]) as archive:
    prefix = next(n[:-len('mod_info.json')] for n in archive.namelist() if n.endswith('/mod_info.json'))
    old_rows = {r['id']: r for r in csv.DictReader(archive.read(prefix+'data/hulls/ship_data.csv').decode().splitlines())}
    changed_fields = set(fields) | {'shield efficiency'}
    for r in rows:
        id = r['id']; base = id.removeprefix('pm_').removeprefix('trial_').removesuffix('_released')
        path = 'data/hulls/'+id+'.ship'
        hull = json.loads((ROOT/path).read_text()); old = json.loads(archive.read(prefix+path))
        size, *stats = expected[base]
        assert hull['hullSize'] == size and [int(r[k]) for k in fields] == stats, id
        if base == 'guardian':
            assert r['shield type'] == 'OMNI' and float(r['shield efficiency']) == .75
            assert hull.pop('builtInMods') == ['pm_guardian_flux']
        else:
            assert r['shield type'] == 'NONE'
            assert r['shield efficiency'] == old_rows[id]['shield efficiency']
        assert {k:v for k,v in r.items() if k not in changed_fields} == {k:v for k,v in old_rows[id].items() if k not in changed_fields}, id
        hull.pop('hullSize'); old.pop('hullSize'); assert hull == old, id
    allowed = {'src/pathmaker/guardians/GuardianFormation.java', 'src/pathmaker/guardians/GuardianFlux.java', 'data/hullmods/hull_mods.csv', 'data/hulls/ship_data.csv'} | {'data/hulls/'+r['id']+'.ship' for r in rows}
    old_files = {n[len(prefix):] for n in archive.namelist() if n.startswith(prefix) and not n.endswith('/')}
    current = {p.relative_to(ROOT).as_posix() for p in ROOT.rglob('*') if p.is_file()}
    for name in (old_files | current):
        if not name.startswith(('src/','data/','graphics/','sounds/')) or name in allowed: continue
        assert name in old_files and name in current, name
        assert (ROOT/name).read_bytes() == archive.read(prefix+name), name
    assert 'pm_guardian_flux' in (ROOT/'data/hullmods/hull_mods.csv').read_text()
print('PASS all 18 hulls: approved base statistics, actual sizes, shield types; Guardian native flux hullmod')
print('PASS all other CSV stats, hull geometry, variants, missions, weapons, artwork, sound and unrelated production code unchanged')
