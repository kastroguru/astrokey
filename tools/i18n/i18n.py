#!/usr/bin/env python3
"""Translations of everything the app says, for every language but Bulgarian and English.

    i18n.py status                     what is translated, per language and section
    i18n.py show SECTION [FROM TO]     the English texts of a section, numbered
    i18n.py put LANG SECTION < file    store lines "number|translation" (\\n is a new paragraph)
    i18n.py build                      check everything, write the app's files
    i18n.py missing LANG               what still has no translation

A translation is stored in content/LANG/SECTION.json under a hash of its English text, so the order
of the texts may change freely, and an edited English text loses its old translation instead of
keeping one that no longer matches. The app computes the same hash (data/AppText.kt).

The Kotlin texts come from kotlin_texts.csv: run TextCorpusDumpTest after editing any of them.
"""
import csv, glob, hashlib, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(HERE + "/../..")
MAIN = ROOT + "/app/src/main"
JAVA = MAIN + "/java/eu/kastroguru/astrodiary"
CONTENT = HERE + "/content"
# Written but never shown on any screen, so not worth a translator's hour.
UNUSED = {"PlanetMeanings", "SignMeanings", "HouseMeanings", "AngleMeanings", "ChartConcepts", "MidheavenInSign"}
CYRILLIC = {"ru"}
LITERAL = r'"((?:[^"\\]|\\.)*)"'


def key(en):
    return hashlib.sha1(en.encode("utf-8")).hexdigest()[:10]


def unescape(literal):
    return literal.replace('\\n', '\n').replace('\\"', '"').replace("\\'", "'").replace('\\$', '$').replace('\\\\', '\\')


def read(path):
    with open(path, encoding="utf-8") as f:
        return f.read()


def ui_strings():
    """name -> value of the English strings.xml, as written there."""
    return dict(re.findall(r'<string name="(\w+)"(?![^>]*translatable="false")[^>]*>(.*?)</string>', read(MAIN + "/res/values/strings.xml"), re.S))


def sections():
    """Section -> [English text] in a stable order. Every text appears once."""
    out, seen = {}, set()

    def add(section, en):
        if en and en not in seen:
            seen.add(en)
            out.setdefault(section, []).append(en)

    for path in sorted(glob.glob(JAVA + "/ui/**/*.kt", recursive=True)):
        for en in re.findall(r'\btr\(' + LITERAL, read(path)):
            add("Labels", unescape(en))
    for name in ("domain/interpretation/NatalInterpretations.kt", "domain/sky/SkyEventTexts.kt"):
        text = read(f"{JAVA}/{name}")
        for en, bg in re.findall(r'\bt\(\s*' + LITERAL + r',\s*' + LITERAL, text):
            if "$" not in en:
                add("SkyEvents" if "sky" in name else "Labels", unescape(en))
    with open(ROOT + "/tools/interpretations/kotlin_texts.csv", encoding="utf-8") as f:
        for row in csv.DictReader(f):
            if row["source"] not in UNUSED:
                add(row["source"], row["en"])
    for name in ("band", "cusp", "resonance", "placement"):
        for path in sorted(glob.glob(f"{ROOT}/tools/interpretations/content/{name}*.csv")):
            with open(path, encoding="utf-8") as f:
                for row in csv.DictReader(f):
                    if "title_en" in row:
                        add(name, row["title_en"])
                    add(name, row["en"])
    return out


def store(lang, section):
    path = f"{CONTENT}/{lang}/{section}.json"
    return json.loads(read(path)) if os.path.exists(path) else {}


def save(lang, section, data):
    os.makedirs(f"{CONTENT}/{lang}", exist_ok=True)
    with open(f"{CONTENT}/{lang}/{section}.json", "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=0)
        f.write("\n")


def names(section):
    """[(storage key, English)] of a section; interface strings go by name, texts by hash."""
    if section == "strings":
        return list(ui_strings().items())
    return [(key(en), en) for en in sections()[section]]


def placeholders(text):
    return sorted(re.findall(r"%(?:\d+\$)?[a-zA-Z]", text.replace("%%", "")))


def problems(lang, en, text):
    if en == "Български":                 # a language's own name
        return []
    found = []
    if placeholders(en) != placeholders(text):
        found.append("placeholders differ")
    if text.count("**") % 2 or (en.count("**") > 0) != (text.count("**") > 0):
        found.append("bold marks differ")
    if en.count("\n\n") != text.count("\n\n"):
        found.append("paragraphs differ")
    if re.match(r"[^.:]{1,60}: [A-Z]", en) and ":" not in text:
        found.append("colon lost")          # the screen splits headings from texts at the colon
    cyr, lat = len(re.findall("[Ѐ-ӿ]", text)), len(re.findall("[A-Za-zÀ-ɏ]", text))
    if lang in CYRILLIC:
        text = text.replace("\\n", " \n")   # an Android line break is not a Latin letter
        if re.search(r"[A-Za-z][Ѐ-ӿ]|[Ѐ-ӿ][A-Za-z]", text) or (lat > cyr and len(en) > 40):
            found.append("mixed alphabets")
        if re.search("[ъ](?![еёюя])|[ѝЍ]", text):
            found.append("Bulgarian spelling")
    elif cyr:
        found.append("Cyrillic letters")
    if len(en) > 80 and not 0.5 < len(text) / len(en) < 2.0:
        found.append(f"length {len(text)} against {len(en)}")
    if ("  " in text and "  " not in en) or text != text.strip() and en == en.strip():
        found.append("stray spaces")
    return found


def typography(lang, text):
    """French wants a no-break space inside its quotes and before : ; ! ?; it, Italian and Turkish want a curly apostrophe."""
    if lang == "fr":
        text = re.sub(r" (?=[:;!?»])", "\u00a0", text)
        text = re.sub(r"(?<=«) ", "\u00a0", text)
        text = re.sub(r"(?<=\w)\\?'(?=\w|%)", "’", text)
    elif lang in ("it", "tr"):
        text = re.sub(r"\\?'", "’", text)
    return text


def put(lang, section):
    wanted, data, bad = names(section), store(lang, section), 0
    count = 0
    for line in sys.stdin.read().splitlines():
        if not line.strip():
            continue
        number, _, text = line.partition("|")
        k, en = wanted[int(number) - 1]
        if section != "strings":
            text = text.replace("\\n", "\n")
        if en != en.lstrip():
            text = en[:len(en) - len(en.lstrip())] + text.lstrip()
        text = typography(lang, text)
        for p in problems(lang, en, text):
            bad += 1
            print(f"  {number}: {p}: {text[:80]}")
        data[k] = text
        count += 1
    save(lang, section, data)
    left = [i + 1 for i, (k, _) in enumerate(wanted) if k not in data]
    print(f"{lang} {section}: +{count}, {len(wanted) - len(left)}/{len(wanted)}, {bad} problems" + (f", missing {left[:30]}" if left else ""))


def languages():
    return sorted(os.path.basename(p) for p in glob.glob(CONTENT + "/*") if os.path.isdir(p))


def missing(lang):
    out = []
    for section in ["strings", *sections()]:
        data = store(lang, section)
        gap = [i + 1 for i, (k, _) in enumerate(names(section)) if k not in data]
        if gap:
            out.append((section, gap))
    return out


def build():
    for lang in languages():
        table, bad = {}, 0
        for section in sections():
            data = store(lang, section)
            for k, en in names(section):
                if k in data:
                    table[k] = data[k]
                    for p in problems(lang, en, data[k]):
                        bad += 1
                        print(f"  {lang} {section}: {p}: {data[k][:80]}")
        os.makedirs(f"{MAIN}/assets/i18n/{lang}", exist_ok=True)
        with open(f"{MAIN}/assets/i18n/{lang}/core.json", "w", encoding="utf-8") as f:
            json.dump(table, f, ensure_ascii=False, separators=(",", ":"))
        strings = store(lang, "strings")
        folder = MAIN + "/res/values-" + ("b+" + lang.replace("-", "+") if "-" in lang else lang)
        os.makedirs(folder, exist_ok=True)
        with open(folder + "/strings.xml", "w", encoding="utf-8") as f:
            f.write('<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated by tools/i18n/i18n.py: edit the translation there. -->\n<resources>\n')
            for name in ui_strings():
                if name in strings:
                    value = re.sub(r"(?<!\\)(['\"])", r"\\\1", strings[name]) if "<" not in strings[name] else re.sub(r"(?<!\\)'", r"\\'", strings[name])
                    f.write(f'    <string name="{name}">{value}</string>\n')
            f.write("</resources>\n")
        gaps = sum(len(g) for _, g in missing(lang))
        print(f"{lang}: {len(table)} texts, {len(strings)} interface strings, {gaps} missing, {bad} problems")


def main():
    command, args = (sys.argv + ["status"])[1], sys.argv[2:]
    if command == "show":
        rows = names(args[0])
        lo, hi = (int(args[1]), int(args[2])) if len(args) > 2 else (1, len(rows))
        for i, (k, en) in enumerate(rows[lo - 1:hi], lo):
            print(f"{i}|" + en.replace("\n", "\\n"))
    elif command == "put":
        put(*args)
    elif command == "build":
        build()
    elif command == "missing":
        for section, gap in missing(args[0]):
            print(section, len(gap), gap[:20])
    else:
        rows = {"strings": names("strings"), **{s: names(s) for s in sections()}}
        for section, r in rows.items():
            done = "  ".join(f"{l} {sum(k in store(l, section) for k, _ in r)}" for l in languages())
            print(f"{section:24} {len(r):5} texts {sum(len(e) for _, e in r):8,} chars   {done}")
        print(f"{'total':24} {sum(len(r) for r in rows.values()):5} texts {sum(len(e) for r in rows.values() for _, e in r):8,} chars")


if __name__ == "__main__":
    main()
