# Arquitectura, Pruebas y Operación — Desarrollo de Software II

Consolidado técnico de arquitectura, cobertura de pruebas, flujo de CI/CD y diagnóstico de fallos del sistema de chatarrería.

## 1. Responsabilidades, dependencias y riesgos

La arquitectura del backend en `backend/src/main/java/` separa la lógica de negocio de la entrada HTTP, el acceso a archivos y la API externa (detalle completo en [DECISIONES_DISENO.md](../DECISIONES_DISENO.md)):

- **Entrada HTTP:** `ChatarreriaHttpServer` traduce formularios HTTP y tokens `Bearer` en llamadas a los servicios y responde JSON.
- **Lógica y reglas:** `ReglasNegocio` valida rangos y redondeos (R1–R3, R5) sin dependencias externas; `ChatarreriaService` y `UsuarioService` orquestan materiales, operaciones, roles (R4, R6) y métricas.
- **Persistencia e integración:** `Almacen` lee y escribe en `backend/data/*.txt`; `PreciosExternos` es el único módulo que consulta API Ninjas – Metals Price.

### Riesgos técnicos identificados

1. **Indisponibilidad o límite de cuota en la API externa de metales (Riesgo priorizado):**
   - **Decisión:** consultar la API al iniciar y cada 6 horas, persistiendo el último valor en `data/precios.txt` (`CACHE`) y manteniendo un precio de respaldo (`MANUAL`) multiplicado por el porcentaje configurable (`10 %–90 %`).
   - **Beneficio:** la consulta pública y las operaciones nunca se bloquean si falla el proveedor externo y se consumen pocas peticiones diarias dentro del plan gratuito.
   - **Costo / limitación:** los precios derivados de la bolsa internacional pueden tener hasta 6 horas de desfase frente al mercado en vivo y requieren revisión periódica de porcentajes por parte del `ADMIN`.
2. **Concurrencia limitada en almacenamiento sobre archivos planos:**
   - **Mitigación:** centralizar toda la lectura/escritura en `Almacen` para facilitar una futura migración a base de datos relacional sin alterar `ReglasNegocio` ni `ChatarreriaHttpServer`.

## 2. Cobertura de pruebas y riesgos mitigados

| Suite de pruebas (`backend/src/test/java/`) | Qué riesgo mitiga | Cómo se identifica un fallo |
|---|---|---|
| `ReglasNegocioTest` | Cálculos erróneos en compras/ventas o aceptación de pesos, porcentajes y tarifas fuera de rango (R1–R3, R5). | Gradle marca el test en rojo indicando la aserción de estado `400` o el valor calculado esperado frente al obtenido. |
| `ChatarreriaServiceIntegrationTest` | Pérdida de materiales, usuarios u operaciones tras reiniciar la aplicación y escalamiento de privilegios de `VENDEDOR`. | Falla la verificación contra la segunda instancia de `Almacen` sobre `@TempDir` o no se lanza `ErrorNegocio` `403`. |
| `ChatarreriaHttpServerTest` | Regresiones en rutas HTTP, autenticación `Bearer`, bloqueo de registro público, ventas sin tarifa configurada y persistencia end-to-end. | Falla el código HTTP esperado (`200`, `201`, `400`, `401`, `403`) o la estructura JSON devuelta por el servidor real. |
| `PreciosExternosFalloTest` | Caída del sistema o de `/health` cuando `METALS_API_KEY` falta o la API externa no responde. | `/health` devuelve código distinto a `200` o `preciosExternos` no cambia a `MANUAL`/`CACHE`. |
| `FormatosLegadosTest` | Ruptura de compatibilidad al leer líneas antiguas de `materiales.txt` o `usuarios.txt`. | Error al reconstruir `Material` o `Usuario` desde registros previos al campo `precioVentaKg`. |

Comando local de verificación:

```bash
cd backend && ./gradlew test
```

## 3. Flujo de CI/CD, controles y artefactos

El detalle de despliegue y secretos se encuentra en [CD.md](CD.md). El pipeline en [`.github/workflows/ci.yml`](../../.github/workflows/ci.yml) distingue entre pasos automáticos y decisiones manuales:

| Etapa | Tipo | Comportamiento y control |
|---|---|---|
| Compilación y pruebas (`./gradlew build --no-daemon`) | **Automático** (en `push` y `pull_request` hacia `main`) | Si una prueba unitaria o de integración falla, el job termina con error y **bloquea la aprobación** del Pull Request. |
| Generación de artefactos (`actions/upload-artifact@v4`) | **Automático** | Publica el ejecutable versionado `chatarreria-api-${{ github.sha }}` (`backend/build/libs/*.jar`) y el reporte HTML `test-report-${{ github.sha }}` (`backend/build/reports/tests/test/`, incluso si hay fallo para facilitar el diagnóstico). |
| Revisión técnica y merge a `main` | **Decisión manual** | Requiere revisión de un compañero en el PR y confirmación del estado verde del CI. |
| Despliegue con Docker Compose (`docker compose up --build`) | **Decisión manual** | Se ejecuta en el entorno destino usando `backend/.env` fuera del repositorio y volumen persistente `chatarreria_data:/app/data`. |

## 4. Simulación documentada de escenario de fallo

Para validar observabilidad ante fallos externos, se fuerza una URL inválida de la API de metales:

```bash
METALS_API_URL=http://127.0.0.1:1/no-existe ./gradlew run
```

1. **Log generado (sin exponer secretos):**
   `WARNING PreciosExternos - No se pudo consultar el precio internacional de COBRE: java.net.ConnectException. Se usará el último precio guardado o el manual.`
2. **Respuesta de `GET /health`:**
   `{"status":"UP","almacenamiento":"UP","preciosExternos":"CACHE"}` (o `"MANUAL"` si nunca existió caché previa).
3. **Diagnóstico:** `/health` confirma que el proceso y el disco (`almacenamiento: UP`) operan con normalidad y aísla la falla en el proveedor externo (`preciosExternos`), mientras el log indica el motivo exacto (`ConnectException`) sin imprimir `METALS_API_KEY`, tokens ni correos.
