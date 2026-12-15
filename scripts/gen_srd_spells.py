"""Genera domain/spells/SrdSpells<n>.kt desde el JSON de 5e-database (SRD 5.1, 2014).
Uso: python3 -I scripts/gen_srd_spells.py <spells.json> src/main/kotlin/com/valsagnapps/dndapp/domain/spells
El JSON es src/2014/en/5e-SRD-Spells.json de github.com/5e-bits/5e-database, fijado a un commit (se generó con
a6212beb4b278917c2cff41c2b04c4ef4f3e0d6f). Bajarlo a una carpeta temporal, no al repo."""
import json, re, sys, textwrap

src, out = sys.argv[1], sys.argv[2]
spells = json.load(open(src))

CT = {'1 action': (1, 'ACTION'), '1 bonus action': (1, 'BONUS_ACTION'), '1 reaction': (1, 'REACTION'),
      '1 minute': (1, 'MINUTE'), '10 minutes': (10, 'MINUTE'), '1 hour': (1, 'HOUR'), '8 hours': (8, 'HOUR'),
      '12 hours': (12, 'HOUR'), '24 hours': (24, 'HOUR')}
COMP = {'V': 'VERBAL', 'S': 'SOMATIC', 'M': 'MATERIAL'}
CLASS_ORDER = ['BARBARIAN', 'BARD', 'CLERIC', 'DRUID', 'FIGHTER', 'MONK', 'PALADIN', 'RANGER', 'ROGUE',
               'SORCERER', 'WARLOCK', 'WIZARD']
WIDTH = 120


def plain(p):
    # Errores de tipeo de la fuente.
    p = p.replace("'range'", 'range')
    p = re.sub(r'(?<=\S)  +(?=\S)', ' ', p)
    p = re.sub(r'\*\*\*(.+?)\*\*\*', r'\1', p)
    p = re.sub(r'\*\*(.+?)\*\*', r'\1', p)
    p = re.sub(r'(?<!\w)\*(.+?)\*(?!\w)', r'\1', p)
    p = re.sub(r'^#+\s*', '', p)
    if p.startswith('- '):
        p = '• ' + p[2:]
    return p.strip()


def text(s):
    """Paragraphs joined with a blank line; table rows and bullets, one per line."""
    parts = []
    for p in s['desc']:
        if re.fullmatch(r'\|[\s\-|:]+\|', p.strip()):
            continue  # separator row of a table
        is_row = p.strip().startswith('|')
        if is_row:
            p = ' · '.join(c.strip() for c in p.strip().strip('|').split('|'))
        p = plain(p)
        compact = is_row or p.startswith('• ')
        parts.append(('\n' if compact and parts and parts[-1][1] else '\n\n', p, compact))
        parts[-1] = (parts[-1][0], p, compact)
    out_text = ''
    prev_compact = False
    for i, (_, p, compact) in enumerate(parts):
        if i:
            out_text += '\n' if (compact and prev_compact) else '\n\n'
        out_text += p
        prev_compact = compact
    for h in s.get('higher_level', []):
        out_text += '\n\nAt Higher Levels. ' + plain(h)
    return out_text


def esc(s):
    return s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')


def kstring(name, value, indent=8):
    pad = ' ' * indent
    single = f'{pad}{name} = "{esc(value)}",'
    if len(single) <= WIDTH:
        return single
    # Cut the escaped text at spaces: a space is never inside an escape sequence.
    escaped = esc(value)
    first = WIDTH - indent - 4  # two quotes and " +"
    rest = WIDTH - indent - 4 - 4
    chunks, i, limit = [], 0, first
    while i < len(escaped):
        end = len(escaped)
        if end - i > limit:
            end = escaped.rfind(' ', i + 1, i + limit) + 1
            assert end > i, escaped[i:i + limit]
        chunks.append(escaped[i:end])
        i, limit = end, rest
    lines = [f'{pad}{name} =']
    for n, c in enumerate(chunks):
        ind = pad if n == 0 else pad + '    '
        tail = ' +' if n < len(chunks) - 1 else ','
        lines.append(f'{ind}"{c}"{tail}')
    return '\n'.join(lines)


def kotlin(s):
    amount, unit = CT[s['casting_time']]
    classes = sorted({c['index'].upper() for c in s['classes']}, key=CLASS_ORDER.index)
    lines = ['    Spell(',
             f'        id = "{s["index"].upper().replace("-", "_")}",',
             f'        name = "{esc(s["name"])}",',
             f'        level = {s["level"]},',
             f'        school = SpellSchool.{s["school"]["index"].upper()},',
             f'        classes = listOf({", ".join(classes)}),',
             f'        castingTime = CastingTime({amount}, CastingTimeUnit.{unit}),',
             f'        range = "{esc(s["range"])}",',
             f'        components = listOf({", ".join(COMP[c] for c in s["components"])}),']
    if 'M' in s['components']:
        lines.append(kstring('material', s.get('material') or 'A material component.'))
    lines.append(f'        duration = "{esc(s["duration"])}",')
    if s['concentration']:
        lines.append('        concentration = true,')
    if s['ritual']:
        lines.append('        ritual = true,')
    lines.append(kstring('srdText', text(s)))
    lines.append('    ),')
    return '\n'.join(lines)


NAMES = {0: 'SRD_CANTRIPS', **{n: f'SRD_LEVEL_{n}' for n in range(1, 10)}}
for level in range(10):
    group = sorted((s for s in spells if s['level'] == level), key=lambda s: s['name'])
    used_classes = sorted({c['index'].upper() for s in group for c in s['classes']}, key=CLASS_ORDER.index)
    used_comp = sorted({COMP[c] for s in group for c in s['components']}, key=list(COMP.values()).index)
    imports = ['com.valsagnapps.dndapp.domain.CastingTime', 'com.valsagnapps.dndapp.domain.CastingTimeUnit',
               'com.valsagnapps.dndapp.domain.Spell', 'com.valsagnapps.dndapp.domain.SpellSchool']
    imports += [f'com.valsagnapps.dndapp.domain.CharacterClass.{c}' for c in used_classes]
    imports += [f'com.valsagnapps.dndapp.domain.SpellComponent.{c}' for c in used_comp]
    label = 'Cantrips' if level == 0 else f'Spells de nivel {level}'
    body = '\n'.join(kotlin(s) for s in group)
    src_kt = (f'package com.valsagnapps.dndapp.domain.spells\n\n'
              + ''.join(f'import {i}\n' for i in sorted(imports))
              + f'\n// {label} del SRD 5.1, generados desde 5e-database (src/2014/en/5e-SRD-Spells.json). No editar a mano:\n'
              + '// se regeneran con el script descripto en ../docs/features/spellcasting.md.\n'
              + f'internal val {NAMES[level]} = listOf(\n{body}\n)\n')
    open(f'{out}/SrdSpells{level}.kt', 'w').write(src_kt)
    print(level, len(group))
