// Portada pública de GeoGasto.
document.addEventListener('DOMContentLoaded', () => {
    const token = localStorage.getItem('geogasto_token');
    const primaryCta = document.getElementById('landingPrimaryCta');

    if (token && primaryCta) {
        primaryCta.textContent = 'Ir a mi panel';
        primaryCta.href = '/index.html';
    }

    const year = document.getElementById('landingYear');
    if (year) {
        year.textContent = String(new Date().getFullYear());
    }
});
