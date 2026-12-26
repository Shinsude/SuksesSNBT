"use strict";
const fs = require("node:fs");
const assert = require("node:assert/strict");
const vm = require("node:vm");
const base = "https://suksessnbt.vercel.app";
function read(path) { return fs.readFileSync(path, "utf8"); }
function head(html) { return html.match(/<head\b[^>]*>([\s\S]*?)<\/head>/i)?.[1] || ""; }
function count(re, text) { return [...text.matchAll(re)].length; }
for (const [path, canonical] of [["index.html",base+"/"],["materi.html",base+"/materi.html"],["latihan.html",base+"/latihan.html"]]) {
  const html=read(path), h=head(html);
  assert.match(h, /<title>[^<]{10,}<\/title>/i, path+": title");
  assert.match(h, /<meta\b[^>]*name=["']description["'][^>]*content=["'][^"']{50,}["']/i, path+": description");
  const c=h.match(/<link\b[^>]*rel=["']canonical["'][^>]*>/gi)||[];
  assert.equal(c.length,1,path+": exactly one canonical"); assert.ok(c[0].includes(canonical),path+": canonical URL");
  assert.equal(count(/<h1\b/gi,html),1,path+": exactly one H1");
  for(const tag of ["og:title","og:description","og:image"]) assert.ok(h.includes('property="'+tag+'"'),path+": "+tag);
  assert.match(h,/name=["']twitter:card["']/i,path+": Twitter card");
  assert.match(h,/name=["']twitter:title["']/i,path+": Twitter title");
  assert.match(h,/name=["']twitter:description["']/i,path+": Twitter description");
}
const practice=read("latihan.html"); assert.ok(practice.includes("js/latihan.js")); assert.ok(!practice.includes("\\n"));
const quiz=read("js/latihan.js"); for(const token of ["function startTimer","function finishPractice","function renderQuestion","function ensureUser","submit_attempt","retryButton","review-item"]) assert.ok(quiz.includes(token),"quiz contract: "+token);
const dashboard=read("seo-dashboard.html"), dh=head(dashboard); assert.match(dh,/name=["']robots["'][^>]*content=["']noindex,nofollow/i);
for(const token of ['id="csv"','id="clear"','id="clicks"','id="impressions"','id="ctr"','id="position"','id="trend"',"function csvRows","function parseNum","function renderTrend"]) assert.ok(dashboard.includes(token),"dashboard contract: "+token);
const parserStart=dashboard.indexOf("function detectDelimiter(text){"), parserEnd=dashboard.indexOf("function fmt(n)",parserStart);
assert.ok(parserStart>=0&&parserEnd>parserStart,"CSV parser functions available");
const parserContext={};
vm.runInNewContext(dashboard.slice(parserStart,parserEnd)+"this.csvParser={csvRows,parseNum,norm};",parserContext);
const parser=parserContext.csvParser;
const fixture=parser.csvRows(read("docs/seo/fixtures/gsc-api-snapshot-2026-12-07.csv"));
const headers=fixture.shift().map(parser.norm);
const col=name=>headers.indexOf(parser.norm(name));
assert.equal(fixture.length,7,"GSC API fixture row count");
const clicks=fixture.reduce((sum,row)=>sum+parser.parseNum(row[col("Clicks")]),0);
const impressions=fixture.reduce((sum,row)=>sum+parser.parseNum(row[col("Impressions")]),0);
const weightedPosition=fixture.reduce((sum,row)=>sum+parser.parseNum(row[col("Position")])*parser.parseNum(row[col("Impressions")]),0)/impressions;
assert.equal(clicks,0); assert.equal(impressions,10); assert.ok(Math.abs(weightedPosition-42.31)<0.001);
const quoted=parser.csvRows('\uFEFFQuery,Clicks,Impressions,Position\r\n"SNBT, latihan",1,2,3');
assert.equal(quoted[1][0],"SNBT, latihan");
const semicolon=parser.csvRows("Query;Clicks;Impressions;Position\nMateri;1,5;1.234;2,5");
assert.equal(parser.parseNum(semicolon[1][1]),1.5); assert.equal(parser.parseNum(semicolon[1][2]),1234);
assert.throws(()=>parser.csvRows('Query,Clicks\n"broken,1'),/kutip/);
assert.throws(()=>parser.parseNum("not-a-number"),/tidak valid/);
const robots=read("robots.txt"); assert.match(robots,/User-agent:\s*\*/i); assert.match(robots,/Sitemap:\s*https:\/\/suksessnbt\.vercel\.app\/sitemap\.xml/i);
const sitemap=read("sitemap.xml"); assert.match(sitemap,/<urlset[\s>]/i); assert.ok((sitemap.match(/<loc>/g)||[]).length>=50,"public sitemap URL count");
for(const path of ["login.html","dashboard.html","seo-dashboard.html","offline.html"]) { const h=head(read(path)); assert.match(h,/name=["']robots["'][^>]*content=["'][^"']*noindex/i,path+" noindex"); assert.ok(!sitemap.includes(base+"/"+path),path+" excluded from sitemap"); }
console.log("PASS: SEO metadata, canonical/H1, OG/Twitter, quiz wiring, dashboard noindex/CSV contracts, robots, sitemap and private-page exclusions.");
