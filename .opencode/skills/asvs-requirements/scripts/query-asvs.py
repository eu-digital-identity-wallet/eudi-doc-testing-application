import json
import os
import sys

skill_dir = os.path.dirname(os.path.abspath(__file__))
asvs_file = os.path.join(skill_dir, '..', 'references', 'asvs-v5.0.0.json')

with open(asvs_file, 'r', encoding='utf-8') as f:
    raw = f.read().lstrip('\ufeff')
d = json.loads(raw)

args = sys.argv[1:]
max_level = None
as_json = False
selectors = []
i = 0
while i < len(args):
    if args[i] == '--level' and i + 1 < len(args):
        max_level = int(args[i + 1])
        i += 2
    elif args[i] == '--json':
        as_json = True
        i += 1
    else:
        selectors.append(args[i])
        i += 1

if not selectors and max_level is None:
    print('Usage: python query-asvs.py <chapter|section>... [--level N] [--json]', file=sys.stderr)
    print('Examples:', file=sys.stderr)
    print('  python query-asvs.py V7', file=sys.stderr)
    print('  python query-asvs.py V6 V7 V8 --level 1', file=sys.stderr)
    print('  python query-asvs.py V7.5', file=sys.stderr)
    print('  python query-asvs.py --level 1 (all chapters, L1 only)', file=sys.stderr)
    print('  python query-asvs.py V7 --json (structured JSON output)', file=sys.stderr)
    sys.exit(1)

results = []

def walk(items, chapter, section):
    for item in (items or []):
        if 'Items' in item:
            # Container node. The first container below a chapter is its section.
            if section is None:
                walk(item['Items'], chapter, item)
            else:
                walk(item['Items'], chapter, section)
        else:
            id_ = item.get('Shortcode', '')
            level = int(item.get('L', 0))

            if selectors:
                matches = any(
                    id_ == sel or id_.startswith(sel + '.')
                    for sel in selectors
                    if sel
                )
            else:
                matches = True

            if matches and (max_level is None or level <= max_level):
                results.append({
                    'id': id_,
                    'level': level,
                    'chapter_code': chapter.get('Shortcode', '') if chapter else '',
                    'chapter_name': chapter.get('Name', '') if chapter else '',
                    'section_code': section.get('Shortcode', '') if section else '',
                    'section_name': section.get('Name', '') if section else '',
                    'text': item.get('Description', ''),
                })

for ch in d.get('Requirements', []):
    walk(ch.get('Items'), ch, None)

if as_json:
    print(json.dumps(results, indent=2, ensure_ascii=False))
else:
    print(f'Found {len(results)} requirements:\n')
    for r in results:
        chapter = f"{r['chapter_code']} {r['chapter_name']}".strip()
        section = f"{r['section_code']} {r['section_name']}".strip()
        loc = ' > '.join(x for x in (chapter, section) if x)
        print(f"{r['id']} (L{r['level']}) | {loc}")
        print(f"  {r['text']}")
        print()
