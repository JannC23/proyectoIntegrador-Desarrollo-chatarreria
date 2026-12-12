# Proyecto Integrador I · Chatarrería

Documento de soporte técnico y de investigación para la sustentación conjunta de **Proyecto Integrador I** y **Desarrollo de Software II**.

## 4.1 Problema y usuarios objetivo

Quien lleva chatarra a un centro de acopio suele desconocer cuánto paga el negocio por cada material y cuánto recibiría antes de desplazarse. Por otro lado, la administración de la chatarrería necesita centralizar la actualización de tarifas, controlar las compras y ventas del personal y emitir comprobantes ordenados.

La aplicación resuelve esto separando dos contextos de uso:

- **Sitio público (Cliente):** cualquier persona puede consultar los precios vigentes por kilogramo en pesos colombianos (COP) y usar el cotizador multi-material sin necesidad de crear una cuenta.
- **Módulo de negocio (`ADMIN` y `VENDEDOR`):** el personal autorizado inicia sesión para registrar operaciones de compra y venta con comprobante imprimible. El administrador además gestiona tarifas (porcentaje de pago, precio manual y precio de venta), crea cuentas de vendedor y consulta métricas e historial.

## 4.2 Investigación de usuarios

Se diseñó una encuesta corta en Google Forms dirigida a recicladores, hogares y talleres (objetivo mínimo: 10 respuestas) para validar la necesidad de consulta previa de precios y estimación por peso.

### Cuestionario aplicado

1. ¿Con qué frecuencia vendes materiales reciclables?
2. ¿Qué materiales vendes con mayor frecuencia?
3. ¿Cómo averiguas actualmente cuánto te pagan?
4. ¿Te han cambiado el precio sin que lo supieras antes de ir?
5. ¿Qué información necesitas para decidir si llevar el material?
6. ¿Usas un teléfono inteligente para consultar información?
7. ¿Te serviría ver el precio por kilogramo antes de desplazarte?
8. ¿Te gustaría calcular el valor aproximado según el peso?
9. ¿Qué tan fácil te resulta consultar información en una página web desde el celular?
10. ¿Qué mejorarías de una herramienta de cotización para chatarrería?

### Registro de resultados

| Aspecto | Detalle |
|---|---|
| Enlace al formulario | *Adjuntar enlace de Google Forms antes de la sustentación* |
| Fecha de aplicación | *Registrar fecha real de cierre* |
| Total de respuestas | *Mínimo 10 participantes* |
| Evidencia gráfica | *Adjuntar capturas exportadas de Google Forms* |

### Resumen de hallazgos y conclusiones

| N.º | Hallazgo observado en la encuesta | Decisión de diseño asociada |
|---|---|---|
| 1 | *Por completar con porcentaje real de uso de celular* | Diseño responsivo con Bootstrap y tablas adaptables (`.table-responsive`). |
| 2 | *Por completar con necesidad de conocer tarifas previas* | Tabla pública de precios en `index.html` y `precios.html` sin registro obligatorio. |
| 3 | *Por completar con interés en estimar el pago* | Cotizador multi-renglón en `precios.html` con cálculo en vivo en COP. |

## 4.3 Análisis de competencia

Se revisaron tres referentes del sector de compra de chatarra y reciclaje en Colombia para comparar su presencia digital, publicación de precios y herramientas de cotización:

| Competidor y referencia | Servicios principales | Presencia web | Cotizador en línea | Fortalezas | Debilidades |
|---|---|---|---|---|---|
| **Depósito Gaitán** ([depositogaitan.com](https://depositogaitan.com)) | Compra de chatarra ferrosa y no ferrosa; recolección a domicilio en varias ciudades | Sitio web informativo con tabla de precios por kilo y contacto por WhatsApp | No tiene calculadora web; cotizan por foto vía WhatsApp | Amplia cobertura nacional y transparencia al publicar precios de referencia | Depende de atención manual por chat para calcular el total de varios materiales |
| **Reciperez** ([reciperez.com](https://reciperez.com)) | Compra al por menor y mayor de metales, plásticos, papel, cartón y baterías | Sitio web con listado de precios vigentes y fecha de última actualización | No cuenta con simulador automático por kilogramos | Indica claramente cuándo se actualizaron los precios y diferencia tarifas | El usuario debe calcular manualmente el valor total según el peso |
| **Los Chatarreros** ([loschatarreros.com](https://loschatarreros.com)) | Compra de metales ferrosos, no ferrosos y electrodomésticos en Bogotá | Sitio web con sección de precios y preguntas frecuentes | No dispone de cotizador web interactivo | Buena orientación para clientes nuevos mediante preguntas frecuentes | No ofrece panel de operaciones ni cálculo inmediato de múltiples materiales |

**Diferencial del proyecto:** además de publicar precios actualizados (conectados a referencia internacional para cobre, bronce y aluminio), el sistema integra una calculadora multi-material sin registro para el cliente y un módulo interno de negocio para registrar compras/ventas con comprobante imprimible.

## 4.4 Personas y escenarios de uso

Perfiles definidos para orientar el diseño y validar frente a los resultados de la encuesta y las pruebas con usuarios:

| Ícono / Perfil | Objetivo | Frustración principal | Escenario en la aplicación |
|---|---|---|---|
| **RI** · Reciclador independiente (usa celular en ruta) | Saber cuánto le pagarán por su carga antes de desplazarse | Tener que preguntar en varios puntos de acopio | Abre `precios.html`, revisa el precio del cobre y usa el cotizador para estimar su carga sin crear cuenta |
| **HC** · Persona del hogar que reúne reciclaje | Identificar si sus materiales tienen valor comercial | Desconocer el precio de cartón, PET o chatarra | Consulta la tabla en `index.html`, pasa a `precios.html` y calcula un estimado aproximado |
| **VD** · Vendedor del centro de acopio (`VENDEDOR`) | Registrar rápido una compra o venta y entregar soporte | Calcular totales a mano y llevar recibos en papel | Inicia sesión en `login.html`, entra a `precios.html#negocio`, registra la operación y genera el comprobante imprimible |
| **AD** · Administrador de la chatarrería (`ADMIN`) | Mantener precios al día, controlar vendedores y revisar movimientos | Actualizar tarifas manualmente sin historial consolidado | Entra a `admin.html`, ajusta porcentajes o precios manuales/de venta, crea cuentas de vendedor y revisa métricas e historial |

## 4.5 Sitemap

El sitio web organiza sus rutas públicas para clientes y las rutas autenticadas para el personal del negocio:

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
    L --> M["Métricas generales"]
    L --> N["Edición de precios (compra, % y venta)"]
    L --> O["Gestión de vendedores"]
    L --> P["Historial de operaciones"]
```

### Descripción breve de pantallas

- **Inicio (`index.html`):** portada con carrusel informativo, resumen del proyecto y vista rápida de la tabla de precios.
- **Precios y cotizador (`precios.html`):** tabla completa de materiales con fuente de precio (`API`, `CACHE`, `MANUAL`), calculadora pública multi-renglón y sección `#negocio` visible solo para personal autenticado.
- **Nosotros (`nosotros.html`):** presentación del equipo de estudiantes y enfoque del proyecto.
- **Objetivos (`objetivos.html`):** objetivo general y objetivos específicos en acordeón interactivo.
- **Avances (`avances.html`):** galería de wireframes iniciales, guía visual y enlace al documento de tipografía y color.
- **Contacto (`contacto.html`):** formulario de contacto con validación en navegador para recibir comentarios y sugerencias.
- **Acceso de negocio (`login.html`):** inicio de sesión exclusivo para `ADMIN` y `VENDEDOR` (sin registro público en `registro.html`).
- **Operaciones y comprobantes (`precios.html#negocio`):** formulario para registrar `COMPRA` o `VENTA` con múltiples materiales y generación inmediata de comprobante imprimible (`window.print()`).
- **Administración (`admin.html`):** resumen de métricas (usuarios, operaciones, compras, ventas, kilos), edición de tarifas, creación/listado de vendedores e historial de operaciones.

## 4.6 Wireframes y prototipo

Los wireframes base se encuentran en `img/wireframe-inicio.jpg`, `img/wireframe-precios.jpeg`, `img/wireframe-login.jpeg`, `img/wireframe-registro.jpeg`, `img/wireframe-contacto.jpeg` e `img/wireframe-inventario.jpg` (expuestos también en `avances.html`).

A partir de esos bocetos se evolucionó la implementación navegable en HTML/CSS/Bootstrap incorporando los flujos de **Cliente/Negocio**:
- En `precios.html`, la vista pública de precios y cotizador se complementó con el bloque `#negocio` para registro de operaciones (`COMPRA`/`VENTA`) y emisión de comprobante.
- En `admin.html`, el boceto de inventario evolucionó hacia un panel integral con métricas, edición de precios de compra/venta, gestión de vendedores e historial de operaciones.

**Enlace al prototipo interactivo:** *Adjuntar enlace de Figma del equipo si aplica para la sustentación.*

## 4.7 Pruebas de usabilidad (5 usuarios)

Evaluación prevista con cinco participantes sin intervención guiada sobre las tareas clave del sistema:
1. **Tarea 1:** Consultar el precio por kilogramo de un material en `precios.html`.
2. **Tarea 2:** Calcular una cotización con dos materiales distintos en el cotizador público.
3. **Tarea 3:** Identificar cómo acceder al módulo de negocio (`login.html`) o enviar una consulta en `contacto.html`.

| Participante | Tareas asignadas | ¿Completó? | Tiempo total | Observaciones | Cambio derivado |
|---|---|---|---|---|---|
| P1 | 1, 2 y 3 | — | — | — | — |
| P2 | 1, 2 y 3 | — | — | — | — |
| P3 | 1, 2 y 3 | — | — | — | — |
| P4 | 1, 2 y 3 | — | — | — | — |
| P5 | 1, 2 y 3 | — | — | — | — |

## 4.8 Guía de estilo

Basada en `docs/Actividad_2_Tipografia_y_color.pdf` y aplicada en `css/style.css` y `css/actividad2.css`.

| Elemento | Decisión |
|---|---|
| Logo y eslogan | Logo Chatarrería; “Más control para reciclar mejor.” |
| Títulos y botones | Roboto Condensed; título principal de referencia: 40 px |
| Texto y tablas | Open Sans; párrafo de referencia: 16 px |
| Colores | Verde oscuro `#103D30`; verde principal `#1E6346`; verde suave `#E8F3ED`; texto secundario `#627066`; fondo `#F7FAF8`; blanco `#FFFFFF`; pie `#102A20` |
| Espaciado | Secciones con 65 px verticales (45 px en móvil); formularios y tarjetas usan márgenes Bootstrap |
| Botones | Verde principal con texto blanco; foco de teclado visible |

La guía reporta contraste aproximado de 12,12:1 para verde oscuro sobre blanco y 7,17:1 para texto blanco sobre verde principal.

## 4.9 Accesibilidad e inclusión

Los formularios tienen etiquetas asociadas (`<label for>`); las imágenes incluyen texto alternativo (`alt`); las páginas declaran `lang="es"`; las tablas usan `<caption>` y `scope="col"`; los estados dinámicos se anuncian con `aria-live="polite"`; botones y enlaces mantienen foco visible y recorrido por teclado. El detalle de verificación se documenta en [compatibilidad.md](pruebas/compatibilidad.md).

## 4.10 Seguridad

El backend cifra contraseñas con PBKDF2 y una sal individual; el acceso autenticado usa un token enviado en `Authorization: Bearer`. El frontend guarda el token, nombre y rol en `localStorage`, sin almacenar la contraseña. El servidor restringe la edición de materiales, vendedores y métricas al rol `ADMIN` (regla R4) y las operaciones a `ADMIN` y `VENDEDOR` (regla R6). Las claves se mantienen en variables de entorno / `.env` fuera del repositorio (ver `backend/.env.ejemplo`).

## 4.11 Plan de marketing

- **Público:** personas que venden reciclaje y chatarrerías de Tuluá y la región.
- **Mensaje:** “Consulta cuánto paga la chatarrería y calcula tu material antes de ir”.
- **Canales:** WhatsApp, Facebook, volantes con código QR en puntos de acopio y ficha de Google Maps.
- **Acciones propuestas:** (1) publicar demostración breve del cotizador; (2) compartir enlace directo a `precios.html` en redes locales; (3) invitar a centros de acopio aliados a mostrar el tarifario en línea.

## 4.12 Estrategia de sostenibilidad

1. **Impacto ambiental del reciclaje formal:** al transparentar tarifas de materiales aprovechables (cobre, bronce, aluminio, hierro, cartón y PET), se incentiva la separación en la fuente y la entrega en centros de acopio formales, reduciendo el descarte en rellenos sanitarios y fomentando la economía circular. El panel administrativo consolida los kilos operados y cotizados para dar seguimiento al volumen gestionado.
2. **Mantenimiento técnico del sistema:**
   - **Respaldo de datos:** copia periódica de la carpeta `backend/data/` (`usuarios.txt`, `materiales.txt`, `operaciones.txt`, `precios.txt`).
   - **Actualización de precios:** revisión periódica por parte del `ADMIN` sobre los porcentajes de pago (10 %–90 %), precios manuales y precios de venta.
   - **Monitoreo de salud:** verificación del endpoint `GET /health`, que reporta el estado del almacenamiento y de la fuente de precios externos (`API`, `CACHE` o `MANUAL`).
3. **Mecanismos de retroalimentación de usuarios:** el sitio dispone de `contacto.html` para recibir dudas y sugerencias de clientes, además de las observaciones recogidas en pruebas de usabilidad y la retroalimentación directa de los vendedores en ventanilla.
4. **Plan de mejoras evolutivas:**
   - Migrar la capa de persistencia (`Almacen`) de archivos de texto a una base de datos relacional (PostgreSQL o SQLite) si aumenta la concurrencia de operaciones.
   - Habilitar notificaciones push en segundo plano mediante Service Worker para avisar cambios de tarifas incluso con la pestaña cerrada.
   - Agregar exportación de reportes diarios/mensuales en CSV o PDF desde `admin.html` para facilitar la contabilidad del negocio.

## 4.13 Monetización

La consulta web y el cotizador son gratuitos para los clientes. La chatarrería obtiene ingresos de su operación comercial de compra y venta de materiales reciclables (ahora trazada en el módulo de operaciones). Como línea futura, el sistema podría ofrecerse bajo suscripción a otros centros de acopio de la región.

## 4.14 Métricas de éxito

Métricas expuestas en `admin.html` junto con metas iniciales propuestas para el piloto:

| Métrica | Cómo se entiende | Meta propuesta para el piloto |
|---|---|---|
| Usuarios / vendedores activos | Cuentas de personal operando el sistema | 3 cuentas |
| Cotizaciones / operaciones | Operaciones de compra y venta registradas | 20 operaciones |
| Kilos gestionados | Suma de kilogramos operados en el negocio | 200 kg |

## 4.15 Localización / i18n

El selector ES/EN guarda la preferencia en `localStorage`. El diccionario está en `js/i18n.js`; el menú, páginas principales, precios, formularios y acciones clave cuentan con traducción en español e inglés. Los mensajes de error devueltos por el backend se muestran en español tal como llegan.

## 4.16 SEO, optimización y pruebas web

- **SEO técnico:** Todas las páginas tienen `<title>` y `<meta name="description">` propios, imágenes con `alt`, `loading="lazy"` en recursos secundarios y scripts con `defer`. Se verificaron `sitemap.xml` (con las 8 rutas públicas: `index.html`, `precios.html`, `nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`, `login.html`, `registro.html`) y `robots.txt` (permitiendo el rastreo público y bloqueando `/admin.html` y `/mis-cotizaciones.html`). Ambos archivos usan el origen local `http://127.0.0.1:5500` listo para sustituirse por el dominio definitivo antes de publicar.
- **Informes de pruebas web:**
  - [Pruebas funcionales](pruebas/funcionales.md)
  - [Informe de rendimiento y Lighthouse](pruebas/rendimiento.md)
  - [Compatibilidad entre navegadores y accesibilidad](pruebas/compatibilidad.md)

## 4.17 Metodología ágil (Kanban)

El equipo organiza el trabajo mediante un tablero Kanban con flujo continuo en cuatro columnas: **Pendiente → En curso → Revisión → Terminado**, asignando una tarjeta por entregable técnico o documental y responsables visibles.

| Elemento | Detalle |
|---|---|
| Herramienta | GitHub Projects / Trello |
| Enlace al tablero | *Adjuntar URL del tablero del equipo* |
| Evidencia | *Adjuntar captura de pantalla del tablero con tarjetas en Terminado* |

## 4.18 API externa

El backend consulta **API Ninjas – Metals Price** para obtener el precio internacional de cobre y aluminio en COP/kg, multiplicándolo por el porcentaje de pago configurado por `ADMIN` (el bronce reutiliza la referencia de cobre). Si la API falla, utiliza el último valor guardado (`CACHE`) o el precio manual (`MANUAL`). Detalles en `docs/CONTRATO_API.md`.

## 4.19 Soporte de notificaciones

### Funcionamiento actual
En `js/app.js`, la función `iniciarAvisosPrecios()` implementa avisos en el navegador mediante la **Web Notifications API**:
1. Verifica soporte de `Notification` en `window` y solicita permiso al usuario (`Notification.requestPermission()`).
2. Consulta `GET /api/materiales` al cargar y cada 60 segundos (`window.setInterval(..., 60_000)`).
3. Compara la fecha `actualizado` de cada material con el registro guardado en `localStorage` (`fechasMateriales`).
4. Si detecta un cambio, dispara `new Notification(...)` mostrando el material y el nuevo precio por kg en COP.

Esta implementación funciona de forma estable sin dependencias externas, pero requiere que la pestaña del sitio permanezca abierta.

### Arquitectura para notificaciones en segundo plano (Service Worker)
Para evolucionar hacia notificaciones push reales con la pestaña cerrada sin alterar la estabilidad actual, se plantea la siguiente arquitectura:
1. **Registro del Service Worker:** en la carga principal de `js/app.js`, registrar `/sw.js` mediante `navigator.serviceWorker.register("sw.js")` verificando soporte en `navigator`.
2. **Suscripción Push:** usar `registration.pushManager.subscribe()` con clave pública VAPID generada en el backend y enviar el objeto de suscripción a un endpoint protegido.
3. **Envío desde el backend:** cuando `ADMIN` actualice un precio o `PreciosExternos` detecte una variación relevante, el servidor enviará el evento cifrado al servicio push del navegador.
4. **Recepción en `sw.js`:** el Service Worker escuchará el evento `push` (`self.addEventListener("push", ...)`) y mostrará la alerta con `self.registration.showNotification(...)`, permitiendo abrir `precios.html` al hacer clic (`notificationclick`).
