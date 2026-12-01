
<?php

/*LOGIN*/


$passw = $_POST['usuario'];
$lic = $_POST['licencia'];


	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "SELECT nombre,fecha_ini,fecha_fin,tipo,n_intalaciones,campo_club,pagina_BD FROM licencias WHERE dni='$passw'";
	$disp_sql = $con->query($sql);
	$row = $disp_sql->fetch_row();

	$aux=""+$row[0];
    	$usuario = array();
	if ($aux==""){
			
    	$nombre=utf8_encode($row[0]);
		$fecha_ini=$row[1];
		$fecha_fin=$row[2];
		$tipo=$row[3];
		$n_instalaciones=$row[4]-$lic;
		$campo_club=$row[5];
		$pagina_BD=$row[6];

		if ($n_instalaciones=="-1"){

			
		}else{
			
			$sql = "UPDATE licencias SET n_intalaciones='$n_instalaciones' WHERE dni='$passw'";
			$disp_sql = $con->query($sql);
			
		}

		
		$usuario[] = array('nombre'=> $nombre, 'fecha_ini'=> $fecha_ini, 'fecha_fin'=> $fecha_fin, 'tipo'=> $tipo, 'n_intalaciones'=> $n_instalaciones, 'campo_club'=> $campo_club, 'pagina_BD'=> $pagina_BD);
		
	}
	
	$json_string = json_encode($usuario);



	echo $json_string;

?>
