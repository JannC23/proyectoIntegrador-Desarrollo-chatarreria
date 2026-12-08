# Contrato de la API – Chatarrería

Este documento es el acuerdo entre quien hace el backend, quien hace el frontend y quien hace las pruebas.
**Si algo de aquí cambia, se avisa al grupo antes de cambiarlo.**

## 1. Tecnología (la misma de las clases de Desarrollo de Software II)

| Cosa | Elección |
|---|---|
| Lenguaje | Java 21, **sin frameworks ni librerías externas** |
| Servidor HTTP | `HttpServer`, el que trae Java (como `DeliveryHttpServer` de la clase 5) |
| Construcción | Gradle Wrapper (`gradlew`), con `build.gradle.kts` como el de la clase 5 |
| Almacenamiento | Archivos de texto en la carpeta `backend/data/` → los datos **no se pierden** al reiniciar |
| Contraseñas | Cifradas con PBKDF2 + sal (viene incluido en Java; nunca se guardan en texto plano) |
| API externa | **API Ninjas – Metals Price**: precio internacional del cobre y del aluminio |
| Pruebas | JUnit 5 |

Estructura del repo:

```
/                  ← frontend (HTML, CSS, JS que ya existe)
/backend           ← API en Java (Gradle)
/docs              ← documentación
```

## 2. Idea principal: precios de compra calculados con el mercado internacional

No existe una API pública con precios de chatarra en Colombia. Por eso usamos el **precio internacional del metal** y la chatarrería paga **un porcentaje** de ese precio, que es como funcionan las chatarrerías de verdad.

```
precio de compra (COP/kg) = precio internacional (COP/kg) × porcentaje de pago
```

Ejemplo (precio real del 8 dic 2026): el cobre está a 42.713 COP/kg en el mercado internacional y la chatarrería paga el 60 % → **25.628 COP/kg**.

- **Materiales con referencia internacional** (cobre, bronce y aluminio): el precio se calcula solo. El admin solo cambia el porcentaje.
- **Materiales sin referencia** (hierro, cartón y PET): el admin pone el precio a mano.

### API externa usada

- Proveedor: API Ninjas (`https://api.api-ninjas.com/v1/metalsprice`). Clave gratis, sin tarjeta.
- Petición: `GET ?metal=copper&currency=COP&unit=kg` (y `metal=aluminum`), con el encabezado `X-Api-Key`.
- Devuelve el precio directamente en **COP por kg**. Del JSON de respuesta solo se usa el campo `price`.
- El backend la consulta **al arrancar y cada 6 horas**, y guarda el resultado en `data/precios.txt`. Si la primera conexión falla, lo intenta una segunda vez.
- **Es la única API externa del proyecto.**

### Si la API externa falla (escenario de fallo)

1. Se usa el **último precio guardado** → `fuentePrecio: "CACHE"`.
2. Si nunca se ha guardado ninguno, se usa el **precio manual** del material → `fuentePrecio: "MANUAL"`.
3. La app **nunca se cae** por culpa de la API externa, y se escribe un log `WARNING`.

## 3. Cómo correr el backend

```bash
cd backend
./gradlew run        # en Windows: .\gradlew.bat run
```

Queda en `http://localhost:8080`. Probar con `http://localhost:8080/health`.

El frontend se abre con Live Server (`http://127.0.0.1:5500`). El backend ya permite peticiones (CORS) desde ese origen.

## 4. Configuración (variables de entorno, sin secretos en el repo)

Cada valor se busca primero como variable de entorno, después en el archivo `backend/.env` y, si no está, se usa el valor por defecto.

| Variable | Para qué | Valor por defecto |
|---|---|---|
| `PORT` | Puerto del backend | `8080` |
| `DATA_DIR` | Carpeta donde se guardan los datos | `data` |
| `ADMIN_EMAIL` | Correo del admin que se crea al arrancar | `admin@chatarreria.local` |
| `ADMIN_PASSWORD` | Contraseña del admin | *(sin valor: si falta, no se crea el admin y sale un WARNING en el log)* |
| `METALS_API_URL` | URL de la API de metales | `https://api.api-ninjas.com/v1/metalsprice` |
| `METALS_API_KEY` | Clave de API Ninjas (**secreto**) | *(sin valor: si falta, se usa CACHE o MANUAL)* |
| `FRONTEND_ORIGIN` | Orígenes permitidos (CORS), separados por coma | `http://127.0.0.1:5500,http://localhost:5500` |

En el repo solo va `backend/.env.example` con valores de ejemplo. El `.env` real **no se sube**, y menos la clave de la API.

## 5. Datos (tipos de información relacionados)

```
Usuario (id, nombre, email, hash, sal, rol: ADMIN | CLIENTE)          → data/usuarios.txt
   │ 1
   │ hace
   │ N
Cotizacion (id, usuarioId, materialId, kilos, precioKg, totalCop, fecha) → data/cotizaciones.txt
   │ N
   │ es de
   │ 1
Material (id, nombre, categoria, referencia: COBRE | ALUMINIO | vacío,
          porcentajePago, precioManualKg, actualizado)                 → data/materiales.txt

PrecioInternacional (referencia, precioKgCop, actualizado, fuente)     → data/precios.txt (caché de la API)
```

Materiales iniciales (precios **de referencia**; el admin los ajusta):

| id | Material | Referencia | % de pago | Precio manual |
|---|---|---|---|---|
| 1 | Cobre | COBRE | 60 % | 25.000 |
| 2 | Bronce | COBRE | 40 % | 18.000 |
| 3 | Aluminio | ALUMINIO | 45 % | 4.500 |
| 4 | Hierro / chatarra | — | — | 900 |
| 5 | Cartón | — | — | 500 |
| 6 | PET | — | — | 1.200 |

(El precio manual de los materiales con referencia solo se usa si la API nunca ha respondido.)

## 6. Reglas de negocio

| Regla | Válido | Rechazado | Caso límite |
|---|---|---|---|
| **R1.** Precio manual por kg entre 1 y 100.000 COP | 4.500 | 0, -10, 150.000 | 1 y 100.000 se aceptan |
| **R2.** Kilos de una cotización entre 0,1 y 1.000 | 25 | 0, -5, 1.500, "abc" | 0,1 y 1.000 se aceptan; 1.000,1 se rechaza |
| **R3.** Porcentaje de pago entre 10 % y 90 % (materiales con referencia) | 60 | 5, 95 | 10 y 90 se aceptan |
| **R4.** Solo un ADMIN edita materiales y ve las métricas | admin edita | cliente intenta editar → 403 | — |

Además se validan los datos del registro: nombre obligatorio, correo con formato válido y no repetido, y contraseña de mínimo 6 caracteres.

## 7. Cómo se envían los datos

Las peticiones `POST` y `PUT` envían los datos **como formulario**, no como JSON:

```js
fetch(API_URL + "/api/auth/login", {
  method: "POST",
  body: new URLSearchParams({ email: "ana@mail.com", password: "123456" })
});
```

Las **respuestas** sí son siempre JSON.

## 8. Autenticación (sencilla)

1. `POST /api/auth/login` devuelve un `token`.
2. El frontend lo guarda en `localStorage`.
3. En las peticiones que lo piden se envía el encabezado:
   `Authorization: Bearer <token>`
4. Las sesiones viven en memoria: si el backend se reinicia, hay que volver a iniciar sesión. Si el backend responde `401`, el frontend debe mandar al usuario al login.

## 9. Endpoints

Montos en COP como número entero.

| Método | Ruta | Auth | Datos que se envían | Respuesta |
|---|---|---|---|---|
| GET | `/health` | No | — | `200` `{"status":"UP","almacenamiento":"UP","preciosExternos":"API"}` (`preciosExternos`: `API`, `CACHE` o `MANUAL`). Si no se puede guardar en `data/`, responde `503` con `"status":"DOWN"`. |
| POST | `/api/auth/registro` | No | `nombre`, `email`, `password` | `201` `{"id":2,"nombre":"Ana","email":"ana@mail.com","rol":"CLIENTE"}` |
| POST | `/api/auth/login` | No | `email`, `password` | `200` `{"token":"a1b2...","nombre":"Ana","rol":"CLIENTE"}` |
| GET | `/api/materiales` | No | — | `200` lista de materiales (ver abajo) |
| PUT | `/api/materiales/{id}` | ADMIN | `precioManualKg` y, si el material tiene referencia, `porcentajePago` | `200` el material editado |
| POST | `/api/cotizaciones` | Sí | `materialId`, `kilos` (acepta `0.5` o `0,5`) | `201` la cotización (ver abajo) |
| GET | `/api/cotizaciones` | Sí | — | `200` lista: el ADMIN ve todas y el CLIENTE solo las suyas, las más recientes primero |
| GET | `/api/admin/metricas` | ADMIN | — | `200` métricas (ver abajo) |

### Material **con** referencia
```json
{
  "id": 1,
  "nombre": "Cobre",
  "categoria": "No ferroso",
  "referencia": "COBRE",
  "porcentajePago": 60,
  "precioManualKg": 25000,
  "precioInternacionalKg": 42713,
  "precioKg": 25628,
  "fuentePrecio": "API",
  "actualizado": "2026-12-08T16:55:27"
}
```

### Material **sin** referencia
```json
{
  "id": 4,
  "nombre": "Hierro / chatarra",
  "categoria": "Ferroso",
  "referencia": null,
  "porcentajePago": null,
  "precioManualKg": 900,
  "precioInternacionalKg": null,
  "precioKg": 900,
  "fuentePrecio": "MANUAL",
  "actualizado": "2026-12-08T16:55:27"
}
```
`precioKg` es **siempre** el precio que paga la chatarrería. Es el que se muestra y el que se usa para cotizar.

### Cotización
```json
{
  "id": 7,
  "usuario": "Ana",
  "material": "Cobre",
  "kilos": 25.0,
  "precioKg": 25628,
  "totalCop": 640700,
  "fecha": "2026-12-08T16:55:27"
}
```

### Métricas (panel admin)
```json
{
  "totalUsuarios": 12,
  "totalCotizaciones": 40,
  "kilosCotizados": 1530.5,
  "kilosPorMaterial": [
    {"material": "Aluminio", "kilos": 820.5},
    {"material": "Cobre", "kilos": 300.0}
  ]
}
```

## 10. Errores

Siempre con el mismo formato:
```json
{"error": "Los kilos deben estar entre 0,1 y 1000"}
```

| Código | Cuándo |
|---|---|
| 400 | Dato inválido (falla R1, R2, R3 o una validación) |
| 401 | Falta el token o es inválido, o el login es incorrecto |
| 403 | Usuario sin permiso (falla R4) |
| 404 | No existe el material o la ruta |
| 409 | Ya existe una cuenta con ese correo |
| 500 | Error inesperado (queda en el log del backend) |

El frontend debe **mostrar el texto de `error` al usuario** tal cual.
