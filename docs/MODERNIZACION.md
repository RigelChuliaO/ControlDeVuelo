# Modernización del proyecto (2026)

[← Volver al README](../README.md)

ControlDeVuelo se desarrolló en 2016–2017 y dejó de usarse en 2021, cuando cerró la escuela de vuelo. En 2026 se ha recuperado para publicarlo como muestra de trabajo. Este documento explica qué se ha cambiado respecto al proyecto original, por qué, y qué problemas aparecieron por el camino.

## Sobre el historial del repositorio

El proyecto original no estaba en un sistema de control de versiones y la modernización se hizo sobre los mismos archivos. Además, el código de 2017 contenía contraseñas, claves y datos de conexión que no pueden publicarse. Por eso el repositorio empieza con un **único commit inicial** (etiqueta `v1.0-original`): el código de 2016–2017 ya adaptado para compilar hoy y sin datos sensibles. Este documento es el registro de lo que se cambió para llegar a ese punto. Las mejoras posteriores se añaden en commits separados.

Criterio seguido: **tocar lo mínimo el código de la app**. Solo se han cambiado dos cosas en el código Java (ver más abajo); todo lo demás es configuración de compilación, el servidor nuevo y documentación.

## 1. Compilación

El proyecto no compilaba con las herramientas actuales.

| | Original | Ahora |
|---|---|---|
| Gradle | 3.3 | 8.13 |
| Android Gradle Plugin | 2.3.0 | 8.13.0 |
| compileSdk | no consta | 35 |
| minSdk | no consta | 21 |
| targetSdk | 20 | 20 (sin cambios, ver abajo) |
| Repositorios | `jcenter()` | `google()` + `mavenCentral()` |
| JDK para Gradle | no consta | 21 |

Otros cambios necesarios en la configuración:

- `namespace` declarado en `app/build.gradle` (obligatorio en AGP 8).
- `android:exported="true"` en la actividad principal del manifiesto (obligatorio en Android moderno para actividades con `intent-filter`).
- `useLibrary 'org.apache.http.legacy'`: la app usa Apache HttpClient, que se retiró del SDK en la API 23.
- `android.nonFinalResIds=false`: el menú usa `switch` con identificadores `R.id`, que en AGP 8 dejan de ser constantes por defecto.
- `buildConfig true`: necesario para generar `BuildConfig.SERVER_URL` (ver apartado 3).

**¿Por qué se mantiene `targetSdkVersion 20`?** El código no pide permisos en tiempo de ejecución (ubicación, almacenamiento), que Android exige a partir de `targetSdk 23`. Subirlo sin cambiar el código haría que la app fallara. Con `targetSdk 20` los permisos se conceden al instalar y además se permite HTTP sin cifrar hacia el servidor de pruebas. La contrapartida es que en Android 14+ hay que instalar con `adb install --bypass-low-target-sdk-block` y aparecen avisos al abrir la app. Subir el `targetSdk` está previsto como mejora posterior.

## 2. Servidor nuevo con Docker

El servidor original (PHP + MySQL) ya no existe, así que la app no podía validar la licencia ni enviar vuelos. Se ha creado en `server/` un servidor de pruebas que simula el original:

- **Docker Compose** con tres contenedores: `web` (PHP 8.2 + Apache), `db` (MariaDB 11) y `phpMyAdmin`.
- **Esquema de la base de datos reconstruido** a partir de las consultas de los PHP originales, porque no había ninguna copia SQL. Tablas: `licencias`, `horasdevuelo`, `camposvuelo`.
- **Datos de demostración**: dos licencias (piloto e instructor), cuatro aeródromos con coordenadas aproximadas y algunos vuelos.
- **Endpoints reescritos** (`cargar_licencia.php`, `addhora_completa.php`, `pruebacampo.php`, `listar_vuelos.php`) con los mismos parámetros y el mismo formato de respuesta que espera la app, pero con **consultas preparadas**.

¿Por qué no reutilizar los PHP originales? No funcionan en PHP 8 (usan `mysql_query`, concatenaciones como `""+$row[0]` y les falta un archivo de conexión) y son vulnerables a inyección SQL. Se conservan en `legacy/` como referencia, con los datos de conexión sustituidos.

## 3. Cambios en el código de la app

Solo dos, ambos en `Activiti_Principal.java`:

1. **URL del servidor configurable.** La app tenía escrita la dirección del servidor original. Ahora usa `BuildConfig.SERVER_URL`, que `app/build.gradle` lee de `local.properties` (`server.url=...`) y que por defecto apunta al servidor de pruebas visto desde el emulador (`http://10.0.2.2:8090/millaerea/`). Es la única URL fija de la app: la respuesta de la licencia trae la URL base (`pagina_BD`) para el resto de llamadas.
2. **Correo de contacto retirado.** Cuatro mensajes de error mostraban el correo de contacto del cliente. Ahora dicen "Pongase en contacto con el administrador."

## 4. Datos sensibles fuera del repositorio

| Dato | Dónde estaba | Solución |
|---|---|---|
| Contraseñas y ruta del almacén de firma | `app/build.gradle` | `keystore.properties` (no se sube) + `keystore.properties.example`. Si no existe, la app compila igual en debug. |
| Clave de Google Maps | recursos de la app | `MAPS_API_KEY` en `local.properties`, inyectada con `manifestPlaceholders`. Cada persona usa su propia clave. |
| Datos de conexión a la base de datos | PHP originales | Sustituidos por `SERVIDOR` / `USUARIO` / `CONTRASENA` / `BASE_DE_DATOS` en `legacy/`. |
| Contraseñas del servidor de pruebas | (nuevo) | `server/.env` (no se sube) + `server/.env.example`. |
| Ruta personal al JDK | `gradle.properties` del proyecto | Movida al `gradle.properties` personal del usuario. |
| Correo de contacto del cliente | mensajes de la app | Sustituido (apartado 3). |

Todo lo que no debe subirse está en `.gitignore`.

## 5. Problemas encontrados y cómo se resolvieron

- **JDK demasiado nuevo.** El JDK 25 que trae Android Studio no es compatible con Gradle 8.13. Se usa el JDK 21.
- **Puerto 8080 ocupado** en el PC de desarrollo por un servicio de Windows. El servidor web de pruebas usa el **8090** y phpMyAdmin el 8081.
- **La app se cerraba al abrir la lista de vuelos** con un DNI de prueba no numérico (`DEMO`). El código original convierte el DNI a número (`Integer.parseInt`). En lugar de tocar el código, los DNI de prueba son numéricos (`12345678` y `87654321`).
- **Acentos mal mostrados** ("OcaÃ±a"). La app envía y lee el texto en ISO-8859-1, y el servidor nuevo trabaja en UTF-8. El servidor convierte el texto en las dos direcciones.
- **El mapa no cargaba** (`Authorization failure`). La clave de Google Maps de 2017 estaba ligada al certificado de depuración de entonces. Se creó una clave nueva, restringida a la app, que se guarda fuera del repositorio.
- **Instalación en Android 14+.** Android bloquea la instalación de apps con `targetSdk` antiguo. Se instala con `adb install -r --bypass-low-target-sdk-block`.
- **Emulador sin aeródromos cerca.** La posición por defecto del emulador está en California. Se simula con `adb emu geo fix` (por ejemplo, Requena u Ocaña) para probar la detección de aeródromos.

## 6. Cómo se ha comprobado

Todas las pantallas se han probado en un emulador con Android 16 (API 36) contra el servidor Docker:

- Validación de la licencia, pantalla de inicio y datos de licencia.
- Registro de un vuelo nuevo y comprobación en phpMyAdmin de que se guarda en la tabla `horasdevuelo`.
- Lista de vuelos descargada del servidor.
- Registro de rutas, informe Excel (generado, copiado al PC y abierto) y mapa, con la ruta de ejemplo que incluye la app.
- Peticiones de la app visibles en el registro de Apache del contenedor.

Las capturas están en [`docs/screenshots/`](screenshots/).

## 7. Próximas mejoras

Se harán en commits separados, encima de `v1.0-original`, y se documentarán aquí:

1. Migrar de Android Support Library a **AndroidX**.
2. Sustituir **Apache HttpClient** (obsoleto) y mostrar los errores de conexión, que ahora se ocultan.
3. Subir el **`targetSdkVersion`**: pedir permisos en tiempo de ejecución, guardar el Excel en una ubicación permitida en Android moderno y configurar el acceso por HTTP al servidor local.
4. Añadir **pruebas automáticas**.
