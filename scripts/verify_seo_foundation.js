"use strict";
const fs = require("node:fs");
const assert = require("node:assert/strict");
const base = "https://suksessnbt.vercel.app";
function read(path) { return fs.readFileSync(path, "utf8"); }
function head(html) { return html.match(/<head\\b[^>]*>([\\s\\S]*?)<\\/head>/i)?.[1] || ""; }
function count(re, text) { return [...text.matchAll(re)].length; }
for (const [path, canonical] of [["index.html",base+"/"],["materi.html",base+"/materi.html"],["latihan.html",base+"/latihan.html"]]) {
 const html=read(path), h=head(html);
 assert.match(h, /<title>[^<]{10,}<\\/title>/i, path+": title");
 assert.match(h, /<meta\\b[^>]*name=["\x27]description["\x27][^>]*content=["\x27][^"\x27]{50,}["\x27]/i, path+": description");
 const c=h.match(/<link\\b[^>]*rel=["\x27]canonical["\x27][^>]*>/gi)||[];
 assert.equal(c.length,1,path+": exactly one canonical"); assert.ok(c[0].includes(canonical),path+": canonical URL");
 assert.equal(count(/<h1\\b/gi,html),1,path+": exactly one H1");
 for(const tag of ["og:title","og:description","og:image"]) assert.ok(h.includes("property=\x22"+tag+"\x22"),path+": "+tag);
 assert.match(h,/name=["\x27]twitter:card["\x27]/i,path+": Twitter card");
}
const practice=read("latihan.html"); assert.ok(practice.includes("js/latihan.js")); assert.ok(!practice.includes("\\\\n"));
const quiz=read("js/latihan.js"); for(const token of ["function startTimer","function finishPractice","function renderQuestion","function saveResult","retryButton","review-item"]) assert.ok(quiz.includes(token),"quiz contract: "+token);
const dashboard=read("seo-dashboard.html"), dh=head(dashboard); assert.match(dh,/name=["\x27]robots["\x27][^>]*content=["\x27]noindex,nofollow/i);
for(const token of [\x27id="csv"\x27,\x27id="clear"\x27,\x27id="clicks"\x27,\x27id="impressions"\x27,\x27id="ctr"\x27,\x27id="position"\x27,\x27id="trend"\x27,"function csvRows","function parseNum","function renderTrend"]) assert.ok(dashboard.includes(token),"dashboard contract: "+token);
const robots=read("robots.txt"); assert.match(robots,/User-agent:\\s*\\*/i); assert.match(robots,/Sitemap:\\s*https:\\/\\/suksessnbt\\.vercel\\.app\\/sitemap\\.xml/i);
const sitemap=read("sitemap.xml"); assert.match(sitemap,/<urlset[\\s>]/i); assert.ok((sitemap.match(/<loc>/g)||[]).length>=50,"public sitemap URL count");
for(const path of ["login.html","dashboard.html","seo-dashboard.html","offline.html"]) { const h=head(read(path)); assert.match(h,/name=["\x27]robots["\x27][^>]*content=["\x27][^"\x27]*noindex/i,path+" noindex"); assert.ok(!sitemap.includes(base+"/"+path),path+" excluded from sitemap"); }
console.log("PASS: SEO metadata, canonical/H1, OG/Twitter, quiz wiring, dashboard noindex/CSV contracts, robots, sitemap and private-page exclusions.");