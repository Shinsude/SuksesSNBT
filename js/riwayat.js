(() => {
  "use strict";

  const PAGE_SIZE = 20;
  const $ = (selector) => document.querySelector(selector);
  const db = () => window.snbtSupabase || null;
  let userId = null;
  let offset = 0;
  let totalCount = 0;
  let activeFilter = "all";
  let activeSubtest = null;
  let entries = [];
  let loading = false;

  // Nilai details.subtest di database tidak seragam: kode paket (PU, PENMAT), kode bank soal
  // (PU, PM, LI, LE), dan nama lengkap dari latihan harian. Tryout menyimpan "ALL" dengan
  // rincian nilai per subtes di details.subtestScores (kunci huruf kecil: pu, ppu, pbm, pk, pm, li, le).
  const SUBTESTS = [
    { code: "PU", name: "Penalaran Umum", aliases: ["PU"] },
    { code: "PPU", name: "Pengetahuan dan Pemahaman Umum", aliases: ["PPU"] },
    { code: "PBM", name: "Pemahaman Bacaan dan Menulis", aliases: ["PBM"] },
    { code: "PK", name: "Pengetahuan Kuantitatif", aliases: ["PK"] },
    { code: "PM", name: "Penalaran Matematika", aliases: ["PM", "PENMAT", "PenMat"] },
    { code: "LI", name: "Literasi Bahasa Indonesia", aliases: ["LI"] },
    { code: "LE", name: "Literasi Bahasa Inggris", aliases: ["LE"] }
  ];

  function subtestClause(subtest) {
    const values = subtest.aliases.concat(subtest.name).map((value) => '"' + value + '"').join(",");
    return "details->>subtest.in.(" + values + "),details->subtestScores->>" + subtest.code.toLowerCase() + ".not.is.null";
  }

  const escapeHtml = (value) => String(value ?? "").replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[char]);

  function formatDate(value) {
    if (!value) return "Tanggal tidak tersedia";
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "Tanggal tidak tersedia";
    return new Intl.DateTimeFormat("id-ID", { dateStyle: "medium", timeStyle: "short" }).format(date);
  }

  function render() {
    const list = $("#historyList");
    list.replaceChildren();
    if (!entries.length) {
      const empty = document.createElement("div");
      empty.className = "history-empty";
      empty.textContent = activeFilter === "all" && !activeSubtest
        ? "Belum ada aktivitas belajar tersimpan pada akun ini."
        : "Belum ada aktivitas untuk filter ini.";
      list.append(empty);
    } else {
      entries.forEach((entry) => {
        const article = document.createElement("article");
        article.className = "history-item";
        const details = document.createElement("div");
        const title = document.createElement("strong");
        title.textContent = entry.label || "Aktivitas SNBT";
        const meta = document.createElement("small");
        const type = entry.activity_type === "tryout" ? "Tryout" : "Latihan";
        const correct = Number(entry.correct_count || 0);
        const total = Number(entry.total_count || 0);
        let metaText = type + " · " + formatDate(entry.completed_at || entry.created_at) + " · " + correct + " benar dari " + total + " soal";
        const partScore = activeSubtest && entry.details && entry.details.subtestScores
          ? entry.details.subtestScores[activeSubtest.code.toLowerCase()]
          : null;
        if (typeof partScore === "number" && Number.isFinite(partScore)) {
          metaText += " · nilai " + activeSubtest.code + " dalam tryout: " + partScore + "/100";
        }
        meta.textContent = metaText;
        details.append(title, meta);
        const score = document.createElement("span");
        score.className = "history-score";
        const numericScore = Number(entry.score);
        score.textContent = Number.isFinite(numericScore) ? numericScore + "/100" : "—";
        article.append(details, score);
        list.append(article);
      });
    }

    $("#totalCount").textContent = totalCount;
    const scores = entries.map((entry) => Number(entry.score)).filter(Number.isFinite);
    $("#averageScore").textContent = scores.length
      ? Math.round(scores.reduce((sum, score) => sum + score, 0) / scores.length)
      : "—";
    $("#bestScore").textContent = scores.length ? Math.max(...scores) : "—";
    $("#loadMore").hidden = offset >= totalCount;
  }

  async function loadPage(reset = false) {
    if (loading) return;
    const client = db();
    if (!client || !userId) return;
    if (reset) {
      offset = 0;
      totalCount = 0;
      entries = [];
    }
    loading = true;
    const button = $("#loadMore");
    button.disabled = true;
    $("#historyStatus").textContent = "Memuat riwayat…";

    try {
      let query = client.from("progress_entries")
        .select("id,activity_type,label,score,correct_count,total_count,completed_at,created_at,details", { count: "exact" })
        .eq("user_id", userId);
      if (activeFilter !== "all") query = query.eq("activity_type", activeFilter);
      if (activeSubtest) query = query.or(subtestClause(activeSubtest));
      const { data, error, count } = await query
        .order("completed_at", { ascending: false, nullsFirst: false })
        .order("created_at", { ascending: false })
        .range(offset, offset + PAGE_SIZE - 1);
      if (error) throw error;
      const rows = data || [];
      entries = reset ? rows : entries.concat(rows);
      offset = entries.length;
      totalCount = Number.isFinite(count) ? count : offset;
      render();
      $("#historyStatus").textContent = totalCount
        ? "Menampilkan " + entries.length + " dari " + totalCount + " aktivitas."
        : "Belum ada aktivitas belajar. Selesaikan latihan atau tryout pertamamu untuk melihat riwayat di sini.";
    } catch (error) {
      $("#historyStatus").textContent = "Riwayat belum dapat dimuat. " + (error?.message || "Periksa koneksi lalu coba lagi.");
    } finally {
      loading = false;
      button.disabled = false;
    }
  }

  async function init() {
    const client = db();
    if (!client) {
      $("#historyStatus").textContent = "Layanan akun belum siap. Muat ulang halaman beberapa saat lagi.";
      return;
    }
    try {
      const { data, error } = await client.auth.getUser();
      if (error || !data?.user) {
        window.location.replace("akun.html?next=riwayat.html");
        return;
      }
      userId = data.user.id;
      await loadPage(true);
    } catch (_) {
      $("#historyStatus").textContent = "Sesi akun belum dapat diperiksa. Muat ulang halaman.";
    }
  }

  document.querySelectorAll("[data-filter]").forEach((button) => {
    button.addEventListener("click", () => {
      activeFilter = button.dataset.filter;
      document.querySelectorAll("[data-filter]").forEach((item) => {
        item.setAttribute("aria-pressed", String(item === button));
      });
      loadPage(true);
    });
  });

  document.querySelectorAll("[data-subtes]").forEach((button) => {
    button.addEventListener("click", () => {
      activeSubtest = SUBTESTS.find((item) => item.code === button.dataset.subtes) || null;
      document.querySelectorAll("[data-subtes]").forEach((item) => {
        item.setAttribute("aria-pressed", String(item === button));
      });
      loadPage(true);
    });
  });

  $("#loadMore").addEventListener("click", () => loadPage(false));
  init();
})();
