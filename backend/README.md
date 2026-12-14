# Backend académico CIM UC

Microservicio REST Spring Boot para la demo de exploración CIM UC. Usa datos sintéticos; no se conecta a sistemas institucionales ni envía solicitudes de contacto reales. La app móvil opera con un único rol `USER`.

## Requisitos y ejecución

- JDK 17.
- La base H2 de demo persiste en `backend/data/cimuc` y se inicializa con proyectos ficticios al primer arranque.
- Desde la raíz del repositorio:

```bash
./android/gradlew -p backend bootRun
```

Para iniciar la cuenta de acceso rápido, activa el perfil `demo`:

```bash
./android/gradlew -p backend bootRun --args='--spring.profiles.active=demo'
```

Credenciales en ese perfil: `demo@example.test` / `ClaveDemo123`. El usuario se crea una sola vez si no existe; la contraseña se guarda con hash. El seed está limitado al perfil `demo` y nunca sobrescribe una cuenta existente.

El servicio escucha en `http://localhost:8080`. Para emulador/dispositivo se debe configurar una dirección alcanzable desde ese entorno; no usar `localhost` del teléfono como si fuera el equipo de desarrollo.

La app Android usa por defecto `http://10.0.2.2:8080/` en la variante `debug` (host del emulador Android). Para un teléfono físico conectado por ADB, desde la raíz ejecuta `adb reverse tcp:8080 tcp:8080`; luego, desde `android/`, instala la variante debug con `./gradlew -PcimApiBaseUrl=http://127.0.0.1:8080/ :app:installDebug`. Repite ambos pasos si desconectas el teléfono o vuelves a instalar la app desde Android Studio sin esa propiedad. Como alternativa, compila con una dirección LAN alcanzable y terminada en `/`, por ejemplo `./gradlew -PcimApiBaseUrl=http://192.168.1.20:8080/ :app:assembleDebug`. El manifiesto solo permite HTTP sin cifrar en `debug`; no es una configuración de producción.

Variables opcionales: `SERVER_PORT`, `CIM_DB_URL`, `CIM_DB_USER` y `CIM_DB_PASSWORD`. No poner credenciales reales en archivos versionados. Este perfil HTTP local es solo para desarrollo; cualquier despliegue de prueba debe usar HTTPS.

## Endpoints

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| `POST` | `/api/auth/register` | Público | Crea una cuenta de prueba (`name`, `email`, `password`). |
| `POST` | `/api/auth/recovery/request` | Público | Genera un código de recuperación temporal de demostración. |
| `POST` | `/api/auth/recovery/confirm` | Público | Restablece la contraseña con correo, código y nueva contraseña. |
| `GET` | `/api/auth/me` | Usuario autenticado | Consulta el perfil asociado a las credenciales HTTP Basic. |
| `PATCH` | `/api/auth/me` | Usuario autenticado | Modifica nombre y correo del perfil propio. |
| `PATCH` | `/api/auth/me/password` | Usuario autenticado | Cambia la contraseña verificando la actual. |
| `GET` | `/api/projects` | Público | Lista proyectos; admite `query`, `areaId` y `year`. |
| `GET` | `/api/projects/{id}` | Público | Obtiene el detalle de un proyecto. |
| `POST` | `/api/contact-requests` | Usuario autenticado | Crea una solicitud simulada asociada al usuario autenticado. |
| `GET` | `/api/contact-requests` | Usuario autenticado | Lista solo las solicitudes propias. |
| `GET` | `/api/contact-requests/{id}` | Usuario autenticado | Obtiene una solicitud propia. |
| `PUT` | `/api/contact-requests/{id}` | Usuario autenticado | Actualiza una solicitud propia. |
| `DELETE` | `/api/contact-requests/{id}` | Usuario autenticado | Elimina una solicitud propia. |

El login de esta primera fase utiliza HTTP Basic: el cliente presenta correo y contraseña en los endpoints protegidos; no se emite token. Las contraseñas se almacenan con hash y nunca se incluyen en respuestas. En pruebas, las cuentas y solicitudes deben ser ficticias.

La recuperación también es simulada: el endpoint de solicitud entrega un código de prueba en la respuesta, válido por 10 minutos y solo en memoria. No envía correo y no debe habilitarse así en producción.

La pantalla de inicio sincroniza el catálogo de proyectos con el backend y conserva la base local si falla la conexión. «Mi perfil» permite actualizar nombre/correo y contraseña, cerrar sesión y administrar las solicitudes propias (listar, editar y eliminar). La pantalla «Investigación externa» consulta Crossref por HTTPS; sus resultados solo se muestran y no se incorporan a los datos locales CIM UC.

## Ejemplo de uso

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"name":"Usuario Demo","email":"demo@example.test","password":"ClaveDemo123"}'

curl -u 'demo@example.test:ClaveDemo123' \
  http://localhost:8080/api/auth/me

curl 'http://localhost:8080/api/projects?areaId=1&year=2025'
```

## Verificación

```bash
./android/gradlew -p backend test
./android/gradlew -p backend bootJar
```

Las pruebas cubren registro/autenticación, recuperación simulada, lectura del catálogo y operaciones CRUD de solicitudes, incluida la separación entre propietarios. No hay envío de correo real en este microservicio.
