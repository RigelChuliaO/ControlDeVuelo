<?php
 
class funciones_BD {
 
    private $db;
	public $con;
 
    // constructor

    function __construct() {
        require_once 'connectbd.php';
        // connecting to database
       	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
		
        $this->db = new DB_Connect();

		$con=$this->db->connect();
		

    }
 
    // destructor
    function __destruct() {
 
    }
 
    /**
     * agregar nuevo usuario
     */
    public function adduser($username, $password) {

    $result = mysql_query("INSERT INTO usuarios(username,passw) VALUES('$username', '$password')");
        // check for successful store

        if ($result) {

            return true;

        } else {

            return false;
        }

    }
 public function addvuelo($forma, $matricula,$fecha, $hora_ini,$hora_fin, $id_usuario, $id_copiloto, $comentario, $ruta, $aterrizajes,$latini,$lonini,$origen) {



	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
	
	$sql = "INSERT INTO `horasdevuelo`(`id_hora_vuelo`, `forma`, `matricula`, `fecha`, `hora_ini`, `hora_fin`, `id_usuario`, `id_copiloto`, `comentario`, `ruta`, `aterrizajes`,`latini`,`lonini`,`campoini`) VALUES ('','$forma','$matricula','$fecha','$hora_ini','$hora_fin','$id_usuario','$id_copiloto','$comentario','$ruta',$aterrizajes,$latini,$lonini,'$origen')";
	$disp_sql = $con->query($sql);

	      //if ($disp_sql) {
	
            return mysqli_insert_id($con);

      //  } else {

           // return -1;
      //  }

     }
 public function modvuelo($id_vuelo, $hora_fin,$lat,$lon,$destino,$aterrizajes) {

	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "UPDATE horasdevuelo SET hora_fin='$hora_fin',latfin='$lat',lonfin='$lon',campofin='$destino',aterrizajes='$aterrizajes' WHERE id_hora_vuelo='$id_vuelo'";
	$disp_sql = $con->query($sql);
	$row_cnt = $con->affected_rows;
 
	return $row_cnt;

    }
 
	public function esta_ads($user){

		$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');

	$sql = "SELECT ads FROM usuarios WHERE dni='$user'";
	$disp_sql = $con->query($sql);
	$row_cnt = $disp_sql->num_rows;
 
	return $row_cnt;
}


public function tipo_act($user){

	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
	
	$sql = "SELECT act FROM usuarios WHERE dni='$user'";
	$disp_sql = $con->query($sql);
	$row = $disp_sql->fetch_row();

	return $row[0];
}
	
public function usuario($user){


	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "SELECT nombre FROM usuarios WHERE dni='$user'";
	$disp_sql = $con->query($sql);
	$row = $disp_sql->fetch_row();

	return $row[0];
  
}
public function numero_instalaciones($user){


	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "SELECT ads FROM usuarios WHERE dni='$user'";
	$disp_sql = $con->query($sql);
	$row = $disp_sql->fetch_row();
	
	$aux=$row[0];
	
	if ($aux == '0') {
	
	$aux='-1';

	}else{
		
	$aux=$row[0]-1;
  	$sql = "UPDATE usuarios SET ads='$aux' WHERE dni='$user'";
	$disp_sql = $con->query($sql);
		
	}

	
	return $aux;
  
}
public function borrarhora($id_vuelo) {


	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
 
	$sql = "DELETE FROM horasdevuelo WHERE id_hora_vuelo='$id_vuelo'";
	$disp_sql = $con->query($sql);

	return $disp_sql->affected_rows();//devuelve el numero de filas afectadas

    }

public function campo($latpos,$lonpos){
	
	

	$con = new mysqli('SERVIDOR', 'USUARIO', 'CONTRASENA', 'BASE_DE_DATOS');
	
	$distmin = 0.03;
	$campo='ZZZ';
	$sql = "select * from camposvuelo";
	$disp_sql = $con->query($sql);

	while ($fila = $disp_sql->fetch_assoc()) {
        $lat= $fila["lat"];
		$lon=$fila["lon"];
		$nom=$fila["nom"];
		$dis=sqrt(pow($lat-$latpos,2)+pow($lon-$lonpos,2));
		if ($dis<$distmin) {
			$distmin=$dis;
			$campo=$nom;

		}
    }
	
return $campo;

}
}

?>
