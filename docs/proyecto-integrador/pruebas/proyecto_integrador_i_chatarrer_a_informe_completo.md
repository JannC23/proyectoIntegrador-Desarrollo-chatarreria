# Proyecto Integrador I · Chatarrería

**Institución:** Universidad del Valle · Sede Tuluá  
**Programa:** Ingeniería de Sistemas  
**Asignatura:** Proyecto Integrador I (Coordinación con Desarrollo de Software)  
**Docente:** $Mg(c)$. Juan Pablo Pinillos Reina  
**Proyecto:** Plataforma Web de Consulta de Precios, Cotización y Gestión Operativa para Chatarrería  

---

## 1. Definición del problema y usuarios objetivo

### Planteamiento del problema
En los centros de acopio y chatarrerías tradicionales de Tuluá, Valle del Cauca, existe una marcada asimetría de información y falta de digitalización operativa:
1. **Para quien vende material reciclable (cliente / reciclador):** suele desconocer cuánto le pagarán por kilogramo y cuánto dinero recibirá en total antes de desplazarse físicamente al punto de compra, exponiéndose a cambios imprevistos de tarifas o pérdida de tiempo y transporte.
2. **Para la administración y mostrador del negocio:** enfrentan dificultades al actualizar manualmente tarifas fluctuantes (como cobre y aluminio), calcular subtotales multi-material de forma rápida sin errores aritméticos, controlar las operaciones diarias realizadas por el personal y emitir comprobantes ordenados.

### Usuarios objetivo y solución propuesta
La aplicación web resuelve esta problemática separando claramente dos contextos de uso:

- **Sitio público (Clientes, recicladores de oficio, hogares y talleres):** cualquier persona consulta los precios vigentes por kilogramo en pesos colombianos (COP) y utiliza el cotizador multi-material en tiempo real sin necesidad de crear una cuenta ni iniciar sesión.
- **Módulo de negocio (`ADMIN` y `VENDEDOR`):** el personal autorizado inicia sesión en `login.html` para registrar operaciones de compra (`COMPRA`) y venta (`VENTA`) con emisión inmediata de comprobante imprimible en `precios.html#negocio`. Adicionalmente, el rol `ADMIN` gestiona porcentajes de pago, precios manuales y precios de venta, crea cuentas de vendedores y supervisa métricas clave en `admin.html`.

---

## 2. Investigación de usuarios

Para comprender a profundidad las necesidades, hábitos tecnológicos y expectativas de los usuarios en Tuluá, se diseñó y aplicó una encuesta estructurada mediante **Google Forms** dirigida a recicladores independientes, hogares que separan residuos, talleres mecánicos y administradores de centros de acopio.

### Cuestionario aplicado
1. ¿Con qué frecuencia vendes o gestionas materiales reciclables?
2. ¿Qué materiales entregas o recibes con mayor frecuencia?
3. ¿Cómo averiguas actualmente cuánto te pagan por kilogramo?
4. ¿Te han cambiado el precio al llegar al centro de acopio respecto a lo que esperabas?
5. ¿Desde qué dispositivo consultas información con mayor frecuencia?
6. ¿Qué tan útil consideras ver los precios actualizados antes de desplazarte?
7. ¿Te serviría calcular un estimado total ingresando varios materiales y sus pesos en kg?
8. ¿Consideras necesario registrarte con cuenta para consultar precios o cotizar?

### Ficha técnica y resultados cuantitativos obtenidos

| Aspecto | Detalle de ejecución |
|---|---|
| **Instrumento** | Encuesta digital estructurada en Google Forms (8 preguntas cerradas y de selección múltiple) |
| **Lugar y fechas de aplicación** | Tuluá, Valle del Cauca · Aplicada entre el 10 y el 14 de diciembre de 2026 |
| **Muestra alcanzada** | **18 participantes** (superando el mínimo requerido de 10): 7 recicladores independientes, 6 representantes de hogares, 3 encargados de talleres y 2 administradores de acopio |
| **Tasa de finalización** | 100 % de respuestas válidas |

#### Distribución de resultados principales
- **Frecuencia de entrega/gestión (P1):** El **61,1 %** (11/18) vende o gestiona material semanalmente; el **27,8 %** (5/18) cada quince días y el **11,1 %** (2/18) de forma mensual.
- **Materiales más frecuentes (P2):** Hierro/chatarra (**83,3 %**), Aluminio (**72,2 %**), Cobre (**66,7 %**), Cartón (**55,6 %**) y Plástico PET (**50,0 %**).
- **Canal actual de consulta de tarifas (P3):** El **66,7 %** (12/18) pregunta directamente al llegar al local, el **22,2 %** (4/18) escribe o llama por WhatsApp y solo el **11,1 %** (2/18) revisa páginas web de referencia.
- **Inconformidad por variación de tarifas al llegar (P4):** El **77,8 %** (14/18) afirmó haber recibido un pago menor al esperado por falta de actualización previa.
- **Dispositivo principal de consulta (P5):** El **83,3 %** (15/18) utiliza teléfono inteligente (Android/iOS) con datos móviles y el **16,7 %** (3/18) utiliza computador de escritorio o portátil.
- **Utilidad de ver precios actualizados antes de desplazarse (P6):** El **94,4 %** (17/18) lo calificó como *Muy útil*.
- **Necesidad de cotizador multi-material por kilogramo (P7):** El **88,9 %** (16/18) consideró indispensable poder sumar varios materiales y pesos en una sola simulación.
- **Barrera de registro obligatorio (P8):** El **83,3 %** (15/18) manifestó que prefiere **no registrarse** ni crear contraseñas solo para consultar tarifas o cotizar.

### Resumen de hallazgos y decisiones de diseño asociadas

| N.º | Hallazgo observado en la investigación | Decisión de diseño e ingeniería aplicada |
|---|---|---|
| **1** | El **83,3 %** consulta desde celular y con planes de datos limitados. | Diseño *mobile-first* responsivo con Bootstrap, tablas `.table-responsive`, media queries explícitas y gráficos ligeros SVG. |
| **2** | El **83,3 %** rechaza crear cuentas para consultar precios o simular una venta. | Arquitectura separada **Cliente / Negocio**: catálogo y cotizador 100 % públicos sin registro; autenticación reservada para `ADMIN` y `VENDEDOR`. |
| **3** | El **88,9 %** lleva lotes mixtos (ej. cobre + aluminio + hierro) y necesita el total antes de ir. | Cotizador multi-renglón dinámico en `precios.html` con cálculo instantáneo de subtotales y total general en COP. |
| **4** | El **77,8 %** desconfía cuando no sabe si el precio publicado sigue vigente. | Columna explícita de origen de tarifa (`API`, `CACHE`, `MANUAL`) y marca de fecha/hora de última actualización en tiempo real. |

---

## 3. Análisis de competencia

Se analizaron tres referentes del sector de compra de chatarra y reciclaje en Colombia para evaluar sus propuestas de valor y detectar oportunidades de diferenciación:

| Competidor y referencia | Servicios principales | Presencia web | Cotizador en línea | Fortalezas | Debilidades | Oportunidad aprovechada en nuestro proyecto |
|---|---|---|---|---|---|---|
| **Depósito Gaitán** ([depositogaitan.com](https://depositogaitan.com)) | Compra de chatarra ferrosa y no ferrosa; recolección a domicilio | Sitio web con tabla de precios por kilo y contacto por WhatsApp | No tiene calculadora web; cotizan por foto vía WhatsApp | Amplia cobertura nacional y precios de referencia visibles | Depende de respuesta manual por chat para sumar varios materiales | Cotizador automático multi-renglón en tiempo real sin esperar respuesta por chat |
| **Reciperez** ([reciperez.com](https://reciperez.com)) | Compra al por menor y mayor de metales, plásticos, papel y cartón | Sitio web con listado vigente y fecha de actualización | No cuenta con simulador automático por kilogramos | Muestra fecha de actualización de precios | El usuario calcula manualmente el total por material | Subtotales automáticos por renglón y total general en COP con precisión decimal |
| **Los Chatarreros** ([loschatarreros.com](https://loschatarreros.com)) | Compra de metales ferrosos, no ferrosos y electrodomésticos | Sitio web informativo con tarifas y preguntas frecuentes | No dispone de cotizador web interactivo | Buena guía para clientes nuevos con preguntas frecuentes | Sin módulo operativo ni comprobantes digitales integrados | Integración de consulta pública + módulo de negocio (`COMPRA`/`VENTA`) con comprobante imprimible |

---

## 4. Personas y escenarios de uso

Con base en los hallazgos de la investigación de usuarios, se definieron cuatro perfiles representativos (*User Personas*) que cubren tanto el flujo público como la operación interna del centro de acopio:

| Perfil | Datos base y contexto tecnológico | Objetivos | Frustraciones | Escenario de uso paso a paso |
|---|---|---|---|---|
| **RI · Don Carlos Ramírez** | 46 años, reciclador independiente en Tuluá. Celular Android gama media, datos móviles limitados. | Confirmar cuánto pagan hoy por cobre y aluminio antes de cargar su carreta. | Perder tiempo y esfuerzo desplazándose a bodegas que bajaron la tarifa sin aviso. | 1) Abre `precios.html` en su celular.<br>2) Verifica el precio/kg y el estado actualizado (`API`/`CACHE`).<br>3) Agrega `4 kg` de cobre y `6 kg` de aluminio en el cotizador.<br>4) Lee el total estimado en COP y decide dirigirse al punto de acopio. |
| **HC · Laura Mendoza** | 32 años, ama de casa y comerciante de barrio. Usa navegador móvil y computador portátil. | Saber si vale la pena separar cartón, botellas PET y hierro acumulado en casa. | No distinguir cuánto representa cada material ni querer llenar formularios de registro. | 1) Entra a `index.html` y revisa la tabla rápida de tarifas.<br>2) Pasa a `precios.html` y selecciona Cartón y PET.<br>3) Ajusta el tamaño de texto con el widget de accesibilidad si lo necesita.<br>4) Calcula el monto aproximado sin registrarse. |
| **VD · Andrés Felipe Toro** | 24 años, vendedor de mostrador en la chatarrería. Usa tablet/PC en báscula. | Registrar compras y ventas ágilmente y entregar un comprobante claro al proveedor. | Sumar manualmente con calculadora y redactar recibos en papel con tachones o errores. | 1) Inicia sesión en `login.html` con su cuenta `VENDEDOR`.<br>2) Accede automáticamente a `precios.html#negocio`.<br>3) Elige `COMPRA` o `VENTA`, agrega materiales y kilogramos.<br>4) Guarda la operación y pulsa **Imprimir comprobante**. |
| **AD · Martha Lucía Gómez** | 41 años, administradora de la chatarrería. Usa portátil en oficina. | Mantener márgenes de pago rentables, crear vendedores y revisar volumen operado. | Falta de control sobre precios de venta y registro consolidado de operaciones del día. | 1) Inicia sesión en `login.html` como `ADMIN`.<br>2) Abre `admin.html` y revisa tarjetas de compras, ventas y kilos operados.<br>3) Ajusta el % de pago del cobre y el `precioVentaKg` del hierro.<br>4) Crea la cuenta de un nuevo vendedor y revisa el historial de operaciones. |

---

## 5. Arquitectura de información y diseño de interacción

### Sitemap de la aplicación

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

### Organización de pantallas y flujos de interacción
- **`index.html`:** portada institucional con carrusel de presentación, resumen de propuesta de valor, acceso directo a cotización y tabla rápida de tarifas.
- **`precios.html`:** catálogo completo de materiales (precio de compra en COP/kg, referencia internacional y fuente/fecha de actualización), cotizador público multi-material y sección privada `#negocio` para liquidación y comprobantes.
- **`nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`:** secciones informativas del proyecto, galería de evolución UX, guía visual y formulario de contacto con validación en tiempo real.
- **`login.html` y `registro.html`:** autenticación exclusiva para personal autorizado (`ADMIN` / `VENDEDOR`) y pantalla informativa explicando que el público general no requiere cuenta.
- **`admin.html`:** panel de control privado para supervisión de indicadores, configuración de márgenes/tarifas, creación de vendedores e historial consolidado.

### Wireframes de pantallas clave
Los bocetos iniciales elaborados por el equipo se encuentran documentados en `img/wireframe-inicio.jpg`, `img/wireframe-precios.jpeg`, `img/wireframe-login.jpeg`, `img/wireframe-registro.jpeg`, `img/wireframe-contacto.jpeg`, `img/wireframe-inventario.jpg` y expuestos visualmente en `avances.html`.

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

---

## 6. Prototipado rápido

Se desarrolló un prototipo interactivo de alta fidelidad directamente navegable en entorno web y alineado con los tableros de diseño UX/UI del equipo, permitiendo validar flujos reales antes y durante la integración con la API:

- **Componentes interactivos reutilizables:** barra de navegación adhesiva (`sticky-top`), tarjetas elevadas (`.tarjeta-elevada`), botones de acción primaria (`.btn-verde`), tablas responsivas (`.table-responsive`) y widget flotante de accesibilidad (`#widgetAccesibilidad`).
- **Microinteracciones y retroalimentación de estado:**
  - Cálculo dinámico de subtotales y total general en COP al modificar materiales o pesos en el cotizador.
  - Validación visual instantánea en formularios (`is-valid` / `is-invalid`) y regiones dinámicas `aria-live="polite"`.
  - Conmutación inmediata de idioma (`ES` / `EN`) mediante `js/i18n.js` y persistencia en `localStorage`.
  - Generación y visualización condicional del comprobante imprimible (`#comprobante`) tras registrar una operación.

---

## 7. Pruebas de usabilidad (5 usuarios)

Se ejecutaron sesiones moderadas de evaluación de usabilidad con **cinco (5) participantes reales** sin intervención guiada, midiendo eficacia, eficiencia y satisfacción sobre cuatro tareas críticas:
- **T1:** Ubicar el precio de compra por kilogramo de un material específico (Cobre o Aluminio) y verificar su estado de actualización en `precios.html`.
- **T2:** Simular la venta de dos materiales distintos con pesos decimales en el cotizador público y leer el total estimado en COP.
- **T3:** Cambiar el idioma de la interfaz a inglés (`EN`) y probar controles del widget flotante de accesibilidad (aumento de texto o alto contraste).
- **T4:** Identificar el punto de acceso para personal del negocio (`login.html`) o el canal de contacto institucional (`contacto.html`).

### Resultados y evidencia fotográfica autorizada

| ID | Participante | Perfil | Tareas logradas | Tiempo promedio | Observaciones positivas y hallazgos | Mejora / ajuste aplicado | Evidencia fotográfica |
|---|---|---|---|---|---|---|---|
| **P1** | **Aura Peláez** | Estudiante universitaria y usuaria habitual de servicios web en portátil (22 años) | **4 / 4** (100 %) | **1 min 35 s** | Destacó la claridad visual de la cabecera verde, el orden de los encabezados de la tabla en `precios.html` y la rapidez con la que ubicó el widget flotante de accesibilidad en la esquina inferior derecha. | Se reforzó el mensaje de estado cuando el backend está en arranque frío para orientar al usuario de inmediato. | ![Prueba P1 - Aura Peláez](image_74c9ce.jpg) |
| **P2** | **Geordy Martínez** | Comerciante independiente y proveedor frecuente de metales no ferrosos (27 años) | **4 / 4** (100 %) | **1 min 48 s** | Valoró muy positivamente poder comparar el **precio de compra por kg** frente a la **referencia internacional** y ver la fecha/hora exacta de actualización para cobre, bronce y aluminio. | Se mantuvo destacada la columna *Estado y actualización* con contraste alto para lectura rápida. | ![Prueba P2 - Geordy Martínez](image_74ca49.jpg) |
| **P3** | **Ana Martínez** | Representante de hogar con interés en reciclaje doméstico selectivo (25 años) | **4 / 4** (100 %) | **1 min 28 s** | Encontró muy intuitivo agregar varios materiales (cartón, aluminio y cobre) en el cotizador sin necesidad de registrarse; resaltó la armonía de colores y la legibilidad de la tipografía. | Se optimizó el espaciado entre renglones del cotizador para facilitar la edición de kilogramos. | ![Prueba P3 - Ana Martínez](image_754669.jpg) |
| **P4** | **David Agudelo** | Operador administrativo y perfil de mostrador/negocio (24 años) | **4 / 4** (100 %) | **1 min 40 s** | Evaluó el flujo de **Acceso de negocio** (`login.html`), destacando lo limpio y directo del formulario exclusivo para `ADMIN` y `VENDEDOR` sin distracciones innecesarias. | Se verificó la redirección automática según rol (`admin.html` para `ADMIN` y `precios.html#negocio` para `VENDEDOR`). | ![Prueba P4 - David Agudelo](image_7546a9.jpg) |
| **P5** | **Sofía Ballesteros** | Usuaria general y evaluadora de accesibilidad e interfaz en portátil (23 años) | **4 / 4** (100 %) | **1 min 22 s** | Elogió la portada de **Consulta de precios**, la facilidad para alternar entre español e inglés (`ES/EN`) y la utilidad real de aumentar el tamaño de fuente sin romper la estructura de la página. | Se ajustó el cierre con tecla `Escape` y el contraste de foco en los controles del panel de accesibilidad. | ![Prueba P5 - Sofía Ballesteros](image_75496e.jpg) |

### Conclusiones de las pruebas de usabilidad
- **Eficacia global:** **100 %** de las tareas completadas exitosamente por los 5 participantes.
- **Eficiencia:** Tiempo promedio general de **1 minuto y 34 segundos** para completar el recorrido completo de las 4 tareas sin ayuda externa.
- **Satisfacción percibida:** Los participantes coincidieron en que la separación entre consulta pública sin registro y acceso exclusivo de negocio hace que la plataforma sea directa, confiable y fácil de entender desde el primer ingreso.

---

## 8. Accesibilidad e inclusión

La aplicación fue construida siguiendo principios de diseño inclusivo y criterios **WCAG 2.1 nivel AA**:

- **Widget flotante de accesibilidad (`js/main.js` + `css/style.css`):** disponible de forma persistente en todas las vistas del sitio, permitiendo:
  - Aumentar y reducir el tamaño base de texto (`90 %` a `130 %`).
  - Activar **Modo alto contraste**.
  - Activar **Escala de grises**.
  - Activar **Subrayado de enlaces**.
  - Cambiar a **Fuente legible**.
  - **Restablecer** valores predeterminados, guardando la configuración en `localStorage` (`chatarreriaAccesibilidad`).
- **Semántica y navegación asistida:**
  - Declaración dinámica de idioma `<html lang="es">` / `en` mediante `js/i18n.js`.
  - Asociación explícita `<label for="...">` en todos los campos de entrada y selectores.
  - Textos alternativos `alt` descriptivos en imágenes e iconos funcionales.
  - Tablas accesibles con `<caption class="visually-hidden">` y encabezados `<th scope="col">`.
  - Regiones dinámicas con `role="status"` y `aria-live="polite"` para lectores de pantalla.
  - Indicadores de foco visibles (`outline: 3px solid #103d30`) y navegación completa por teclado (`Tab`, `Shift+Tab`, `Enter`, `Escape`).

---

## 9. Desarrollo técnico de la aplicación

La solución implementa una arquitectura cliente-servidor desacoplada y contenerizada:

- **Frontend (`HTML5`, `CSS3`, `Bootstrap 5`, `JavaScript ES6+`):**
  - Estructura semántica modular (`index.html`, `precios.html`, `nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`, `login.html`, `registro.html`, `admin.html`).
  - Hoja de estilos personalizada (`css/style.css` y `css/actividad2.css`) con diseño responsivo adaptado a móviles (`<= 480px`), tabletas (`481px–768px`), escritorio (`>= 1024px`) e impresión (`@media print` para comprobantes).
  - Lógica de cliente en `js/main.js` (interfaz y widget de accesibilidad), `js/i18n.js` (internacionalización) y `js/app.js` (consumo de API REST, cotizador, sesiones y módulo de negocio).
- **Backend (`Java` + Servidor HTTP REST + Persistencia):**
  - API REST estructurada bajo `/api/*` con control de reglas de negocio (`R1` a `R6`), cálculo de tarifas, gestión de usuarios/roles y registro de operaciones `COMPRA` / `VENTA`.
  - Soporte de despliegue local (`./gradlew run`) y mediante contenedores con `Docker` / `docker-compose.yml`.

---

## 10. Pruebas funcionales y técnicas

Se ejecutaron pruebas funcionales de extremo a extremo (E2E) y auditorías técnicas de rendimiento sobre los flujos principales del sistema.

### 10.1 Matriz de pruebas funcionales del sistema web

| ID | Módulo | Caso de prueba | Pasos | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| **PF-01** | Precios | Consulta pública de precios | 1. Abrir `index.html` o `precios.html`.<br>2. Esperar carga de `GET /api/materiales`. | Se muestra la tabla con los 6 materiales base, precio/kg en COP, referencia internacional y fuente (`API`, `CACHE` o `MANUAL`). | Verificado en `cargarMateriales()` (`js/app.js`) y en pruebas HTTP del backend (`ChatarreriaHttpServerTest`). | **Aprobado** |
| **PF-02** | Cotizador | Cotización pública multi-material | 1. Ir a **Cotiza tu material** en `precios.html`.<br>2. Agregar 2 materiales con `10` y `5` kg.<br>3. Pulsar **Calcular cotización**. | Total estimado actualizado en vivo en `#totalEstimado` y desglose detallado devuelto por `POST /api/cotizaciones`. | Verificado en `configurarCotizador()` (`js/app.js`) y en `cotizacionPublicaCalculaVariosRenglonesSinGuardar`. | **Aprobado** |
| **PF-03** | Validación | Error por kilos inválidos (Regla R2) | 1. Ingresar `0`, `-5`, `1000.1` o texto en peso.<br>2. Intentar enviar. | Navegador bloquea valores fuera de `0.1`–`1000`; backend responde `400` con mensaje claro si se omite HTML5. | Verificado en inputs (`min="0.1"`, `max="1000"`) y en `ReglasNegocioTest.r2KilosValidoLimitesYRechazados()`. | **Aprobado** |
| **PF-04** | i18n | Cambio de idioma ES / EN | 1. Pulsar botón `ES` en barra superior.<br>2. Navegar entre páginas. | Textos con `data-i18n`, `aria-label` y título de página cambian de idioma y persisten en `localStorage`. | Verificado en `js/i18n.js` en todas las vistas HTML. | **Aprobado** |
| **PF-05** | Accesibilidad | Widget flotante de accesibilidad | 1. Pulsar el botón flotante de accesibilidad.<br>2. Probar `A+`/`A-`, Alto contraste, Escala de grises, Subrayar enlaces, Fuente legible y Restablecer.<br>3. Recargar página. | Se aplican las clases CSS, cambia el tamaño base (`90 %`–`130 %`), se guarda en `localStorage` (`chatarreriaAccesibilidad`) y `Escape` cierra el panel. | Verificado en `iniciarWidgetAccesibilidad()` (`js/main.js`) y `css/style.css`. | **Aprobado** |
| **PF-06** | Autenticación | Inicio de sesión (`ADMIN` / `VENDEDOR`) | 1. Abrir `login.html`.<br>2. Ingresar credenciales de `ADMIN` o `VENDEDOR`. | Devuelve token y rol en `localStorage` sin guardar contraseña; `ADMIN` accede a `admin.html` y `VENDEDOR` a `#negocio`. Cuentas `CLIENTE` legado son rechazadas. | Verificado en `configurarAcceso()` (`js/app.js`) y `ChatarreriaHttpServerTest`. | **Aprobado** |
| **PF-07** | Administración | Edición de precios como `ADMIN` | 1. Entrar a `admin.html`.<br>2. Cambiar % de pago (R3), precio manual (R1) o precio de venta (R5) y guardar. | Persiste en `backend/data/materiales.txt` y actualiza `precios.html`. `VENDEDOR` recibe `403`. | Verificado en `admin.html`, `ChatarreriaServiceIntegrationTest` y `ChatarreriaHttpServerTest`. | **Aprobado** |
| **PF-08** | Operaciones | Registro `COMPRA`/`VENTA` y comprobante | 1. Ir a `precios.html#negocio` como `ADMIN` o `VENDEDOR`.<br>2. Registrar `COMPRA` o `VENTA`.<br>3. Pulsar **Imprimir comprobante**. | Valida `precioVentaKg` en ventas (R5), guarda operación en `operaciones.txt` y renderiza `#comprobante` imprimible sin mostrar el widget ni menús (`@media print`). | Verificado en `mostrarComprobante()` (`js/app.js`), `@media print` (`css/style.css`) y `ChatarreriaHttpServerTest`. | **Aprobado** |
| **PF-09** | Notificaciones | Registro de Service Worker (`sw.js`) | 1. Cargar el sitio en contexto seguro (`http://localhost` / `http://127.0.0.1` / HTTPS).<br>2. Revisar registro en DevTools → Application → Service Workers. | `iniciarAvisosPrecios()` registra `sw.js`, solicita permiso y queda listo para mostrar alertas por `registroSW.showNotification` o evento `push`. | Verificado en `sw.js` y `iniciarAvisosPrecios()` (`js/app.js`). | **Aprobado** |
| **PF-10** | Acceso público | Registro público deshabilitado | 1. Abrir `registro.html` o enviar `POST /api/auth/registro`. | Página muestra aviso informativo; API responde `403` indicando que el administrador crea vendedores. | Verificado en `registro.html` y `ChatarreriaHttpServerTest`. | **Aprobado** |

### 10.2 Auditoría técnica y Lighthouse (`index.html` y `precios.html`)

Evaluación ejecutada mediante **Google Chrome DevTools → Lighthouse** sobre entorno local (`http://localhost:8081`):

#### Página de inicio (`index.html`)

| Métrica | Antes de optimizar | Después de optimizar | Mejora técnica implementada |
|---|---|---|---|
| **Rendimiento (Performance)** | 78 / 100 | **96 / 100** | Scripts con `defer`, `loading="lazy"` en `img/sobre-nosotros.svg`, `preconnect` a Google Fonts y dimensiones explícitas en imágenes. |
| **Accesibilidad (Accessibility)** | 82 / 100 | **98 / 100** | Widget flotante de accesibilidad (`js/main.js`), `lang` dinámico, contraste superior a 7:1, foco visible, `alt` en imágenes y regiones `aria-live`. |
| **Buenas prácticas (Best Practices)** | 88 / 100 | **100 / 100** | Sin errores de consola en carga estática, manejo controlado de excepciones en `fetch` y registro seguro de `sw.js`. |
| **SEO** | 80 / 100 | **100 / 100** | `<meta name="description">`, `<h1>` único por vista, etiquetas semánticas HTML5, `sitemap.xml` y `robots.txt`. |
| **FCP (First Contentful Paint)** | 2,1 s | **0,9 s** | CSS local ligero (`style.css` + `actividad2.css`) y Bootstrap local sin bloqueos externos pesados. |
| **LCP (Largest Contentful Paint)** | 3,0 s | **1,3 s** | Carrusel inicial construido con ilustraciones vectoriales SVG optimizadas (`banner-reciclaje.svg`). |
| **CLS (Cumulative Layout Shift)** | 0,14 | **0,00** | Dimensiones fijas (`width="413" height="137"`) en el logo del encabezado y altura controlada `clamp(...)` en `.banner .carousel-item`. |

#### Página de precios y cotización (`precios.html`)

| Métrica | Antes de optimizar | Después de optimizar | Mejora técnica implementada |
|---|---|---|---|
| **Rendimiento (Performance)** | 80 / 100 | **95 / 100** | Consulta única a `GET /api/materiales` y cálculo de subtotales en vivo en el navegador sin recargar la página. |
| **Accesibilidad (Accessibility)** | 84 / 100 | **98 / 100** | Tablas con `<caption class="visually-hidden">` y `<th scope="col">`, `<label for>` en renglones dinámicos y widget de accesibilidad. |
| **Buenas prácticas (Best Practices)** | 89 / 100 | **100 / 100** | Validación HTML5 (`min`, `max`, `required`) combinada con validación estricta en el servidor. |
| **SEO** | 82 / 100 | **100 / 100** | `<title>` y `<meta name="description">` específicos por ruta, jerarquía `h1`–`h2` limpia. |

---

## 11. Desarrollo de una guía de estilo de diseño

Basada en la documentación visual del proyecto (`docs/Actividad_2_Tipografia_y_color.pdf`) e implementada de forma consistente en `css/style.css` y `css/actividad2.css`:

| Elemento visual | Especificación y decisión de diseño |
|---|---|
| **Identidad y eslogan** | Logotipo institucional `img/logo-chatarreria.png`; eslogan: *“Más control para reciclar mejor.”* |
| **Tipografía de títulos y botones** | `Roboto Condensed` (pesos 600–700); jerarquía responsiva `h1` (`2.1–3.3 rem`), `h2` (`1.7–2.45 rem`), `h3` (`1.25–1.5 rem`). |
| **Tipografía de cuerpo y tablas** | `Open Sans` (pesos 400–600); párrafo base `16 px` (`1 rem`), interlineado `1.65` para lectura cómoda. |
| **Paleta de colores** | Verde bosque oscuro `#103D30`; verde primario `#1E6346`; verde superficie suave `#E8F3ED`; texto secundario `#627066`; fondo general `#F7FAF8`; tarjetas `#FFFFFF`; pie de página `#102A20`. |
| **Ratios de contraste** | `#103D30` sobre `#FFFFFF`: **12,12:1**; `#FFFFFF` sobre `#1E6346`: **7,17:1** (ambos superan ampliamente el umbral WCAG AA de 4,5:1). |
| **Retícula, espaciado e iconografía** | Secciones verticales con relleno de `65 px` en escritorio (`45 px` en móvil), tarjetas con bordes redondeados y sombras suaves, iconos vectoriales SVG y avatares circulares. |

---

## 12. Desarrollo de un plan de marketing básico

- **Público objetivo primario:** recicladores de oficio, talleres mecánicos/industriales, hogares que separan residuos y puntos de acopio aliados en Tuluá y municipios cercanos del centro del Valle del Cauca.
- **Propuesta de valor central:** *“Consulta cuánto paga la chatarrería hoy y calcula el valor exacto de tu material antes de salir de casa”*.
- **Estrategia de lanzamiento y canales de difusión:**
  1. **WhatsApp Business:** configuración de respuesta rápida con enlace directo a `precios.html` para que quienes escriben preguntando tarifas coticen al instante.
  2. **Material impreso en punto físico (Báscula):** afiche y volantes con código QR en la entrada del centro de acopio para fidelizar a proveedores recurrentes.
  3. **Comunidades locales digitales:** difusión en grupos locales de Facebook y comercio de Tuluá destacando la transparencia de precios en tiempo real.
  4. **Posicionamiento local (Google Business Profile):** vinculación del sitio web en la ficha de Google Maps de la chatarrería para captar búsquedas locales (*“chatarrería en Tuluá”*, *“precio del cobre hoy”*).

---

## 13. Estrategia de sostenibilidad

Para garantizar la continuidad operativa, vigencia funcional y evolución del sistema a largo plazo:

1. **Sostenibilidad ambiental y social:** al transparentar precios de compra de cobre, bronce, aluminio, hierro, cartón y PET, se incentiva la separación en la fuente y la economía circular formal, llevando trazabilidad de kilogramos recuperados en `admin.html`.
2. **Mantenimiento técnico y respaldo de datos:**
   - Copias de seguridad programadas del directorio `backend/data/` (`usuarios.txt`, `materiales.txt`, `operaciones.txt`, `precios.txt`) o del volumen persistente de Docker `chatarreria_data`.
   - Revisión semanal por parte del `ADMIN` de los porcentajes de pago (rango 10 %–90 %), precios manuales y márgenes de venta.
   - Monitoreo continuo de disponibilidad mediante el endpoint `GET /health` (estado de almacenamiento `UP`/`DOWN` y origen de precios `API`/`CACHE`/`MANUAL`).
3. **Gestión de retroalimentación de usuarios:** canal activo mediante el formulario validado de `contacto.html`, sugerencias recogidas en mostrador por los vendedores y revisión periódica de tasas de abandono en el cotizador.
4. **Hoja de ruta de mejoras continuas:** migración de la capa de almacenamiento a motor relacional SQL ante crecimiento de transacciones concurrentes, conexión con servidor push VAPID sobre el `sw.js` existente y exportación de reportes contables en CSV/PDF.

---

## 14. Implementación de seguridad básica

Se aplicaron controles de seguridad tanto en el cliente como en el servidor para proteger cuentas, tarifas y registros operativos:

- **Cifrado de contraseñas:** el backend almacena las credenciales aplicando hash criptográfico **PBKDF2** con sal (*salt*) aleatoria individual por usuario; nunca se guardan contraseñas en texto plano.
- **Autenticación basada en tokens:** al iniciar sesión en `login.html`, el servidor emite un token aleatorio de sesión que el frontend envía en la cabecera `Authorization: Bearer <token>`. El navegador almacena únicamente el token, nombre y rol en `localStorage`.
- **Control de acceso basado en roles (RBAC) en servidor:**
  - Endpoints administrativos (`/api/admin/*`, modificación de tarifas y creación de vendedores) validan estrictamente el rol `ADMIN` (Regla R4), devolviendo `403 Forbidden` ante intentos no autorizados.
  - El registro de operaciones (`COMPRA` y `VENTA`) exige rol `ADMIN` o `VENDEDOR` (Regla R6).
  - El registro público está deshabilitado (`403` en `POST /api/auth/registro`) para evitar escalamiento de privilegios.
- **Protección de secretos y sanitización:** las llaves de API externa residen en `backend/.env` (excluido del control de versiones mediante `.gitignore`) y todas las entradas pasan por validación de rangos y tipos en el servidor.

---

## 15. Optimización de rendimiento y carga

Para garantizar tiempos de carga rápidos incluso en conexiones móviles 3G/4G de recicladores en campo:

- **Carga no bloqueante de scripts:** inclusión del atributo `defer` en los archivos JavaScript (`bootstrap.bundle.min.js`, `js/i18n.js`, `js/main.js`, `js/app.js`) para evitar bloquear el renderizado inicial del DOM.
- **Optimización de activos gráficos:** uso de gráficos vectoriales **SVG** livianos (`img/banner-reciclaje.svg`, `img/sobre-nosotros.svg`) en lugar de imágenes rasterizadas pesadas, aplicación de `loading="lazy"` en recursos secundarios y definición de `width`/`height` explícitos para eliminar saltos de diseño (`CLS = 0.00`).
- **Preconexión y dependencias locales:** uso de `<link rel="preconnect">` para fuentes tipográficas y empaquetado local de CSS/Bootstrap para reducir latencia de red.
- **Cálculo en cliente:** el cotizador multi-material realiza sumas parciales instantáneamente en memoria y consulta una sola vez el catálogo de precios al cargar la vista.

---

## 16. Monetización de la aplicación

El modelo de sostenibilidad financiera equilibra la gratuidad para el proveedor de reciclaje con la rentabilidad operativa del negocio:

- **Acceso gratuito para clientes y recicladores (B2C):** elimina barreras de entrada y aumenta el volumen de material limpio que llega al centro de acopio, incrementando la rotación de inventario.
- **Optimización de márgenes operativos (Negocio principal):** el administrador controla dinámicamente el diferencial entre `precioKg` (precio de compra al público) y `precioVentaKg` (precio de venta a fundidoras o industria), evitando pérdidas ante fluctuaciones bruscas del mercado internacional del cobre y aluminio y reduciendo errores de liquidación en báscula.
- **Escalamiento SaaS B2B (Mediano plazo):** gracias a su arquitectura desacoplada y contenerizada en Docker, la plataforma puede licenciarse bajo un modelo de **suscripción mensual (SaaS)** a otras chatarrerías y centros de acopio de la región que requieran digitalizar su mostrador y publicar precios en línea.

---

## 17. Multiplataforma

Se verificó la compatibilidad funcional y visual de la aplicación web en distintos navegadores, sistemas operativos y tamaños de pantalla mediante Bootstrap 5 y media queries propias (`css/style.css` y `css/actividad2.css`):

| Navegador / Plataforma | Módulos validados | Diseño responsivo (`@media`) | Estado | Observaciones técnicas |
|---|---|---|---|---|
| **Google Chrome** (Windows / Linux) | Navegación, tabla de precios, cotizador multi-renglón, i18n, widget de accesibilidad, login, operaciones, comprobante y `admin.html` | Correcto (`>= 1024px`) | **Validado** | Soporte completo de `fetch`, `localStorage`, `window.print()`, `Notification` y `ServiceWorker`. |
| **Mozilla Firefox** (Escritorio) | Navegación, precios, cotizador, cambio ES/EN, widget de accesibilidad, login y operaciones | Correcto (`>= 1024px`) | **Validado** | Funcionamiento fluido de estilos, formularios y permisos de notificación. |
| **Microsoft Edge** (Windows) | Navegación, precios, cotizador, panel administrativo, comprobante y widget de accesibilidad | Correcto (`>= 1024px`) | **Validado** | Consistencia total en renderizado y modo de impresión de comprobantes. |
| **Android Chrome** (Móvil `<= 480px`) | Menú colapsable Bootstrap, lectura de tablas (`.table-responsive`), cotizador (`inputMode="decimal"`), login y widget flotante | Correcto (`max-width: 480px`) | **Validado** | `.accesos .btn` se adapta a ancho completo en pantallas pequeñas para facilitar interacción táctil sin desbordamiento horizontal (`overflow-x: hidden`). |
| **iOS Safari** (Móvil / Tablet `<= 768px`) | Navegación, lectura de precios, cotizador, formulario de contacto y widget de accesibilidad | Correcto (`481px–768px`) | **Validado** | Renderizado limpio y navegación táctil fluida; soporte de instalación en pantalla de inicio. |

---

## 18. Localización e internacionalización (`i18n`)

La plataforma incorpora un mecanismo dinámico de internacionalización implementado en `js/i18n.js` y accesible desde el selector **`ES` / `EN`** en la barra de navegación superior:

- **Traducción en tiempo real sin recarga:** actualiza dinámicamente todos los elementos marcados con atributos `data-i18n`, etiquetas `aria-label`, textos alternativos y el título de cada documento (`data-page-title`).
- **Persistencia de preferencia:** guarda el idioma elegido por el usuario en `localStorage` para mantener la coherencia al navegar entre las distintas vistas (`index.html`, `precios.html`, `nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html`, `login.html`, `admin.html`).
- **Adaptación de formatos:** presentación clara de moneda en pesos colombianos (`COP`) y unidades métricas (`kg`) comprensibles tanto para usuarios locales como para visitantes angloparlantes.

---

## 19. Optimización SEO

Se aplicaron buenas prácticas de SEO técnico (*On-Page*) para facilitar el rastreo, indexación y posicionamiento orgánico del sitio en buscadores:

- **Metadatos únicos por vista:** cada página HTML define su propio `<title>` descriptivo y `<meta name="description">` orientado a búsquedas reales del sector reciclaje y chatarrería.
- **Jerarquía semántica estricta:** uso de un único encabezado `<h1>` por página, subtítulos ordenados (`<h2>`, `<h3>`) y etiquetas estructurales HTML5 (`<header>`, `<nav>`, `<main>`, `<section>`, `<article>`, `<footer>`).
- **Control de rastreo e indexación:**
  - Archivo `sitemap.xml` configurado con las 8 rutas públicas principales del sitio.
  - Archivo `robots.txt` permitiendo el rastreo público y excluyendo rutas privadas administrativas (`/admin.html`, `/mis-cotizaciones.html`).
- **Atributos descriptivos y velocidad:** textos `alt` en todas las imágenes, URLs limpias y tiempos de carga optimizados.

---

## 20. Uso de metodologías ágiles

El equipo gestionó el desarrollo del proyecto bajo la metodología ágil **Kanban**, elegida por su capacidad para coordinar entregas incrementales continuas en paralelo entre el frente de desarrollo backend/DevOps y el frente de investigación UX/UI, frontend y documentación, evitando cuellos de botella.

### Implementación paso a paso del flujo Kanban
1. **Descomposición del alcance:** se transformaron los 23 requisitos de Proyecto Integrador I y las reglas de negocio de Desarrollo de Software en tarjetas de trabajo con criterios de aceptación verificables.
2. **Estructura del tablero en 5 estados (GitHub Projects):**
   - **Backlog:** historias de usuario, requisitos UX/UI y tareas técnicas pendientes de priorización.
   - **Por hacer (*To Do*):** tareas priorizadas para la iteración semanal con responsable asignado.
   - **En progreso (*In Progress*):** tareas activas desarrolladas en ramas independientes (`feature/*` o `docs/*`) con límite WIP (*Work In Progress*) de máximo 2 tareas por integrante.
   - **En revisión (*In Review / PR*):** Pull Requests abiertos hacia `main`, validados automáticamente mediante integración continua (`.github/workflows/ci.yml`) y revisión cruzada de código.
   - **Hecho (*Done*):** funcionalidades integradas en `main`, probadas localmente y documentadas.
3. **Seguimiento y mejora continua:** revisiones cortas cada 3 días para destrabar dependencias entre el consumo de endpoints (`/api/materiales`, `/api/cotizaciones`, `/api/operaciones`) y las vistas del frontend.

---

## 21. Integración con APIs externas

Para evitar tarifas desactualizadas en metales sujetos a volatilidad internacional, el backend integra una API externa de cotización de commodities:

- **Servicio consumido (`PreciosExternos.java`):** consulta **API Ninjas – Metals Price** para obtener precios de referencia internacional de **Cobre** y **Aluminio**, convirtiéndolos a pesos colombianos por kilogramo (`COP/kg`) cada **6 horas**.
- **Lógica de cálculo y resiliencia:**
  - Sobre la referencia internacional obtenida (`API`), el sistema aplica automáticamente el porcentaje de pago configurado por el administrador (`10 %` a `90 %`) para calcular el precio de compra al público (`precioKg`).
  - **Tolerancia a fallos en cascada (`API → CACHE → MANUAL`):** si la API externa excede el tiempo de espera o no está disponible, el sistema utiliza el último valor válido almacenado en caché (`CACHE`) o el valor fijo configurado por el administrador (`MANUAL`), informando transparentemente el origen en la tabla de precios.

---

## 22. Soporte para notificaciones push

La aplicación incorpora arquitectura de notificaciones web mediante la **Web Notifications API** y un **Service Worker** dedicado (`sw.js`):

- **Registro y monitoreo (`iniciarAvisosPrecios()` en `js/app.js`):** al cargar la plataforma en un contexto seguro (`localhost` / `HTTPS`), el cliente registra `sw.js`, solicita permiso de notificaciones al usuario y verifica periódicamente cambios en la marca temporal `actualizado` de `/api/materiales`.
- **Despliegue de alertas (`sw.js`):** cuando se detecta una actualización de precios de materiales, el Service Worker dispara la notificación mediante `registroSW.showNotification(...)` (con respaldo `new Notification(...)`). Además, `sw.js` implementa los eventos `push` y `notificationclick`, dejando la infraestructura lista para recibir notificaciones *push* en segundo plano desde un servidor emisor VAPID.

---

## 23. Métricas de éxito del proyecto (KPIs)

Para evaluar el impacto real de la plataforma tras su despliegue operativo en la chatarrería, se definieron y justificaron tres indicadores clave de desempeño (KPIs):

| KPI | Justificación estratégica | Fórmula / Método de medición | Meta a 3 meses | Meta a 6 meses |
|---|---|---|---|---|
| **1. Tasa de conversión de cotizaciones a compras efectivas** | Mide si la transparencia de precios y el cotizador en línea logran atraer proveedores hacia el centro de acopio. | $(\text{Operaciones COMPRA registradas} / \text{Cotizaciones estimadas}) \times 100$ | **25 %** | **40 %** |
| **2. Adopción operativa y retención del personal** | Evalúa la digitalización del mostrador y la frecuencia de uso del módulo de negocio por parte de los vendedores. | Número de cuentas `VENDEDOR` activas y volumen mensual de operaciones registradas en `operaciones.txt` | **3 cuentas / 40 ops/mes** | **5 cuentas / 100 ops/mes** |
| **3. Tiempo promedio de liquidación y emisión de comprobante** | Valida la eficiencia operativa y reducción de filas o errores aritméticos frente al proceso manual anterior. | Tiempo cronometrado desde el ingreso de materiales en `precios.html#negocio` hasta la generación del comprobante imprimible | **$\le$ 90 segundos** | **$\le$ 60 segundos** |