"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const pages = [
  ["index.html", "https://suksessnbt.vercel.app/"],
  ["materi.html", "https://suksessnbt.vercel.app/materi.html"],
  ["latihan.html", "https://suksessnbt.vercel.app/latihan.html"],
  ["materi/literasi-indonesia.html", "https://suksessnbt.vercel.app/materi/literasi-indonesia.html"],
  ["materi/literasi-inggris.html", "https://suksessnbt.vercel.app/materi/literasi-inggris.html"],
  ["materi/pbm.html", "https://suksessnbt.vercel.app/materi/pbm.html"],
  ["materi/penalaran-matematika.html", "https://suksessnbt.vercel.app/materi/penalaran-matematika.html"],
  ["materi/penalaran-umum.html", "https://suksessnbt.vercel.app/materi/penalaran-umum.html"],
  ["materi/pk.html", "https://suksessnbt.vercel.app/materi/pk.html"],
  ["materi/ppu.html", "https://suksessnbt.vercel.app/materi/ppu.html"],
  ["materi/ppu-pertemuan-1.html", "https://suksessnbt.vercel.app/materi/ppu-pertemuan-1.html"],
];
for (const [path, canonical] of pages) {
  const html = fs.readFileSync(path, "utf8");
  const head = html.match(/<head\b[^>]*>([\s\S]*?)<\/head>/i)?.[1] || "";
  const canonicals = [...head.matchAll(/<link\b[^>]*rel=["']canonical["'][^>]*>/gi)];
  assert.equal(canonicals.length, 1, path + " must have exactly one canonical link");
  assert.ok(canonicals[0][0].includes(canonical), path + " canonical URL mismatch");
  assert.match(head, /<title\b[\s\S]*?<\/title>/i, path + " title missing");
  assert.match(head, /<meta\b[^>]*name=["']description["']/i, path + " description missing");
  assert.match(head, /<meta\b[^>]*property=["']og:title["']/i, path + " Open Graph title missing");
  assert.match(head, /<meta\b[^>]*name=["']twitter:card["']/i, path + " Twitter card missing");
  assert.match(head, /<meta\b[^>]*name=["']twitter:title["']/i, path + " Twitter title missing");
  assert.match(head, /<meta\b[^>]*name=["']twitter:description["']/i, path + " Twitter description missing");
}
const offline = fs.readFileSync("offline.html", "utf8");
assert.match(offline.match(/<head\b[^>]*>([\s\S]*?)<\/head>/i)?.[1] || "", /name=["']robots["'][^>]*content=["']noindex/i, "offline page must remain noindex");
console.log("OK: 11 canonical public pages, one canonical each, SEO/social metadata, and offline noindex.");
