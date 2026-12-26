#!/usr/bin/env python3
"""Send a release and the store listing to Google Play.

Without --publish everything is uploaded into a temporary edit, validated by Google and
thrown away: nothing changes on Play. With --publish the edit is committed, which sends it
for review; managed publishing is off, so it goes live by itself once approved.

    python3 play_publish.py --aab app.aab --name "11 (1.8)" --notes notes.md \
        --listing DIR [--icon icon.png] [--feature-bg f.png --feature-en f.png --feature-de f.png] \
        [--default-language en-US] [--publish]

--notes    a file holding <bg-BG>...</bg-BG>, <en-US>...</en-US> and, once Play has a German listing, <de-DE>...</de-DE>
--listing  a folder with описание_<bg|en|de>.txt and the pictures in bg/, en/ and de/

The key is a service account file kept outside the repository; PLAY_KEY overrides its path.
"""
import argparse
import os
import re
import sys
from pathlib import Path

from google.auth.transport.requests import AuthorizedSession
from google.oauth2 import service_account

PACKAGE = "eu.kastroguru.astrokey"
HOST = "https://androidpublisher.googleapis.com"
API = f"{HOST}/androidpublisher/v3/applications/{PACKAGE}/edits"
UPLOAD = f"{HOST}/upload/androidpublisher/v3/applications/{PACKAGE}/edits"
KEY = os.environ.get("PLAY_KEY", "~/.config/astrokey/play-service-account.json")
# Play's language code -> the suffix our files use. Play stores Bulgarian as "bg".
LANGUAGES = {"bg": "bg", "en-US": "en", "de-DE": "de"}
TITLE = "Astro Key"   # only for a language Play does not have yet; an existing title is left alone


def fail(message):
    sys.exit("STOPPED: " + message)


def read_notes(path):
    text = Path(path).read_text(encoding="utf-8")
    notes = []
    for tag, language in (("bg-BG", "bg"), ("en-US", "en-US"), ("de-DE", "de-DE")):
        found = re.search(rf"<{tag}>\s*(.*?)\s*</{tag}>", text, re.S)
        if not found and language == "de-DE":
            continue    # Play has no German listing yet; Bulgarian and English are required
        if not found:
            fail(f"no <{tag}> notes in {path}")
        if len(found[1]) > 500:
            fail(f"{tag} notes are {len(found[1])} characters, the limit is 500")
        notes.append({"language": language, "text": found[1]})
    return notes


def read_description(path):
    parts = re.split(r"^===.*===\s*$", Path(path).read_text(encoding="utf-8"), flags=re.M)
    if len(parts) != 3:
        fail(f"{path} must hold exactly a short and a full description")
    short, full = parts[1].strip(), parts[2].strip()
    if not 0 < len(short) <= 80 or not 0 < len(full) <= 4000:
        fail(f"{path}: short {len(short)}/80, full {len(full)}/4000")
    return {"shortDescription": short, "fullDescription": full}


class Play:
    def __init__(self):
        credentials = service_account.Credentials.from_service_account_file(
            os.path.expanduser(KEY), scopes=["https://www.googleapis.com/auth/androidpublisher"])
        self.session = AuthorizedSession(credentials)
        self.edit = self.call("POST", API, json={})["id"]

    def call(self, method, url, **kwargs):
        response = self.session.request(method, url, timeout=180, **kwargs)
        if not response.ok:
            fail(f"{method} {url.split('/edits')[-1]} -> {response.status_code}\n{response.text}")
        return response.json() if response.content else {}

    def do(self, method, path, **kwargs):
        return self.call(method, f"{API}/{self.edit}{path}", **kwargs)

    def upload(self, path, file, mime):
        return self.call("POST", f"{UPLOAD}/{self.edit}{path}", params={"uploadType": "media"},
                         data=Path(file).read_bytes(), headers={"Content-Type": mime})

    def replace_images(self, language, kind, files):
        self.do("DELETE", f"/listings/{language}/{kind}")
        for file in files:
            self.upload(f"/listings/{language}/{kind}", file, "image/png")
        count = len(self.do("GET", f"/listings/{language}/{kind}").get("images", []))
        if count != len(files):
            fail(f"{language} {kind}: sent {len(files)}, Play holds {count}")
        print(f"  {language:6} {kind}: {', '.join(Path(f).name for f in files)}")


def main():
    parser = argparse.ArgumentParser(description=__doc__,
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--aab")
    parser.add_argument("--name")
    parser.add_argument("--notes")
    parser.add_argument("--listing")
    parser.add_argument("--icon")
    parser.add_argument("--feature-bg")
    parser.add_argument("--feature-en")
    parser.add_argument("--feature-de")
    parser.add_argument("--default-language", choices=LANGUAGES)
    parser.add_argument("--publish", action="store_true")
    args = parser.parse_args()
    if args.aab and not (args.name and args.notes):
        fail("--aab needs --name and --notes")

    # Read everything local first, so a bad file stops us before anything is uploaded.
    notes = read_notes(args.notes) if args.aab else None
    texts, shots = {}, {}
    if args.listing:
        for language, suffix in LANGUAGES.items():
            texts[language] = read_description(Path(args.listing) / f"описание_{suffix}.txt")
            shots[language] = sorted((Path(args.listing) / suffix).glob("*.png"))
            if not 2 <= len(shots[language]) <= 8:
                fail(f"{language}: {len(shots[language])} screenshots, Play takes 2 to 8")

    play = Play()
    committed = False
    try:
        if args.aab:
            code = play.upload("/bundles", args.aab, "application/octet-stream")["versionCode"]
            play.do("PUT", "/tracks/production", json={"track": "production", "releases": [{
                "name": args.name, "versionCodes": [str(code)],
                "status": "completed", "releaseNotes": notes}]})
            print(f"  production: versionCode {code}, '{args.name}', 100 %")
        existing = {item["language"] for item in play.do("GET", "/listings").get("listings", [])}
        for language, text in texts.items():
            if language in existing:
                play.do("PATCH", f"/listings/{language}", json=text)
            else:
                play.do("PUT", f"/listings/{language}", json={**text, "language": language, "title": TITLE})
                print(f"  {language:6} is new on Play")
            print(f"  {language:6} texts: {len(text['shortDescription'])}/80, "
                  f"{len(text['fullDescription'])}/4000")
            play.replace_images(language, "phoneScreenshots", shots[language])
        if args.icon:
            for language in LANGUAGES:
                play.replace_images(language, "icon", [args.icon])
        for language, file in (("bg", args.feature_bg), ("en-US", args.feature_en),
                               ("de-DE", args.feature_de)):
            if file:
                play.replace_images(language, "featureGraphic", [file])

        if args.default_language:
            play.do("PATCH", "/details", json={"defaultLanguage": args.default_language})
            print("  default language:", play.do("GET", "/details")["defaultLanguage"])

        play.do("POST", ":validate")
        print("Google's validation passed.")
        if args.publish:
            play.do("POST", ":commit")
            committed = True
            print("SENT for review. It goes live once Google approves it.")
        else:
            print("Check only: nothing was changed on Google Play.")
    finally:
        if not committed:
            play.session.delete(f"{API}/{play.edit}", timeout=30)


if __name__ == "__main__":
    main()
