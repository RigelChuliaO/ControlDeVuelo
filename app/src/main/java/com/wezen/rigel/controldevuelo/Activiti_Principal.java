package com.wezen.rigel.controldevuelo;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.ParseException;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.text.InputType;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.View;
import android.support.design.widget.NavigationView;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.app.ActionBarDrawerToggle;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class Activiti_Principal extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    Dialog dialogo;
    Httppostaux post;
    private ProgressDialog pDialog;
    String nombre_usuario, dni_usuario,vuelo_sin_cerrar,licencia_fecha_ini,licencia_fecha_fin,licencia_campo,licencia_pagina;
    String vuelos="";
    String fecha_ini,fecha_fin,tipo,n_instalaciones,campo_club,pagina_BD;
    Context contextt;
    String URL_Licencias;
    private LocationManager locManager;
    Fragment fragment;
    String fragment_seleccionado="inicio";
    Sqlclass_controlvuelo usdbh =new Sqlclass_controlvuelo(this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_principal);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();



        contextt=this;

        crearBBDD();

         post=new Httppostaux();

        final SharedPreferences prefs = getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
        dni_usuario = prefs.getString("dni_usuario", "Error");
        nombre_usuario = prefs.getString("nombre_usuario", "Sin Registrar");
        licencia_fecha_ini=prefs.getString("licencia_fecha_ini", "Sin Registrar");
        licencia_fecha_fin=prefs.getString("licencia_fecha_fin", "Sin Registrar");
        tipo=prefs.getString("tipo", "Sin Registrar");
        licencia_campo=prefs.getString("licencia_campo", "Sin Registrar");
        licencia_pagina=prefs.getString("licencia_pagina", "Sin Registrar");
        vuelos = prefs.getString("Vuelos_pendientes", "0");
        vuelo_sin_cerrar = prefs.getString("vuelo_sin_cerrar", "NO");

        // Antes: http://magnigyro.es/millaerea/android/cargar_licencia.php (servidor ya no disponible)
        URL_Licencias = BuildConfig.SERVER_URL + "android/cargar_licencia.php";

        Log.e("ControlDeVuelo","PHP Licencia : "+licencia_pagina);

        if ( dni_usuario=="Error"){

            if (verificaConexion(this)) {

                    // Instalar la aplicacion

              //  Log.e("ControlDeVuelo","Princial: Nueva Instalacion");

                AlertDialog.Builder alert = new AlertDialog.Builder(this);
                alert.setTitle("Validar aplicacion"); //Set Alert dialog title here
                alert.setMessage("Introduce tu DNI"); //Message here

                final EditText input = new EditText(this);
                input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                alert.setView(input);

                alert.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        //  COMPROBAR QUE tiene Licencia

                        String srt = input.getEditableText().toString();
                        new async_comprobar_licencia().execute(srt,"1");


                    } // End of onClick(DialogInterface dialog, int whichButton)
                });
                alert.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {

                        dialog.cancel();
                        finish();
                    }
                });
                AlertDialog alertDialog = alert.create();
                alertDialog.show();

            } else{

                    // Es la primera instalacion y no hay datos para activarla.
                Log.e("ControlDeVuelo","Princial: Nueva Instalacion no se puede error datos");
                dialogo = Sin_Datos("La primera vez que se inicia la aplicacion es necesario conexion de datos.");
                dialogo.show();
            }

        }else{

            if (verificaConexion(this)) {
                //CArga la licencia y comprueba su estado
                Log.e("ControlDeVuelo","Princial: Comprobar Licencias atraves de Internet");

                new async_comprobar_licencia().execute(dni_usuario,"0");


            }else{
                // Con los datos de la licencia del movil comprobar si es posible continuar.
                
                Date fecha_licencia = null;
                Log.e("ControlDeVuelo","Princial: Comprobar Licencias con datos movil");

            }
            if (comprobar_fecha(licencia_fecha_fin)){
                Log.e("ControlDeVuelo","Princial: LICENCIA CORRECTA");
                //Licencia correcta

                //CARGAR Y PREPARAR LOS VUELOS

                if (vuelo_sin_cerrar.equals("NO")){

                    //No tiene vuelos a medias asi que continua

                    Fragment fragment = null;
                    fragment = new Fragment_general();

                    setTitle("Inicio");
                    actualizar_Fragment(fragment);

                }else{
                    //tiene un vuelo a medias asi que a cerrarlo

                    if (GPS_encendido()){

                        //Tiene que cerrar el vuelo
                        Log.e("ControlDeVuelo","Princial: Vuelo pendiente y GPS encendido");
                        Fragment fragment = null;
                        fragment = new Fragment_Vuelo();
                        Log.e("ControlDeVuelo", "  Cargar Fragment VUELO");
                        setTitle("Vuelo");
                        actualizar_Fragment(fragment);
                    }

                }


            }else {

                dialogo = Sin_Datos("La licencia ha caducado. Pongase en contacto con el administrador.");
                dialogo.show();

            }
            }

            NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
            navigationView.setNavigationItemSelectedListener(this);
            View header=navigationView.getHeaderView(0);

        TextView usuario_cabecera = (TextView)header.findViewById(R.id.text_usuario_cabecera);
        TextView club_cabecera = (TextView)header.findViewById(R.id.text_club);

        usuario_cabecera.setText(nombre_usuario);
        club_cabecera.setText(licencia_campo);

    }

    private Boolean GPS_encendido(){

        locManager =(LocationManager)getSystemService(Context.LOCATION_SERVICE);

        if (!locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Log.e("GPS APAGADO","");
            dialogo = GPS_apagado();
            dialogo.show();
            return false;
        }else
        {
            Log.e("GPS ENCENDIDO", "");



            return true;


        }



    }
    private Dialog GPS_apagado(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ATENCIÓN GPS APAGADO¡¡");
        builder.setMessage("Encienda el GPS antes de Iniciar la Aplicacion");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which)
            {

            }
        });

        return builder.create();
    }

    public boolean comprobar_fecha(String fecha){

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date strDate = null,d = new Date();
        try {
            strDate = sdf.parse(fecha);
        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }
        Log.e("ControlDeVuelo", "Fechas now (" + DateFormat.format("yyyy-MM-dd", d.getTime())+") "+ System.currentTimeMillis()+"  fin:("+fecha+")"+strDate.getTime());
        if (System.currentTimeMillis()<strDate.getTime()) {

            Log.e("ControlDeVuelo","Comprobar FEchas: TRUE");
            return true;

        }else{
            Log.e("ControlDeVuelo","Comprobar FEchas: False");

        return false;
        }

    }

    @Override
    public void onBackPressed() {


        if (fragment_seleccionado=="Vuelo"){


        }else{

            DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
            if (drawer.isDrawerOpen(GravityCompat.START)) {
                drawer.closeDrawer(GravityCompat.START);
            } else {
                super.onBackPressed();
            }

        }

    }

    /*@Override
    public boolean onCreateOptionsMenu(Menu menu) {
          // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.activiti__principal, menu);
        return true;
    }*/


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")
    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();

        fragment = null;

        switch (id) {
            case R.id.nav_vuelo:
                fragment = new Fragment_Vuelo();
                fragment_seleccionado="Vuelo";
                Log.e("ControlDeVuelo", "  Cargar Fragment VUELO");
                setTitle("Vuelo");
                break;

            case R.id.nav_lista_vuelos:
                if (verificaConexion(contextt)){

                    fragment = new Fragment_Lista_vuelos();
                    fragment_seleccionado="Lista";
                    Log.e("ControlDeVuelo", "  Cargar Fragment Lista Vuelos");
                    setTitle("Lista de Vuelos");
                }else{
                    Toast toast1 =
                            Toast.makeText(this,"Es necesaria conexion de datos para mostrar los vuelos", Toast.LENGTH_SHORT);
                    toast1.show();

                }

                break;

            case R.id.nav_licecnicia:
                /*Intent i = new Intent(contextt,Activity_maps.class);
                i.putExtra("vuelo","1" );
                startActivityForResult(i, 0);*/

                fragment = new Fragment_Licencia();
                fragment_seleccionado="Licencia";
                Log.e("ControlDeVuelo", " Cargar Fragment Licencia");
                setTitle("Licencia");
                break;
            case R.id.nav_inicio:
                fragment = new Fragment_general();
                fragment_seleccionado="inicio";
                Log.e("ControlDeVuelo", "  Cargar Fragment INICIO");
                setTitle("Control de Vuelo");
                break;
            case R.id.nav_regitro_vuelos:
                fragment = new Fragment_Registro_Vuelos();
                fragment_seleccionado="Registro";
                Log.e("ControlDeVuelo", "  Cargar Fragment Registro Vuelos");
                setTitle("Registro de Vuelos");
                break;
            default:
                //Codigo a ejecutar si no se cumple ningún caso anterior

                break;
        }

        final SharedPreferences prefs = getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
        vuelo_sin_cerrar = prefs.getString("vuelo_sin_cerrar", "NO");

        if (vuelo_sin_cerrar.equals("NO")){
            actualizar_Fragment(fragment);
            DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
            drawer.closeDrawer(GravityCompat.START);
        }
        return true;
    }

    public void actualizar_Fragment(Fragment fragment){

        if (fragment != null) {

            FragmentManager fragmentManager = getFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.content_activiti__principal, fragment).commit();

        } else {

            Log.e("ERROR", "No se puede cargar el Fragment");
        }

    }
    public static boolean verificaConexion(Context ctx) {

        boolean estaConectado=false;
        ConnectivityManager cm =
                (ConnectivityManager)ctx.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        //Log.e("ControlDeVuelo", "VERIFICAR DATOS Tiene datos: "+estaConectado);

        return activeNetwork != null && activeNetwork.isConnected();


    }

    public String usuario_BD (String username,String lic) {

        String nombre="normbre ";

        ArrayList<NameValuePair> postparameters2send= new ArrayList<NameValuePair>();

        postparameters2send.add(new BasicNameValuePair("usuario", username));
        postparameters2send.add(new BasicNameValuePair("licencia", lic));

        JSONObject jsonObj = null;
        JSONArray usuario = post.getserverdata(postparameters2send, URL_Licencias);
        Log.e("ControlDeVuelo", "Licencia desde "+ URL_Licencias +  " para usuario " + username+lic+" :  "+ usuario);
        try {
            jsonObj = usuario.getJSONObject(0);
            nombre_usuario = ""+jsonObj.getString("nombre");
            n_instalaciones = ""+jsonObj.getString("n_intalaciones");
            tipo = ""+jsonObj.getString("tipo");
            fecha_ini = ""+jsonObj.getString("fecha_ini");
            fecha_fin = ""+jsonObj.getString("fecha_fin");
            pagina_BD = ""+jsonObj.getString("pagina_BD");
            campo_club = ""+jsonObj.getString("campo_club");

            //Log.e("ControlDeVuelo","pagina_BD "+pagina_BD);
            if (nombre_usuario.equals("")){
                //.e("ControlDeVuelo", "Licencia no encontrada en la base " + usuario);
                return "no esta en la base";
            }else {
                Date d = new Date();
                CharSequence fecha_actualizacion =DateFormat.format("MMMM d, yyyy HH:mm", d.getTime());

                SharedPreferences prefs = getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("nombre_usuario", "" + nombre_usuario);
                editor.putString("dni_usuario", "" + username);
                editor.putString("licencia_fecha_ini", "" + fecha_ini);
                editor.putString("licencia_fecha_fin", "" + fecha_fin);
                editor.putString("licencia_campo", "" + campo_club);
                editor.putString("licencia_pagina", "" + pagina_BD);
                editor.putString("Vuelos_pendientes", "0");
                editor.putString("vuelo_sin_cerrar", "NO");
                editor.putString("tipo", "" + tipo);
                editor.putString("fecha_actualizacion","" + fecha_actualizacion);



                editor.commit();

               // Log.e("ControlDeVuelo", "Cargado en preferences " + usuario);

                if (comprobar_fecha(fecha_fin)) {

                    if (n_instalaciones.equals("0")) {

                        return "0";

                    }

                }else{
                    // Se ha pasado la fecha de la licencia
                  //  Log.e("ControlDeVuelo", "Licencia caducada " + usuario);
                    return "licencia caducada";


                }
            }


        }catch (Exception e ) {
            e.printStackTrace();
           // Log.e("ControlDeVuelo", "ERROR EN JSON USUARIO" + e);
            return "imposible comprobar licencia";
        }


        return nombre_usuario;
    }

    class async_comprobar_licencia extends AsyncTask< String, String, String > {

        String user,lic;
        protected void onPreExecute() {
            pDialog = new ProgressDialog(contextt);
            pDialog.setMessage("Actualizando Licencia .....");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        protected String doInBackground(String... params) {

            user=params[0];
            lic=params[1];
            String Aux="SI";
            Aux=usuario_BD(user,lic);
            return Aux;
        }
        protected void onPostExecute(String result)
        {

           // Log.e("ControlDeVuelo", "Resultado Usuario_BD: " + result);
            if (result.equals("no esta en la base")){

                dialogo = Sin_Datos("No tiene Licencia para la aplicacion, Pongase en contacto con el administrador.");
                dialogo.show();

            }else{

                if (result.equals("0")){

                    dialogo = Sin_Datos("No tiene permiso para una nueva instalacion. Pongase en contacto con el administrador.");
                    dialogo.show();

                }else{
                    if (result.equals("licencia caducada")){
                        dialogo = Sin_Datos("La licencia ha caducado. Pongase en contacto con el administrador.");
                        dialogo.show();
                    }else {

                        if (result.equals("imposible comprobar licencia")){

                            dialogo = Sin_Datos("La licencia no esta correcta y no es posible en estos momentos comprobarla. Revise su conexion a internet e intentelo de nuevo");
                            dialogo.show();

                        }else{
                       //     Log.e("ControlDeVuelo", "Resultado nombre_usuario: " + nombre_usuario);
                        }


                    }
                }


            }

            pDialog.dismiss();
        }

    }
    private Dialog Sin_Datos(String texto){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("AVISO");
        builder.setMessage(texto);
        builder.setPositiveButton("SALIR", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

                finish();
            }
        });

        return builder.create();
    }
    public void crearBBDD() {

        usdbh = new Sqlclass_controlvuelo(this);
        try {
            usdbh.crearDataBase();
        } catch (IOException ioe) {
            throw new Error("ERRROR AL CREAR LA BASE DE DATOSSSS");
        }
    }
}
