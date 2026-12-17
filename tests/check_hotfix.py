#!/usr/bin/env python3
"""Validate the scoped 0.9.27 data changes against the campaign baseline."""
import csv, io, json, sys, zipfile
from pathlib import Path
root = Path(__file__).resolve().parents[1]
with zipfile.ZipFile(sys.argv[1]) as baseline:
    prefix = next(n[:-len('mod_info.json')] for n in baseline.namelist() if n.endswith('/mod_info.json'))
    def old(path): return baseline.read(prefix + path)
    def new(path): return (root / path).read_bytes()
    def csv_rows(content): return {r['id']: r for r in csv.DictReader(io.StringIO(content.decode()))}
    path = 'data/hulls/ship_data.csv'
    before, after = csv_rows(old(path)), csv_rows(new(path))
    assert before.keys() == after.keys()
    for name, row in before.items():
        expected = dict(row)
        if name in ('pm_pathmaker', 'pm_trial_pathmaker'): expected['max burn'] = '8'
        if name in ('pm_assault', 'pm_assault_released', 'pm_trial_assault_released'): expected['ordnance points'] = '120'
        assert after[name] == expected, name
    print('PASS all 18 ship rows: only core burn and Rammer OP changed')
    path = 'data/weapons/weapon_data.csv'
    assert new(path) == old(path).replace(b'150%', b'150 percent').replace(b'25%', b'25 percent')
    breath = csv_rows(new(path))['pm_ludds_breath']
    assert not any('%' in v for v in breath.values() if isinstance(v, str))
    print('PASS Breath tooltip no raw percent flags; numerical combat data unchanged')
    def weapons(variant):
        slots = [(slot, weapon, group['autofire']) for group in variant['weaponGroups'] for slot, weapon in group['weapons'].items()]
        assert len(slots) == len({s[0] for s in slots})
        return {s[0]:s[1:] for s in slots}
    for name in ('pm_pathmaker', 'pm_assault'):
        path = f'data/variants/pathmaker/{name}_Standard.variant'
        before, after = json.loads(old(path)), json.loads(new(path))
        expected = weapons(before)
        if name == 'pm_assault': expected['WS 109'] = ('hurricane', False)
        assert weapons(after) == expected
        assert len(after['weaponGroups']) <= 7
        hull = json.loads(new(f'data/hulls/{name}.ship'))
        slots = {s['id']:s for s in hull['weaponSlots']}
        assert set(expected) <= set(slots)
        if name == 'pm_assault':
            for slot in ('WS 108', 'WS 109'):
                assert slots[slot]['size'] == 'LARGE' and slots[slot]['type'] == 'MISSILE'
        before.pop('weaponGroups'); after.pop('weaponGroups'); assert before == after
    print('PASS core/Rammer group counts, existing weapon assignments, paired large missile mounts')
    allowed = {'data/hulls/ship_data.csv', 'data/weapons/weapon_data.csv', 'data/variants/pathmaker/pm_pathmaker_Standard.variant', 'data/variants/pathmaker/pm_assault_Standard.variant'}
    for folder in ('data','src','graphics','sounds'):
        for path in (root/folder).rglob('*'):
            if path.is_file() and (relative := path.relative_to(root).as_posix()) not in allowed:
                assert path.read_bytes() == old(relative), relative
    print('PASS all other source, config, artwork, missions and sound files unchanged')
