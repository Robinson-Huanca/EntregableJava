# Desplegar StreamFlix en Railway

Necesitas: cuenta de GitHub, cuenta de Railway (railway.com) y MySQL Workbench (o el cliente `mysql`).

## 1. Subir el código a GitHub
1. Crea un repositorio nuevo en GitHub (por ejemplo `streamflix`).
2. Sube el contenido de esta carpeta (la que tiene `Dockerfile`, `src/` y `database/`).

## 2. Crear el proyecto en Railway
1. En Railway: **New Project → Deploy from GitHub repo** y elige tu repositorio. Railway detecta el `Dockerfile` y construye solo.
2. En el mismo proyecto: **+ New → Database → Add MySQL**.

## 3. Conectar la app con la base de datos
En el servicio de la app (no el de MySQL) abre **Variables** y agrega estas, usando "Add Reference" / referencia al servicio MySQL:

| Variable        | Valor                     |
|-----------------|---------------------------|
| MYSQLHOST       | ${{MySQL.MYSQLHOST}}      |
| MYSQLPORT       | ${{MySQL.MYSQLPORT}}      |
| MYSQLDATABASE   | ${{MySQL.MYSQLDATABASE}}  |
| MYSQLUSER       | ${{MySQL.MYSQLUSER}}      |
| MYSQLPASSWORD   | ${{MySQL.MYSQLPASSWORD}}  |

(Si tu servicio de base de datos tiene otro nombre, cambia `MySQL` por ese nombre.)

## 4. Cargar los datos
1. En el servicio MySQL abre **Connect** y copia los datos de la conexión pública (host, puerto, usuario, clave y base `railway`).
2. En MySQL Workbench crea una conexión con esos datos y usa **Server → Data Import → Import from Self-Contained File**, eligiendo `database/streamflix.sql` y como destino la base `railway`.
   Con consola: `mysql -h HOST -P PUERTO -u USUARIO -p railway < database/streamflix.sql`

## 5. Publicar
En el servicio de la app: **Settings → Networking → Generate Domain**. Ese es el link para compartir.
Si el servicio ya había arrancado antes de cargar los datos, haz **Redeploy**.

## Correr en tu PC
La clave ya no está en el código. Define la variable de entorno `DB_PASSWORD` con tu clave de MySQL local
(en Eclipse: Run → Run Configurations → Environment). Opcionales: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`.

## Notas
- En el plan gratuito el servicio se duerme si no tiene visitas; la primera carga puede tardar unos segundos.
- No subas `build/`, `.classpath` ni `.settings` (ya están en `.gitignore`).
