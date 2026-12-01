package com.wezen.rigel.controldevuelo;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.view.Gravity;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


/**
 * Created by Rigel on 06/04/2015.
 */
public class Sqlclass_controlvuelo extends SQLiteOpenHelper {



    String sqlCreate = "CREATE TABLE vuelos (id INTEGER PRIMARY KEY, comentario TEXT,origen TEXT,destino TEXT, fecha TEXT";

    private static String DB_PATH = "/data/data/com.wezen.rigel.controldevuelo/databases/";
    private static String DB_NAME = "ControlVuelo_bd";
    private SQLiteDatabase myDataBase;

    private final Context myContext;

    public Sqlclass_controlvuelo(Context context)
    {
        super(context, DB_NAME, null, 2);
        this.myContext = context;

    }

    public void crearDataBase() throws IOException {

        boolean dbExist = comprobarBaseDatos();

        if(dbExist){
            //Si ya existe no hacemos nada
            Toast toast2 =
                    Toast.makeText(myContext, "existe la base", Toast.LENGTH_SHORT);

            toast2.setGravity(Gravity.CENTER| Gravity.LEFT,0,0);

            toast2.show();

            Log.e("ControlDeVuelo","SQLHELPER existe la base");

        }else{

            Toast toast2 =
                    Toast.makeText(myContext, "Creando la base", Toast.LENGTH_SHORT);

            toast2.setGravity(Gravity.CENTER| Gravity.LEFT,0,0);

            toast2.show();
            Log.e("ControlDeVuelo","SQLHELPER Creando la base");
            this.getReadableDatabase();

            try {
                copiarBaseDatos();
            } catch (IOException e) {
                Log.e("ControlDeVuelo","SQLHELPER Error al copiar BD");
                throw new Error("Error al copiar la Base de Datos"+e);

            }

        }
    }

    /**
     * Comprobamos si la base de datos existe
     * @return true si existe, false en otro caso
     **/
    private boolean comprobarBaseDatos(){
        boolean checkDB = false;

        String Path = DB_PATH + DB_NAME;

        File ficheroBD=myContext.getDatabasePath(Path);
        checkDB = ficheroBD.exists();

        Toast toast2 =
                Toast.makeText(myContext, Path + "  ----> " + checkDB, Toast.LENGTH_SHORT);

        toast2.setGravity(Gravity.CENTER | Gravity.LEFT, 0, 0);

        toast2.show();

        return checkDB;
    }

    /**
     * Copia la base de datos desde la carpeta Assets sobre la base de datos vac�a reci�n creada en la carpeta del sistema,
     * desde donde es accesible
     **/
    private void copiarBaseDatos() throws IOException {

        //Abrimos la BBDD de la carpeta Assets como un InputStream
        InputStream myInput = myContext.getAssets().open(DB_NAME);
        Log.e("BASE DE DATOS COPIADA","");
        //Carpeta de destino (donde hemos creado la BBDD vacia)
        String outFileName = DB_PATH + DB_NAME;

        //Abrimos la BBDD vacia como OutputStream
        OutputStream myOutput = new FileOutputStream(outFileName);

        //Transfiere los Bytes entre el Stream de entrada y el de Salida
        byte[] buffer = new byte[1024];
        int length;
        while ((length = myInput.read(buffer))>0){
            myOutput.write(buffer, 0, length);
        }

        //Cerramos los ficheros abiertos
        myOutput.flush();
        myOutput.close();
        myInput.close();


    }

    /**
     * Abre la base de datos
     **/
    public void abrirBaseDatos() throws android.database.SQLException {
        String myPath = DB_PATH + DB_NAME;
        myDataBase = SQLiteDatabase.openDatabase(myPath, null, SQLiteDatabase.OPEN_READWRITE);

    }

    /**
     * Cierra la base de datos
     **/
    @Override
    public synchronized void close() {
        if(myDataBase != null)
            myDataBase.close();

        super.close();
    }


    public void onCreate(SQLiteDatabase db) {

        //Se ejecuta la sentencia SQL de creaci�n de la tabla
	       /* db.execSQL(sqlCreate);
			//db.execSQL("DROP TABLE IF EXISTS Medidas_ruido");
	        db.execSQL(sqlCreate2);
	        db.execSQL(sqlCreate3);
	        db.execSQL(sqlCreate4);
	        db2=db;*/

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
/*		// TODO Auto-generated method stub
		db.execSQL("DROP TABLE IF EXISTS Torre");
		db.execSQL("DROP TABLE IF EXISTS Proyecto");
		db.execSQL("DROP TABLE IF EXISTS Objeto");
		db.execSQL("DROP TABLE IF EXISTS Objeto_puesto");

        //Se crea la nueva versi�n de la tabla
        db.execSQL(sqlCreate);
        db.execSQL(sqlCreate2);
        db.execSQL(sqlCreate3);
        db.execSQL(sqlCreate4);
        db2=db;*/
    }

    public String campo_cercano(double latitud, double longitud){

        String[] columnas={"nombre","lon","lat"};
        Cursor a = this.getReadableDatabase().query("camposvuelo", columnas, null,null,null,null, null);
        double distmin=0.03;
        double dist1,dist2,dist3;
        double aux_lat=0,aux_lon=0;
        String aux_nombre="ZZZ";


        if (a.moveToFirst())
        {
            do
            {
                aux_lat= Double.parseDouble(a.getString(2));
                aux_lon= Double.parseDouble(a.getString(1));
                dist1= Math.pow((aux_lat - latitud), 2);
                dist2= Math.pow((aux_lon - longitud), 2);
                dist3= Math.sqrt(dist1 + dist2);
             //   Log.e("distancia a "+a.getString(0),"dist1:" +dist1+"    dist2:"+dist2+"     dist3:"+dist3);
                if (dist3<distmin){
                    distmin=dist3;
                    aux_nombre=a.getString(0);
                }

            } while(a.moveToNext());


        }
        return aux_nombre;
    }

    public Integer insertar_nuevo_vuelo(ContentValues Objeto){

        String[] columnas={"id"};
        Integer aux=0;
        Log.e("ControlDeVuelo", " BASE DE DATOS vuelo: "+Objeto);

        this.getWritableDatabase().insert("vuelos", null, Objeto);
        Log.e("ControlDeVuelo", " BASE DE DATOS vuelo: "+Objeto);
        try{

            Cursor a = this.getReadableDatabase().query("vuelos", columnas, null,null,null,null, null);
            a.moveToLast();

            aux= a.getInt(0);

        }catch (Exception e){

        }



        return aux;

    }

    public void insertar_registro_vuelo(ContentValues Objeto){


        this.getWritableDatabase().insert("registros", null, Objeto);
        Log.e("ControlDeVuelo", " BASE DE DATOS registro: "+Objeto);

    }


    public Integer numero_vuelos_registrados(){

        String[] columnas={"id"};
        Integer aux=0;

        try{

            Cursor a = this.getReadableDatabase().query("vuelos", columnas, null,null,null,null, null);

            aux=a.getCount();

        }catch (Exception e){


        }



        return aux;

    }
    public vuelo_registro[] lista_vuelos_registro()
    {

        String[] columnas={"matricula","fecha","origen","comentario","id","Destino","tiempo","distancia"};
        try {
            Cursor a = this.getReadableDatabase().query("vuelos", columnas, null, null, null, null, null);

            int aux2=0;
            vuelo_registro[] lista_aux= new vuelo_registro[a.getCount()];


            if (a.moveToFirst())
            {
                //Recorremos el cursor hasta que no haya m�s registros
                do
                {
                    Log.e("ControlDeVuelo", " SQL REgistro de vuelo"+a.getString(1)+" " +a.getString(3)+" "+a.getString(2)+" "+a.getString(0));
                    vuelo_registro aux=new vuelo_registro(a.getString(1), a.getString(3), a.getString(2),a.getString(0),a.getInt(4),a.getString(5),a.getString(6),a.getString(7));
                    lista_aux[aux2]= aux;
                    aux2=aux2+1;
                } while(a.moveToNext());


            }
            return lista_aux;




        }catch (Exception e){
            return null;
        }


    }
    public registro[] lista_registros(String vuelo)
    {
        String[] args = new String[] {vuelo};
        String[] columnas={"id","vuelo","lat","lon","alt","fecha"};
        Cursor a= this.getReadableDatabase().query("registros", columnas,  "vuelo= ?",args,null,null, null);
        int aux2=0;
        registro[] lista_aux= new registro[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Log.e("ControlDeVuelo", " SQL REgistros de vuelo"+a.getString(1)+" " +a.getString(3)+" "+a.getString(2)+" "+a.getString(0));
                registro aux=new registro(a.getInt(0), a.getString(1), a.getString(2),a.getString(3),a.getString(4),a.getString(5));
                lista_aux[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return lista_aux;

    }

    /*
    public Otro[] otros_torre(String codigo_emplazamiento)
    {
        String[] args = new String[] {codigo_emplazamiento};
        String[] columnas={"codigo","codigo_elemento","altura","ancho","alto","superficie","posicion_x","cara","numero","emplazamiento","azimut","nota"};
        Cursor a= this.getReadableDatabase().query("Otros", columnas,  "emplazamiento = ?",args,null,null, null);
        int aux2=0;
        Otro[] lista_aux= new Otro[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Otro aux=new Otro(a.getInt(0),a.getString(1), a.getString(2), a.getString(3),a.getString(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8),a.getString(9),a.getString(10),a.getString(11));
                lista_aux[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return lista_aux;

    }

    public Elemento[] Listar_elementos(String codigo_emplazamiento)
    {


        String[] args = new String[] {codigo_emplazamiento};
        String[] sql_antenas={"codigo","codigo_elemento","altura","ancho","alto","superficie","posicion_x","cara","numero","emplazamiento","azimut","nota"};
        Cursor a= this.getReadableDatabase().query("Antenas", sql_antenas,  "emplazamiento = ?",args,null,null, null);
        String[] sql_parabolas={"codigo","codigo_elemento","diametro","altura","numero","posicion_x","cara","emplazamiento","superficie","azimut","nota"};
        Cursor b= this.getReadableDatabase().query("Parabolas", sql_parabolas,  "emplazamiento = ?",args,null,null, null);
        String[] sql_otros={"codigo","codigo_elemento","altura","ancho","alto","superficie","posicion_x","cara","numero","emplazamiento","azimut","nota"};
        Cursor c= this.getReadableDatabase().query("Otros", sql_otros,  "emplazamiento = ?",args,null,null, null);

        Elemento[] lista_general= new Elemento[a.getCount()+b.getCount()+c.getCount()];

        int aux2=0;

        //CARGO LAS ANTENAS
        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {

              //  Log.e("COSA QUE BUSCO", "" + a.getString(1));
                Objeto antena_aux=leer_objeto(a.getString(1));
                Elemento aux=new Elemento(a.getString(8),antena_aux.getNombre(), a.getString(2), a.getString(5),a.getString(10), a.getString(11),antena_aux.getAlto(),antena_aux.getAncho(),"--");
                lista_general[aux2]= aux;
                aux2=aux2+1;

                Log.e("Antena introducida en Elementos", "" + antena_aux.getNombre());

            } while(a.moveToNext());


        }


        //CARGO LAS PARABOLAS
        if (b.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {

                Log.e("COSA QUE BUSCO", "" + b.getString(1));
                Objeto parabola_aux=leer_objeto(b.getString(1));
                Elemento aux=new Elemento(b.getString(4),parabola_aux.getNombre(), b.getString(3), b.getString(8),b.getString(9), b.getString(10),"--","--",parabola_aux.getDiametro());
                lista_general[aux2]= aux;
                aux2=aux2+1;

                Log.e("Parabola introducida en Elementos", "" + parabola_aux.getNombre());

            } while(b.moveToNext());


        }

        return lista_general;

    }

    public Objeto leer_objeto(String codigo){

        String[] args2 = new String[] {codigo};
        String[] columnas={"codigo","nombre","superficie","tipo","altura","ancho","profundo","peso","diametro","notas"};
        Cursor g= this.getReadableDatabase().query("Objeto", columnas,  "codigo = ?", args2, null, null, null);
        g.moveToFirst();

        Objeto aux=new Objeto(g.getInt(0),g.getString(1), g.getLong(2), g.getInt(3),g.getString(4),g.getString(5),g.getString(6),g.getString(7),g.getString(8),g.getString(9));



      return aux;
    }

    public Antena[] antenas_torre(String codigo_emplazamiento)
    {
        String[] args = new String[] {codigo_emplazamiento};
        String[] columnas={"codigo","codigo_elemento","altura","ancho","alto","superficie","posicion_x","cara","numero","emplazamiento","azimut","nota"};
        Cursor a= this.getReadableDatabase().query("Antenas", columnas,  "emplazamiento = ?",args,null,null, null);
        int aux2=0;
        Antena[] lista_aux= new Antena[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Antena aux=new Antena(a.getInt(0),a.getString(1), a.getString(2), a.getString(3),a.getString(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8),a.getString(9),a.getString(10),a.getString(11));
                lista_aux[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());

        }
        return lista_aux;

    }
    public Parabola[] parabolas_torre(String codigo_emplazamiento)
    {
        String[] args = new String[] {codigo_emplazamiento};
        String[] columnas={"codigo","codigo_elemento","diametro","altura","numero","posicion_x","cara","emplazamiento","superficie","azimut","nota"};
        Cursor a= this.getReadableDatabase().query("Parabolas", columnas,  "emplazamiento = ?",args,null,null, null);
        int aux2=0;
        Parabola[] lista_aux= new Parabola[a.getCount()];

    Log.e("numero de parabolas en la torre " + codigo_emplazamiento, "" + a.getCount());
        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {

                Parabola aux=new Parabola(a.getInt(0),a.getString(1), a.getString(3), a.getString(2), a.getString(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9), a.getString(10));
                lista_aux[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return lista_aux;

    }
    public Torre[] listar_tipos_torre()
    {

        String[] columnas={"codigo","nombre","tipo","altura","n_pernos","h1","h2","sh1","sh2","s_total","cruz_sanandres","distancia_montantes","montantes","material","caras","fabricante","viento"};
        Cursor a= this.getReadableDatabase().query("Torre", columnas, null, null, null, null, null);
        int aux2=0;
        Torre[] ListadoTorres= new Torre[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Torre aux=new Torre(a.getInt(0),a.getString(1), a.getInt(2), a.getString(3), a.getInt(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9),a.getInt(10), a.getString(11), a.getString(12), a.getString(13), a.getInt(14), a.getString(15),a.getInt(16));
                ListadoTorres[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return ListadoTorres;

    }
    public Torre[] buscar_tipos_torre(String texto)
    {
        abrirBaseDatos();

        String[] c = new String[1];
        c[0]       = '%'+texto + '%';
        Cursor a = myDataBase.rawQuery("SELECT * FROM Torre WHERE nombre LIKE ?", c);
        //Cursor a= this.getReadableDatabase().query("Torre", columnas,  "nombre like = ?",args,null,null, null);
        int aux2=0;
        Torre[] ListadoTorres= new Torre[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Torre aux=new Torre(a.getInt(0),a.getString(1), a.getInt(2), a.getString(3), a.getInt(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9),a.getInt(10), a.getString(11), a.getString(12), a.getString(13), a.getInt(14), a.getString(15),a.getInt(16));
                ListadoTorres[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return ListadoTorres;

    }
    public Objeto buscar_objeto(String codigo)
    {
        abrirBaseDatos();

        String[] args = new String[] {codigo};
        String[] columnas={"codigo","nombre","superficie","tipo","altura","ancho","profundo","peso","diametro","notas"};
        Cursor a= this.getReadableDatabase().query("Objeto", columnas,  "codigo = ?", args, null, null, null);
        a.moveToFirst();
        Objeto aux=new Objeto(a.getInt(0),a.getString(1), a.getDouble(2), a.getInt(3), a.getString(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9));

        return aux;
    }

    public Proyecto[] buscar_proyectos(String texto)
    {
        abrirBaseDatos();

        String[] c = new String[1];
        c[0]       = '%'+texto + '%';
        Cursor a = myDataBase.rawQuery("SELECT * FROM Proyecto WHERE nombre LIKE ?", c);
        //Cursor a= this.getReadableDatabase().query("Torre", columnas,  "nombre like = ?",args,null,null, null);
        int aux2=0;
        Proyecto[] ListadoProyectos= new Proyecto[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Proyecto aux=new Proyecto(a.getInt(0),a.getString(1), a.getInt(3), a.getString(4), a.getString(5), a.getString(2), a.getString(6));
                ListadoProyectos[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return ListadoProyectos;

    }


    public String[] buscar_nombre_objetos()
    {

        String[] columnas={"nombre"};
        Cursor a= this.getReadableDatabase().query("Objeto", columnas, null, null, null, null, null);
        int aux2=0;
        String[] ListadoObjetos= new String[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {

                ListadoObjetos[aux2]= a.getString(0);
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return ListadoObjetos;

    }

    public Objeto[] buscar_objetos(String texto)
    {
        abrirBaseDatos();

        String[] c = new String[1];
        c[0]       = '%'+texto + '%';
        Cursor a = myDataBase.rawQuery("SELECT * FROM Objeto WHERE nombre LIKE ?", c);

        int aux2=0;
        Objeto[] ListadoObjetos= new Objeto[a.getCount()];


        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {
                Log.e("NNN: ", a.getString(0));
                Objeto aux=new Objeto(a.getInt(0),a.getString(1), a.getDouble(2), a.getInt(3), a.getString(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9));
                ListadoObjetos[aux2]= aux;
                aux2=aux2+1;
            } while(a.moveToNext());


        }
        return ListadoObjetos;

    }
    public Torre Cargar_torre(String codigo)
    {

        String[] args = new String[] {codigo};
        String[] columnas={"codigo","nombre","tipo","altura","n_pernos","h1","h2","sh1","sh2","s_total","cruz_sanandres","distancia_montantes","montantes","material","caras","fabricante","viento"};
        Cursor a= this.getReadableDatabase().query("Torre", columnas, "codigo = ?", args, null,null, null);
        a.moveToFirst();
        return new Torre(a.getInt(0), a.getString(1), a.getInt(2), a.getString(3), a.getInt(4), a.getString(5), a.getString(6), a.getString(7), a.getString(8), a.getString(9),a.getInt(10), a.getString(11), a.getString(12), a.getString(13), a.getInt(14), a.getString(15),a.getInt(16));

    }

    public void insertar_objeto_en_torre(ContentValues Objeto,String tipo){


        this.getWritableDatabase().insert(tipo, null, Objeto);
        Toast toast2 =
                Toast.makeText(myContext, "Nuevo Elemento Insertado en " + tipo, Toast.LENGTH_SHORT);

        toast2.setGravity(Gravity.CENTER| Gravity.LEFT,0,0);

        toast2.show();

    }
    public void insertar_objeto(ContentValues Objeto){


        this.getWritableDatabase().insert("Objeto", null, Objeto);
        Toast toast2 =
                Toast.makeText(myContext, "Nuevo Elemento Insertado", Toast.LENGTH_SHORT);

        toast2.setGravity(Gravity.CENTER| Gravity.LEFT,0,0);

        toast2.show();

    }

    public void eliminar_objeto(String cara,String emplazamiento,String objeto,float x,float y,Torre torre_seleccionada,float alto){

        String[] args = new String[] {emplazamiento};
        String[] columnas={"codigo","nombre","numero","altura","posicion_x"};
        Cursor a= this.getReadableDatabase().query(objeto, columnas,  "emplazamiento = ?",args,null,null, null);
        int aux2=0;
        float distancia=0;
        float altura_aux2;
        altura_aux2=(alto/ Float.parseFloat(torre_seleccionada.getAltura()));//conversion m a pixeles

        int codigo_aux;
        String nombre_aux,numero_aux;



        if (a.moveToFirst())
        {
            //Recorremos el cursor hasta que no haya m�s registros
            do
            {

                codigo_aux=a.getInt(0);
                nombre_aux=a.getString(1);
                numero_aux=a.getString(2);

                aux2=aux2+1;
            } while(a.moveToNext());


        }


    }


    public int crear_emplazamiento(String nombre,int torre,String orientacion){

        ContentValues valores = new ContentValues();
        valores.put("nombre", nombre);
        valores.put("torre", torre);
        valores.put("orientacion", orientacion);

        this.getWritableDatabase().insert("Proyecto", null, valores);

        String[] columnas={"codigo"};
        Cursor a = this.getReadableDatabase().query("Proyecto", columnas, null,null,null,null, null);
        a.moveToLast();



        Toast toast2 =
                Toast.makeText(myContext, "CODIGO PRO:" + a.getInt(0), Toast.LENGTH_SHORT);

        toast2.setGravity(Gravity.CENTER| Gravity.LEFT,0,0);

        toast2.show();


        Log.e("CODIGO PRO:", "" + a.getInt(0));
        return a.getInt(0);



    }*/

}