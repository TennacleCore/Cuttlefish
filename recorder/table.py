"""Turns the recorded shapes into the table the mod ships: only what differs, by modern block state.

python recorder/table.py <legacy_blocks.json> <modern shapes, "state | collision | aim" a line>...

legacy_blocks.json maps "id:meta" to a modern state (hollow-cube/schem has one). Every modern file must give the same table.
"""
import collections, json, re, sys

SHAPES, TABLE = 'src/test/resources/legacy/shapes.txt', 'src/main/resources/assets/cuttlefish/legacy_shapes.txt'
SIDES = ['north', 'east', 'south', 'west']
# recorded from the world around it, so better than what the id says
SEEN = {*SIDES, 'up', 'shape', 'hinge', 'powered', 'open', 'in_wall', 'facing', 'half'}
RENAMED = {'minecraft:grass': 'minecraft:short_grass'}


def state(text):
    name, props = re.match(r'([^\[]+)(?:\[(.*)\])?$', text).groups()
    return name, dict(p.split('=') for p in props.split(',')) if props else {}


def boxes(text): return [] if text == '-' else [tuple(map(float, b.split())) for b in text.split(', ')]


def same(a, b):
    if sorted(a) == sorted(b): return True
    grid = [sorted({v for box in a + b for v in (box[i], box[i + 3])}) for i in range(3)]
    inside = lambda bs, p: any(all(box[i] <= p[i] <= box[i + 3] for i in range(3)) for box in bs)
    cells = [[((u + v) / 2) for u, v in zip(g, g[1:]) if v - u > 1e-4] for g in grid]
    return all(inside(a, (x, y, z)) == inside(b, (x, y, z)) for x in cells[0] for y in cells[1] for z in cells[2])


def meant(ids, idmeta, seen, modern):
    """The modern states one recorded line stands for."""
    name, props = state(ids[idmeta])
    name = name if name in modern else RENAMED.get(name, name)
    there = modern.get(name, [])
    if not there: return name, []
    for key, value in seen.items():
        if key not in SEEN or key not in there[0][0]: continue
        values = {s[0][key] for s in there}
        if 'low' in values: value = {'true': 'joined', 'false': 'none'}[value]
        if value in values or value == 'joined': props[key] = value
    if name.endswith('_stairs') and props['half'] == 'top':  # 1.8 names an upside-down corner from below
        props['shape'] = re.sub('left|right', lambda m: 'right' if m[0] == 'left' else 'left', props['shape'])
    if 'joined' in seen:
        turn = (SIDES.index(seen['joined']) - SIDES.index(props['facing'])) % 4
        if turn % 2 == 0: return name, []
        props['type'] = 'left' if turn == 1 else 'right'
    fits = lambda has, want: has in ('low', 'tall') if want == 'joined' else has == want
    return name, [s for s in there if all(k not in s[0] or fits(s[0][k], v) for k, v in props.items())]


def table(ids, recorded, path):
    modern = collections.defaultdict(list)
    for line in open(path):
        key, collision, aim = line.rstrip('\n').split(' | ')
        name, props = state(key)
        modern[name].append((props, boxes(collision), boxes(aim)))
    wanted = collections.defaultdict(dict)
    for key, collision, aim in recorded:
        idmeta, text = key.split(' ', 1)
        if idmeta not in ids: continue
        name, states = meant(ids, idmeta, state(text)[1], modern)
        for props, modern_collision, modern_aim in states:
            change = ('=' if same(boxes(collision), modern_collision) else collision, '=' if same(boxes(aim), modern_aim) else aim)
            old = wanted[name].setdefault(tuple(sorted(props.items())), change)
            if old != change: sys.exit(f'{name}{props}: two shapes, {old} and {change}')
    out = collections.defaultdict(list)
    for name, states in sorted(wanted.items()):
        if all(c == ('=', '=') for c in states.values()): continue
        keys = [k for k, _ in next(iter(states))]
        for key in list(keys):
            rest = [k for k in keys if k != key]
            found = collections.defaultdict(set)
            for props, change in states.items(): found[tuple(v for k, v in props if k in rest)].add(change)
            if all(len(c) == 1 for c in found.values()): keys = rest
        lines = {}
        for props, change in states.items():
            if change != ('=', '='): lines[','.join(f'{k}={v}' for k, v in props if k in keys)] = change
        # 1.8 has one bed, in red
        names = sorted(n.replace('_carpet', '_bed') for n in modern if n.endswith('_carpet') and n.replace('_carpet', '_bed') in modern) if name == 'minecraft:red_bed' else [name]
        out[tuple(sorted(lines.items()))] += [n.removeprefix('minecraft:') for n in names]
    return ''.join(f'{" ".join(names)}\n' + ''.join(f'  {props} | {c} | {a}\n' for props, (c, a) in lines) for lines, names in out.items()), sum(map(len, out.values()))


ids = json.load(open(sys.argv[1]))
recorded = [line.rstrip('\n').split(' | ') for line in open(SHAPES)][1:]
results = {path: table(ids, recorded, path) for path in sys.argv[2:]}
if len({text for text, _ in results.values()}) != 1: sys.exit('the versions differ')
text, blocks = next(iter(results.values()))
open(TABLE, 'w', newline='\n').write('# what 1.8.9 collides with and aims at where newer versions differ: blocks, then their states, in sixteenths; = is the same\n' + text)
print(blocks, 'blocks,', text.count('\n'), 'lines')
