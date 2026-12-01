
<?php

/*LOGIN*/

$passw = $_POST['usuario'];

$server = "SERVIDOR";
$user = "USUARIO";
$pass = "CONTRASENA";
$bd = "BASE_DE_DATOS";

//Creamos la conexión
$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 

	$sql = "SELECT * FROM horasdevuelo WHERE id_usuario='$passw' or id_copiloto='$passw' ORDER BY fecha DESC";
	$disp_sql = $con->query($sql);
	//$row = $disp_sql->fetch_row();

	
while($row = mysqli_fetch_array($disp_sql)) 
{ 
     $id=$row[0];
	$forma=$row[1];
    $matricula=$row[2];
    $fecha=$row[3];
    $hora_ini=$row[4];
    $hora_fin=$row[5];
	$id_usuario=$row[6];
    $id_copiloto=$row[7];
    $latini=$row[11];
    $lonini=$row[12];
	$campoini=$row[13];
	$latfin=$row[14];
    $lonfin=$row[15];
	$campofin=$row[16];
	$aterrizajes=$row[10];

   
   $vuelos [] = array('forma'=> $forma, 'matricula'=> $matricula, 'fecha'=> $fecha, 'hora_ini'=> $hora_ini,'hora_fin'=> $hora_fin,'id_copiloto'=> $id_copiloto,'id_usuario'=> $id_usuario, 'latini'=> $latini, 'lonini'=> $lonini,'campoini'=> $campoini,'latfin'=> $latfin, 'lonfin'=> $lonfin, 'campofin'=> $campofin, 'aterrizajes'=> $aterrizajes, 'id'=> $id);

}
    
//Creamos el JSON
$json_string = json_encode($vuelos);
echo $json_string;



?>
