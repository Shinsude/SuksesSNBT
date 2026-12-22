#!/usr/bin/env python3
"""Validate crawlable metadata and heading semantics for every sitemap URL."""
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlparse
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
BASE = "https://suksessnbt.vercel.app"

class PageMeta(HTMLParser):
    def __init__(self):
        super().__init__()
        self.title = ""
        self.in_title = False
        self.description = ""
        self.canonical = ""
        self.robots = ""
        self.h1_count = 0

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag.lower() == "title":
            self.in_title = True
        elif tag.lower() == "h1":
            self.h1_count += 1
        elif tag.lower() == "meta":
            name = (attrs.get("name") or "").lower()
            if name == "description":
                self.description = attrs.get("content", "").strip()
            elif name == "robots":
                self.robots = attrs.get("content", "").strip().lower()
        elif tag.lower() == "link" and "canonical" in (attrs.get("rel") or "").lower().split():
            if self.canonical:
                self.canonical = "__duplicate__"
            else:
                self.canonical = attrs.get("href", "").strip()

    def handle_endtag(self, tag):
        if tag.lower() == "title":
            self.in_title = False

    def handle_data(self, data):
        if self.in_title:
            self.title += data

tree = ET.parse(ROOT / "sitemap.xml")
ns = {"sm": "http://www.sitemaps.org/schemas/sitemap/0.9"}
urls = [node.text.strip() for node in tree.findall(".//sm:loc", ns) if node.text]
errors = []
long_titles = []
seen = set()

for url in urls:
    if url in seen:
        errors.append(f"duplicate sitemap URL: {url}")
        continue
    seen.add(url)
    parsed = urlparse(url)
    if parsed.scheme != "https" or parsed.netloc != "suksessnbt.vercel.app" or parsed.query or parsed.fragment:
        errors.append(f"non-canonical sitemap URL shape: {url}")
        continue
    relative = parsed.path.lstrip("/") or "index.html"
    file_path = ROOT / relative
    if not file_path.is_file() or file_path.suffix.lower() != ".html":
        errors.append(f"sitemap target missing or not HTML: {url}")
        continue
    parser = PageMeta()
    parser.feed(file_path.read_text(encoding="utf-8"))
    title = " ".join(parser.title.split())
    if not title:
        errors.append(f"missing title: {url}")
    elif len(title) > 60:
        long_titles.append((url, len(title)))
    if len(parser.description) < 50:
        errors.append(f"missing/short meta description: {url}")
    if parser.canonical != url:
        errors.append(f"canonical missing, duplicate, or mismatched: {url} -> {parser.canonical}")
    if parser.h1_count != 1:
        errors.append(f"expected exactly one H1, found {parser.h1_count}: {url}")
    if "noindex" in parser.robots:
        errors.append(f"noindex page must not be in sitemap: {url}")

if not urls:
    errors.append("sitemap contains no URLs")

if errors:
    print(*["ERROR: " + item for item in errors], sep="\n")
    raise SystemExit(1)

print(f"PASS: validated {len(urls)} sitemap URLs for existence, unique URL, title, description, canonical, robots and exactly one H1.")
if long_titles:
    print(f"WARNING: {len(long_titles)} titles exceed 60 characters; review for SERP display width.")
    for url, length in long_titles:
        print(f"  TITLE-LENGTH {length}: {url}")
