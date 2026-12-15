import { expect, test, type Page } from "@playwright/test";

const pages = [
  "/index.html",
  "/kamus-istilah-snbt.html",
  "/latihan.html",
  "/materi/penalaran-umum.html",
  "/materi/ppu.html",
  "/materi/pbm.html",
  "/materi/pk.html",
  "/materi/penalaran-matematika.html",
  "/materi/literasi-indonesia.html",
  "/materi/literasi-inggris.html",
];

const browserErrors = new WeakMap<Page, string[]>();

test.beforeEach(({ page }) => {
  const errors: string[] = [];
  browserErrors.set(page, errors);
  page.on("console", (message) => {
    if (message.type() === "error") errors.push(`console: ${message.text()}`);
  });
  page.on("pageerror", (error) => errors.push(`pageerror: ${error.message}`));
});

test.beforeEach(async ({ page }) => {
  await page.route("https://fonts.googleapis.com/**", (route) =>
    route.fulfill({ status: 200, contentType: "text/css", body: "" }),
  );
  await page.route(
    "https://cdn.jsdelivr.net/npm/@supabase/supabase-js@2.119.0/+esm",
    (route) =>
      route.fulfill({
        status: 200,
        contentType: "application/javascript",
        body: `
          export function createClient() {
            return {
              auth: {
                getSession: async () => ({ data: { session: null } }),
                getUser: async () => ({ data: { user: null } }),
              },
              from: () => ({ insert: async () => ({ error: null }) }),
            };
          }
        `,
      }),
  );
});

test.afterEach(({ page }) => {
  expect(browserErrors.get(page), "console errors and page errors").toEqual([]);
});

for (const path of pages) {
  test(`${path} responds successfully and has a visible h1`, async ({ page }) => {
    const response = await page.goto(path);

    expect(response?.status()).toBe(200);
    await expect(page.locator("h1").first()).toBeVisible();
  });
}

test("latihan buttons select each of the seven subtests", async ({ page }) => {
  const response = await page.goto("/latihan.html");

  expect(response?.status()).toBe(200);
  await expect(page.locator("h1").first()).toBeVisible();

  const subtests = page.locator("[data-subtest]");
  await expect(subtests).toHaveCount(7);

  for (let index = 0; index < 7; index += 1) {
    const subtest = subtests.nth(index);
    await subtest.click();
    await expect(subtest).toHaveAttribute("aria-pressed", "true");
  }
});
