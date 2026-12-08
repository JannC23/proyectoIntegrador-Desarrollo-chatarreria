# Contexto y tareas – Bloques 2 y 4 (Frontend + documentación de Proyecto Integrador)

## 1. Qué está pasando

Proyecto Integrador I y Desarrollo de Software II **comparten el mismo proyecto**: la web de la Chatarrería.
Revisamos los requisitos de las dos materias y armamos el trabajo para que **cada cosa se haga una sola vez y sirva para las dos**.

Regla de oro: **todo lo más sencillo posible**, que lo podamos explicar en la sustentación.

**Fecha límite del equipo: viernes 11 de diciembre** (la entrega de Desarrollo II es el sábado 12).

## 2. Qué ya existe en el repo

- Páginas: `index.html`, `nosotros.html`, `objetivos.html`, `avances.html`, `contacto.html` (Bootstrap 5.3.8).
- Estilos en `css/style.css` y `css/actividad2.css`; JS en `js/main.js`.
- Wireframes en `img/` (inicio, inventario, precios, login, registro, contacto).
- Guía de tipografía y color: `docs/Actividad_2_Tipografia_y_color.pdf`.
- Los precios que se ven hoy son **inventados** (placeholders).

## 3. Decisiones ya tomadas (no cambiar sin avisar)

- **Backend propio** en Java 21 puro, igual que el ejemplo de las clases de Desarrollo II (sin frameworks ni librerías). Lo hace Cristhian (Bloques 1 y 3) y **ya está listo** en `main` (se hizo en la rama `cristhian-backend` y se unió con el PR #5).
- **Una sola API externa: precios internacionales de metales** (API Ninjas, cobre y aluminio). Sirve para las dos materias: Proyecto Integrador pide integrar una API externa y Desarrollo II pide explicar qué hacer si falla.
- Como no existe una API con precios de chatarra en Colombia, la chatarrería paga **un porcentaje del precio internacional**: por ejemplo, el 60 % para el cobre. Así el precio del cobre y del aluminio se actualiza solo cada día. Los materiales sin referencia (hierro, cartón, PET) los pone el admin a mano. Está explicado en el contrato, sección 2.
- Hay 2 roles: **ADMIN** y **CLIENTE**.
- Todo lo que tu frontend necesita del backend está en **[`docs/CONTRATO_API.md`](CONTRATO_API.md)**. Léelo primero.

## 4. Quién hace qué

| Quién | Qué |
|---|---|
| Cristhian | Bloque 1 (backend/API) y Bloque 3 (documentación técnica de Desarrollo II, README) |
| **Tú** | **Bloque 2 (frontend) y Bloque 4 (documentación de Proyecto Integrador)** |
| Compañeros DevOps | Pruebas, GitHub Actions, Docker, CD, pruebas de rendimiento y compatibilidad |

## 5. Calendario

| Día | Qué debe estar |
|---|---|
| Mar 8 | Contrato de la API y backend listos |
| Mié 9 | Tú: HTML de login, registro, cotización y admin + i18n + SEO + empezar Bloque 4 |
| Jue 10 | Frontend conectado al backend. Encuestas y pruebas de usabilidad hechas |
| Vie 11 | Todo con PR revisado y unido a `main`. Bloque 4 terminado |

Para probar con el backend: en la carpeta `backend`, copia `.env.example` como `.env`, pon una contraseña de admin y tu propia clave gratis de API Ninjas (o déjala vacía y se usan los precios manuales), y corre `.\gradlew.bat run`. Necesitas Java 21.

---

## 6. Bloque 2 – Frontend

Crea un archivo `js/config.js` con la dirección del backend y úsalo en todas las páginas:
```js
const API_URL = "http://localhost:8080";
```

**Importante:** los datos se envían **como formulario** (`URLSearchParams`), no como JSON. Las respuestas sí son JSON:
```js
const respuesta = await fetch(API_URL + "/api/cotizaciones", {
  method: "POST",
  headers: { "Authorization": "Bearer " + localStorage.getItem("token") },
  body: new URLSearchParams({ materialId: 1, kilos: 25 })
});
const datos = await respuesta.json();
if (!respuesta.ok) alert(datos.error); // mostrar el mensaje del backend
```
Si el backend responde `401`, la sesión venció (por ejemplo, porque se reinició el backend): manda al usuario al login.

| # | Tarea | Listo cuando… |
|---|---|---|
| 2.1 | **Página de precios** conectada a `GET /api/materiales` | La tabla muestra nombre, categoría y precio que paga la chatarrería (`precioKg`). En cobre y aluminio se ve también el precio internacional y un texto como "Actualizado con el mercado internacional". Si `fuentePrecio` es `CACHE`, aparece un aviso: "Precio del último día disponible". |
| 2.2 | **Cotizador** (en la página de precios o en una nueva `cotizar.html`) con `POST /api/cotizaciones` | Eliges material + kilos y ves el total en COP. Si no has iniciado sesión, te manda al login. Los errores del backend se muestran tal cual (ej. "Los kilos deben estar entre 0,1 y 1000"). |
| 2.3 | **Registro y login** (según los wireframes) | El registro llama a `/api/auth/registro`; el login guarda `token`, `nombre` y `rol` en `localStorage`. El menú muestra "Hola, Ana" y un botón de cerrar sesión. Validar en el navegador antes de enviar: campos vacíos, formato de email, contraseña de 6 caracteres o más. |
| 2.4 | **`admin.html`** (solo si `rol === "ADMIN"`) | Tabla de materiales con botón para editar (`PUT`): en los que tienen referencia se edita el **porcentaje de pago**, en los demás el **precio manual**. Tarjetas con las métricas de `GET /api/admin/metricas`: usuarios, cotizaciones y kilos cotizados, más una tabla de kilos por material. |
| 2.5 | **"Mis cotizaciones"** para el cliente | Lista de `GET /api/cotizaciones`. |
| 2.6 | **Cambio de idioma ES/EN** | Archivo `js/i18n.js` con un diccionario `{es:{...}, en:{...}}`; los textos llevan `data-i18n="clave"`; un botón ES/EN en el menú; el idioma elegido se guarda en `localStorage`. Con traducir menú, títulos, botones y formularios basta. |
| 2.7 | **Notificación push** (Web Notifications API) | Al entrar se pide permiso. Cada 60 s se consulta `GET /api/materiales`; si cambió alguna fecha `actualizado`, sale una notificación del navegador, por ejemplo "Cobre ahora a $33.000/kg". |
| 2.8 | **SEO** | Cada página tiene su `<title>` y su `<meta name="description">`, un solo `<h1>` y `alt` en las imágenes. Crear `sitemap.xml` y `robots.txt` en la raíz. |
| 2.9 | **Accesibilidad** | `<label>` en todos los campos, contraste suficiente, que se pueda usar todo con teclado (Tab), `aria-label` en botones que solo tienen ícono y `lang="es"` en `<html>`. |
| 2.10 | **Optimización** | Imágenes comprimidas (PNG/JPG grandes → WebP o comprimidas), `defer` en los `<script>`, `loading="lazy"` en imágenes que no se ven al inicio. |
| 2.11 | **Seguridad en el front** | Nunca guardar la contraseña en `localStorage`. Mostrar los datos con `textContent`, no con `innerHTML`, para evitar inyección de código. |

No hagas cambios al README (lo actualiza Cristhian).

---

## 7. Bloque 4 – Documentación de Proyecto Integrador

Guárdalo en `docs/proyecto-integrador/` (un `.md` por punto o un solo documento) y las imágenes en `docs/proyecto-integrador/img/`. Corto y concreto: 1 o 2 páginas por punto como máximo.

| # | Entregable | Mínimo que debe tener |
|---|---|---|
| 4.1 | Problema y usuarios objetivo | Qué problema resolvemos (la gente no sabe cuánto le pagan por su chatarra ni puede cotizar antes de ir) y para quién. |
| 4.2 | Investigación de usuarios | Encuesta en Google Forms (unas 10 respuestas o más): preguntas, gráficas y 3 a 5 conclusiones. |
| 4.3 | Análisis de competencia | 2 o 3 competidores (otras chatarrerías con web o apps de reciclaje): tabla con lo que tienen y lo que no, y qué hacemos distinto. |
| 4.4 | 4 personas + escenarios de uso | Por ejemplo: reciclador independiente, ama de casa, dueño de taller y administrador de la chatarrería. Cada una con foto/ícono, datos, objetivos, frustraciones y un escenario. |
| 4.5 | Sitemap | Diagrama de páginas: inicio, nosotros, objetivos, precios, cotizar, login, registro, contacto, admin. |
| 4.6 | Prototipo interactivo | En Figma, a partir de los wireframes que ya están. Pegar el enlace en el documento. |
| 4.7 | Pruebas de usabilidad | **5 usuarios** hacen 3 tareas (ver precios, registrarse, cotizar). Tabla con quién, qué tarea, si lo logró, tiempo y comentarios; **fotos**; y la lista de cambios que hicimos por lo que encontramos. |
| 4.8 | Guía de estilo | Completar la Actividad 2 con: logo, tipografías, paleta (con códigos HEX), espaciados y botones. |
| 4.9 | Accesibilidad e inclusión | Lo que se hizo en la tarea 2.9 y por qué. |
| 4.10 | Seguridad | Explicar: contraseñas cifradas con PBKDF2 y sal, token de sesión, sin secretos en el repo y protección de datos personales (Ley 1581 de 2012, Habeas Data). |
| 4.11 | Plan de marketing | Público, canales (WhatsApp, Facebook, volantes en el barrio, Google Maps), mensaje y 3 acciones. |
| 4.12 | Sostenibilidad | Impacto ambiental del reciclaje y cómo la web lo apoya (kilos reciclados en el panel). |
| 4.13 | Monetización | Por ejemplo: la web es gratis y la chatarrería gana con el margen de compraventa; a futuro, anuncios de empresas recicladoras. |
| 4.14 | 3 métricas de éxito | Usuarios registrados, cotizaciones realizadas y kilos cotizados (las mismas del panel admin), cada una con una meta. |
| 4.15 | Localización / i18n | Lo que se hizo en la tarea 2.6. |
| 4.16 | SEO y optimización | Lo que se hizo en 2.8 y 2.10. |
| 4.17 | Metodología ágil | Kanban en Trello (o GitHub Projects): columnas, tarjetas y capturas; y por qué Kanban (equipo pequeño, poco tiempo, flujo continuo). |
| 4.18 | API externa | Qué es API Ninjas – Metals Price, qué datos trae (precio internacional del cobre y del aluminio), cómo lo usamos (porcentaje de pago) y qué pasa si falla (último precio guardado o precio manual). |
| 4.19 | Notificaciones push | Lo que se hizo en la tarea 2.7. |

Ojo: las **pruebas funcionales, de rendimiento (Lighthouse) y de compatibilidad entre navegadores** las hacen los compañeros de DevOps. Tú solo enlazas sus resultados en el documento.

---

## 8. Cómo trabajamos en Git

1. Nunca trabajar directo en `main`.
2. Una rama por tarea: `feature/frontend-precios`, `feature/i18n`, `docs/proyecto-integrador`, etc.
3. Commits pequeños y con un mensaje claro: `agrega cotizador en precios.html`.
4. Pull Request hacia `main` y **otra persona lo revisa dejando al menos un comentario técnico** (lo pide Desarrollo II).

Dudas sobre la API: pregúntale a Cristhian **antes** de inventarte un endpoint.
