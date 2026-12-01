<?php
// POST usuario (DNI), licencia (1 = instalación nueva, 0 = comprobación)
// Devuelve [{nombre, fecha_ini, fecha_fin, tipo, n_intalaciones, campo_club, pagina_BD}]
require __DIR__ . '/db.php';
header('Content-Type: application/json; charset=utf-8');

$dni = post('usuario');
$lic = (int)post('licencia');

$con = conectar();
$st = $con->prepare('SELECT nombre, fecha_ini, fecha_fin, tipo, n_intalaciones, campo_club, pagina_BD FROM licencias WHERE dni = ?');
$st->bind_param('s', $dni);
$st->execute();
$fila = $st->get_result()->fetch_assoc();

if (!$fila) {
    // La app interpreta nombre vacío como "no está en la base"
    echo json_encode([['nombre' => '', 'fecha_ini' => '', 'fecha_fin' => '', 'tipo' => '',
        'n_intalaciones' => '', 'campo_club' => '', 'pagina_BD' => '']]);
    exit;
}

// Igual que el original: se resta la instalación; si queda en -1 no se guarda.
$restantes = (int)$fila['n_intalaciones'] - $lic;
if ($restantes !== -1 && $lic !== 0) {
    $up = $con->prepare('UPDATE licencias SET n_intalaciones = ? WHERE dni = ?');
    $up->bind_param('is', $restantes, $dni);
    $up->execute();
}

echo json_encode([[
    'nombre'         => $fila['nombre'],
    'fecha_ini'      => $fila['fecha_ini'],
    'fecha_fin'      => $fila['fecha_fin'],
    'tipo'           => $fila['tipo'],
    'n_intalaciones' => (string)$restantes,
    'campo_club'     => $fila['campo_club'],
    'pagina_BD'      => $fila['pagina_BD'],
]], JSON_UNESCAPED_SLASHES);
