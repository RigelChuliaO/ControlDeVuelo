<?php
// Conexión común. Las credenciales llegan como variables de entorno desde docker-compose (.env).

mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

function conectar(): mysqli
{
    $con = new mysqli(getenv('DB_HOST'), getenv('DB_USER'), getenv('DB_PASS'), getenv('DB_NAME'));
    $con->set_charset('utf8mb4');
    return $con;
}

// La app (Apache HttpClient) envía y lee el texto en ISO-8859-1, no en UTF-8.
// Lo que llega se convierte a UTF-8 para guardarlo bien en la base de datos.
function post(string $campo): string
{
    $valor = trim((string)($_POST[$campo] ?? ''));
    return mb_convert_encoding($valor, 'UTF-8', 'ISO-8859-1');
}

// Texto plano de respuesta para la app: UTF-8 -> ISO-8859-1.
// (Las respuestas JSON no lo necesitan: json_encode escapa los acentos como \u00f1.)
function texto_app(string $texto): string
{
    return mb_convert_encoding($texto, 'ISO-8859-1', 'UTF-8');
}

// Aeródromo más cercano a una posición (mismo algoritmo que el original: distancia < 0,03 grados).
function campo_cercano(mysqli $con, string $lat, string $lon): string
{
    if (!is_numeric($lat) || !is_numeric($lon)) {
        return 'ZZZ';
    }
    $distmin = 0.03;
    $campo = 'ZZZ';
    $res = $con->query('SELECT nom, lat, lon FROM camposvuelo');
    while ($fila = $res->fetch_assoc()) {
        $dis = sqrt(pow($fila['lat'] - $lat, 2) + pow($fila['lon'] - $lon, 2));
        if ($dis < $distmin) {
            $distmin = $dis;
            $campo = $fila['nom'];
        }
    }
    return $campo;
}
