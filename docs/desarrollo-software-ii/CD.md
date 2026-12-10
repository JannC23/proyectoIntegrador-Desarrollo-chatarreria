# Entrega Continua (CD)

Este documento describe el flujo de entrega continua para el backend de la chatarrería.

## Flujo de despliegue

1. **Revisión y merge a `main`:** Todo cambio entra mediante Pull Request con revisión de otro integrante del equipo.
2. **Integración Continua (CI):** Al hacer push o merge a `main`, el workflow `.github/workflows/ci.yml` compila el proyecto en Java 21, ejecuta las pruebas con `./gradlew build` y verifica que todo pase en verde.
3. **Construcción de la imagen Docker:** Una vez el CI pasa en verde, se construye la imagen multi-stage definida en `backend/Dockerfile` (`eclipse-temurin:21-jdk` para compilar y `eclipse-temurin:21-jre` para ejecutar).
4. **Publicación en GitHub Container Registry (GHCR):** La imagen se etiqueta y se publica en `ghcr.io/<owner>/<repo>/chatarreria-backend:latest` autenticándose con el token automático `GITHUB_TOKEN` (con permiso `packages: write`).
5. **Despliegue en el servidor:** En el entorno destino, que ya cuenta con el archivo `backend/.env` y el `docker-compose.yml`, se actualiza y reinicia el servicio sin perder los datos del volumen `/app/data`:

```bash
docker compose pull
docker compose up -d
```

## Manejo de secretos

- **En local:** Las variables sensibles viven únicamente en `backend/.env` (ignorado por Git en `backend/.gitignore`). En el repositorio solo existe `backend/.env.ejemplo`.
- **En la imagen Docker:** Nunca se copian archivos `.env` ni claves dentro de la imagen; se inyectan en tiempo de ejecución mediante `env_file` en `docker-compose.yml` o con `-e` / `--env-file`.
- **En GitHub Actions:** Los valores sensibles se configuran en **Settings → Secrets and variables → Actions** del repositorio:
  - `ADMIN_PASSWORD`: contraseña inicial del usuario administrador.
  - `METALS_API_KEY`: clave de API Ninjas para consultar precios internacionales.
