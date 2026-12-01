# Changelog

## Sin publicar

### Interfaz
- Portada pública en `/landing.html` con capturas reales, eslogan y footer de MNTWARE.
- La raíz `/` redirige a la portada; el dashboard privado sigue en `/index.html`.
- La portada registra el service worker y permite instalar la PWA desde el celular.

### Despliegue
- Configuración de producción con Docker Compose, PostgreSQL, Caddy y HTTPS automático.
- Guía paso a paso para AWS EC2 t3.small, DuckDNS y respaldos.
- El healthcheck ya no falla si el correo SMTP no está configurado.

### Corregido
- La eliminación de cuenta ahora exige la contraseña actual también en el backend.
- Los JWT anteriores se invalidan al cambiar o restablecer la contraseña.
- El rate limiting cubre `forgot-password` y `reset-password`.
- Los presupuestos rechazan meses anteriores a enero de 2000.
- Los formularios limitan los montos al máximo admitido por la base de datos.

### Pruebas
- 54 pruebas de backend, incluidas regresiones de borrado seguro, revocación de tokens, montos fuera de rango y meses anteriores a 2000.

## v1.0.0 — 2026-11-30

### Añadido
- Recuperación de contraseña con token de un solo uso y enlace por email.
- Eliminación de cuenta con borrado de datos y comprobantes.
- Aviso opcional de ubicación al iniciar el dashboard.
- Búsqueda de lugares cercanos usando la ubicación compartida o el centro del mapa.
- Validación de fechas mínimas: no se permiten fechas anteriores al 1 de enero de 2000.

### Corregido
- Los gastos recurrentes pueden empezar en una fecha futura, pero no antes del año 2000.
- La búsqueda de lugares ya no devuelve resultados de cualquier parte del mundo por defecto.

### Calidad
- 52 pruebas de backend.
- Flujo E2E completo con Playwright.
- CI en GitHub Actions y build reproducible con Docker.
