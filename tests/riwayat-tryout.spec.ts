import { test, expect, type Page } from '@playwright/test';

// Kode subtes mengikuti database: PU, PPU, PBM, PK, PM, LI, LE.
const KODE = ['PU', 'PPU', 'PBM', 'PK', 'PM', 'LI', 'LE'] as const;

// Contoh baris progress_entries. Format details.subtest sengaja dicampur seperti data asli:
// nama lengkap (latihan harian), kode paket (PU, PENMAT), kode bank soal, dan "ALL" (tryout).
const BARIS = [
  { id: '1', activity_type: 'latihan', label: 'Latihan Penalaran Umum — 15 Soal', score: 70, correct_count: 10, total_count: 15, completed_at: '2026-12-10T08:00:00Z', created_at: '2026-12-10T08:00:00Z', details: { subtest: 'Penalaran Umum' } },
  { id: '2', activity_type: 'latihan', label: 'PU Dasar', score: 80, correct_count: 12, total_count: 15, completed_at: '2026-12-11T08:00:00Z', created_at: '2026-12-11T08:00:00Z', details: { subtest: 'PU' } },
  { id: '3', activity_type: 'latihan', label: 'PenMat Dasar', score: 60, correct_count: 9, total_count: 15, completed_at: '2026-12-12T08:00:00Z', created_at: '2026-12-12T08:00:00Z', details: { subtest: 'PENMAT' } },
  { id: '4', activity_type: 'tryout', label: 'Simulasi Komprehensif 7 Subtes', score: 60, correct_count: 63, total_count: 105, completed_at: '2026-12-13T08:00:00Z', created_at: '2026-12-13T08:00:00Z', details: { subtest: 'ALL', subtestScores: { pu: 80, ppu: 60, pbm: 70, pk: 50, pm: 90, li: 40, le: 30 } } },
  { id: '5', activity_type: 'latihan', label: 'English Literacy Basics', score: 50, correct_count: 7, total_count: 15, completed_at: '2026-12-14T08:00:00Z', created_at: '2026-12-14T08:00:00Z', details: { subtest: 'LE' } },
  { id: '6', activity_type: 'latihan', label: 'Bank Soal Campuran', score: 90, correct_count: 14, total_count: 15, completed_at: '2026-12-15T08:00:00Z', created_at: '2026-12-15T08:00:00Z', details: { subtest: 'Bank Soal' } },
];

let errors: string[];

test.beforeEach(async ({ page }) => {
  errors = [];
  page.on('console', (m) => {
    if (m.type() === 'error') errors.push(`${m.text()} (${m.location().url})`);
  });
  page.on('pageerror', (e) => errors.push(e.message));

  // Tes tidak boleh bergantung pada jaringan: font dan SDK Supabase diganti tiruan.
  await page.route(/fonts\.(googleapis|gstatic)\.com/, (r) => r.fulfill({ contentType: 'text/css', body: '' }));
  await page.route(/cdn\.jsdelivr\.net/, (r) =>
    r.fulfill({ contentType: 'application/javascript', body: 'window.supabase={createClient:function(){return window.__fakeClient;}};' }),
  );
  await page.route(/js\/supabase-config\.js/, (r) =>
    r.fulfill({ contentType: 'application/javascript', body: 'window.SNBT_SUPABASE_CONFIG={url:"https://tes.supabase.co",publishableKey:"kunci-tes"};' }),
  );
});

test.afterEach(() => {
  expect(errors, 'error console').toEqual([]);
});

// Klien Supabase tiruan: mencatat filter .or() dan menerapkannya pada BARIS.
async function pasangKlienTiruan(page: Page, { login }: { login: boolean }) {
  await page.addInitScript(
    ({ baris, login }) => {
      const w = window as any;
      w.__orCalls = [];
      w.__fakeClient = {
        auth: {
          getUser: async () => ({ data: { user: login ? { id: 'user-1' } : null }, error: null }),
          getSession: async () => ({ data: { session: login ? { user: { id: 'user-1' } } : null }, error: null }),
          onAuthStateChange: () => ({ data: { subscription: { unsubscribe() {} } } }),
        },
        from() {
          const filters: Array<(r: any) => boolean> = [];
          let from = 0;
          let to = 19;
          const b: any = {
            select: () => b,
            eq: (col: string, val: string) => {
              if (col === 'activity_type') filters.push((r) => r.activity_type === val);
              return b;
            },
            or: (clause: string) => {
              w.__orCalls.push(clause);
              const m = clause.match(/^details->>subtest\.in\.\((.*?)\),details->subtestScores->>(\w+)\.not\.is\.null$/);
              if (!m) throw new Error('Format .or() tidak dikenal: ' + clause);
              const nilai = m[1].split(',').map((v) => v.replace(/^"|"$/g, ''));
              filters.push((r) => nilai.includes(r.details?.subtest) || (r.details?.subtestScores?.[m[2]] ?? null) !== null);
              return b;
            },
            order: () => b,
            range: (a: number, z: number) => { from = a; to = z; return b; },
            then: (ok: any, fail: any) => {
              const hasil = baris.filter((r: any) => filters.every((f) => f(r)));
              return Promise.resolve({ data: hasil.slice(from, to + 1), error: null, count: hasil.length }).then(ok, fail);
            },
          };
          return b;
        },
      };
    },
    { baris: BARIS, login },
  );
}

const itemRiwayat = (page: Page) => page.locator('#historyList .history-item');

test('tryout: mulai, selesai, dan hasil menyimpan nilai 7 subtes', async ({ page }) => {
  await page.goto('/tryout.html');
  await expect(page.locator('#tryout-intro')).toBeVisible();

  await page.locator('#start-tryout').click();
  await expect(page.locator('#tryout-shell')).toBeVisible();
  await expect(page.locator('#timer-value')).toHaveText(/^10[45]:\d\d$/);
  await expect(page.locator('#question-counter')).toContainText('Soal 1 dari');

  await page.locator('#answer-list input').first().check();
  await expect(page.locator('#answered-summary')).toContainText('1 dari');

  await page.locator('#finish-tryout').click();
  await expect(page.locator('#tryout-result')).toBeVisible();
  await expect(page.locator('#subtest-result-grid .subtest-result-item')).toHaveCount(KODE.length);

  const entri = await page.evaluate(() => JSON.parse(localStorage.getItem('snbt-progress-history') || '[]')[0]);
  expect(entri.type).toBe('tryout');
  expect(entri.subtest).toBe('ALL');
  expect(Object.keys(entri.subtestScores).sort()).toEqual(KODE.map((k) => k.toLowerCase()).sort());
});

test('riwayat: pengguna yang belum login diarahkan ke halaman akun', async ({ page }) => {
  await pasangKlienTiruan(page, { login: false });
  await page.goto('/riwayat.html');
  await page.waitForURL(/akun\.html\?next=riwayat\.html/);
});

test('riwayat: tersedia filter Semua subtes dan 7 subtes', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/riwayat.html');
  await expect(itemRiwayat(page)).toHaveCount(BARIS.length);

  const tombol = page.locator('[data-subtes]');
  await expect(tombol).toHaveCount(KODE.length + 1);
  await expect(page.locator('[data-subtes="all"]')).toHaveAttribute('aria-pressed', 'true');
  for (const kode of KODE) {
    await expect(page.locator(`[data-subtes="${kode}"]`)).toHaveText(kode);
  }
});

test('riwayat: filter PU memuat semua format penulisan dan tryout', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/riwayat.html');
  await expect(itemRiwayat(page)).toHaveCount(BARIS.length);

  await page.locator('[data-subtes="PU"]').click();
  await expect(page.locator('[data-subtes="PU"]')).toHaveAttribute('aria-pressed', 'true');
  await expect(page.locator('[data-subtes="all"]')).toHaveAttribute('aria-pressed', 'false');
  await expect(itemRiwayat(page)).toHaveCount(3);
  await expect(page.locator('#historyList')).toContainText('Latihan Penalaran Umum');
  await expect(page.locator('#historyList')).toContainText('PU Dasar');
  await expect(page.locator('#historyList')).toContainText('Simulasi Komprehensif 7 Subtes');
  await expect(page.locator('#historyList')).toContainText('nilai PU dalam tryout: 80/100');
  await expect(page.locator('#historyList')).not.toContainText('PenMat Dasar');
  await expect(page.locator('#totalCount')).toHaveText('3');

  const clause = await page.evaluate(() => (window as any).__orCalls.at(-1));
  expect(clause).toBe('details->>subtest.in.("PU","Penalaran Umum"),details->subtestScores->>pu.not.is.null');
});

test('riwayat: PM juga mencakup data lama bertanda PENMAT', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/riwayat.html');
  await page.locator('[data-subtes="PM"]').click();
  await expect(itemRiwayat(page)).toHaveCount(2);
  await expect(page.locator('#historyList')).toContainText('PenMat Dasar');
  await expect(page.locator('#historyList')).toContainText('nilai PM dalam tryout: 90/100');
});

test('riwayat: filter subtes bisa digabung dengan filter jenis aktivitas', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/riwayat.html');

  await page.locator('[data-filter="tryout"]').click();
  await page.locator('[data-subtes="LE"]').click();
  await expect(itemRiwayat(page)).toHaveCount(1);
  await expect(page.locator('#historyList')).toContainText('nilai LE dalam tryout: 30/100');

  await page.locator('[data-filter="latihan"]').click();
  await expect(itemRiwayat(page)).toHaveCount(1);
  await expect(page.locator('#historyList')).toContainText('English Literacy Basics');

  await page.locator('[data-subtes="all"]').click();
  await page.locator('[data-filter="all"]').click();
  await expect(itemRiwayat(page)).toHaveCount(BARIS.length);
});

test('riwayat: subtes tanpa aktivitas menampilkan pesan kosong', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/riwayat.html');
  await page.locator('[data-filter="latihan"]').click();
  await page.locator('[data-subtes="PBM"]').click();
  await expect(page.locator('#historyList .history-empty')).toHaveText('Belum ada aktivitas untuk filter ini.');
});

const HALAMAN_MENU = ['akun', 'latihan-paket', 'materi-tambahan', 'paket-latihan', 'progres', 'riwayat', 'tryout'];

test('menu aplikasi memuat tautan Riwayat di semua halaman bermenu', async ({ request }) => {
  for (const halaman of HALAMAN_MENU) {
    const res = await request.get(`/${halaman}.html`);
    expect(res.status(), halaman).toBe(200);
    const nav = (await res.text()).match(/<nav class="nav"[\s\S]*?<\/nav>/)?.[0] ?? '';
    expect(nav, halaman).toContain('<a href="riwayat.html"');
  }
});

test('menu Riwayat dari halaman Progres membuka Riwayat dan ditandai aktif', async ({ page }) => {
  await pasangKlienTiruan(page, { login: true });
  await page.goto('/progres.html');
  await page.locator('#navToggle').click(); // di layar HP menu tertutup di balik tombol hamburger
  await page.locator('#nav').getByRole('link', { name: 'Riwayat' }).click();
  await page.waitForURL(/riwayat\.html/);
  await expect(itemRiwayat(page)).toHaveCount(BARIS.length);
  await expect(page.locator('#nav a[aria-current="page"]')).toHaveText('Riwayat');
});
