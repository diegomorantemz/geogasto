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

    initInstallPrompt();
});

function initInstallPrompt() {
    const installBtn = document.getElementById('installAppBtn');
    const installHelp = document.getElementById('installHelp');
    const installClose = document.getElementById('installHelpClose');
    if (!installBtn) return;

    const standalone = window.matchMedia('(display-mode: standalone)').matches
        || window.navigator.standalone === true;
    const isIos = /iphone|ipad|ipod/i.test(window.navigator.userAgent)
        || (window.navigator.platform === 'MacIntel' && window.navigator.maxTouchPoints > 1);

    let deferredPrompt = null;

    const showInstallButton = () => {
        if (!standalone) installBtn.classList.remove('d-none');
    };

    const hideInstallButton = () => {
        installBtn.classList.add('d-none');
        installHelp?.classList.add('d-none');
    };

    if (!standalone && isIos) {
        showInstallButton();
    }

    window.addEventListener('beforeinstallprompt', (event) => {
        event.preventDefault();
        deferredPrompt = event;
        showInstallButton();
    });

    installBtn.addEventListener('click', async () => {
        if (deferredPrompt) {
            deferredPrompt.prompt();
            try {
                await deferredPrompt.userChoice;
            } catch (ignored) {
                // El navegador puede cancelar el diálogo sin devolver elección.
            }
            deferredPrompt = null;
            hideInstallButton();
            return;
        }

        if (isIos) {
            installHelp?.classList.remove('d-none');
        }
    });

    installClose?.addEventListener('click', () => {
        installHelp?.classList.add('d-none');
    });

    window.addEventListener('appinstalled', hideInstallButton);
}
