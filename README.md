# ControlDeVuelo

🇪🇸 Español · 🇬🇧 [English](README.en.md)

> **Estado del proyecto:** aplicación desarrollada en **2016–2017** para la escuela de vuelo / aeródromo **Millaerea**. La escuela cerró en **2021** y desde entonces la app está fuera de uso. Se publica como **muestra de trabajo**. En 2026 se ha modernizado para que compile con las herramientas actuales y se ha creado un **servidor de pruebas con Docker** que simula el servidor original (que ya no existe), de modo que la app puede probarse completa.

App Android para que pilotos e instructores registren sus vuelos desde el móvil: cronometra el vuelo, detecta por GPS el aeródromo de salida y de llegada, envía el vuelo al servidor del club, muestra el historial con totales de horas y aterrizajes, guarda la ruta GPS y genera un informe en Excel. El acceso está controlado por una licencia asociada al DNI del usuario.

## Capturas

| Validación de licencia | Menú | Inicio | Lista de vuelos |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/01_validar_dni.png" width="200"> | <img src="docs/screenshots/02_menu.png" width="200"> | <img src="docs/screenshots/03_inicio.png" width="200"> | <img src="docs/screenshots/04_lista_vuelos.png" width="200"> |
| **Licencia** | **Nuevo vuelo** | **Vuelo en curso** | **Vuelo terminado** |
| <img src="docs/screenshots/05_licencia.png" width="200"> | <img src="docs/screenshots/06_vuelo.png" width="200"> | <img src="docs/screenshots/07_vuelo_en_curso.png" width="200"> | <img src="docs/screenshots/08_vuelo_terminado.png" width="200"> |
| **Registro de rutas** | **Ruta en Google Maps** | | |
| <img src="docs/screenshots/09_registro.png" width="200"> | <img src="docs/screenshots/14_mapa.png" width="200"> | | |

**Informe Excel** generado por la app desde la pantalla Registro (contenido de las dos hojas de `informe.xls`, dibujado a partir del archivo real; no es una captura de Excel):

<img src="docs/screenshots/15_informe_excel.png" width="860">

**Servidor de pruebas (Docker):**

| Contenedores | Peticiones de la app en el registro de Apache |
|:---:|:---:|
| <img src="docs/screenshots/12_docker_desktop.png" width="420"> | <img src="docs/screenshots/13_log_servidor.png" width="420"> |
| **Vuelos guardados (phpMyAdmin)** | **Licencias (phpMyAdmin)** |
| <img src="docs/screenshots/10_phpmyadmin_vuelos.png" width="420"> | <img src="docs/screenshots/11_phpmyadmin_licencias.png" width="420"> |

En la captura de vuelos guardados, la fila 5 es un vuelo registrado desde la app durante las pruebas (Requena → Ocaña).

## Funcionalidades

Comprobadas en un emulador Android 16 (API 36) contra el servidor Docker del repositorio (el registro de rutas, el informe Excel y el mapa se han probado con la ruta de ejemplo que incluye la app):

- **Licencia por DNI**: al instalar, la app pide el DNI y lo valida contra el servidor (nombre, fechas de validez, tipo piloto/instructor, número de instalaciones).
- **Registro de vuelos**: matrícula, tipo de vuelo (piloto al mando, instrucción en doble mando, instructor en vuelo solo, examinador), copiloto, comentario, aterrizajes, hora de inicio y de fin.
- **Detección automática del aeródromo** de origen y destino a partir de la posición GPS (el servidor devuelve el aeródromo más cercano).
- **Envío del vuelo al servidor** al terminarlo.
- **Lista de vuelos** descargada del servidor, con filtros por tipo de vuelo y periodo y totales de tiempo, número de vuelos y aterrizajes.
- **Registro de la ruta GPS** en una base de datos SQLite del móvil (opción "Registrar ruta" al iniciar el vuelo).
- **Informe en Excel** (`.xls`) de cada ruta: puntos GPS, velocidades, alturas y distancia.
- **Ruta en Google Maps** con los puntos registrados (necesita una clave propia de Google Maps, ver más abajo).

## Arquitectura

```mermaid
flowchart LR
    A["App Android<br/>(Java)"] -- "HTTP POST" --> B["API PHP 8<br/>(Apache)"]
    B --> C[("MariaDB")]
    D["phpMyAdmin"] --> C
    A -. "rutas GPS" .-> E[("SQLite<br/>en el móvil")]
    A -. "mapa" .-> F["Google Maps SDK"]
```

- La app solo conoce la URL del servidor de licencias. La respuesta de la licencia incluye la URL base (`pagina_BD`) que la app usa para el resto de llamadas.
- El servidor de pruebas (`server/`) levanta con Docker Compose tres contenedores: **web** (PHP 8.2 + Apache), **db** (MariaDB 11, que se inicializa con el esquema y los datos de demostración) y **phpMyAdmin**.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| App | Java, Android SDK (compileSdk 35, minSdk 21), Android Support Library, Apache HttpClient, SQLite, Google Maps SDK, JExcelApi |
| Compilación | Gradle 8.13, Android Gradle Plugin 8.13, JDK 21 |
| Servidor | PHP 8.2 (mysqli, consultas preparadas), Apache, MariaDB 11, phpMyAdmin, Docker Compose |

## Puesta en marcha

### Requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [Android Studio](https://developer.android.com/studio) con un emulador
- JDK 17–21 para Gradle (probado con JDK 21; el JDK 25 que trae Android Studio es demasiado nuevo para Gradle 8.13). En Android Studio: *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK*.

### 1. Arrancar el servidor

```bash
cd server
copy .env.example .env      # en Linux/macOS: cp .env.example .env
docker compose up -d --build
```

- API: `http://localhost:8090/millaerea/android/` (desde el emulador: `http://10.0.2.2:8090/...`)
- phpMyAdmin: `http://localhost:8081` (usuario y contraseña de `server/.env`)

Prueba rápida:

```bash
curl -d "usuario=12345678&licencia=0" http://localhost:8090/millaerea/android/cargar_licencia.php
```

### 2. Ejecutar la app

1. Abre el proyecto en Android Studio y compila la versión de depuración (`gradlew assembleDebug`).
2. Instálala en el emulador. Como la app tiene un `targetSdkVersion` antiguo, en Android 14 o superior hay que instalarla así (es como se ha probado):
   ```bash
   adb install -r --bypass-low-target-sdk-block app/build/outputs/apk/debug/app-debug.apk
   ```
   Al abrirla, Android avisa de que es una app para una versión antigua: pulsa **Continue** y **OK**.
3. Introduce uno de los DNI de prueba:

| DNI | Usuario | Tipo |
|---|---|---|
| `12345678` | Piloto Demo | Piloto (P) |
| `87654321` | Instructor Demo | Instructor (Ins) |

### 3. Simular el GPS (opcional)

El emulador viene con la posición en California, donde no hay aeródromos de prueba. Para ver la detección de aeródromos:

```bash
adb emu geo fix -1.0331 39.4747   # Requena
adb emu geo fix -3.5033 39.9375   # Ocaña
```

### 4. Google Maps (opcional)

Sin clave el resto de la app funciona igual; solo el mapa sale en blanco. Para verlo:

1. En [Google Cloud Console](https://console.cloud.google.com/) activa **Maps SDK for Android** y crea una clave de API.
2. Restríngela a *Apps de Android* con el paquete `com.wezen.rigel.controldevuelo` y la huella SHA-1 de tu certificado de depuración:
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
3. Añádela a `local.properties` (este archivo no se sube al repositorio):
   ```properties
   MAPS_API_KEY=tu_clave
   ```

### Móvil real

Añade la IP de tu PC en `local.properties` y pon la misma URL en el campo `pagina_BD` de la tabla `licencias` (phpMyAdmin):

```properties
server.url=http://IP_DE_TU_PC:8090/millaerea/
```

## API del servidor de pruebas

| Endpoint | Parámetros (POST) | Respuesta |
|---|---|---|
| `cargar_licencia.php` | `usuario` (DNI), `licencia` (1 = instalación nueva, 0 = comprobación) | JSON con nombre, fechas, tipo, instalaciones restantes, aeródromo del club y `pagina_BD` |
| `addhora_completa.php` | datos del vuelo (`forma`, `matricula`, `fecha`, `hora_ini`, `hora_fin`, `id_usuario`, `id_copiloto`, `comentario`, `ruta`, `aterrizajes`, `lat`, `lon`, `origen`, `latfin`, `lonfin`, `destino`) | texto con el resultado |
| `pruebacampo.php` | `latpos`, `lonpos` | nombre del aeródromo más cercano o `ZZZ` si no hay ninguno |
| `listar_vuelos.php` | `usuario` (DNI) | JSON con los vuelos del piloto |

## Modernización (2026)

El código de la app se ha mantenido prácticamente igual que en 2017. Los cambios han sido:

- **Compilación**: migración de Gradle 3.3 / AGP 2.3 a Gradle 8.13 / AGP 8.13 y compileSdk 35, sin cambiar la lógica de la app.
- **Servidor nuevo**: el original (PHP + MySQL) ya no existe y su código PHP no funciona en PHP 8. Se ha reconstruido el esquema de la base de datos a partir de las consultas (no había copia SQL) y se han reescrito los endpoints con consultas preparadas, respetando los mismos parámetros y respuestas. Se ha adaptado la codificación de texto (la app trabaja en ISO-8859-1).
- **Configuración fuera del código**: la URL del servidor (`BuildConfig.SERVER_URL`), la clave de Google Maps (`manifestPlaceholders`) y los datos de firma (`keystore.properties`) se leen de archivos locales que no se suben.
- **Datos personales retirados**: el correo de contacto del cliente se ha sustituido en los mensajes de la app.

Detalle de la modernización y de los problemas encontrados: [docs/MODERNIZACION.md](docs/MODERNIZACION.md).

**Historial del repositorio:** el commit inicial (etiqueta `v1.0-original`) es el código de 2016–2017 ya adaptado para compilar hoy y sin datos sensibles; lo que se cambió para llegar ahí está en [docs/MODERNIZACION.md](docs/MODERNIZACION.md). Las mejoras posteriores van en commits separados.

### Próximas mejoras

1. Migrar de Android Support Library a AndroidX.
2. Sustituir Apache HttpClient (obsoleto) y mostrar los errores de conexión.
3. Subir el `targetSdkVersion` (permisos en tiempo de ejecución, almacenamiento moderno para el Excel).
4. Añadir pruebas automáticas.

## Limitaciones conocidas

- Google Maps necesita una clave propia.
- `targetSdkVersion` antiguo (20): se mantiene porque el código no pide permisos en tiempo de ejecución. En Android 14+ hay que instalar con `--bypass-low-target-sdk-block` y aparecen avisos al abrir.
- Comunicación por HTTP sin cifrar: pensado solo para pruebas en local.
- El DNI debe ser numérico (el código original lo convierte a número).

## Estructura del repositorio

```
app/                      App Android (código Java original)
  src/jexcelapi_2_6_12/   Librería JExcelApi (terceros, LGPL)
server/                   Servidor de pruebas con Docker (PHP 8 + MariaDB + phpMyAdmin)
legacy/                   Código PHP original de 2016–2017, como referencia (no se usa)
docs/screenshots/         Capturas
KMz/                      Rutas KML/KMZ de prueba
iconos/                   Diseños de los iconos
```

## Librerías de terceros

- **JExcelApi 2.6.12** (Andrew Khan y colaboradores) — GNU LGPL 2.1 o posterior. Incluida en `app/src/jexcelapi_2_6_12/jexcelapi/` con su texto de licencia. Ver [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Autor

**Rigel Chuliá Ortega** — [LinkedIn](https://www.linkedin.com/in/rigel-chulia-ortega/)

- **2016–2017:** desarrollé en solitario la app Android y los scripts PHP de su API (hoy en `legacy/`) para la escuela de vuelo Millaerea. El mantenimiento del servidor lo llevaba otra persona.
- **2026:** modernicé el proyecto para publicarlo: migración a las herramientas actuales, servidor de pruebas con Docker, retirada de datos sensibles y documentación.

## Licencia

El código propio se publica con licencia [MIT](LICENSE). JExcelApi mantiene su propia licencia (LGPL 2.1+).
