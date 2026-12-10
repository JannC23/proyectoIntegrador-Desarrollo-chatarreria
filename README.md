# Chatarrería – Precios y cotizaciones de material reciclable

Proyecto compartido de **Proyecto Integrador I** y **Desarrollo de Software II** (Univalle).

## 1. Necesidad que resuelve

Quien vende chatarra o material reciclable normalmente no sabe cuánto le van a pagar hasta que llega a la chatarrería. Esta web:

- muestra el **precio actual por kg** de cada material;
- calcula los precios de cobre, bronce y aluminio a partir del **precio internacional del metal** (API externa), así que se actualizan solos;
- deja **cotizar** antes de ir: material + kilos → total en pesos;
- le da al administrador un **panel** para ajustar precios, crear vendedores y ver métricas (operaciones, compras, ventas, kilos).

## 2. Estructura

```
/            → frontend: HTML + CSS + JS con Bootstrap 5.3.8 (index.html, precios, contacto...)
/backend     → API REST en Java 21 puro: HttpServer de Java, sin librerías (Gradle + JUnit 5)
/docs        → documentación (contrato de la API, decisiones de diseño, Desarrollo II)
```

Documentos importantes:
- [docs/CONTRATO_API.md](docs/CONTRATO_API.md): endpoints, reglas de negocio y variables de entorno.
- [docs/DECISIONES_DISENO.md](docs/DECISIONES_DISENO.md): responsabilidades, riesgos, decisión priorizada y escenario de fallo.
- [docs/desarrollo-software-ii/CD.md](docs/desarrollo-software-ii/CD.md): flujo de entrega continua y manejo de secretos.

## 3. Configurar

Requisitos: **Java 21** (no hace falta instalar Gradle, el proyecto trae `gradlew`).

> Si al compilar sale `JAVA_HOME is set to an invalid directory`, apunta `JAVA_HOME` a la carpeta de tu Java 21
> (por ejemplo `C:\Program Files\Eclipse Adoptium\jdk-21...`).

1. Entra a la carpeta `backend`.
2. Copia `.env.ejemplo` como `.env` y llena los valores:
   - `ADMIN_PASSWORD`: contraseña del usuario administrador (`admin@chatarreria.local`).
   - `METALS_API_KEY`: clave gratis de [API Ninjas](https://api-ninjas.com). Sin ella la app funciona, pero con precios manuales.
3. El archivo `.env` **no se sube a Git** (está en `.gitignore`).

## 4. Ejecutar

**Backend:**
```bash
cd backend
./gradlew run          # Windows: .\gradlew.bat run
```
Queda en `http://localhost:8080`. Los datos se guardan en archivos de texto en `backend/data/` (la carpeta se crea sola) y no se pierden al reiniciar.

**Frontend:** abre `index.html` con **Live Server** de VS Code (`http://127.0.0.1:5500`).

## 5. Probar

- Salud del sistema: abre `http://localhost:8080/health` → `{"status":"UP","almacenamiento":"UP","preciosExternos":"API"}` (o `CACHE` / `MANUAL` si no hay clave de API).
- Ver precios: `http://localhost:8080/api/materiales`.
- Cotización pública (estimación sin sesión) e inicio de sesión de personal desde la terminal:
  ```bash
  # 1. estimar 25 kg de cobre (público, no requiere token)
  curl -d "cantidadRenglones=1&materialId_0=1&kilos_0=25" http://localhost:8080/api/cotizaciones
  # 2. iniciar sesión como administrador (devuelve un token)
  curl -d "email=admin@chatarreria.local&password=tu_clave" http://localhost:8080/api/auth/login
  # 3. registrar una operación de compra (requiere token de ADMIN o VENDEDOR)
  curl -H "Authorization: Bearer <token>" -d "tipo=COMPRA&cantidadRenglones=1&materialId_0=1&kilos_0=25" http://localhost:8080/api/operaciones
  ```
- Pruebas automáticas: `cd backend && ./gradlew test`.

## 6. Cómo probar y ejecutar con Docker

1. Crea `backend/.env` a partir de `backend/.env.ejemplo`:
   ```bash
   cp backend/.env.ejemplo backend/.env
   ```
   En Windows PowerShell:
   ```powershell
   Copy-Item backend\.env.ejemplo backend\.env
   ```
2. Ejecuta las pruebas unitarias y de integración del backend:
   ```bash
   cd backend && ./gradlew test
   ```
3. Ejecución local sin Docker:
   ```bash
   cd backend && ./gradlew run
   ```
   Luego abre `index.html` con Live Server (`http://127.0.0.1:5500`).
4. Ejecución completa con Docker (backend en `http://localhost:8080` y frontend en `http://localhost:8081`):
   ```bash
   docker compose up --build
   ```
