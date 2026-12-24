"""Run from repository root after :app:testDebugUnitTest --tests "*BenchmarkTest.paired"."""
import csv
import json
import random
import statistics
from pathlib import Path
from verify import digest, lock, paths, rows

def table(path, delimiter='\t'):
    with open(path, encoding='utf8') as f:
        return list(csv.DictReader(f, delimiter=delimiter))

for r in table(paths[1]):
    rows.append(dict(case_id=r['id'], scenario_group_id=r['id'], split='regression',
                     input_type=r['type'], ground_truth_label=r['label'],
                     source_type='legacy_synthetic', scam_categories=''))
cases = {r['case_id']:r for r in rows}
inputs = Path('app/build/bench/paired.csv')
scores = table(inputs, ',')
assert len(scores) == len(cases)*2 == 1056
out = Path('benchmark/results')
out.mkdir(exist_ok=True)

def export(name, data):
    with (out/name).open('w', encoding='utf8', newline='') as f:
        writer = csv.DictWriter(f, list(data[0]), lineterminator='\n')
        writer.writeheader()
        writer.writerows(data)

def ratio(a,b):
    return round(a/b, 5) if b else None

def metrics(part, threshold):
    tp = fp = tn = fn = 0
    for r in part:
        target = cases[r['id']]['ground_truth_label'] == 'SCAM'
        positive = int(r['score']) >= threshold
        tp += target and positive
        tn += not target and not positive
        fp += not target and positive
        fn += target and not positive
    return dict(N=len(part), TP=tp, TN=tn, FP=fp, FN=fn,
                accuracy=ratio(tp+tn, len(part)), precision=ratio(tp,tp+fp), recall=ratio(tp,tp+fn),
                F1=ratio(2*tp,2*tp+fp+fn), FPR=ratio(fp,tn+fp), FNR=ratio(fn,tp+fn))

def groups(r):
    row = cases[r['id']]
    return {row['input_type'], row['source_type'], 'ALL'} | {
        x.split('.')[0] for x in row['scam_categories'].split('|') if x}

def bootstrap(part, t):
    clusters = {}
    for r in part:
        clusters.setdefault(cases[r['id']]['scenario_group_id'], []).append(r)
    rng = random.Random(20261225)
    values = sorted(metrics([x for b in rng.choices(list(clusters.values()), k=len(clusters))
                              for x in b], t)['F1'] for _ in range(1000))
    return [values[24],values[974]]

def paired_delta(split):
    by_id = {(r['engine'],r['id']):r for r in scores}
    clusters = {}
    for key,case in cases.items():
        if case['split']==split:
            clusters.setdefault(case['scenario_group_id'], []).append(key)
    rng = random.Random(20261225)
    diffs = []
    for _ in range(1000):
        keys = [k for c in rng.choices(list(clusters.values()), k=len(clusters)) for k in c]
        old, new = [metrics([by_id[engine,k] for k in keys],35)['F1'] for engine in ('old','new')]
        diffs.append(round(new-old,5))
    diffs.sort()
    return [diffs[24],diffs[974]]

delta = {s:paired_delta(s) for s in ('development','holdout')}
results = []
for split in ['development','holdout','regression']:
    for t in [35,70]:
        for engine in ['old','new']:
            sample = [r for r in scores if r['engine']==engine and cases[r['id']]['split']==split]
            assert len(sample) == len({r['id'] for r in sample}) == (48 if split=='regression' else 240)
            by_group = {g:metrics([r for r in sample if g in groups(r)], t)
                        for g in sorted(set.union(*(groups(r) for r in sample)))}
            for group, values in by_group.items():
                low = high = macro = None
                if group == 'ALL' and split != 'regression':
                    low,high = bootstrap(sample,t)
                    macro = round(statistics.mean(v['F1'] for k,v in by_group.items()
                                                  if k.startswith('G') and v['F1'] is not None),5)
                results.append(dict(split=split,threshold=t,engine=engine,group=group,**values,
                                    macroF1=macro,low95=low,high95=high))
export('metrics.csv', results)
export('predictions.csv',scores)
export('errors.csv',[dict(**r,truth=cases[r['id']]['ground_truth_label'],threshold=t)
                     for r in scores for t in (35,70)
                     if (int(r['score'])>=t) != (cases[r['id']]['ground_truth_label']=='SCAM')])
latency = []
for engine in ('old','new'):
    for kind in ('MESSAGE','URL'):
        ns = sorted(int(r['ns']) for r in scores if r['engine']==engine and cases[r['id']]['input_type']==kind)
        latency.append(dict(engine=engine,kind=kind,n=len(ns),median_us=statistics.median(ns)/1000,
                            p95_us=ns[(len(ns)*95-1)//100]/1000))
(out/'summary.json').write_text(json.dumps(dict(manifest=digest(lock), metrics=results, delta95=delta,
                                                 latency=latency),indent=2)+'\n',encoding='utf8')
def show(x):
    if x is None: return 'NA'
    return f'{x:.3f}' if isinstance(x,float) else str(x)

header = list(results[0])
lines = ['# Đánh giá ghép cặp v1', '',
         'Manifest SHA-256 ' + digest(lock) + '. [Giao thức](EVALUATION_PROTOCOL.md) · [Phân tích lỗi](ERROR_ANALYSIS.md).',
         '', 'old là luật 4. new là luật 5. ALL là micro, macroF1 lấy trung bình bốn nhóm. '
         'Khoảng 95% của F1 dùng 1.000 lần lấy lại mẫu cụm với hoàn lại, hạt giống 20261225. '
         'Các nhóm giao nhau, không cộng các hàng. G1 và G3 cùng có URL mạo danh. '
         'NA là không xác định hoặc không tính. Tất cả là mô phỏng. Chưa có dữ liệu thật hoặc blind test độc lập.',
         '', 'Phân tích bổ sung sau đo, khoảng bootstrap ghép cặp 95% cho chênh lệch F1 mới trừ cũ ở ngưỡng 35. '
         f'Development {delta["development"]}, holdout {delta["holdout"]}. Mỗi lần lấy lại cùng cụm cho hai luật.',
         '', '![So sánh F1](../benchmark/results/f1.svg)', '', '## Độ trễ JVM sau khởi động',
         '', 'Hai lượt làm nóng, trung vị 7 lần mỗi mẫu, thống kê trên toàn bộ 528 đầu vào, đơn vị µs. '
         'Thứ tự cũ rồi mới cố định, có thể chịu ảnh hưởng của JIT, GC và tải máy. Không đo camera hay mạng.',
         '', '|Luật|Kênh|N|p50|p95|','|---|---|---:|---:|---:|']
lines.extend('|'+'|'.join(map(show,r.values()))+'|' for r in latency)
for split in ['development','holdout','regression']:
    lines += ['', '## '+split, '', '|'+'|'.join(header[1:])+'|', '|'+'---|'*(len(header)-1)]
    lines.extend('|'+'|'.join(map(show,list(r.values())[1:]))+'|' for r in results if r['split']==split)
Path('docs/EVALUATION_REPORT.md').write_text('\n'.join(lines)+'\n', encoding='utf8')
svg = ['<svg xmlns="http://www.w3.org/2000/svg" width="740" height="430" viewBox="0 0 740 430">',
       '<rect width="740" height="430" fill="white"/><g font-family="Arial" font-size="16" fill="#16283a">',
       '<text x="20" y="30" font-weight="bold">F1 · Kịch bản tổng hợp · Ngưỡng 35 và 70</text>']
for i,r in enumerate(x for x in results if x['group']=='ALL'):
    y = 65+i*29
    color = '#537090' if r['engine']=='old' else '#087960'
    svg += [f'<text x="20" y="{y}">{r["split"]} · {r["threshold"]} · {r["engine"]}</text>',
            f'<rect x="225" y="{y-15}" width="{r["F1"]*420}" height="16" fill="{color}"/>',
            f'<text x="660" y="{y}">{show(r["F1"])}</text>']
(out/'f1.svg').write_text('\n'.join(svg+['</g></svg>'])+'\n',encoding='utf8')
