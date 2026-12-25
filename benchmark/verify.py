import csv, hashlib, json, sys, unicodedata
from pathlib import Path
from collections import Counter

def digest(name):
    return hashlib.sha256(Path(name).read_bytes().replace(b'\r\n', b'\n')).hexdigest()

paths = ['benchmark/cases.tsv', 'app/src/test/resources/evaluation/rule-engine-v1.tsv',
         'docs/EVALUATION_PROTOCOL.md', 'docs/SCAM_TAXONOMY.md', 'docs/DATASET_SOURCES.md']
paths += [f'app/src/test/java/vn/scamshield/baseline/{n}.kt' for n in ('RuleEngine', 'UrlRules')]
manifest = dict(version='1.0', baseline='bb8dff3', encoding='UTF-8 LF',
                sha256={p: digest(p) for p in paths})
lock = Path('benchmark/manifest.json')
with open(paths[0], encoding='utf8') as f:
    rows = list(csv.DictReader(f, delimiter='\t'))
assert len(rows) == len({r['case_id'] for r in rows}) == len({r['input_content'] for r in rows}) == 480
seen = {}
for r in rows:
    normalized = ''.join(c for c in unicodedata.normalize('NFKD', r['input_content'].casefold()) if c.isalnum())
    for key in (normalized, r['scenario_group_id']):
        assert seen.setdefault(key, r['split']) == r['split'], key
for split in ['development', 'holdout']:
    s = [r for r in rows if r['split'] == split]
    assert len({r['scenario_group_id'] for r in s}) == 45
    for label in ['BENIGN','SCAM']:
        part = [r for r in s if r['ground_truth_label'] == label]
        assert Counter(r['input_type'] for r in part) == {'MESSAGE':90,'URL':30}
        assert len(set(c for r in part for c in r['scam_categories'].split('|'))) == 15
if '--freeze' in sys.argv:
    with lock.open('x', encoding='utf8', newline='\n') as f:
        json.dump(manifest, f, indent=2)
        f.write('\n')
assert manifest == json.loads(lock.read_text())
print('v1.0 OK',digest(lock))
