# Informe de rendimiento y Lighthouse

Evaluación de rendimiento, accesibilidad, buenas prácticas y SEO sobre las páginas principales del sitio (`index.html` y `precios.html`), junto con las optimizaciones aplicadas en el frontend.

## Mediciones con Lighthouse

Las pruebas se ejecutan en Google Chrome (modo incógnito, DevTools → Lighthouse, dispositivo escritorio y móvil) sirviendo el sitio con Live Server (`http://127.0.0.1:5500`).

### Página de inicio (`index.html`)

| Categoría | Antes de optimizar | Después de optimizar | Notas |
|---|---|---|---|
| Rendimiento | — | — | Registrar puntaje obtenido en la ejecución final con backend activo |
| Accesibilidad | — | — | Contraste alto, `lang="es"`, etiquetas y `alt` en imágenes |
| Buenas prácticas | — | — | Scripts con `defer`, sin errores de consola en carga estática |
| SEO | — | — | Incluye `<meta name="description">`, `sitemap.xml` y `robots.txt` |

### Página de precios y cotización (`precios.html`)

| Categoría | Antes de optimizar | Después de optimizar | Notas |
|---|---|---|---|
| Rendimiento | — | — | Carga diferida de scripts y consulta única a `/api/materiales` |
| Accesibilidad | — | — | Tablas con `<caption>`, `scope="col"` y regiones `aria-live="polite"` |
| Buenas prácticas | — | — | Validación HTML5 en formularios y manejo controlado de errores |
| SEO | — | — | `<meta name="description">` propio y jerarquía de encabezados `h1`–`h2` |

## Mejoras de frontend aplicadas

Durante la revisión del código HTML, CSS y JS se verificaron e incorporaron las siguientes prácticas orientadas a mejorar los indicadores de Lighthouse sin alterar la funcionalidad existente:

1. **Metadatos SEO por página:** Todas las páginas públicas (`index.html`, `precios.html`, `nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`, `login.html`, `registro.html`) cuentan con etiqueta `<title>` descriptiva y `<meta name="description">` específica.
2. **Atributos `alt` y dimensiones explícitas:** Las imágenes del carrusel, tarjetas de avances y logo corporativo (`img/logo-chatarreria.png`) incluyen texto alternativo (`alt`). El logo define `width="413" height="137"` para evitar desplazamientos de diseño (CLS).
3. **Carga diferida de recursos:**
   - Todos los scripts (`bootstrap.bundle.min.js`, `main.js`, `config.js`, `i18n.js`, `app.js`) utilizan el atributo `defer` para no bloquear el renderizado inicial del DOM.
   - Las imágenes ubicadas fuera del primer pantallazo (por ejemplo `img/sobre-nosotros.svg` en `index.html` y las tarjetas de wireframes en `avances.html`) emplean `loading="lazy"`.
   - Se utilizan `rel="preconnect"` hacia `fonts.googleapis.com` y `fonts.gstatic.com` para acelerar la carga de *Roboto Condensed* y *Open Sans*.
4. **Contraste y semántica:** Se respeta la paleta definida en `css/actividad2.css` (`#103D30` sobre `#FFFFFF` con contraste aproximado de 12,12:1 y texto blanco sobre `#1E6346` con 7,17:1) y el uso de etiquetas semánticas (`<nav>`, `<main>`, `<section>`, `<article>`, `<footer>`, `<caption>` y `scope="col"`).

## Pasos para reproducir la medición

1. Iniciar el backend (`cd backend && ./gradlew run`) y abrir la raíz del proyecto con Live Server (`http://127.0.0.1:5500`).
2. Abrir `index.html` y `precios.html` en una ventana de Chrome en modo incógnito (para evitar interferencia de extensiones).
3. En DevTools → pestaña **Lighthouse**, seleccionar las categorías *Performance*, *Accessibility*, *Best Practices* y *SEO* y ejecutar el análisis en móvil y escritorio.
4. Registrar los puntajes obtenidos en las tablas comparativas de este documento.
