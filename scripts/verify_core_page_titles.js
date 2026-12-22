"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const pages = [
  ["contoh-soal-snbt.html", "Contoh Soal SNBT + Pembahasan 7 Subtes"],
  ["kamus-istilah-snbt.html", "Kamus Istilah SNBT: Arti TPA & Silogisme"],
  ["panduan-snbt.html", "Panduan UTBK-SNBT 2027: Syarat & Strategi"],
  ["materi/literasi-indonesia.html", "Materi Literasi Indonesia SNBT"],
  ["materi/literasi-inggris.html", "Materi Literasi Inggris SNBT"],
  ["materi/penalaran-matematika.html", "Materi Penalaran Matematika SNBT"],
  ["materi/penalaran-umum.html", "Materi Penalaran Umum SNBT"],
  ["materi/pk.html", "Materi Pengetahuan Kuantitatif SNBT"],
  ["materi/pbm.html", "Materi Pemahaman Bacaan dan Menulis SNBT"],
];
for (const [path, expected] of pages) {
  const html = fs.readFileSync(path, "utf8");
  const title = html.match(/<title>([^<]*)<\/title>/i)?.[1] || "";
  assert.equal(title, expected, path + ": title");
  assert.ok(title.length <= 60, path + ": title <= 60 chars");
  assert.equal((html.match(/<h1\b/gi) || []).length, 1, path + ": one H1");
  assert.match(html, new RegExp('property="og:title" content="' + expected.replace(/[.*+?^${}()|[\]\\]/g, "\\$&") + '"'));
  assert.match(html, new RegExp('name="twitter:title" content="' + expected.replace(/[.*+?^${}()|[\]\\]/g, "\\$&") + '"'));
  assert.match(html, /<link\s+rel=["']canonical["']/i, path + ": canonical");
}
console.log("PASS: nine priority landing pages have concise matching title, OG/Twitter titles, canonical and one H1.");
