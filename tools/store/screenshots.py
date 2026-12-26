"""Builds the Google Play phone screenshots (1080x1920) for Astro Key in English, Bulgarian and German.

A raw 1080x2400 capture is taller than the 2:1 Play accepts, so each one is set on the night-violet
ground of the feature graphic under one line of text, its lower edge running off the picture.

Input: a folder with {lang}1.png .. {lang}8.png, 1080x2400 captures from the API 36 emulator in that
app language with the status bar in demo mode. Output: {out}/{lang}/{n}_{name}.png, RGB, no alpha.
Needs google-chrome (headless) and network for Google Fonts (Montserrat).
Usage: python3 screenshots.py <captures folder> <output folder> [en] [bg] [de]
"""
import os, subprocess, sys, tempfile
from concurrent.futures import ThreadPoolExecutor
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from feature_graphic import stars_svg

# number of the capture, file name, English, Bulgarian and German line; in the order they stand on the listing
SHOTS = [
    (2, "reading", "Your chart,|in plain words", "Картата ви,|с прости думи", "Ihr Horoskop|in einfachen Worten"),
    (3, "chart", "A precise|natal chart", "Точна|рождена карта", "Ein präzises|Geburtshoroskop"),
    (1, "now", "The sky above you,|right now", "Небето над вас,|точно сега", "Der Himmel über Ihnen,|genau jetzt"),
    (4, "transits", "What the day touches|in your chart", "Какво докосва денят|във вашата карта", "Was der Tag|in Ihnen berührt"),
    (5, "aspects", "Every influence,|the strongest first", "Всяко влияние,|най-силното първо", "Jeder Einfluss,|der stärkste zuerst"),
    (6, "synastry", "What works|between two people", "Какво върви|между двама души", "Was zwischen zwei|Menschen gelingt"),
    (7, "human_design", "Human Design,|drawn and explained", "Хюман дизайн,|нарисуван и обяснен", "Human Design,|gezeichnet und erklärt"),
    (8, "decide", "How to decide,|step by step", "Как да решавате,|стъпка по стъпка", "Wie Sie entscheiden,|Schritt für Schritt"),
]

LANGS = ["en", "bg", "de"]


def page(capture, line):
    first, second = line.split("|")
    return f"""<!doctype html><html><head><meta charset="utf-8">
<link href="https://fonts.googleapis.com/css2?family=Montserrat:wght@700;800&display=block" rel="stylesheet"><style>
*{{margin:0;padding:0;box-sizing:border-box}} body{{width:1080px;height:1920px;overflow:hidden}}
.stage{{position:relative;width:1080px;height:1920px;overflow:hidden;font-family:Montserrat,sans-serif;
 background:radial-gradient(ellipse 900px 800px at 540px 1100px,rgba(124,92,255,.55),rgba(70,40,170,.18) 60%,transparent 80%),
 linear-gradient(160deg,#06051A 0%,#0E0A2C 45%,#1B1046 100%)}}
svg{{position:absolute;inset:0}}
h1{{position:absolute;top:84px;width:1080px;text-align:center;font-weight:800;font-size:68px;line-height:1.18;letter-spacing:-1px;color:#fff}}
h1 b{{color:#FFD54A;font-weight:800}}
.screen{{position:absolute;left:110px;top:320px;width:860px;height:1700px;border-radius:44px;overflow:hidden;
 box-shadow:0 0 0 3px rgba(255,214,120,.6),0 40px 90px rgba(0,0,0,.6),0 0 120px rgba(150,120,255,.45)}}
.screen img{{display:block;width:100%}}
</style></head><body><div class="stage"><svg width="1080" height="1920">{stars_svg(1080, 1920)}</svg>
<h1>{first}<br><b>{second}</b></h1><div class="screen"><img src="file://{capture}"></div></div></body></html>"""


def render(job):
    capture, line, out = job
    with tempfile.TemporaryDirectory() as tmp:
        html, raw = os.path.join(tmp, "p.html"), os.path.join(tmp, "p.png")
        with open(html, "w", encoding="utf-8") as f:
            f.write(page(capture, line))
        # Headless Chrome counts its own chrome inside the window, so the window is taller and cropped.
        subprocess.run(["google-chrome", "--headless=new", "--disable-gpu", "--hide-scrollbars", f"--user-data-dir={tmp}/c",
                        "--window-size=1080,2120", "--allow-file-access-from-files", "--virtual-time-budget=8000",
                        f"--screenshot={raw}", "file://" + html],
                       check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        Image.open(raw).convert("RGB").crop((0, 0, 1080, 1920)).save(out, optimize=True)
    return out


if __name__ == "__main__":
    captures, target = os.path.abspath(sys.argv[1]), sys.argv[2]
    jobs = []
    for lang in sys.argv[3:] or LANGS:
        os.makedirs(os.path.join(target, lang), exist_ok=True)
        for place, (n, name, *lines) in enumerate(SHOTS, 1):
            jobs.append((f"{captures}/{lang}{n}.png", lines[LANGS.index(lang)], f"{target}/{lang}/{place}_{name}.png"))
    with ThreadPoolExecutor(4) as pool:
        for done in pool.map(render, jobs):
            print(done)
