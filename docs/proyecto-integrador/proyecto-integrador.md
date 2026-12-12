# Proyecto Integrador I · Chatarrería

Documento de soporte técnico, UX/UI e investigación de usuarios para la entrega de **Proyecto Integrador I** (Universidad del Valle · Sede Tuluá).

## 4.1 Problema y usuarios objetivo

En los centros de acopio y chatarrerías tradicionales de Tuluá, Valle del Cauca, quien lleva material reciclable suele desconocer cuánto le pagarán por kilogramo y cuánto recibirá antes de desplazarse al punto de compra. Al mismo tiempo, la administración del negocio enfrenta dificultades al actualizar tarifas manualmente, controlar las operaciones diarias realizadas por el personal y emitir comprobantes ordenados.

La aplicación resuelve este problema separando dos contextos de uso:

- **Sitio público (Cliente):** cualquier persona consulta los precios vigentes por kilogramo en pesos colombianos (COP) y utiliza el cotizador multi-material sin necesidad de registrarse.
- **Módulo de negocio (`ADMIN` y `VENDEDOR`):** el personal autorizado inicia sesión en `login.html` para registrar operaciones de compra (`COMPRA`) y venta (`VENTA`) con comprobante imprimible en `precios.html#negocio`. El administrador además gestiona precios de compra/venta, crea cuentas de vendedor y supervisa métricas en `admin.html`.

## 4.2 Investigación de usuarios

Se diseñó una encuesta corta en Google Forms dirigida a recicladores, hogares, talleres y administradores de puntos de acopio en Tuluá (objetivo mínimo: 10 respuestas) para validar la necesidad de consulta previa de precios y estimación por peso.

### Cuestionario aplicado

1. ¿Con qué frecuencia vendes o gestionas materiales reciclables?
2. ¿Qué materiales entregas o recibes con mayor frecuencia?
3. ¿Cómo averiguas actualmente cuánto te pagan por kilogramo?
4. ¿Te han cambiado el precio al llegar al centro de acopio respecto a lo que esperabas?
5. ¿Desde qué dispositivo consultas información con mayor frecuencia?
6. ¿Qué tan útil consideras ver los precios actualizados antes de desplazarte?
7. ¿Te serviría calcular un estimado total ingresando varios materiales y sus pesos en kg?
8. ¿Consideras necesario registrarte con cuenta para consultar precios o cotizar?

### Registro de resultados

| Aspecto | Detalle |
|---|---|
| Enlace al formulario | Pendiente de adjuntar enlace de Google Forms |
| Fecha de aplicación | Pendiente |
| Total de respuestas | Pendiente (mínimo 10 participantes) |
| Evidencia gráfica | Pendiente de adjuntar capturas exportadas |

### Resumen de hallazgos y conclusiones

| N.º | Hallazgo observado en la encuesta | Decisión de diseño asociada |
|---|---|---|
| 1 | Pendiente de tabular uso de celular | Diseño responsivo con Bootstrap, tablas `.table-responsive` y media queries para móvil. |
| 2 | Pendiente de tabular preferencia sin registro | Modelo **Cliente/Negocio**: catálogo y cotizador públicos sin cuenta obligatoria. |
| 3 | Pendiente de tabular necesidad de cotizar varios materiales | Cotizador multi-renglón en `precios.html` con cálculo en vivo en COP. |
| 4 | Pendiente de tabular claridad de tarifas | Columna con fuente del precio (`API`, `CACHE`, `MANUAL`) y fecha de actualización. |

## 4.3 Análisis de competencia

Se analizaron tres referentes del sector de compra de chatarra y reciclaje en Colombia para identificar oportunidades de mejora:

| Competidor y referencia | Servicios principales | Presencia web | Cotizador en línea | Fortalezas | Debilidades | Oportunidad aprovechada |
|---|---|---|---|---|---|---|
| **Depósito Gaitán** ([depositogaitan.com](https://depositogaitan.com)) | Compra de chatarra ferrosa y no ferrosa; recolección a domicilio | Sitio web con tabla de precios por kilo y contacto por WhatsApp | No tiene calculadora web; cotizan por foto vía WhatsApp | Amplia cobertura nacional y precios de referencia visibles | Depende de respuesta manual por chat para sumar varios materiales | Cotizador automático multi-renglón en tiempo real sin esperar respuesta por chat |
| **Reciperez** ([reciperez.com](https://reciperez.com)) | Compra al por menor y mayor de metales, plásticos, papel y cartón | Sitio web con listado vigente y fecha de actualización | No cuenta con simulador automático por kilogramos | Muestra fecha de actualización de precios | El usuario calcula manualmente el total por material | Subtotales automáticos por renglón y total general en COP |
| **Los Chatarreros** ([loschatarreros.com](https://loschatarreros.com)) | Compra de metales ferrosos, no ferrosos y electrodomésticos | Sitio web informativo con tarifas y preguntas frecuentes | No dispone de cotizador web interactivo | Buena guía para clientes nuevos con preguntas frecuentes | Sin módulo operativo ni comprobantes digitales integrados | Integración de consulta pública + módulo de negocio con comprobante imprimible |

## 4.4 User Personas y escenarios de uso

| Perfil | Datos base y contexto tecnológico | Objetivos | Frustraciones | Escenario de uso paso a paso |
|---|---|---|---|---|
| **RI · Don Carlos Ramírez** | 46 años, reciclador independiente en Tuluá. Celular Android gama media, datos móviles limitados. | Confirmar cuánto pagan hoy por cobre y aluminio antes de cargar su carreta. | Perder tiempo desplazándose a bodegas que bajaron la tarifa sin aviso. | 1) Abre `precios.html` en el celular.<br>2) Verifica precio/kg y estado actualizado.<br>3) Agrega 4 kg de cobre y 6 kg de aluminio en el cotizador.<br>4) Obtiene el estimado en COP y decide ir al punto de acopio. |
| **HC · Laura Mendoza** | 32 años, ama de casa y comerciante de barrio. Usa navegador móvil y escritorio. | Saber si vale la pena separar cartón, botellas PET y hierro acumulado. | No distinguir cuánto representa cada material ni querer crear cuentas. | 1) Entra a `index.html` y revisa la tabla rápida.<br>2) Pasa a `precios.html` y selecciona Cartón y PET.<br>3) Ajusta el tamaño de texto con el widget de accesibilidad si lo necesita.<br>4) Calcula el monto aproximado sin registrarse. |
| **VD · Andrés Felipe Toro** | 24 años, vendedor de mostrador en la chatarrería. Usa tablet/PC del local. | Registrar compras y ventas ágilmente y entregar un comprobante claro. | Sumar manualmente con calculadora y redactar recibos en papel con errores. | 1) Inicia sesión en `login.html` con su cuenta `VENDEDOR`.<br>2) Accede a `precios.html#negocio`.<br>3) Elige `COMPRA` o `VENTA`, agrega materiales y kilos.<br>4) Guarda la operación y pulsa **Imprimir comprobante**. |
| **AD · Martha Lucía Gómez** | 41 años, administradora de la chatarrería. Usa portátil en oficina. | Mantener márgenes de pago rentables, crear vendedores y revisar volumen operado. | Falta de control sobre precios de venta y registro consolidado del día. | 1) Inicia sesión en `login.html` como `ADMIN`.<br>2) Abre `admin.html` y revisa tarjetas de compras, ventas y kilos.<br>3) Ajusta el % de pago del cobre y el `precioVentaKg` del hierro.<br>4) Crea la cuenta de un nuevo vendedor y revisa el historial de operaciones. |

## 4.5 Arquitectura de información (Sitemap)

```mermaid
flowchart TD
    A["Inicio (index.html)"] --> B["Precios y Cotizador (precios.html)"]
    A --> C["Nosotros (nosotros.html)"]
    A --> D["Objetivos (objetivos.html)"]
    A --> E["Avances (avances.html)"]
    A --> F["Contacto (contacto.html)"]
    A --> G["Acceso de negocio (login.html)"]
    A --> H["Registro deshabilitado (registro.html)"]

    G -->|Rol VENDEDOR o ADMIN| I["Operaciones del negocio (precios.html#negocio)"]
    I --> J["Registro COMPRA / VENTA"]
    J --> K["Comprobante imprimible (#comprobante)"]

    G -->|Rol ADMIN| L["Panel Administrativo (admin.html)"]
    L --> M["Métricas de usuarios, compras, ventas y kilos"]
    L --> N["Edición de tarifas (% compra, manual y venta)"]
    L --> O["Cuentas de vendedores"]
    L --> P["Historial de operaciones"]
```

### Pantallas principales

- **`index.html`:** portada con carrusel de presentación, resumen del equipo y tabla rápida de precios.
- **`precios.html`:** tabla completa de materiales (precio de compra, referencia internacional y estado), cotizador público multi-material y bloque `#negocio` para operaciones y comprobantes.
- **`nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`:** páginas informativas, galería de wireframes, guía visual y formulario de contacto validado.
- **`login.html` y `registro.html`:** acceso exclusivo de personal (`ADMIN`/`VENDEDOR`) y aviso informativo de registro público deshabilitado.
- **`admin.html`:** panel privado de métricas, edición de tarifas, gestión de vendedores e historial de operaciones.

## 4.6 Wireframes y prototipado rápido (Figma / Web)

Los bocetos iniciales se encuentran en `img/wireframe-inicio.jpg`, `img/wireframe-precios.jpeg`, `img/wireframe-login.jpeg`, `img/wireframe-registro.jpeg`, `img/wireframe-contacto.jpeg`, `img/wireframe-inventario.jpg` y en `avances.html`.

### Estructura funcional de pantallas clave

```text
+-----------------------------------------------------------------------+
| [Logo]  Inicio | Precios | Nosotros | Objetivos | Avances | Contacto  |
|                                   [Acceso Negocio] [ES/EN]            |
+-----------------------------------------------------------------------+
| CABECERA: Precios de materiales (COP/kg)                              |
+-----------------------------------------------------------------------+
| Tabla: Material | Categoría | Precio/kg | Ref. Int. | Estado/Fecha    |
+-----------------------------------------------------------------------+
| COTIZADOR PÚBLICO (Sin cuenta)                                        |
|  [Material v] [Kilos] [Subtotal] [Quitar]   + Agregar material        |
|  Total estimado: $XX.XXX                    [Calcular cotización]     |
+-----------------------------------------------------------------------+
| OPERACIONES DEL NEGOCIO (#negocio - Solo ADMIN/VENDEDOR)              |
|  Tipo: [COMPRA / VENTA v]  + Agregar material  [Guardar operación]    |
|  -> Genera Comprobante #ID imprimible (window.print)                  |
+-----------------------------------------------------------------------+
|                                            [Botón flotante Accesibil.]|
+-----------------------------------------------------------------------+
```

### Correspondencia con el prototipo interactivo

- **Componentes reutilizables:** barra de navegación adhesiva (`sticky-top`), tarjetas elevadas (`.tarjeta-elevada`), botones primarios (`.btn-verde`), tablas responsivas (`.table-responsive`) y widget flotante de accesibilidad (`#widgetAccesibilidad`).
- **Estados interactivos:** validación en vivo de formularios (`is-valid` / `is-invalid`), mensajes de estado `aria-live="polite"`, cambio de idioma en tiempo real (`js/i18n.js`) y comprobante oculto/visible según estado de operación.
- **Enlace de Figma del equipo:** *Pegar aquí la URL compartida del archivo Figma si el equipo exportó los tableros adicionales.*

## 4.7 Pruebas de usabilidad (5 usuarios)

Evaluación con cinco participantes sin intervención guiada sobre cuatro tareas clave:
- **T1:** Encontrar el precio de compra por kg de un material (ej. Cobre) en `precios.html`.
- **T2:** Cotizar dos materiales distintos en el cotizador público y leer el total.
- **T3:** Cambiar el idioma de la interfaz a inglés y probar el widget de accesibilidad (aumento de texto o alto contraste).
- **T4:** Ubicar el formulario de contacto o acceso de negocio según el perfil del participante.

| Participante | Perfil | Tareas logradas | Tiempo promedio | Observaciones detectadas | Cambio derivado | Foto con autorización |
|---|---|---|---|---|---|---|
| **P1** | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente |
| **P2** | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente |
| **P3** | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente |
| **P4** | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente |
| **P5** | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente |

> Completar cada fila después de realizar las sesiones reales, vinculando las observaciones con los ajustes aplicados en la interfaz y adjuntando la evidencia fotográfica autorizada.

## 4.8 Guía de estilo

Basada en `docs/Actividad_2_Tipografia_y_color.pdf` y aplicada en `css/style.css` y `css/actividad2.css`.

| Elemento | Decisión |
|---|---|
| Logo y eslogan | `img/logo-chatarreria.png`; “Más control para reciclar mejor.” |
| Títulos y botones | `Roboto Condensed`; jerarquía `h1` (2.1–3.3 rem), `h2` (1.7–2.45 rem), `h3` |
| Texto y tablas | `Open Sans`; párrafo base `16 px`, interlineado `1.65` |
| Paleta de colores | Verde oscuro `#103D30`; verde principal `#1E6346`; verde suave `#E8F3ED`; texto secundario `#627066`; fondo `#F7FAF8`; blanco `#FFFFFF`; pie `#102A20` |
| Contrastes | `#103D30` sobre `#FFFFFF`: ~12,12:1; `#FFFFFF` sobre `#1E6346`: ~7,17:1 (supera WCAG AA) |
| Espaciado e iconografía | Secciones de `65 px` verticales (`45 px` en móvil); iconos vectoriales SVG y avatares circulares |

## 4.9 Accesibilidad e inclusión

- **Widget flotante de accesibilidad (`js/main.js` + `css/style.css`):** presente en todas las páginas del sitio con controles para aumentar/reducir texto (`90 %`–`130 %`), modo alto contraste, escala de grises, subrayado de enlaces, fuente legible y botón **Restablecer**, guardando preferencias en `localStorage`.
- **Cumplimiento WCAG básico:** `lang="es"` dinámico con `js/i18n.js`, `<label for>` en todos los campos, textos `alt` descriptivos, `<caption class="visually-hidden">` y `<th scope="col">` en tablas, regiones `aria-live="polite"`, foco visible (`outline: 3px solid #103d30`) y navegación completa por teclado (`Tab`, `Enter`, `Escape`).

## 4.10 Seguridad

El backend cifra contraseñas con PBKDF2 y sal individual; el acceso autenticado utiliza tokens aleatorios enviados en `Authorization: Bearer`. El frontend guarda token, nombre y rol en `localStorage` (nunca la contraseña). Los permisos se validan en el servidor por rol (`ADMIN` para tarifas, vendedores y métricas — regla R4; `ADMIN`/`VENDEDOR` para operaciones — regla R6) y los secretos viven en `backend/.env` fuera de Git.

## 4.11 Plan de marketing y monetización

### Plan de marketing local

- **Público objetivo:** recicladores independientes, talleres mecánicos, hogares y chatarrerías aliadas de Tuluá.
- **Propuesta de valor:** *“Consulta cuánto paga la chatarrería y calcula tu material antes de ir”*.
- **Canales de difusión:** WhatsApp Business (enlace directo a `precios.html`), grupos locales de Facebook, volantes con código QR en báscula y actualización de ficha en Google Maps.

### Modelo de monetización y sostenibilidad financiera

- **Para clientes:** uso gratuito para atraer mayor flujo de proveedores de material limpio hacia el centro de acopio.
- **Para el negocio:** retorno mediante optimización del margen entre `precioKg` (compra) y `precioVentaKg` (venta), reducción de errores de liquidación en báscula y fidelización de talleres (B2B). A mediano plazo, el software puede licenciarse bajo modelo SaaS de suscripción mensual a otras chatarrerías de la región.

### Métricas clave de éxito (KPIs)

| KPI | Cómo se mide | Meta a 3 meses | Meta a 6 meses |
|---|---|---|---|
| **1. Tasa de conversión de cotizaciones a compras** | Comparación entre consultas/cotizaciones estimadas y operaciones `COMPRA` cerradas | 25 % | 40 % |
| **2. Retención de vendedores/proveedores frecuentes** | Cuentas activas de `VENDEDOR` y recurrencia semanal de operaciones registradas | 3 cuentas / 40 ops/mes | 5 cuentas / 100 ops/mes |
| **3. Tiempo promedio de liquidación y comprobante** | Tiempo desde ingreso de materiales en `#negocio` hasta emisión del comprobante impreso | <= 90 segundos | <= 60 segundos |

## 4.12 Estrategia de sostenibilidad

1. **Impacto ambiental del reciclaje formal:** al transparentar tarifas de cobre, bronce, aluminio, hierro, cartón y PET, se incentiva la separación en la fuente y la recuperación formal de materiales aprovechables, registrando el acumulado de kilogramos operados en `admin.html`.
2. **Mantenimiento técnico del sistema:**
   - Respaldo periódico de `backend/data/` (`usuarios.txt`, `materiales.txt`, `operaciones.txt`, `precios.txt`) o del volumen Docker `chatarreria_data`.
   - Revisión semanal por el `ADMIN` de porcentajes de pago (10 %–90 %), precios manuales y precios de venta.
   - Monitoreo continuo mediante `GET /health` para verificar almacenamiento (`UP`/`DOWN`) y origen de precios (`API`/`CACHE`/`MANUAL`).
3. **Mecanismos de retroalimentación:** formulario de `contacto.html`, buzón de sugerencias en punto físico y registro de observaciones durante la operación diaria de los vendedores.
4. **Plan de mejoras evolutivas:** migración de `Almacen` a base de datos SQL ante mayor volumen concurrente, activación completa de servidor push VAPID sobre el `sw.js` actual y exportación de reportes contables en CSV/PDF.

## 4.13 Localización e internacionalización (`i18n`)

El selector `ES`/`EN` en la barra superior cambia en vivo el idioma de navegación, encabezados, tablas, cotizador, formularios y títulos de página usando `js/i18n.js`, persistiendo la preferencia en `localStorage`. Los mensajes de validación devueltos por el backend permanecen en español tal como llegan del servidor.

## 4.14 SEO, optimización y pruebas web

- **SEO técnico:** `<title>` y `<meta name="description">` únicos por vista, `<h1>` único por página, `alt` en imágenes, `loading="lazy"` en recursos secundarios, `defer` en scripts, `sitemap.xml` con las 8 rutas públicas y `robots.txt` excluyendo `/admin.html` y `/mis-cotizaciones.html` (listos para cambiar `http://127.0.0.1:5500` por el dominio final).
- **Informes de pruebas web:**
  - [Pruebas funcionales](pruebas/funcionales.md)
  - [Informe de rendimiento y Lighthouse](pruebas/rendimiento.md)
  - [Compatibilidad entre navegadores y accesibilidad](pruebas/compatibilidad.md)

## 4.15 Metodología ágil (Kanban)

El equipo adoptó **Kanban** por permitir entregas incrementales continuas en paralelo entre el equipo de backend/DevOps y el equipo de UX/UI/documentación sin sobrecarga ceremonial.

### Columnas y políticas de paso

1. **Backlog:** requerimientos de las guías de Proyecto Integrador I y Desarrollo de Software II.
2. **Por hacer:** tareas priorizadas con criterios de aceptación claros y responsable asignado.
3. **En progreso:** tareas activas en desarrollo sobre rama propia (`feature/*` o `docs/*`).
4. **En revisión PR:** Pull Request abierto hacia `main` sujeto a CI en verde (`.github/workflows/ci.yml`) y observación técnica de un compañero.
5. **Hecho:** código/documentación integrado en `main`, verificado localmente y documentado.

- **Enlace al tablero Kanban del equipo:** *Pegar aquí el enlace de GitHub Projects / Trello y captura final del tablero.*

## 4.16 API externa y soporte de notificaciones

- **API externa (`PreciosExternos.java`):** consulta API Ninjas – Metals Price para cobre y aluminio en COP/kg cada 6 horas, aplicando porcentaje de pago para compra y respaldo automático a `CACHE` o `MANUAL` ante caídas. Ver [CONTRATO_API.md](../CONTRATO_API.md).
- **Notificaciones web y Service Worker (`sw.js` + `js/app.js`):** `iniciarAvisosPrecios()` registra `sw.js` cuando el navegador lo soporta, solicita permiso con la Web Notifications API y revisa cada 60 segundos cambios en `actualizado` de `/api/materiales`, notificando mediante `registroSW.showNotification(...)` (con respaldo `new Notification(...)`). El archivo `sw.js` además deja implementados los manejadores `push` y `notificationclick` listos para recibir notificaciones en segundo plano cuando se conecte un emisor VAPID desde el servidor.

## 4.17 Originalidad e innovación

Frente a las chatarrerías locales que operan con tableros físicos o cotizaciones lentas por WhatsApp, la plataforma aporta tres diferenciales principales:
1. **Precios vinculados al mercado internacional** con respaldo automático (`API → CACHE → MANUAL`) y transparencia de fecha de actualización.
2. **Separación Cliente / Negocio** sin fricción de registro para quien vende chatarra, y trazabilidad formal (`COMPRA`/`VENTA` + comprobante imprimible) para el negocio.
3. **Accesibilidad e internacionalización integradas** (widget flotante persistente + soporte ES/EN) orientadas a usuarios de distintos niveles de alfabetización digital.
