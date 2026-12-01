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
$latfin = $_POST['latfin'];
$lonfin = $_POST['lonfin'];
$destino = $_POST['destino'];

require_once 'funciones_bd.php';
$db = new funciones_BD();

 
 	if ($destino=="Sin Datos"){
		$destino=$db->campo($latfin,$lonfin);
	
	}
	 if ($origen=="Sin Datos"){
		$origen=$db->campo($latini,$lonini );
	
	}
 $con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "INSERT INTO `horasdevuelo`(`forma`, `matricula`, `fecha`, `hora_ini`, `hora_fin`, `id_usuario`, `id_copiloto`, `comentario`, `ruta`, `aterrizajes`,`latini`,`lonini`,`campoini`,`latfin`,`lonfin`,`campofin`,`pagotasa`) VALUES ('$forma','$matricula','$fecha','$hora_ini','$hora_fin','$id_usuario','$id_copiloto','$comentario','$ruta','$aterrizajes','$latini','$lonini','$origen','$latfin','$lonfin','$destino','')";
	//$sql = "INSERT INTO `horasdevuelo`(`forma`, `matricula`, `fecha`, `hora_ini`, `hora_fin`, `id_usuario`, `id_copiloto`, `comentario`, `ruta`, `aterrizajes`,`latini`,`lonini`,`campoini`,`latfin`,`lonfin`,`campofin`,`pagotasa`) VALUES ('r','r','23-4-17','12:00','13:00','333333','333333','coment','ruta','1000','10','10','casa','12','12','destino','')";
	
	
	$disp_sql = $con->query($sql);
	
	 //echo mysqli_insert_id($con);
echo $sql;

?>
