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
