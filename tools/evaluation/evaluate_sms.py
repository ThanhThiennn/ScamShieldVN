"""Offline experiment only. No messages, identifiers or model weights written to disk.
Tran et al., Vietnamese SMS Dataset with Quality Assurance, CC BY 4.0.
https://huggingface.co/datasets/trannguyenthaituan/vietnamese_sms_dataset
Run after compiling Android debug. Only the two checksum-pinned CSVs use the network.
"""
from collections import Counter, defaultdict
import csv
from hashlib import sha256
import io
import math
import os
from pathlib import Path
import random
import re
import subprocess
import struct
import time
import tracemalloc
import unicodedata
from urllib.request import urlopen

BASE = "https://huggingface.co/datasets/trannguyenthaituan/vietnamese_sms_dataset/resolve/a90e2bd7e8df2376939658075ba8094dcee488ad/"
ROOT = Path(__file__).resolve().parents[2]
SIZE = 8192


def read(part, digest):
    with urlopen(BASE + part + ".csv", timeout=30) as stream:
        raw = stream.read(3_000_000)
    if sha256(raw).hexdigest() != digest:
        raise ValueError("Dataset has changed")
    for row in csv.DictReader(io.StringIO(raw.decode("utf-8-sig"))):
        text = " ".join(unicodedata.normalize("NFKC", row["message"]).split())
        text = re.sub(r"\S+@\S+|\d{4,}", "[MASK]", text)
        if not 0 < len(text) <= 5000 or row["label"] not in {"0", "1"}:
            raise ValueError("Unexpected row")
        yield text, int(row["label"])


def template(text):
    text = re.sub(r"https?://\S+|\d+|\[[^]]{1,32}\]", " X ", text.lower())
    return " ".join(re.findall(r"\w+", text))


def split(train, test):
    # Connect exact templates and near-duplicates before allocating the validation set.
    # The official test partition always wins. Test labels play no part in splitting.
    rows = train + test
    parent = list(range(len(rows)))
    def group(i):
        while i != parent[i]:
            parent[i] = parent[parent[i]]
            i = parent[i]
        return i

    inverted = defaultdict(list)
    lengths = []
    for i, (text, _) in enumerate(rows):
        key = template(text)
        grams = {key[k:k+5] for k in range(len(key)-4)} or {key}
        lengths.append(len(grams))
        counts = Counter()
        for g in grams:
            counts.update(inverted[g])
            inverted[g].append(i)
        for j, overlap in counts.items():
            if overlap / (lengths[i] + lengths[j] - overlap) >= .80:
                parent[group(i)] = group(j)

    test_groups = {group(i) for i in range(len(train), len(rows))}
    parts = [[], []]
    membership = [set(), set()]
    for i, row in enumerate(train):
        g = group(i)
        if g in test_groups:
            continue
        bucket = int(g % 5 == 0)
        membership[bucket].add(g)
        parts[bucket].append(row)
    if not all(parts) or not test:
        raise ValueError("Empty split")
    # Independent check on normalized templates after connected-component allocation.
    groups = [{template(text) for text, _ in rows} for rows in [*parts, test]]
    if any(groups[i] & groups[j] for i, j in [(0,1),(0,2),(1,2)]):
        raise ValueError("Template leakage across partitions")
    assert not membership[0] & membership[1]
    assert not test_groups & (membership[0] | membership[1])
    print("train validation test dropped_train", *map(len, parts), len(test), len(train)-sum(map(len, parts)))
    return parts


def features(text):
    text = text.casefold()
    counts = Counter(int.from_bytes(sha256(text[i:i+3].encode()).digest()[:2], "little") % SIZE
                     for i in range(len(text)-2))
    norm = math.sqrt(sum(v*v for v in counts.values())) or 1
    return {k: v / norm for k, v in counts.items()}


def probability(weights, x):
    z = weights[-1] + sum(weights[k]*v for k, v in x.items())
    return 1 / (1 + math.exp(-z))


def fit(train, seed=20261223):
    data = [(features(text), y) for text, y in train]
    weights = [0.0] * (SIZE+1)
    rng = random.Random(seed)
    for epoch in range(18):
        rng.shuffle(data)
        for x, y in data:
            delta = (y - probability(weights, x)) * (.6 / math.sqrt(epoch+1))
            weights[-1] += delta * .1
            for k, v in x.items():
                weights[k] += delta * v
    layout = f"<{SIZE + 1}f"
    return struct.unpack(layout, struct.pack(layout, *weights))


def metrics(rows, predictions):
    assert len(rows) == len(predictions)
    counts = Counter((y, int(p)) for (_, y), p in zip(rows, predictions))
    tp, fp, tn, fn = (counts[k] for k in [(1,1), (0,1), (0,0), (1,0)])
    return (tp, fp, tn, fn, round((tp+tn)/len(rows), 5), round(tp/max(1,tp+fp), 5),
            round(tp/max(1,tp+fn), 5), 2*tp/max(1,2*tp+fp+fn))


def template_metrics(rows, predictions):
    """Additional sensitivity analysis. One vote per consistent normalized template."""
    if len(rows) != len(predictions):
        raise ValueError("Mismatched samples")
    grouped = defaultdict(list)
    for (text, label), guess in zip(rows, predictions):
        grouped[template(text)].append((label, int(guess)))
    labels, guesses = [], []
    for members in grouped.values():
        if len({y for y, _ in members}) != 1:
            continue
        labels.append(("", members[0][0]))
        guesses.append(sum(g for _, g in members) * 2 >= len(members))
    if not labels:
        raise ValueError("No consistently labeled templates")
    return len(grouped) - len(labels), metrics(labels, guesses)


def consistent_training(rows):
    """One observation per normalized template. Never inspect test labels to select training data."""
    groups = defaultdict(list)
    for row in rows:
        groups[template(row[0])].append(row)
    retained = [min(group) for group in groups.values() if len({y for _, y in group}) == 1]
    if {y for _, y in retained} != {0, 1}:
        raise ValueError("Need both classes")
    return retained, sum(len({y for _, y in group}) > 1 for group in groups.values())


def centroid(train):
    # Cosine comparison of class means, expressed as a linear score.
    means = [Counter(), Counter()]
    for text, label in train:
        means[label].update(features(text))
    norms = [math.sqrt(sum(v*v for v in m.values())) for m in means]
    if not all(norms):
        raise ValueError("Empty class vector")
    return [means[1][i]/norms[1] - means[0][i]/norms[0] for i in range(SIZE)] + [0.0]


def compare(train, valid, test):
    training, conflicts = consistent_training(train)
    print("unique train templates, excluded conflicts", len(training), conflicts)
    validation = [features(x) for x, _ in valid]
    heldout = [features(x) for x, _ in test]

    def evaluate(name, weights):
        scores = [probability(weights, x) for x in validation]
        cutoff = max((i/100 for i in range(1, 100)),
                     key=lambda v: template_metrics(valid, [s >= v for s in scores])[1][-1])
        estimates = [probability(weights, x) >= cutoff for x in heldout]
        grouped = template_metrics(test, estimates)[1]
        print(name, "cut", cutoff, "rows", metrics(test, estimates), "templates", grouped)
        return grouped[-1]

    evaluate("centroid", centroid(training))
    trials = [evaluate("dedup-logit-"+str(seed), fit(training, seed)) for seed in (11, 29, 47)]
    print("template F1 range, fixed split", round(min(trials), 5), round(max(trials), 5))


def rules(test):
    cache = Path(os.getenv("GRADLE_USER_HOME", Path.home()/".gradle"))
    jar = next((cache/"caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib").rglob("kotlin-stdlib-2.3.21.jar"))
    classes = ROOT/"app/build/intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
    cmd = ["java", "-cp", os.pathsep.join(map(str, [classes, jar])), str(Path(__file__).with_name("Rules.java"))]
    # Only stdin. Never put messages into process arguments, Android storage or network calls.
    out = subprocess.run(cmd, input="".join(text + "\n" for text, _ in test), encoding="utf-8",
                         capture_output=True, timeout=120)
    if out.returncode:
        raise RuntimeError("Compile debug classes and check the JDK/classpath")
    return list(map(int, out.stdout.splitlines()))


if __name__ == "__main__":
    train = list(read("train", "bf5c34567685fcb9d73e5087289fbc64a196d39fd63d43d027bb68737786da32"))
    test = list(read("test", "166c27e44e90c6648df07c1bf03b7106a909d62d2b5122a727405a3ba8c68391"))
    train, valid = split(train, test)
    for label, rows in [("train",train), ("validation",valid), ("test",test)]:
        print(label, "negative positive unique_templates", sum(y == 0 for _, y in rows),
              sum(y == 1 for _, y in rows), len({template(x) for x, _ in rows}))
    weights = fit(train)
    scores = [probability(weights, features(t)) for t, _ in valid]
    threshold = max((i/20 for i in range(2,19)), key=lambda t: metrics(valid, [s >= t for s in scores])[-1])
    print("validation threshold", threshold, "float32 bytes", 4*len(weights))
    print("TP FP TN FN accuracy precision recall F1")
    baseline = rules(test)
    print("rule", *metrics(test, baseline))
    print("rule template conflicts,metrics", *template_metrics(test, baseline))
    start = time.perf_counter()
    guesses = [probability(weights, features(text)) >= threshold for text, _ in test]
    print("desktop Python mean ms", round(1000*(time.perf_counter()-start)/len(test), 3))
    print("logistic", *metrics(test, guesses))
    print("logistic template conflicts,metrics", *template_metrics(test, guesses))
    tracemalloc.start()
    for text, _ in test:
        probability(weights, features(text))
    print("desktop Python peak temporary allocated bytes", tracemalloc.get_traced_memory()[1])
    tracemalloc.stop()
    compare(train, valid, test)
