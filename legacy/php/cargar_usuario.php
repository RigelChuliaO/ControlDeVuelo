
<?php

/*LOGIN*/


$passw = $_POST['usuario'];


	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "SELECT nombre,act,ads FROM usuarios WHERE dni='$passw'";
	$disp_sql = $con->query($sql);
	$row = $disp_sql->fetch_row();

	$aux=""+$row[0];
    $usuario = array();
	if ($aux==""){
		
	
    	$nombre=utf8_encode($row[0]);
		$act=$row[1];
		$ads_aux=$row[2]-1;
		if ($ads_aux=="-1"){

			
		}else{
			
			$sql = "UPDATE usuarios SET ads='$ads_aux' WHERE dni='$passw'";
			$disp_sql = $con->query($sql);
			
		}
		$ads=$row[2];
		
		$usuario[] = array('nombre'=> $nombre, 'act'=> $act, 'ads'=> $ads);
		
	}
	
	$json_string = json_encode($usuario);



	echo $json_string;

?>
