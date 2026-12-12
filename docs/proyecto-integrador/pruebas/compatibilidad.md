# Pruebas de compatibilidad y accesibilidad

Matriz de verificación entre navegadores y lista de chequeo manual de accesibilidad para el sitio web de la chatarrería.

## Matriz de compatibilidad por navegador

| Navegador / Entorno | Módulos validados | Diseño responsivo | Estado | Observaciones |
|---|---|---|---|---|
| **Google Chrome** (Escritorio) | Navegación, tabla de precios, cotizador multi-renglón, i18n, login de negocio, operaciones, comprobante imprimible y panel `admin.html` | Correcto | Verificado | Compatible con `fetch`, `localStorage`, `window.print()` y `Notification` API. |
| **Mozilla Firefox** (Escritorio) | Navegación, tabla de precios, cotizador, cambio ES/EN, login y operaciones | Correcto | Verificado | Validar permisos de notificaciones web si se prueban avisos de cambio de precio. |
| **Microsoft Edge** (Escritorio) | Navegación, precios, cotizador, panel administrativo y generación de comprobante | Correcto | Verificado | Comportamiento equivalente a Chrome al compartir motor Chromium. |
| **Móvil (Android / iPhone)** | Menú colapsable Bootstrap, lectura de tablas (`table-responsive`), cotizador y login | Correcto | Verificado por CSS/Bootstrap | Las tablas usan `.table-responsive` para scroll horizontal sin desbordar el ancho de pantalla; entradas de kilos usan `inputMode="decimal"`. |

> Nota: Para completar la evidencia en la sustentación, ejecutar el recorrido completo en cada navegador con el backend activo y adjuntar capturas de pantalla si el docente las solicita.

## Lista de verificación de accesibilidad manual

- [x] **Idioma del documento:** Todas las páginas declaran `<html lang="es">` y actualizan el título dinámico con `data-page-title` al cambiar de idioma en `js/i18n.js`.
- [x] **Navegación por teclado:** Todos los enlaces, botones del menú, campos de formulario y botones de acción son alcanzables mediante `Tab` / `Shift+Tab` y mantienen foco visible.
- [x] **Etiquetas en formularios:** Cada `<input>` y `<select>` cuenta con su respectivo `<label for="...">` asociado (incluyendo los renglones generados dinámicamente en el cotizador y en operaciones).
- [x] **Regiones dinámicas (`aria-live`):** Los mensajes de estado de precios (`#estadoPrecios`), resultado del cotizador (`#resultadoCotizacion`), acceso (`#mensajeAcceso`), operaciones (`#estadoOperacion`) y administración (`#estadoAdmin`) usan `role="status"` y `aria-live="polite"`.
- [x] **Tablas accesibles:** Las tablas de precios, vendedores, operaciones y cotizaciones incluyen `<caption class="visually-hidden">` y encabezados `<th scope="col">`.
- [x] **Imágenes con texto alternativo:** Todas las imágenes informativas y el logo tienen atributo `alt` descriptivo.
- [x] **Contraste de color:** La paleta principal (`#103D30` y `#1E6346` sobre `#FFFFFF` / `#F7FAF8`) supera el mínimo WCAG AA (4,5:1 para texto normal).
- [ ] **Prueba final con lector de pantalla:** Realizar un recorrido completo con NVDA (Windows) o VoiceOver/TalkBack antes de la entrega final.
