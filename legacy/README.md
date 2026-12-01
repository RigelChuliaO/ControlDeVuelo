# Código PHP original (2016–2017)

Esta carpeta guarda, como **referencia histórica**, el backend PHP que usaba la app cuando estaba en servicio en la escuela de vuelo Millaerea. Lo escribí yo junto con la app (2016–2017); el mantenimiento del servidor donde se alojaba lo llevaba otra persona.

- `cargar_licencia.php`: validación de la licencia (estaba en la raíz del proyecto).
- `php/`: endpoints que llamaba la app (`addhora_completa.php`, `listar_vuelos.php`, `pruebacampo.php`…) y `funciones_bd.php`.
- `php_nuevo/`: versión posterior de `addhora_completa.php` y `funciones_bd.php` (prácticamente igual a la de `php/`).

## Importante

- **No se usa.** El servidor de pruebas del repositorio (`server/`, con Docker) tiene versiones **reescritas** de estos endpoints, con los mismos parámetros y respuestas que espera la app.
- **No funciona en PHP 8**: usa construcciones antiguas (`""+$row[0]`, `mysql_query`) y depende de un archivo `connectbd.php` que no se conserva.
- Las consultas SQL se construyen concatenando los datos recibidos (vulnerables a inyección SQL). Las versiones de `server/` usan consultas preparadas.
- **Datos de conexión retirados**: el servidor, usuario, contraseña y nombre de la base de datos se han sustituido por `SERVIDOR`, `USUARIO`, `CONTRASENA` y `BASE_DE_DATOS`. El resto del código se mantiene tal como estaba.
