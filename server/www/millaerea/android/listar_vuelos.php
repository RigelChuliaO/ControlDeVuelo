<?php
// POST usuario (DNI) -> lista de vuelos (igual que el original: vuelos donde es el piloto)
require __DIR__ . '/db.php';
header('Content-Type: application/json; charset=utf-8');

$dni = post('usuario');
$con = conectar();
$st = $con->prepare('SELECT id_hora_vuelo, forma, matricula, fecha, hora_ini, hora_fin, id_usuario, id_copiloto,
        aterrizajes, latini, lonini, campoini, latfin, lonfin, campofin
    FROM horasdevuelo WHERE id_usuario = ? ORDER BY fecha DESC, hora_ini DESC');
$st->bind_param('s', $dni);
$st->execute();
$res = $st->get_result();

$vuelos = [];
while ($f = $res->fetch_assoc()) {
    $vuelos[] = [
        'forma' => $f['forma'], 'matricula' => $f['matricula'], 'fecha' => $f['fecha'],
        'hora_ini' => $f['hora_ini'], 'hora_fin' => $f['hora_fin'],
        'id_copiloto' => $f['id_copiloto'], 'id_usuario' => $f['id_usuario'],
        'latini' => $f['latini'], 'lonini' => $f['lonini'], 'campoini' => $f['campoini'],
        'latfin' => $f['latfin'], 'lonfin' => $f['lonfin'], 'campofin' => $f['campofin'],
        'aterrizajes' => (int)$f['aterrizajes'], 'id' => (string)$f['id_hora_vuelo'],
    ];
}
echo json_encode($vuelos, JSON_UNESCAPED_SLASHES);
