# Decisiones de diseño – Backend Chatarrería

## 1. Responsabilidades (qué hace cada clase)

El backend sigue la misma organización del ejemplo de clase (`DeliveryCostCalculator`, `DeliveryService`, `DeliveryHttpServer`, `DeliveryApp`). Todo está en `backend/src/main/java`:

| Clase | Responsabilidad | Equivale en la clase a |
|---|---|---|
| `ReglasNegocio` | Validar las reglas R1, R2 y R3 y hacer los cálculos (precio de compra y total). No depende de nada. | `DeliveryCostCalculator` |
| `ChatarreriaService` | El recorrido principal: listar materiales con su precio, editar un material, cotizar, listar cotizaciones y calcular métricas. | `DeliveryService` |
| `UsuarioService` | Registro, inicio de sesión, cifrado de contraseñas y permisos (R4). | — |
| `PreciosExternos` | Lo único que habla con la API externa. Guarda el precio y maneja los fallos. | — |
| `Almacen` | Guardar y leer los datos en archivos de texto (`data/*.txt`). | — |
| `ChatarreriaHttpServer` | Recibir las peticiones HTTP, llamar al servicio que corresponde y responder en JSON. No tiene reglas de negocio. | `DeliveryHttpServer` |
| `ChatarreriaApp` | El `main`: lee la configuración, arma todo y arranca el servidor. | `DeliveryApp` |
| `Usuario`, `Material`, `Cotizacion`, `PrecioInternacional` | Los datos (records de Java). | — |
| `Config`, `Json`, `ErrorNegocio` | Utilidades: leer variables y `.env`, escribir JSON, y errores con su código HTTP. | — |

## 2. Dependencias

```
Frontend (HTML/JS) ──HTTP──► ChatarreriaHttpServer ──► ChatarreriaService ──► ReglasNegocio
                                     │                    │      │
                                     └──► UsuarioService ─┤      └──► PreciosExternos ──► API Ninjas
                                                          ▼              │
                                                       Almacen ◄─────────┘
                                                          │
                                                   data/*.txt (archivos)
```

- **Sin librerías externas:** todo viene con Java 21 (`HttpServer`, `HttpClient`, cifrado PBKDF2, archivos). La única dependencia es JUnit, y solo para las pruebas. Por eso el Dockerfile puede ser igual al de la clase 7 (`java -cp classes ChatarreriaApp`).
- **Una sola API externa**, API Ninjas, y solo `PreciosExternos` la conoce.
- Cada clase recibe lo que necesita por el constructor. Así, en las pruebas se puede usar una carpeta de datos temporal o una URL falsa para la API.

## 3. Riesgos

| # | Riesgo | Qué hicimos |
|---|---|---|
| 1 | **La API externa se cae, responde lento o se acaba la cuota gratis.** | Se consulta al arrancar y cada 6 horas, no en cada petición. Espera máximo 10 s, con un segundo intento. El último precio queda guardado (caché). Si falla, se usa la caché y, si nunca respondió, el precio manual. La app nunca se cae y deja un `WARNING` en el log. |
| 2 | **El precio internacional no es el precio de la chatarra en Colombia.** | No se usa directamente: la chatarrería paga un **porcentaje** (entre 10 % y 90 %, regla R3) que el admin ajusta. Los materiales sin referencia tienen precio manual. |
| 3 | **Seguridad de las cuentas.** | Contraseñas cifradas con PBKDF2 y una sal distinta por usuario. Token aleatorio por sesión. Solo el ADMIN edita (R4). La clave de la API y la contraseña del admin están en variables de entorno (`.env` fuera de Git). Los logs no tienen correos, contraseñas, tokens ni la clave. *Limitaciones aceptadas:* el token no vence y las sesiones se pierden al reiniciar (hay que volver a iniciar sesión). |
| 4 | **Archivos de texto en lugar de una base de datos.** | Para el alcance del proyecto (pocos usuarios) es suficiente, se entiende fácil y no requiere instalar nada. Toda la lectura y escritura está en `Almacen`, así que cambiar a una base de datos solo tocaría esa clase. *Limitación:* no está pensado para muchos usuarios escribiendo al mismo tiempo. |

## 4. Decisión priorizada: caché del precio internacional + porcentaje de pago

**Decisión:** el precio internacional se guarda en `data/precios.txt` y se actualiza cada 6 horas. El precio de compra se calcula como `precio internacional × porcentaje`. No se llama a la API en cada petición.

| Beneficio | Costo o limitación |
|---|---|
| Las respuestas son rápidas, porque no se espera a la API externa. | El precio puede tener unas horas de atraso. Además, el plan gratis da el cierre del día. |
| Se gastan muy pocas consultas: 2 metales × 4 veces al día. Cabe en el plan gratis. | Hay que saber si el dato es `API`, `CACHE` o `MANUAL` y mostrarlo. |
| Si la API falla, la app sigue funcionando con el último precio. Es el escenario de fallo. | El admin tiene que revisar de vez en cuando los porcentajes y los precios manuales. |

Para una chatarrería, un precio con unas horas de atraso es aceptable: los precios de compra no cambian minuto a minuto.

## 5. Principios SOLID (solo donde se justifican)

- **Responsabilidad única (S):** cada clase tiene un solo propósito. `PreciosExternos` es lo único que habla con la API externa, `Almacen` lo único que toca archivos y `ReglasNegocio` solo valida y calcula. Si cambia el proveedor de precios o la forma de guardar, se toca una sola clase.
- No se crearon interfaces ni capas extra: con una sola implementación de cada cosa no aportan nada, y el enunciado pide no agregar capas que no contribuyan.

## 6. Escenario de fallo demostrado

**Cómo reproducirlo:** arrancar el backend con una URL inválida para la API externa:

```powershell
$env:METALS_API_URL = "http://localhost:1/no-existe"; .\gradlew.bat run
```

**Qué pasa:**
1. En el log aparece:
   ```
   WARNING PreciosExternos - No se pudo consultar el precio internacional de COBRE: java.net.ConnectException. Se usará el último precio guardado o el manual.
   ```
2. `GET /health` responde `{"status":"UP","almacenamiento":"UP","preciosExternos":"CACHE"}`, o `MANUAL` si la API nunca había respondido.
3. `GET /api/materiales` sigue funcionando. Cobre, bronce y aluminio salen con `"fuentePrecio":"CACHE"`.
4. Cotizar sigue funcionando con ese precio.
5. Al quitar la URL inválida y reiniciar, vuelve a `"preciosExternos":"API"`.

**Cómo ayudan las evidencias a investigarlo:** `/health` dice *qué* parte falla (la API externa, no la app ni el almacenamiento) y el log dice *por qué* (no se pudo conectar, código de error de la API o falta la clave).

### Evidencia (prueba real del 8 de diciembre de 2026)

| Momento | `/health` → `preciosExternos` | Cobre: paga / internacional | Log |
|---|---|---|---|
| 1. API funcionando | `API` | 25.628 / 42.713 COP/kg | `INFO PreciosExternos - Precio internacional de COBRE actualizado: 42713 COP/kg` |
| 2. API caída (URL inválida) | `CACHE` | 25.628 / 42.713 COP/kg (último guardado) | `WARNING PreciosExternos - No se pudo consultar el precio internacional de COBRE: java.net.ConnectException. Se usará el último precio guardado o el manual.` |
| 3. API arreglada y reinicio | `API` | 25.628 / 42.713 COP/kg | `INFO PreciosExternos - Precio internacional de COBRE actualizado: 42713 COP/kg` |

Con la API caída se cotizaron 10 kg de cobre sin problema: `{"material":"Cobre","kilos":10.0,"precioKg":25628,"totalCop":256280}`.
Se revisaron los logs y los archivos de datos de todas las corridas: la clave de la API no aparece en ninguno.

**Ajuste hecho gracias a las pruebas:** a veces la primera conexión a la API fallaba por tiempo de espera, aunque la siguiente funcionaba. Se agregó un segundo intento y, después del cambio, tres arranques seguidos desde cero trajeron los dos precios.

## 7. Logs

Formato de una línea: `fecha hora NIVEL Clase - mensaje`.

- `INFO`: admin creado, usuario registrado (solo el id), inicio de sesión (solo el id), material editado, cotización creada y precio internacional actualizado.
- `WARNING`: inicio de sesión fallido (sin mostrar el correo), API externa no disponible y admin no creado por falta de `ADMIN_PASSWORD`.
- `SEVERE`: errores inesperados (500, con el detalle técnico) y carpeta de datos no disponible.
- **Nunca** se registran contraseñas, tokens, la clave de la API ni correos.
