# Pruebas de compatibilidad multiplataforma y accesibilidad

Matriz de verificación entre navegadores, sistemas operativos y lista de chequeo manual de accesibilidad y diseño responsivo.

## Matriz de compatibilidad por navegador y dispositivo

| Navegador / Plataforma | Módulos validados | Diseño responsivo (`@media`) | Estado | Observaciones |
|---|---|---|---|---|
| **Google Chrome** (Escritorio) | Navegación, tabla de precios, cotizador multi-renglón, i18n, widget de accesibilidad, login, operaciones, comprobante y `admin.html` | Correcto (`>= 1024px`) | Listo / Validado | Soporte completo de `fetch`, `localStorage`, `window.print()`, `Notification` y `ServiceWorker`. |
| **Mozilla Firefox** (Escritorio) | Navegación, precios, cotizador, cambio ES/EN, widget de accesibilidad, login y operaciones | Correcto (`>= 1024px`) | Listo / Validado | Comprobar permiso manual de notificaciones al probar avisos en `precios.html`. |
| **Microsoft Edge** (Escritorio) | Navegación, precios, cotizador, panel administrativo, comprobante y widget de accesibilidad | Correcto (`>= 1024px`) | Listo / Validado | Comportamiento consistente al compartir motor Chromium. |
| **Android Chrome** (Móvil `<= 480px`) | Menú colapsable Bootstrap, lectura de tablas (`.table-responsive`), cotizador (`inputMode="decimal"`), login y widget flotante | Correcto (`max-width: 480px`) | Validado por CSS/Bootstrap | `.accesos .btn` ocupa ancho completo en móvil pequeño para facilitar el toque; sin desbordamiento horizontal (`overflow-x: hidden`). |
| **iOS Safari** (Móvil / Tablet `<= 768px`) | Navegación, lectura de precios, cotizador, formulario de contacto y widget de accesibilidad | Correcto (`481px–768px`) | Validado por CSS/Bootstrap | En iOS Safari las notificaciones web requieren instalación como app en pantalla de inicio; el resto del sitio opera normalmente. |

## Lista de verificación de accesibilidad y diseño responsivo

- [x] **Widget flotante de accesibilidad:** Botón accesible en todas las páginas (`#botonAccesibilidad`) con aumento/reducción de texto (`90 %`–`130 %`), alto contraste, escala de grises, subrayado de enlaces, fuente legible y restablecimiento guardado en `localStorage`.
- [x] **Idioma del documento:** Todas las páginas declaran `<html lang="es">` y actualizan el título dinámico con `data-page-title` en `js/i18n.js`.
- [x] **Navegación por teclado:** Todos los enlaces, controles del cotizador, panel administrativo y opciones del widget funcionan con `Tab`, `Shift+Tab`, `Enter` y `Escape` con foco visible (`outline: 3px solid #103d30`).
- [x] **Etiquetas y mensajes dinámicos:** Cada `<input>` y `<select>` tiene su `<label for>` asociado y las alertas usan `role="status"` y `aria-live="polite"`.
- [x] **Tablas y recursos gráficos:** Tablas con `<caption class="visually-hidden">` y `<th scope="col">`; imágenes con `alt` descriptivo.
- [x] **Media queries verificadas:** Breakpoints explícitos en `css/style.css` (`max-width: 480px`, `481px–768px`, `max-width: 991.98px`, `min-width: 1024px`, `@media print`) y `css/actividad2.css`.
- [ ] **Verificación en dispositivos físicos / lector de pantalla:** Realizar una pasada rápida en vivo con Chrome/Firefox y lector de pantalla (NVDA o TalkBack) antes de la sustentación.
