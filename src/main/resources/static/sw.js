const CACHE_NAME = 'geogasto-v8';
const APP_SHELL = [
    '/landing.html',
    '/index.html',
    '/login.html',
    '/register.html',
    '/forgot-password.html',
    '/reset-password.html',
    '/expenses.html',
    '/new-expense.html',
    '/map.html',
    '/budgets.html',
    '/incomes.html',
    '/recurring.html',
    '/categories.html',
    '/places.html',
    '/profile.html',
    '/offline.html',
    '/css/app.css',
    '/css/landing.css',
    '/js/api.js',
    '/js/theme.js',
    '/js/landing.js',
    '/js/auth.js',
    '/js/password-reset.js',
    '/js/layout.js',
    '/js/dashboard.js',
    '/js/expenses.js',
    '/js/new-expense.js',
    '/js/map.js',
    '/js/budgets.js',
    '/js/incomes.js',
    '/js/recurring.js',
    '/js/categories.js',
    '/js/places.js',
    '/js/profile.js',
    '/favicon.svg',
    '/icons/icon-192.png',
    '/icons/icon-512.png',
    '/manifest.webmanifest'
];

self.addEventListener('install', event => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then(cache => cache.addAll(APP_SHELL))
            .then(() => self.skipWaiting())
    );
});

self.addEventListener('activate', event => {
    event.waitUntil(
        caches.keys()
            .then(keys => Promise.all(
                keys.filter(key => key !== CACHE_NAME).map(key => caches.delete(key))
            ))
            .then(() => self.clients.claim())
    );
});

self.addEventListener('fetch', event => {
    const request = event.request;
    if (request.method !== 'GET') return;

    const url = new URL(request.url);
    if (url.origin !== self.location.origin) return;
    if (url.pathname.startsWith('/api/')) return;

    if (request.mode === 'navigate') {
        event.respondWith(
            fetch(request)
                .then(response => {
                    const copy = response.clone();
                    caches.open(CACHE_NAME).then(cache => cache.put(request, copy));
                    return response;
                })
                .catch(() => caches.match(request)
                    .then(cached => cached || caches.match('/offline.html')))
        );
        return;
    }

    event.respondWith(
        fetch(request)
            .then(response => {
                if (response.ok) {
                    const copy = response.clone();
                    caches.open(CACHE_NAME).then(cache => cache.put(request, copy));
                }
                return response;
            })
            .catch(() => caches.match(request))
    );
});
