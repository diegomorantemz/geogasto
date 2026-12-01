const { test, expect } = require('@playwright/test');

test('la portada pública invita a crear una cuenta', async ({ page }) => {
    await page.goto('/');

    await expect(page).toHaveURL(/\/landing\.html$/);
    await expect(page.getByRole('heading', { name: 'Cada gasto tiene un lugar.' })).toBeVisible();
    await expect(page.locator('#landingPrimaryCta')).toHaveText('Crear cuenta');

    await page.locator('.landing-hero-actions a.btn-primary').click();

    await expect(page).toHaveURL(/\/register\.html$/);
    await expect(page.getByRole('heading', { name: 'Crea tu cuenta' })).toBeVisible();
});

test('la portada enlaza el manifest y registra el service worker', async ({ page }) => {
    await page.goto('/landing.html');

    await expect(page.locator('link[rel="manifest"]'))
        .toHaveAttribute('href', '/manifest.webmanifest');

    const serviceWorkerReady = await page.evaluate(async () => {
        if (!('serviceWorker' in navigator)) return false;
        return Promise.race([
            navigator.serviceWorker.ready.then((registration) => Boolean(registration.active)),
            new Promise((resolve) => setTimeout(() => resolve(false), 15000))
        ]);
    });

    expect(serviceWorkerReady).toBe(true);
});
