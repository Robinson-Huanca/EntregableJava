# StreamFlix – Sistema de recomendación de películas

Aplicación web en Java (JSP + Tomcat 10) con MySQL. Recomienda películas combinando filtrado colaborativo,
filtrado por contenido, árbol de géneros y popularidad (usa Weka).

## Probarla
- **Online:** (pega aquí el link de Railway cuando lo tengas)
- **Cuenta de prueba:** entra a *Crear cuenta* y regístrate con cualquier correo (el registro funciona al instante).

## Funciones
Registro e inicio de sesión · recomendaciones personalizadas · calificar películas · encuesta de satisfacción.

## Correrla en tu PC
Con Docker (lo más simple):

    docker compose up --build

y abre http://localhost:8080

## Publicarla en internet
Mira `DESPLIEGUE.md` (Railway, paso a paso).

## Estructura
- `src/main/java` – lógica (DATOS, LOGICA, PRESENTACION)
- `src/main/webapp` – páginas JSP y estilos
- `database/streamflix.sql` – base de datos con datos de ejemplo
- `Dockerfile`, `docker-compose.yml` – ejecución y despliegue
