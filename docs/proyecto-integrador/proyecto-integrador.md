# Proyecto Integrador I · Chatarrería

Documento breve de apoyo para la sustentación. Los datos de investigación y validación se mantienen como pendientes hasta recopilar evidencia real; no se inventan respuestas, resultados, fotografías ni enlaces.

## 4.1 Problema y usuarios objetivo

Quien lleva chatarra a un centro de acopio puede desconocer cuánto paga el negocio por cada material y cuánto recibiría antes de desplazarse. La aplicación publica los precios de compra por kilogramo y permite estimar una cotización. El panel del administrador organiza los precios y resume la actividad. Los usuarios principales son personas que venden materiales reciclables y la persona administradora de la chatarrería.

## 4.2 Investigación de usuarios

**Estado: falta aplicar el formulario y adjuntar sus resultados.** Se propone una encuesta corta en Google Forms; objetivo mínimo: 10 respuestas. Preguntas sugeridas:

1. ¿Con qué frecuencia vendes materiales reciclables?
2. ¿Qué materiales vendes con mayor frecuencia?
3. ¿Cómo averiguas actualmente cuánto te pagan?
4. ¿Te han cambiado el precio sin que lo supieras antes de ir?
5. ¿Qué información necesitas para decidir si llevar el material?
6. ¿Usas un teléfono inteligente para consultar información?
7. ¿Te serviría ver el precio por kilogramo antes de desplazarte?
8. ¿Te gustaría calcular el valor aproximado según el peso?
9. ¿Qué tan fácil te resulta crear una cuenta en una página web?
10. ¿Qué mejorarías de una herramienta de cotización para chatarrería?

**Resultados:** pegar aquí enlace al formulario, fecha de aplicación, número real de respuestas y gráficas exportadas. **Conclusiones (3–5):** redactarlas después de revisar las respuestas y relacionar cada una con una decisión del diseño.

## 4.3 Análisis de competencia

**Estado: falta verificar competidores reales.** No se atribuyen funciones a negocios sin revisar su sitio o aplicación. Completar la tabla con dos o tres negocios, fecha y enlace de la evidencia.

| Competidor y fuente consultada | Consulta precios | Cotización en línea | Registro o historial | Diferencia que propone el proyecto |
|---|---|---|---|---|
| Pendiente de investigación | Pendiente | Pendiente | Pendiente | Precios publicados y cotización en COP |
| Pendiente de investigación | Pendiente | Pendiente | Pendiente | Precios publicados y cotización en COP |
| Pendiente de investigación | Pendiente | Pendiente | Pendiente | Precios publicados y cotización en COP |

## 4.4 Personas y escenarios de uso

Perfiles **hipotéticos para orientar el diseño**, no participantes ni resultados de entrevistas. Los círculos con iniciales sirven de ícono; no son fotografías reales.

| Ícono / perfil | Objetivo | Frustración a comprobar | Escenario |
|---|---|---|---|
| **RI** · Reciclador independiente; usa celular durante su ruta | Saber cuánto le pagarían por su carga | Tener que preguntar en varios negocios | Consulta el precio del cobre, ingresa los kilos y guarda la cotización antes de salir |
| **HC** · Persona del hogar que reúne reciclaje | Identificar si sus materiales tienen valor | No distinguir materiales o sus precios | Revisa la lista, elige cartón y calcula una cantidad aproximada |
| **TT** · Persona encargada de un taller | Estimar el valor de residuos metálicos acumulados | No tener una referencia fácil de consultar | Compara cobre y aluminio por kilo y revisa sus cotizaciones previas |
| **AD** · Administrador de la chatarrería | Mantener precios y revisar el movimiento | Actualizar varios precios manualmente sin una vista común | Ajusta el porcentaje de un metal y consulta kilos y cotizaciones |

Validar estos perfiles mediante la encuesta y las pruebas de usabilidad antes de presentarlos como hallazgos.

## 4.5 Sitemap

```text
Inicio
├── Nosotros
├── Objetivos
├── Avances
├── Contacto
└── Precios
    ├── Cotizar (requiere iniciar sesión)
    ├── Iniciar sesión
    ├── Registro
    ├── Mis cotizaciones (CLIENTE)
    └── Administración (ADMIN)
```

## 4.6 Prototipo interactivo

Los wireframes existentes están en `img/wireframe-inicio.jpg`, `img/wireframe-precios.jpeg`, `img/wireframe-login.jpeg`, `img/wireframe-registro.jpeg`, `img/wireframe-contacto.jpeg` e `img/wireframe-inventario.jpg`. La implementación navegable está en las páginas HTML del repositorio. **Falta copiar los flujos a Figma y pegar el enlace compartido:** `[enlace de Figma pendiente]`.

## 4.7 Pruebas de usabilidad

**Estado: falta realizar con cinco personas, pedir autorización para las fotos y adjuntar evidencia.** Dar estas tres tareas sin explicar dónde están los botones: (1) encontrar el precio de un material, (2) crear una cuenta, (3) cotizar un peso de material. Registrar sin datos personales innecesarios.

| Participante (código) | Tarea | ¿La logró? | Tiempo | Comentario | Foto con autorización |
|---|---|---|---|---|---|
| P1 | 1, 2 y 3 | Pendiente | Pendiente | Pendiente | Pendiente |
| P2 | 1, 2 y 3 | Pendiente | Pendiente | Pendiente | Pendiente |
| P3 | 1, 2 y 3 | Pendiente | Pendiente | Pendiente | Pendiente |
| P4 | 1, 2 y 3 | Pendiente | Pendiente | Pendiente | Pendiente |
| P5 | 1, 2 y 3 | Pendiente | Pendiente | Pendiente | Pendiente |

**Cambios derivados:** completar después de las sesiones, vinculando cada cambio a un comentario observado. No se reportan hallazgos antes de probar.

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

La actividad de referencia reporta contraste aproximado 12,12:1 para verde oscuro sobre blanco y 7,17:1 para texto blanco sobre verde principal.

## 4.9 Accesibilidad e inclusión

Los formularios tienen etiquetas asociadas; las imágenes incluyen texto alternativo; las páginas declaran `lang="es"`; tablas usan encabezados; los estados se anuncian con `aria-live`; botones y enlaces tienen foco visible y pueden recorrerse con teclado. Se conserva texto de alto contraste y el diseño adaptable de Bootstrap. **Pendiente:** recorrido manual final con teclado y revisión de lectores de pantalla.

## 4.10 Seguridad

El backend cifra contraseñas con PBKDF2 y una sal individual; el acceso autenticado usa un token enviado en `Authorization: Bearer`. El frontend guarda el token, nombre y rol en `localStorage`, pero nunca guarda la contraseña. El servidor aplica el rol ADMIN a la edición de materiales y métricas. Las claves y contraseñas de configuración se mantienen fuera del repositorio en variables de entorno/`.env` (ver `backend/.env.example`). Se deben recolectar solo los datos necesarios y explicar su propósito, uso, protección y derechos de consulta, actualización o supresión, conforme a la Ley 1581 de 2012 y el Habeas Data. El token actual permanece en memoria del backend y se pierde al reiniciarlo.

## 4.11 Plan de marketing

**Público:** personas que venden reciclaje y chatarrerías de Tuluá. **Mensaje:** “Consulta cuánto paga la chatarrería y calcula tu material antes de ir”. **Canales:** WhatsApp, Facebook, volantes en el barrio y ficha de Google Maps. **Acciones:** (1) publicar una demostración breve del cotizador; (2) compartir un volante con QR en puntos de acopio, con permiso; (3) pedir a la chatarrería que comparta el enlace y mantenga actualizada su ficha. Son propuestas; no se afirma que ya se ejecutaron.

## 4.12 Sostenibilidad

Al facilitar la consulta de materiales y su posible valor, la web puede apoyar la separación y entrega de reciclables. El panel registra kilos cotizados por material para hacer seguimiento a la actividad; son kilos cotizados, no una medición certificada de material efectivamente reciclado ni de emisiones evitadas.

## 4.13 Monetización

La consulta web se plantea gratis para clientes. La chatarrería obtiene ingresos de su actividad de compra y venta; anuncios de otras empresas recicladoras son una posibilidad futura, no una función actual ni un ingreso medido.

## 4.14 Métricas de éxito

Son las métricas ya expuestas por el panel administrativo. Las metas son **propuestas iniciales para revisión del equipo**, no resultados observados.

| Métrica | Cómo se entiende | Meta propuesta para el piloto |
|---|---|---|
| Usuarios registrados | Cuentas creadas | 10 |
| Cotizaciones realizadas | Cotizaciones guardadas | 20 |
| Kilos cotizados | Suma de los kilos ingresados en cotizaciones | 200 kg |

## 4.15 Localización / i18n

El selector ES/EN guarda la preferencia del usuario en `localStorage`. El diccionario está en `js/i18n.js`; el menú, páginas principales, precios, formularios y acciones clave tienen textos en ambos idiomas. Los mensajes de error del backend se muestran tal como llegan y por eso permanecen en español.

## 4.16 SEO y optimización

Las páginas tienen título y descripción propios; las imágenes tienen `alt`; se agregaron `sitemap.xml` y `robots.txt` con el origen local de Live Server (`127.0.0.1:5500`), que se debe sustituir por el dominio definitivo antes de publicar. `robots.txt` orienta a los buscadores, pero no protege páginas privadas. Los scripts usan `defer`; las imágenes fuera de la vista inicial usan `loading="lazy"`. Los recursos gráficos disponibles son SVG o imágenes de menos de 200 KB; no se modifican los originales. Las pruebas Lighthouse y de compatibilidad corresponden al equipo de DevOps y se enlazarán aquí cuando estén listas: `[resultados DevOps pendientes]`.

## 4.17 Metodología ágil

Se propone Kanban en Trello o GitHub Projects: columnas **Pendiente → En curso → Revisión → Terminado**, una tarjeta por entregable y responsables visibles. Es simple para un equipo pequeño con poco tiempo porque muestra el estado del trabajo y permite avanzar continuamente. **Pendiente:** enlazar el tablero real y agregar capturas; el tablero no se presenta como creado.

## 4.18 API externa

El backend consulta API Ninjas – Metals Price para obtener precio internacional de cobre y aluminio en COP/kg. Multiplica el valor por un porcentaje de pago ajustable por ADMIN; el bronce reutiliza la referencia de cobre con su porcentaje propio. Si la consulta falla, se utiliza el último valor guardado (`CACHE`); si aún no existe, el precio manual (`MANUAL`). El catálogo muestra el precio de compra, no el precio internacional como tarifa local. Es la única API externa del proyecto. Detalles: `docs/CONTRATO_API.md`.

## 4.19 Notificaciones push

La web usa la API Web Notifications del navegador, solicita permiso y consulta los precios cada 60 segundos. Si cambia la fecha de actualización de un material, muestra su precio por kg. Requiere permiso del usuario y que la página siga abierta; no es una notificación en segundo plano.

---

### Material pendiente antes de la sustentación

- Respuestas reales y gráficas de la encuesta; 3–5 conclusiones basadas en ellas.
- Evidencia de dos o tres competidores consultados y sus fuentes.
- Enlace al prototipo Figma.
- Cinco pruebas, tiempos, comentarios, fotos autorizadas y cambios resultantes.
- Enlace/capturas del tablero Kanban.
- Resultados y enlaces de pruebas funcionales, Lighthouse y compatibilidad a cargo de DevOps.

### Recorrido sencillo para demostrar el sistema

1. En `backend/`, configura `ADMIN_PASSWORD` en `.env` y ejecuta `bash gradlew run` (Windows: `gradlew.bat run`). No publiques la contraseña ni la clave de API.
2. Abre la carpeta raíz con Live Server en `http://127.0.0.1:5500`, entra a **Precios**, compara el valor por kg y explica las fuentes `API`, `CACHE` o `MANUAL`.
3. Crea una cuenta de cliente, inicia sesión y cotiza un material con sus kilos; comprueba el total y el historial.
4. Inicia sesión con el correo y contraseña de administrador configurados en el entorno; cambia un porcentaje o precio manual y revisa las métricas.

La cotización es una estimación con el precio actual de compra; el reinicio del backend invalida las sesiones y requiere volver a iniciar sesión.
