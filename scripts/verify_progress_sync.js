#!/usr/bin/env node
"use strict";

const assert = require("node:assert/strict");
const fs = require("node:fs");
const vm = require("node:vm");

const store = new Map();
const localStorage = {
  getItem(key) { return store.has(key) ? store.get(key) : null; },
  setItem(key, value) { store.set(key, String(value)); },
  removeItem(key) { store.delete(key); }
};
const remoteByUser = { A: [], B: [] };
let currentUser = { id: "A" };
let authListener;
const client = {
  auth: {
    async getSession() {
      return { data: { session: currentUser ? { user: currentUser } : null }, error: null };
    },
    onAuthStateChange(callback) { authListener = callback; }
  },
  from() {
    return {
      select() {
        return {
          order() {
            return {
              async limit() {
                return { data: structuredClone(remoteByUser[currentUser.id] || []), error: null };
              }
            };
          }
        };
      }
    };
  }
};

const events = [];
const window = {
  snbtSupabase: client,
  crypto: { randomUUID: (() => { let i = 0; return () => "client-" + (++i); })() },
  dispatchEvent(event) { events.push(event.type); }
};
class CustomEvent {
  constructor(type, options = {}) { this.type = type; this.detail = options.detail; }
}
vm.runInNewContext(fs.readFileSync("js/progress-sync.js", "utf8"), {
  window, localStorage, CustomEvent, queueMicrotask, Date, Math, Map, Number, String, Object, Array, JSON
});

const recordA = {
  clientId: "a-progress", type: "latihan", label: "Riwayat Akun A",
  score: 80, correct: 8, wrong: 2, blank: 0, total: 10,
  completedAt: "2026-11-16T08:00:00.000Z"
};
localStorage.setItem("snbt-progress-history", JSON.stringify([recordA]));
localStorage.setItem("snbt-progress-owner", "A");

(async () => {
  let result = await window.SNBTProgressSync.sync();
  assert.equal(result.synced, true);
  assert.equal(remoteByUser.A.length, 0,
    "local/client-calculated scores must never be uploaded to Supabase");

  currentUser = null;
  authListener("SIGNED_OUT", null);
  assert.equal(localStorage.getItem("snbt-progress-history"), null,
    "sign-out must clear the active cache so another user cannot see it");
  assert.ok(JSON.parse(localStorage.getItem("snbt-progress-history:A")).some((item) => item.label === "Riwayat Akun A"),
    "sign-out must preserve local progress in the account-specific archive");

  currentUser = { id: "B" };
  result = await window.SNBTProgressSync.sync();
  assert.equal(result.synced, true);
  assert.ok(!window.SNBTProgressSync.readLocal().some((item) => item.label === "Riwayat Akun A"),
    "account A cache must be hidden as soon as account B signs in");
  assert.ok(localStorage.getItem("snbt-progress-history:A"),
    "account A progress must be archived separately");

  const recordB = {
    type: "latihan", label: "Riwayat Akun B", score: 90, correct: 9,
    wrong: 1, blank: 0, total: 10, completedAt: "2026-11-16T09:00:00.000Z"
  };
  await window.SNBTProgressSync.save(recordB);
  assert.equal(remoteByUser.B.length, 0,
    "local account B results must remain local and not become authoritative server scores");
  assert.equal(localStorage.getItem("snbt-progress-owner"), "B");
  assert.ok(window.SNBTProgressSync.readLocal().some((item) => item.label === "Riwayat Akun B"));

  currentUser = { id: "A" };
  result = await window.SNBTProgressSync.sync();
  assert.equal(result.synced, true);
  assert.ok(window.SNBTProgressSync.readLocal().some((item) => item.label === "Riwayat Akun A"),
    "account A's archived progress must restore only to account A");
  assert.ok(!window.SNBTProgressSync.readLocal().some((item) => item.label === "Riwayat Akun B"),
    "account B progress must never appear in account A's cache");

  console.log("OK: local-only progress retention, account isolation, and no client-side score uploads.");
})().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
