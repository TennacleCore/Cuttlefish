"""Turns the recorded mining numbers into the table the mod ships, by modern block name.

python recorder/mining.py <legacy_blocks.json> <modern block names, one a line>
"""
import collections, json, re, sys

NUMBERS, TABLE = 'src/test/resources/legacy/mining.txt', 'src/main/resources/assets/cuttlefish/legacy_mining.txt'
RENAMED = {'grass': 'short_grass'}

ids = json.load(open(sys.argv[1]))
modern = set(open(sys.argv[2]).read().split())
blocks, tools = [], []
for line in open(NUMBERS).read().splitlines()[1:]:
    if ' | ' in line:
        names, row = line.split(' | ')
        tools.append((names.replace('minecraft:', ''), row.split(' ')))
    else: blocks.append(line.split(' '))

names = collections.defaultdict(set)
for key, state in ids.items():
    name = re.match(r'minecraft:(\w+)', state)[1]
    names[key.split(':')[0]].add(name if name in modern else RENAMED.get(name, name))
# 1.8 keeps these apart by what stands in the block, or not at all
for old, pattern in {'26': '|'.join(n.replace('_carpet', '_bed') for n in modern if re.fullmatch(r'(?!moss|pale)\w+_carpet', n)), '140': r'flower_pot|potted_\w+', '144': r'(skeleton|wither_skeleton|zombie|player|creeper)_(wall_)?(skull|head)',
                     '176': r'\w+(?<!_wall)_banner', '177': r'\w+_wall_banner', '50': r'(wall_)?torch', '75': r'redstone_(wall_)?torch', '104': r'(attached_)?pumpkin_stem', '105': r'(attached_)?melon_stem', '118': r'(water_|lava_)?cauldron'}.items():
    names[old] |= {n for n in modern if re.fullmatch(pattern, n)}

rows, taken = collections.defaultdict(list), {}
for i, (_, number, hardness) in enumerate(blocks):
    numbers = (hardness, *(row[i] for _, row in tools))
    for name in sorted(names[number]):
        if name not in modern: sys.exit(f'{name} is no block')
        if taken.setdefault(name, numbers) != numbers: print('two kinds of', name, taken[name], numbers, file=sys.stderr)
        elif name not in rows[numbers]: rows[numbers].append(name)
with open(TABLE, 'w', newline='\n') as out:
    out.write("# 1.8.9's mining: the tools, then how hard a block is, each tool's speed on it (! cannot harvest it) and the blocks like it\n")
    out.write(' | '.join(names.replace(',', ' ') for names, _ in tools) + '\n')
    for numbers, like in rows.items(): out.write(f'{" ".join(numbers)} | {" ".join(sorted(like))}\n')
print(len(taken), 'blocks,', len(rows), 'kinds')
