
<?php

$latpos = $_POST['latpos'];
$lonpos = $_POST['lonpos'];

require_once 'funciones_bd.php';
$db = new funciones_BD();

	$resultado=$db->campo($latpos,$lonpos);

echo $resultado;

?>


