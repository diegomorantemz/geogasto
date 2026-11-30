# Changelog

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
