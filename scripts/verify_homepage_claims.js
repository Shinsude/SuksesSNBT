"use strict";
const assert = require("node:assert/strict");
const fs = require("node:fs");
const html = fs.readFileSync("index.html", "utf8");
assert.doesNotMatch(html, /150\+/,
  "homepage must not advertise an unverified 150-plus question count");
assert.match(html, /<strong>7<\/strong>\s*<span>Subtes untuk Dipelajari<\/span>/);
assert.match(html, /<h3>Bank Soal dan Pembahasan<\/h3>/);
for (const marker of ["name=\"description\"", "property=\"og:description\"", "name=\"twitter:description\""]) {
  assert.ok(html.includes(marker), "homepage must include " + marker);
}
console.log("PASS: homepage claims match verified seven-subtest offer without an unverified question total.");
