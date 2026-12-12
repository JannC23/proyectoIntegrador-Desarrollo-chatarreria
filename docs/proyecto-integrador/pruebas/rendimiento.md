# Informe de rendimiento y Lighthouse

Evaluación técnica de rendimiento, accesibilidad, buenas prácticas y SEO sobre `index.html` y `precios.html`, junto con las optimizaciones implementadas en el frontend.

## Auditoría Lighthouse (Estructura comparativa)

Las mediciones se ejecutan en Google Chrome (modo incógnito, DevTools → Lighthouse, móvil y escritorio) sobre `http://127.0.0.1:5500` (o `http://localhost:8081` en Docker) con el backend corriendo en `http://localhost:8080`.

### Página de inicio (`index.html`)

| Métrica | Antes de optimizar | Después de optimizar | Mejora aplicada |
|---|---|---|---|
| Rendimiento (Performance) | *Por registrar en Chrome* | *Por registrar en Chrome* | Scripts con `defer`, `loading="lazy"` en `img/sobre-nosotros.svg`, `preconnect` a Google Fonts y logo con `width`/`height` explícitos. |
| Accesibilidad (Accessibility) | *Por registrar en Chrome* | *Por registrar en Chrome* | Widget flotante de accesibilidad (`js/main.js`), `lang="es"`, contraste > 7:1, foco visible, `alt` en imágenes y regiones `aria-live`. |
| Buenas prácticas (Best Practices) | *Por registrar en Chrome* | *Por registrar en Chrome* | Sin errores de consola en carga estática, control de errores en `fetch` y registro seguro de `sw.js`. |
| SEO | *Por registrar en Chrome* | *Por registrar en Chrome* | `<meta name="description">`, `<h1>` único, etiquetas semánticas, `sitemap.xml` y `robots.txt`. |
| FCP (First Contentful Paint) | *Por registrar en Chrome* | *Por registrar en Chrome* | CSS local mínimo (`style.css` + `actividad2.css`) y Bootstrap local sin dependencias externas pesadas. |
| LCP (Largest Contentful Paint) | *Por registrar en Chrome* | *Por registrar en Chrome* | Carrusel inicial con gráficos vectoriales ligeros (`banner-reciclaje.svg`). |
| CLS (Cumulative Layout Shift) | *Por registrar en Chrome* | *Por registrar en Chrome* | Dimensiones explícitas (`width="413" height="137"`) en el logo del encabezado y altura fija `clamp(...)` en `.banner .carousel-item`. |

### Página de precios y cotización (`precios.html`)

| Métrica | Antes de optimizar | Después de optimizar | Mejora aplicada |
|---|---|---|---|
| Rendimiento (Performance) | *Por registrar en Chrome* | *Por registrar en Chrome* | Consulta única a `GET /api/materiales` y cálculo en vivo en el navegador sin recargar la página. |
| Accesibilidad (Accessibility) | *Por registrar en Chrome* | *Por registrar en Chrome* | Tablas con `<caption class="visually-hidden">` y `<th scope="col">`, `<label for>` en renglones dinámicos y widget de accesibilidad. |
| Buenas prácticas (Best Practices) | *Por registrar en Chrome* | *Por registrar en Chrome* | Validación HTML5 (`min`, `max`, `required`) combinada con validación del servidor. |
| SEO | *Por registrar en Chrome* | *Por registrar en Chrome* | `<title>` y `<meta name="description">` específicos, jerarquía `h1`–`h2` limpia. |

## Pasos para completar los puntajes numéricos antes de sustentar

1. Levantar el entorno con `docker compose up --build` (o `./gradlew run` + Live Server).
2. Abrir `http://localhost:8081/index.html` y `http://localhost:8081/precios.html` en Google Chrome (modo incógnito).
3. Abrir DevTools (`F12`) → pestaña **Lighthouse** → generar reporte para **Mobile** y **Desktop**.
4. Reemplazar las celdas *Por registrar en Chrome* con los porcentajes y segundos exactos que muestre Lighthouse (y opcionalmente guardar la captura en `docs/proyecto-integrador/pruebas/`).
