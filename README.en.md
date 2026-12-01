# ControlDeVuelo

🇪🇸 [Español](README.md) · 🇬🇧 English

> **Project status:** app developed in **2016–2017** for the **Millaerea** flight school / airfield (Spain). The school closed in **2021** and the app has been out of use since then. It is published as a **portfolio project**. In 2026 it was modernized so it builds with current tools, and a **Docker test server** was created to simulate the original server (which no longer exists), so the whole app can be tried out.

Android app that lets pilots and instructors log their flights from their phone: it times the flight, detects the departure and arrival airfields by GPS, sends the flight to the club's server, shows the flight history with total hours and landings, records the GPS track and generates an Excel report. Access is controlled by a license linked to the user's national ID number (DNI).

> The app's user interface is in Spanish.

## Screenshots

| License check | Menu | Home | Flight list |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/01_validar_dni.png" width="200"> | <img src="docs/screenshots/02_menu.png" width="200"> | <img src="docs/screenshots/03_inicio.png" width="200"> | <img src="docs/screenshots/04_lista_vuelos.png" width="200"> |
| **License** | **New flight** | **Flight in progress** | **Flight finished** |
| <img src="docs/screenshots/05_licencia.png" width="200"> | <img src="docs/screenshots/06_vuelo.png" width="200"> | <img src="docs/screenshots/07_vuelo_en_curso.png" width="200"> | <img src="docs/screenshots/08_vuelo_terminado.png" width="200"> |
| **Recorded tracks** | **Track on Google Maps** | | |
| <img src="docs/screenshots/09_registro.png" width="200"> | <img src="docs/screenshots/14_mapa.png" width="200"> | | |

**Test server (Docker):**

| Containers | App requests in the Apache log |
|:---:|:---:|
| <img src="docs/screenshots/12_docker_desktop.png" width="420"> | <img src="docs/screenshots/13_log_servidor.png" width="420"> |
| **Stored flights (phpMyAdmin)** | **Licenses (phpMyAdmin)** |
| <img src="docs/screenshots/10_phpmyadmin_vuelos.png" width="420"> | <img src="docs/screenshots/11_phpmyadmin_licencias.png" width="420"> |

In the stored flights screenshot, row 5 is a flight logged from the app during testing (Requena → Ocaña).

## Features

Tested on an Android 16 (API 36) emulator against the Docker server in this repository (track recording, the Excel report and the map were tested with the sample track included in the app):

- **DNI-based license**: on first install the app asks for the user's DNI and validates it against the server (name, validity dates, pilot/instructor type, number of installations).
- **Flight logging**: aircraft registration, flight type (pilot in command, dual instruction, instructor solo flight, examiner), co-pilot, comment, landings, start and end time.
- **Automatic airfield detection** for departure and arrival from the GPS position (the server returns the nearest airfield).
- **Sends the flight to the server** when it is finished.
- **Flight list** downloaded from the server, with filters by flight type and period, and totals for flight time, number of flights and landings.
- **GPS track recording** in an SQLite database on the phone ("Registrar ruta" option when starting the flight).
- **Excel report** (`.xls`) for each track: GPS points, speeds, altitudes and distance.
- **Track on Google Maps** with the recorded points (requires your own Google Maps key, see below).

## Architecture

```mermaid
flowchart LR
    A["Android app<br/>(Java)"] -- "HTTP POST" --> B["PHP 8 API<br/>(Apache)"]
    B --> C[("MariaDB")]
    D["phpMyAdmin"] --> C
    A -. "GPS tracks" .-> E[("SQLite<br/>on the phone")]
    A -. "map" .-> F["Google Maps SDK"]
```

- The app only knows the URL of the license server. The license response includes the base URL (`pagina_BD`) the app uses for every other call.
- The test server (`server/`) starts three containers with Docker Compose: **web** (PHP 8.2 + Apache), **db** (MariaDB 11, initialized with the schema and demo data) and **phpMyAdmin**.

## Tech stack

| Part | Technologies |
|---|---|
| App | Java, Android SDK (compileSdk 35, minSdk 21), Android Support Library, Apache HttpClient, SQLite, Google Maps SDK, JExcelApi |
| Build | Gradle 8.13, Android Gradle Plugin 8.13, JDK 21 |
| Server | PHP 8.2 (mysqli, prepared statements), Apache, MariaDB 11, phpMyAdmin, Docker Compose |

## Getting started

### Requirements

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [Android Studio](https://developer.android.com/studio) with an emulator
- JDK 17–21 for Gradle (tested with JDK 21; the JDK 25 bundled with Android Studio is too new for Gradle 8.13). In Android Studio: *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK*.

### 1. Start the server

```bash
cd server
copy .env.example .env      # on Linux/macOS: cp .env.example .env
docker compose up -d --build
```

- API: `http://localhost:8090/millaerea/android/` (from the emulator: `http://10.0.2.2:8090/...`)
- phpMyAdmin: `http://localhost:8081` (user and password from `server/.env`)

Quick check:

```bash
curl -d "usuario=12345678&licencia=0" http://localhost:8090/millaerea/android/cargar_licencia.php
```

### 2. Run the app

1. Open the project in Android Studio and build the debug version (`gradlew assembleDebug`).
2. Install it on the emulator. Because the app has an old `targetSdkVersion`, on Android 14 or later it must be installed like this (this is how it was tested):
   ```bash
   adb install -r --bypass-low-target-sdk-block app/build/outputs/apk/debug/app-debug.apk
   ```
   When you open it, Android warns that the app was built for an older version: tap **Continue** and **OK**.
3. Enter one of the test DNIs:

| DNI | User | Type |
|---|---|---|
| `12345678` | Piloto Demo | Pilot (P) |
| `87654321` | Instructor Demo | Instructor (Ins) |

### 3. Simulate GPS (optional)

The emulator's default location is in California, where there are no test airfields. To see airfield detection:

```bash
adb emu geo fix -1.0331 39.4747   # Requena
adb emu geo fix -3.5033 39.9375   # Ocaña
```

### 4. Google Maps (optional)

Without a key the rest of the app works the same; only the map stays blank. To see it:

1. In [Google Cloud Console](https://console.cloud.google.com/) enable **Maps SDK for Android** and create an API key.
2. Restrict it to *Android apps* with the package `com.wezen.rigel.controldevuelo` and the SHA-1 fingerprint of your debug certificate:
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
3. Add it to `local.properties` (this file is not committed):
   ```properties
   MAPS_API_KEY=your_key
   ```

### Real device

Add your PC's IP address to `local.properties` and put the same URL in the `pagina_BD` field of the `licencias` table (phpMyAdmin):

```properties
server.url=http://YOUR_PC_IP:8090/millaerea/
```

## Test server API

| Endpoint | Parameters (POST) | Response |
|---|---|---|
| `cargar_licencia.php` | `usuario` (DNI), `licencia` (1 = new install, 0 = check) | JSON with name, dates, type, remaining installations, club airfield and `pagina_BD` |
| `addhora_completa.php` | flight data (`forma`, `matricula`, `fecha`, `hora_ini`, `hora_fin`, `id_usuario`, `id_copiloto`, `comentario`, `ruta`, `aterrizajes`, `lat`, `lon`, `origen`, `latfin`, `lonfin`, `destino`) | text with the result |
| `pruebacampo.php` | `latpos`, `lonpos` | name of the nearest airfield, or `ZZZ` if there is none |
| `listar_vuelos.php` | `usuario` (DNI) | JSON with the pilot's flights |

## Modernization (2026)

The app's code has been kept almost exactly as it was in 2017. The changes were:

- **Build**: migration from Gradle 3.3 / AGP 2.3 to Gradle 8.13 / AGP 8.13 and compileSdk 35, without changing the app's logic.
- **New server**: the original server (PHP + MySQL) no longer exists and its PHP code does not run on PHP 8. The database schema was rebuilt from the queries (there was no SQL dump) and the endpoints were rewritten with prepared statements, keeping the same parameters and responses. Text encoding was adapted (the app works in ISO-8859-1).
- **Configuration outside the code**: the server URL (`BuildConfig.SERVER_URL`), the Google Maps key (`manifestPlaceholders`) and the signing data (`keystore.properties`) are read from local files that are not committed.
- **Personal data removed**: the client's contact email was replaced in the app's messages.

Details of the modernization and the problems found (in Spanish): [docs/MODERNIZACION.md](docs/MODERNIZACION.md).

**Repository history:** the initial commit (tag `v1.0-original`) is the 2016–2017 code already adapted to build today and without sensitive data; what was changed to get there is described in [docs/MODERNIZACION.md](docs/MODERNIZACION.md). Later improvements go in separate commits.

### Planned improvements

1. Migrate from the Android Support Library to AndroidX.
2. Replace Apache HttpClient (deprecated) and report connection errors.
3. Raise `targetSdkVersion` (runtime permissions, modern storage for the Excel report).
4. Add automated tests.

## Known limitations

- Google Maps requires your own key.
- Old `targetSdkVersion` (20): kept because the code does not request runtime permissions. On Android 14+ it must be installed with `--bypass-low-target-sdk-block`, and warnings appear when opening it.
- Unencrypted HTTP communication: intended for local testing only.
- The DNI must be numeric (the original code converts it to a number).

## Repository structure

```
app/                      Android app (original Java code)
  src/jexcelapi_2_6_12/   JExcelApi library (third party, LGPL)
server/                   Docker test server (PHP 8 + MariaDB + phpMyAdmin)
legacy/                   Original 2016–2017 PHP code, for reference (not used)
docs/screenshots/         Screenshots
KMz/                      Sample KML/KMZ tracks
iconos/                   Icon designs
```

## Third-party libraries

- **JExcelApi 2.6.12** (Andrew Khan and contributors) — GNU LGPL 2.1 or later. Included in `app/src/jexcelapi_2_6_12/jexcelapi/` with its license text. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Author

**Rigel Chuliá Ortega** — [LinkedIn](https://www.linkedin.com/in/rigel-chulia-ortega/)

- **2016–2017:** I developed, on my own, the Android app and the PHP scripts of its API (now in `legacy/`) for the Millaerea flight school. Server maintenance was handled by someone else.
- **2026:** I modernized the project to publish it: migration to current tools, Docker test server, removal of sensitive data and documentation.

## License

The original code is released under the [MIT](LICENSE) license. JExcelApi keeps its own license (LGPL 2.1+).
