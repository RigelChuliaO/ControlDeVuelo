<?php
// POST latpos, lonpos -> nombre del aeródromo más cercano o "ZZZ"
require __DIR__ . '/db.php';
header('Content-Type: text/plain; charset=ISO-8859-1');

echo texto_app(campo_cercano(conectar(), post('latpos'), post('lonpos')));
