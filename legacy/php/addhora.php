
<?php

$forma = $_POST['forma'];
$matricula = $_POST['matricula'];
$fecha = $_POST['fecha'];
$hora_ini = $_POST['hora_ini'];
$hora_fin = $_POST['hora_fin'];
$id_usuario = $_POST['id_usuario'];
$id_copiloto = $_POST['id_copiloto'];
$comentario = $_POST['comentario'];
$ruta = $_POST['ruta'];
$aterrizajes = $_POST['aterrizajes'];
$latini = $_POST['lat'];
$lonini = $_POST['lon'];
$origen = $_POST['origen'];


require_once 'funciones_bd.php';
$db = new funciones_BD();
	
	$aux = $db->addvuelo($forma,$matricula,$fecha,$hora_ini,$hora_fin,$id_usuario,$id_copiloto,$comentario,$ruta,$aterrizajes,$latini,$lonini,$origen);
	
echo $aux;

?>
