# Chatarrería – Precios y cotizaciones de material reciclable

Proyecto compartido de **Proyecto Integrador I** y **Desarrollo de Software II** (Univalle).

## 1. Necesidad que resuelve

Quien vende chatarra o material reciclable normalmente no sabe cuánto le van a pagar hasta que llega a la chatarrería. Esta web:

- muestra el **precio actual por kg** de cada material;
- calcula los precios de cobre, bronce y aluminio a partir del **precio internacional del metal** (API externa), así que se actualizan solos;
- deja **cotizar** antes de ir: material + kilos → total en pesos;
- le da al administrador un **panel** para ajustar precios y ver métricas (usuarios, cotizaciones, kilos).

## 2. Estructura

```
/            → frontend: HTML + CSS + JS con Bootstrap 5.3.8 (index.html, precios, contacto...)
/backend     → API REST en Java 21 puro: HttpServer de Java, sin librerías (Gradle + JUnit 5)
/docs        → documentación (contrato de la API, decisiones de diseño, tareas del equipo)
```

Documentos importantes:
- [docs/CONTRATO_API.md](docs/CONTRATO_API.md): endpoints, reglas de negocio y variables de entorno.
- [docs/DECISIONES_DISENO.md](docs/DECISIONES_DISENO.md): responsabilidades, riesgos, decisión priorizada y escenario de fallo.

## 3. Configurar

Requisitos: **Java 21** (no hace falta instalar Gradle, el proyecto trae `gradlew`).

> Si al compilar sale `JAVA_HOME is set to an invalid directory`, apunta `JAVA_HOME` a la carpeta de tu Java 21
> (por ejemplo `C:\Program Files\Eclipse Adoptium\jdk-21...`).

1. Entra a la carpeta `backend`.
2. Copia `.env.example` como `.env` y llena los valores:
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

- Salud del sistema: abre `http://localhost:8080/health` → `{"status":"UP","almacenamiento":"UP","preciosExternos":"API"}`.
- Ver precios: `http://localhost:8080/api/materiales`.
- Cotizar desde la terminal:
  ```bash
  # 1. registrarse
  curl -d "nombre=Ana&email=ana@mail.com&password=123456" http://localhost:8080/api/auth/registro
  # 2. iniciar sesión (devuelve un token)
  curl -d "email=ana@mail.com&password=123456" http://localhost:8080/api/auth/login
  # 3. cotizar 25 kg de cobre
  curl -H "Authorization: Bearer <token>" -d "materialId=1&kilos=25" http://localhost:8080/api/cotizaciones
  ```
- Pruebas automáticas: `cd backend && ./gradlew test`.
