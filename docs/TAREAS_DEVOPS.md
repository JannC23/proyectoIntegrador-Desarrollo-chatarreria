# Tareas – Compañeros DevOps (pruebas, CI, Docker, CD)

**Fecha límite: viernes 11 de diciembre.** Todo lo más sencillo posible: lo tenemos que poder explicar en la sustentación.

Primero lean **[`docs/CONTRATO_API.md`](CONTRATO_API.md)**: ahí están la tecnología (Java 21 puro + Gradle + JUnit 5, **igual que el proyecto `Delivery` de las clases 5 a 8**), los endpoints, las reglas de negocio y las variables de entorno.

El backend vive en `backend/` y **ya está funcionando** en `main` (se hizo en la rama `cristhian-backend` y se unió con el PR #5). Las clases son las mismas piezas del ejemplo de clase: `ReglasNegocio` (≈ `DeliveryCostCalculator`), `ChatarreriaService` (≈ `DeliveryService`), `ChatarreriaHttpServer` (≈ `DeliveryHttpServer`) y `ChatarreriaApp` (≈ `DeliveryApp`). Las pruebas van en `backend/src/test/java`.

## Tareas

| # | Tarea | Para qué materia | Listo cuando… |
|---|---|---|---|
| D1 | **Pruebas unitarias (JUnit 5)** de `ReglasNegocio`: reglas R1–R3 y los cálculos `precio internacional × porcentaje` y `precio × kilos` | Desarrollo II | Para cada regla hay al menos un caso **válido**, uno **rechazado** y uno **límite** (la tabla está en el contrato, sección 6). Ej.: kilos 1000 → ok; 1000,1 → error; 0 → error. |
| D2 | **Prueba de integración** (como `DeliveryServiceIntegrationTest`) y **de recorrido HTTP** (como `DeliveryEndToEndTest`) | Desarrollo II | Integración: `ChatarreriaService` + `UsuarioService` + `Almacen` con una carpeta temporal (`@TempDir`): registrar → cotizar → la cotización aparece en `listarCotizaciones`, y sigue ahí al crear un `Almacen` nuevo sobre la misma carpeta (persistencia). Recorrido HTTP: arrancar `ChatarreriaHttpServer` en el puerto 0 y llamar con `HttpClient` a `/health`, a login y a `/api/cotizaciones`, revisando códigos y respuestas (R4 → 403). |
| D3 | **Prueba del escenario de fallo** | Desarrollo II | Con `METALS_API_URL` apuntando a una URL inválida (o sin `METALS_API_KEY`), `/api/materiales` responde con `fuentePrecio` `CACHE` o `MANUAL`, `/health` lo indica y la app no se cae. En las pruebas **no se llama a la API real**: se usa una URL falsa o un *mock*, para no gastar la cuota gratis. |
| D4 | **GitHub Actions – CI** (`.github/workflows/ci.yml`) | Desarrollo II | Se ejecuta en cada push y PR a `main`: Java 21 → `./gradlew build` dentro de `backend/` (compila y corre las pruebas) → sube el `.jar` de `backend/build/libs/` como **artefacto identificable** (`chatarreria-api-${{ github.sha }}`) y el reporte de pruebas. El check aparece en verde en los PR. |
| D5 | **Dockerfile** del backend (`backend/Dockerfile`) | Desarrollo II | **Igual al de la clase 7:** etapa 1 `eclipse-temurin:21-jdk` con `./gradlew clean build`, etapa 2 `eclipse-temurin:21-jre` copiando `build/classes/java/main` y `CMD ["java", "-cp", "classes", "ChatarreriaApp"]`. No necesita librerías. Expone el 8080, usa `DATA_DIR=/app/data` con un volumen para no perder los datos y las variables se pasan con `-e` o `--env-file` (nunca dentro de la imagen). |
| D6 | **docker-compose.yml** (raíz) | Desarrollo II | `docker compose up` levanta el backend y el frontend (un `nginx:alpine` que sirve los HTML). Las variables se leen de `.env`. |
| D7 | **CD documentado** (`docs/CD.md`) | Desarrollo II | Explica el flujo: merge a `main` → CI en verde → se construye la imagen Docker → se publica (GHCR con `GITHUB_TOKEN`) → despliegue con `docker compose pull && docker compose up -d`. Con documentarlo basta; si sobra tiempo, el workflow que publica la imagen. |
| D8 | **Configuración sin secretos** | Las dos | `backend/.env.example` con valores de ejemplo; `.env` y `data/` ya están en `backend/.gitignore`; en Actions, `ADMIN_PASSWORD` y `METALS_API_KEY` como *GitHub Secrets*. |
| D9 | **Pruebas funcionales documentadas** (`docs/pruebas/funcionales.md`) | Proyecto Integrador | Tabla: caso, pasos, resultado esperado, resultado obtenido (✔/✘). Mínimo: registro, login, ver precios, cotizar, editar precio como admin, error de kilos y cambio de idioma. |
| D10 | **Pruebas de rendimiento** (`docs/pruebas/rendimiento.md`) | Proyecto Integrador | Informe de **Lighthouse** de `index.html` y de la página de precios: capturas **antes y después** de la optimización que hace el frontend (tarea 2.10). Puntajes de rendimiento, accesibilidad, buenas prácticas y SEO. |
| D11 | **Compatibilidad multiplataforma** (`docs/pruebas/compatibilidad.md`) | Proyecto Integrador | Tabla con Chrome, Firefox, Edge y un celular (Android o iPhone): qué se probó, si funciona y una captura. |
| D12 | **README: sección "Cómo probar / Docker"** | Las dos | Comandos para correr las pruebas (`./gradlew test`) y para levantar todo con Docker. El resto del README lo hace Cristhian. |
| D13 | **Revisión de PRs** | Desarrollo II | Cada uno revisa al menos un PR de otra persona y deja un comentario técnico de verdad (no solo "ok"). |

## Lo que necesitan de nosotros

- Estructura `backend/` con `gradlew` → ya está en `main`.
- Endpoints y variables de entorno → ya están en el contrato.
- Si un test descubre un error, abran un *issue* o avísenle a Cristhian.

## Git

Ramas como `devops/ci`, `devops/docker`, `test/reglas`. PR a `main` con revisión de otra persona.
