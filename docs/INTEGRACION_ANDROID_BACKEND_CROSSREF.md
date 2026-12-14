# Evidencia reproducible: Android, backend y Crossref

## Alcance

La app de demostración usa cuentas y solicitudes sintéticas. No se conecta a servicios productivos de CIM UC. La autenticación implementada es para un único rol de usuario y la sesión se mantiene en memoria mientras la app está abierta.

## Ejecución local

1. Desde la raíz, iniciar el backend:

   ```bash
   ./android/gradlew -p backend bootRun
   ```

2. Ejecutar la app en un emulador Android. La variante `debug` usa por defecto `http://10.0.2.2:8080/`. Para un teléfono físico conectado por ADB, crear un túnel al puerto local del backend y desde `android/` instalar una compilación configurada para `localhost` del teléfono:

   ```bash
   adb reverse tcp:8080 tcp:8080
   ./gradlew -PcimApiBaseUrl=http://127.0.0.1:8080/ :app:installDebug
   ```

   Repetir el túnel al reconectar el teléfono. Como alternativa, para un dispositivo con acceso LAN al host, compilar desde `android/` con una URL alcanzable y terminada en `/`:

   ```bash
   ./gradlew -PcimApiBaseUrl=http://192.168.1.20:8080/ :app:assembleDebug
   ```

   Sustituir la dirección de ejemplo por la IP accesible del host. La URL debe terminar en `/`. El backend y el dispositivo deben estar en una red que permita esa conexión.

3. Crear una cuenta ficticia desde la app, iniciar sesión y recorrer `Mi perfil` y `Mis solicitudes de contacto`. En la pantalla de inicio se informa si la sincronización del catálogo no está disponible; en ese caso se conserva la copia local.

4. Abrir `Investigación externa` para consultar registros públicos de Crossref. Esta operación requiere internet y no almacena los resultados en Room ni en el backend CIM UC.

## Verificación automatizada

Desde `android/`:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Desde `backend/`:

```bash
../android/gradlew test bootJar
```

También se verificó `git diff --check`. Al completar esta integración, los tres comandos finalizaron correctamente. Las pruebas Android incluyen la conversión de metadatos Crossref; las pruebas de integración backend incluyen autenticación, solicitudes CRUD y recuperación de contraseña de demostración.

## Límites de la demo

- La recuperación devuelve el código temporal en la respuesta y no envía correo. El código expira en 10 minutos, vive solo en memoria y no es apropiado para producción.
- Se usa HTTP Basic sobre HTTP local solo en `debug`; no se emite token ni se persiste la sesión. No desplegar esta configuración en producción.
- La variante `release` no habilita tráfico HTTP sin cifrar.
- La integración externa se limita a búsqueda bibliográfica Crossref; sus metadatos dependen de disponibilidad y calidad de esa fuente pública.
- La aplicación ofrece un único rol `usuario`; esto no satisface el requisito EFT de cuatro perfiles/roles si se interpreta literalmente.
