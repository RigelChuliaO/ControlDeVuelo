<?php
// Registra un vuelo terminado. Devuelve "OK <id>" o "ERROR".
require __DIR__ . '/db.php';
header('Content-Type: text/plain; charset=utf-8');

$con = conectar();

$v = [];
foreach (['forma', 'matricula', 'fecha', 'hora_ini', 'hora_fin', 'id_usuario', 'id_copiloto',
          'comentario', 'ruta', 'aterrizajes', 'lat', 'lon', 'origen', 'latfin', 'lonfin', 'destino'] as $c) {
    $v[$c] = post($c);
}
if ($v['origen'] === '' || $v['origen'] === 'Sin Datos') {
    $v['origen'] = campo_cercano($con, $v['lat'], $v['lon']);
}
if ($v['destino'] === '' || $v['destino'] === 'Sin Datos') {
    $v['destino'] = campo_cercano($con, $v['latfin'], $v['lonfin']);
}
$aterrizajes = (int)$v['aterrizajes'];

$st = $con->prepare('INSERT INTO horasdevuelo
    (forma, matricula, fecha, hora_ini, hora_fin, id_usuario, id_copiloto, comentario, ruta, aterrizajes,
     latini, lonini, campoini, latfin, lonfin, campofin, pagotasa)
    VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, \'\')');
$st->bind_param('sssssssssissssss',
    $v['forma'], $v['matricula'], $v['fecha'], $v['hora_ini'], $v['hora_fin'], $v['id_usuario'],
    $v['id_copiloto'], $v['comentario'], $v['ruta'], $aterrizajes,
    $v['lat'], $v['lon'], $v['origen'], $v['latfin'], $v['lonfin'], $v['destino']);

echo $st->execute() ? 'OK ' . $con->insert_id : 'ERROR';
