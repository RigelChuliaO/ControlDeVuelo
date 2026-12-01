package com.wezen.rigel.controldevuelo;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.drawable.AnimationDrawable;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.SystemClock;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.widget.AppCompatCheckBox;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import java.io.IOException;
import java.sql.SQLClientInfoException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;

/**
 * Created by Rigel on 15/05/2016.
 */
public class Fragment_Vuelo extends Fragment {

    private LocationManager locManager;
    private TextView piloto,t_aterrizajes,destino_tt,lat_origen,lon_origen,lat_destino,lon_destino;
    private TextView copiloto,dni_piloto,dni_copiloto,hora_origenn,hora_destinoo;
    private EditText aeronave,ruta,comentario,destino_t,origen_t;
    private Spinner tipo;
    private Button boton_volar,mas_aterrizajes,menos_aterrizajes;
    private int aterrizajes=1,id_vuelo_registrado;
    private vuelo Vuelo;
    private ImageView img,img2;
    private LinearLayout l_matricula, l_coordenadas_origen,l_botones,l_coordenadas_destino,l_botones_aterrizajes,hora_origen,hora_final,l_piloto,l_copiloto;
    private CheckBox cb_registrar ;
    Httppostaux post;
    Httppostaux post2;
    Httppostaux post3;
    private ProgressDialog pDialog;
    private String id_vuelo_insertado="",tipo_act,tipo_licencia;
    private String[] datos_tipo=new String[]{"N"};
    private String longitud,vuelos="",vuelo_sin_cerrar,invitado="",tipo_vuelo="N",URL_connect_campo,URL_connect,licencia_pagina;
    public String latitud,altitud;
    Sqlclass_controlvuelo usdbh;
    public int vuelos_pendientes=0;

    public boolean terminado=false,registrar=false;
    public boolean tengo_coordenadas=false,en_vuelo=false;

    Dialog dialogo;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        final View rootView = inflater.inflate(R.layout.layout_fragment_vuelo, container, false);

        usdbh =new Sqlclass_controlvuelo(rootView.getContext());



        vuelo aux= new vuelo("","","","","","","","","","",0,"","","","","","","","");
        Vuelo=aux;

        piloto = (TextView)rootView.findViewById(R.id.tv_datos_piloto);
        dni_piloto = (TextView)rootView.findViewById(R.id.tv_dni_piloto);
        copiloto = (TextView)rootView.findViewById(R.id.tv_datos_copiloto);
        dni_copiloto = (TextView)rootView.findViewById(R.id.tv_dni_copiloto);
        aeronave = (EditText)rootView.findViewById(R.id.et_aeronave);
        ruta = (EditText)rootView.findViewById(R.id.et_origen);
        destino_tt =(TextView)rootView.findViewById(R.id.tt_destino);
        destino_t = (EditText)rootView.findViewById(R.id.et_destino);
        origen_t = (EditText)rootView.findViewById(R.id.et_origen);
        comentario = (EditText)rootView.findViewById(R.id.et_comentario);
        hora_origen = (LinearLayout)rootView.findViewById(R.id.t_hora_inicio);
        hora_final = (LinearLayout)rootView.findViewById(R.id.t_hora_final);
        hora_origenn = (TextView)rootView.findViewById(R.id.t_hora_inicio_);
        hora_destinoo = (TextView)rootView.findViewById(R.id.t_hora_final_);
        l_copiloto=(LinearLayout)rootView.findViewById(R.id.layout_copiloto);
        img = (ImageView)rootView.findViewById(R.id.img_piloto);
        img2 = (ImageView)rootView.findViewById(R.id.imagen_copi);
        lat_origen= (TextView)rootView.findViewById(R.id.t_lat_origen);
        lon_origen= (TextView)rootView.findViewById(R.id.t_lon_origen);
        lat_destino= (TextView)rootView.findViewById(R.id.t_lat_destino);
        lon_destino= (TextView)rootView.findViewById(R.id.t_lon_destino);
        t_aterrizajes = (TextView)rootView.findViewById(R.id.t_aterrizajes);
        l_matricula= (LinearLayout) rootView.findViewById(R.id.layout_matricula);
        l_coordenadas_origen= (LinearLayout) rootView.findViewById(R.id.layout_coordenadas_origen);
        l_coordenadas_destino= (LinearLayout) rootView.findViewById(R.id.layout_coordenadas_destino);
        l_botones_aterrizajes= (LinearLayout) rootView.findViewById(R.id.layout_botones_aterrizajes);
        l_piloto= (LinearLayout) rootView.findViewById(R.id.layout_piloto);
        l_botones= (LinearLayout) rootView.findViewById(R.id.layout_botones);
        boton_volar = (Button)rootView.findViewById(R.id.b_datos_volar);
        cb_registrar = (CheckBox)rootView.findViewById(R.id.cb_registrar);


        //CARGA  EL USUARIO EN PILOTO
        SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);
        final String dni_usuario = prefs.getString("dni_usuario", "Error dni usuario Preferencias.");
        final String nombre_usuario = prefs.getString("nombre_usuario", "Error nombre usuario Preferencias.");
        final String matricula_s= prefs.getString("matricula_sincerrar", "Matricula Aeronave");
        final String hora_ini_s=prefs.getString("hora_inicio_sincerrar", "Tarde");
        final String origen_s=prefs.getString("origen_sincerrar", "Desconocido");
        final String latitud_origen_s=prefs.getString("latitudOrigen_sincerrar", "Lat: buscandooo");
        final String longitud_origen_s=prefs.getString("longitudOrigen_sincerrar", "Lon: buscandooo");
        final String comentario_s=prefs.getString("comentario_sincerrar", "");
        final String tipo_s=prefs.getString("tipo_sincerrar", "Nere");
        final String copiloto_dni_s=prefs.getString("copiloto_dni_sincerrar", "Sin dni copiloto");
        final String aterrizajes_s=prefs.getString("aterrizajes_sincerrar", "1");
        final String vuelos_ms=prefs.getString("Vuelos_pendientes", "0");

        vuelos_pendientes=Integer.parseInt(vuelos_ms);

        licencia_pagina=prefs.getString("licencia_pagina", "Sin Registrar");


        URL_connect_campo=licencia_pagina+"android/pruebacampo.php";
        URL_connect=licencia_pagina+"android/addhora_completa.php";

        Log.e("ControlDeVuelo","PHP vuelo : "+URL_connect);


        tipo_licencia= prefs.getString("tipo", "Sin Tipo");
        vuelo_sin_cerrar=prefs.getString("vuelo_sin_cerrar", "NO");
        tipo_act= prefs.getString("Act", "Sin tipo");
        if (copiloto_dni_s.equals("Sin dni copiloto")){
            invitado="";

        }else{

            invitado=copiloto_dni_s;
        }

        dni_piloto.setText(dni_usuario);
        piloto.setText(nombre_usuario);
        aeronave.setText(matricula_s);

        //COMPLETA EL SPINER DE TIPO DE VUELO SEGUN LOS PERMISOS DE PILOTO
        tipo = (Spinner)rootView.findViewById(R.id.sp_tipo);

        Log.e("ControlDeVuelo","Vuelo: tipo: "+tipo_licencia +" Nº Vuelos:"+vuelos_pendientes);
        if (tipo_licencia.equals("P")){

            datos_tipo = new String[]{"Piloto al mando"};
            tipo.setEnabled(false);
        }
        if (tipo_licencia.equals("Ins")){
                  datos_tipo = new String[]{"Piloto al mando","Instructor en doble mando","Instructor en Vuelo solo","Examinador"};
        }
        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(getActivity(),android.R.layout.simple_spinner_item, datos_tipo);
        tipo.setAdapter(adaptador);

        //PARA CUANDO CAMBIA EL TIPO DE VUELO

        tipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent,
                                       View v, int position, long id) {
                if(datos_tipo[position]=="Piloto al mando"){

                    dni_piloto.setText(dni_usuario);
                    piloto.setText(nombre_usuario);

                    l_copiloto.setVisibility(View.GONE);
                    tipo_vuelo="N";
                    piloto.setEnabled(false);

                }
                if(datos_tipo[position]=="Instructor en doble mando"){

                    dni_piloto.setText(dni_usuario);
                    piloto.setText(nombre_usuario);

                    dni_copiloto.setText(""+invitado);
                    copiloto.setText("Pulsa aqui para modificar el Copiloto");

                    l_copiloto.setVisibility(View.VISIBLE);
                    tipo_vuelo="I";
                    piloto.setEnabled(false);
                    copiloto.setEnabled(true);

                }
                if(datos_tipo[position]=="Instructor en Vuelo solo"){

                    dni_copiloto.setText(dni_usuario);
                    copiloto.setText(nombre_usuario);
                    dni_piloto.setText(invitado);
                    piloto.setText("Pulsa aqui para modificar el Piloto");
                    piloto.setEnabled(true);

                    tipo_vuelo="IS";
                    l_copiloto.setVisibility(View.VISIBLE);
                    copiloto.setEnabled(false);
                }
                if(datos_tipo[position]=="Examinador"){

                    dni_piloto.setText(dni_usuario);
                    piloto.setText(nombre_usuario);

                    dni_copiloto.setText(""+invitado);
                    copiloto.setText("Pulsa aqui para modificar el Copiloto");

                    l_copiloto.setVisibility(View.VISIBLE);
                    tipo_vuelo="E";
                    piloto.setEnabled(false);
                    copiloto.setEnabled(true);

                }
            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        post=new Httppostaux();
        post2=new Httppostaux();
        post3=new Httppostaux();
///----------------CAMBIA LA MATRICULA DE AERONAVE-----------------------------
        aeronave.addTextChangedListener(new TextWatcher()
        {
            @Override
            public void afterTextChanged(Editable s) {

                activar_boton();

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }
        });

        ///----------------PULSA REGISTRA VUELO-----------------------------

        cb_registrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean isChecked = ((CheckBox)view).isChecked();

                registrar=isChecked;

            }
        });
//----------------------------------------------------BOTON A VOLAR---------------------------------------------------------------------------------------------------------------------------------------


        boton_volar.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                Log.e("ControlDeVuelo", "en el boton pone----"+boton_volar.getText().toString());
                    if (boton_volar.getText().toString().equals("Iniciar vuelo"))
                    {
                            dialogo = crearDialogoconfirmacion(v);
                            dialogo.show();

                    }else{

                        //AQUI PARA TERMINAR EL VUELO
                        locManager = (LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);
                        Location loc =locManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);

                        if (loc != null || Vuelo.getLat_Destino()!="") {

                            Log.e("ControlDeVuelo","Pulsado Boton TERMINAR");
                            Vuelo.setLat_Destino(""+loc.getLatitude());
                            Vuelo.setLon_Destino("" + loc.getLongitude());
                            lat_destino.setText("Lat: " + Vuelo.getLat_Destino().toString());
                            lon_destino.setText("Lon: " + Vuelo.getLon_Destino().toString());
                            //campo("" + loc.getLatitude(), "" + loc.getLongitude(), "destino");

                            Log.e("ControlDeVuelo","Ultima posicion Lat:" + loc.getLatitude() + "   Lon:" + loc.getLongitude() + " Alt:" + loc.getAltitude());

                            dialogo = crearDialogoconfirmacion_terminar(v);
                            dialogo.show();
                            // completa todos los datos del vuelo.

                        }else{

                            Toast toast1 =
                                    Toast.makeText(getActivity(),
                                            "Espera a que el GPS localice coordenadas para cerrar el vuelo", Toast.LENGTH_SHORT);
                            toast1.show();

                        }



                    }


                    }
            });

        //PULSAR TEXTO PILOTO----------------------------------------------------------------------------------------------------------------


        piloto.setOnClickListener(new View.OnClickListener()
        {
            public void onClick(View v) {
                dialogo = invitado(v,"Piloto");
                dialogo.show();
            }
        });
        //////////////////////-----------------------------Botones ATERRIZAJES--------------------------
        //PULSAR + ATERRIZAJES
        mas_aterrizajes = (Button)rootView.findViewById(R.id.b_mas_aterrizajes);

        mas_aterrizajes.setOnClickListener(new View.OnClickListener()
        {
            public void onClick(View v) {
                aterrizajes=aterrizajes+1;
                t_aterrizajes.setText("Aterrizajes:"+aterrizajes);
                Vuelo.setAterrizajes(aterrizajes);

                SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("aterrizajes_sincerrar",""+Vuelo.getAterrizajes());
                editor.commit();

            }
        });

        //PULSAR - ATERRIZAJES
        menos_aterrizajes = (Button)rootView.findViewById(R.id.b_menos_aterrizajes);
        menos_aterrizajes.setOnClickListener(new View.OnClickListener()
        {
            public void onClick(View v) {

                if (aterrizajes==1)
                {
                    t_aterrizajes.setText("Aterrizajes:"+aterrizajes);

                }else{
                    aterrizajes=aterrizajes-1;
                    t_aterrizajes.setText("Aterrizajes:"+aterrizajes);
                }
                Vuelo.setAterrizajes(aterrizajes);
                SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("aterrizajes_sincerrar",""+Vuelo.getAterrizajes());
                editor.commit();
            }
        });

        //PULSAR TEXTO COPILOTO

        copiloto.setOnClickListener(new View.OnClickListener()
        {
            public void onClick(View v) {
                dialogo = invitado(v,"Copiloto");
                dialogo.show();

            }
        });

        //SI HAY VUELO PENDIENTE

        if (vuelo_sin_cerrar.equals("NO"))
        {
            boton_volar.setEnabled(false);
        }else{
            // Tiene qe cargar los datos del fichero
            //ivAnimacion.setVisibility(View.VISIBLE);
            //savingAnimation.start();

            en_vuelo=true;
            aeronave.setEnabled(false);
            ruta.setEnabled(false);
            comentario.setEnabled(false);
            piloto.setEnabled(false);
            piloto.setEnabled(false);
            l_copiloto.setEnabled(false);
            l_copiloto.setVisibility((View.GONE));
            tipo.setEnabled(false);
            aterrizajes=Integer.parseInt(aterrizajes_s);
            t_aterrizajes.setText("Aterrizajes:"+aterrizajes_s);
            Log.e("ControlDeVuelo", "Hay vuelo pendiente   "+tipo_s);
            if(tipo_s.equals("N")){
                datos_tipo = new String[]{"Piloto al mando"};
            }
            if(tipo_s.equals("Ins")){

                datos_tipo = new String[]{"Instructor en doble mando"};
                l_copiloto.setEnabled(true);
                l_copiloto.setVisibility((View.VISIBLE));
                copiloto.setText("");
            }
            if(tipo_s.equals("I")) {
                datos_tipo = new String[]{"Instructor en Vuelo solo"};
                l_copiloto.setEnabled(true);
                l_copiloto.setVisibility((View.VISIBLE));
            }
            if(tipo_s.equals("E")) {
                datos_tipo = new String[]{"Instructor en Vuelo solo"};
                l_copiloto.setEnabled(true);
                l_copiloto.setVisibility((View.VISIBLE));
            }

            activar_boton();

            ArrayAdapter<String> adaptador2 = new ArrayAdapter<String>(getActivity(),android.R.layout.simple_spinner_item, datos_tipo);
            tipo.setAdapter(adaptador2);
            tipo.setVisibility(View.VISIBLE);

            //Que rellene bien los campos
            if(tipo_s.equals("Piloto al mando")){

                l_copiloto.setVisibility(View.GONE);

            }else {
                mas_aterrizajes.setVisibility(View.VISIBLE);
                menos_aterrizajes.setVisibility(View.VISIBLE);
                t_aterrizajes.setVisibility(View.VISIBLE);
                dni_copiloto.setText(copiloto_dni_s);
                dni_copiloto.setVisibility(View.VISIBLE);
            }

            hora_origenn.setText(hora_ini_s);
            hora_origen.setVisibility(View.VISIBLE);
            comentario.setText(comentario_s);
            comentario.setVisibility(View.VISIBLE);

            lat_origen.setText("Lat: " + latitud_origen_s);
            lon_origen.setText("Lon: "+longitud_origen_s);

            dialogo = aviso_vuelo_pendiente();
            dialogo.show();

            l_coordenadas_destino.setVisibility(View.VISIBLE);
            l_coordenadas_origen.setBackgroundResource(R.drawable.stilo2);
            origen_t.setText(origen_s);
            lat_destino.setText("Lat: Buscando...");
            lon_destino.setText("Lon: Buscando...");

            destino_tt.setVisibility(View.VISIBLE);
            destino_t.setVisibility(View.VISIBLE);
            lat_destino.setVisibility(View.VISIBLE);
            lon_destino.setVisibility(View.VISIBLE);

            locManager =(LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);

            if (!locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                Log.e("GPS APAGADO","");
                dialogo = GPS_apagado();
                dialogo.show();
            }else
            {
                Log.e("GPS ENCENDIDO","");
                iniciarServicio();
            }

            boton_volar.setText("Cerrar Vuelo Pendiente");
        }

        iniciarServicio();
        activar_boton();

        return rootView;

    }
    public void cambiar_fragment(){

        Fragment fragment = null;

        fragment = new Fragment_general();
        Log.e("Cargar Fragment", "VUELO");

        FragmentManager fragmentManager = getFragmentManager();
        fragmentManager.beginTransaction()
                .replace(R.id.content_activiti__principal, fragment).commit();

    }

    public void salir(){

        if(boton_volar.getText().equals("Terminar Vuelo"))
        {

            new AlertDialog.Builder(getActivity())
                    .setTitle("El Vuelo esta en marcha")
                    .setMessage("Seguro que quieres salir?. El vuelo quedara pendiente de que lo cierres cuando abras de nuevo la aplicacion.")
                    .setNegativeButton(android.R.string.no, null)
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface arg0, int arg1) {
                            Log.e("SALIENDO","Ha salido del vuelo sin cerrar el vuelo");

                            cambiar_fragment();
                        }
                    }).create().show();

        }
        if(boton_volar.getText().equals("Vuelo Terminado")){
            cambiar_fragment();
        }
        if(boton_volar.getText().equals("INICIAR VUELO")){
            cambiar_fragment();
        }
        if(boton_volar.getText().equals("Cerrar Vuelo Pendiente")){
            new AlertDialog.Builder(getActivity())
                    .setTitle("El Vuelo esta en marcha")
                    .setMessage("Seguro que quieres salir?. El vuelo quedara pendiente de que lo cierres cuando abras de nuevo la aplicacion.")
                    .setNegativeButton(android.R.string.no, null)
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {

                        public void onClick(DialogInterface arg0, int arg1) {
                            Log.e("SALIENDO","Ha salido del vuelo sin cerrar el vuelo");
                            cambiar_fragment();
                        }
                    }).create().show();

        }
    }

    private Dialog crearDialogoconfirmacion(final View v)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Seguro que quieres iniciar el Vuelo??");
        builder.setPositiveButton("SI", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

                l_coordenadas_destino.setVisibility(View.VISIBLE);
                //Animacion
               //ivAnimacion.setVisibility(View.VISIBLE);
                //savingAnimation.start();
                //INICIAR EL VUELOOOOOOOOOOOOOO

                //-- marcar la hora de inicio

                String aux_piloto = "",aux_copiloto="";

                Vuelo.setHora(hora_origenn.getText().toString());
                Vuelo.setPiloto(dni_piloto.getText().toString());
                Vuelo.setRuta("");
                Vuelo.setCopiloto(dni_copiloto.getText().toString());
                Vuelo.setAeronave(aeronave.getText().toString());
                Vuelo.setComentario(""+comentario.getText());
                boton_volar.setEnabled(false);
                //LA FECHA
                String aux_fecha="";
                String aux_fecha_registro="";
                SimpleDateFormat sf_2 = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat sf_1 = new SimpleDateFormat("yyyy-MM-dd hh:mm");
                Calendar calendari_2 = Calendar.getInstance();
                aux_fecha_registro=sf_1.format(calendari_2.getTime());
                aux_fecha=sf_2.format(calendari_2.getTime());


                if(tipo_vuelo.equals("N")){
                    aux_piloto=Vuelo.getPiloto().toString();
                    aux_copiloto="";
                }else{
                    l_botones_aterrizajes.setVisibility(View.VISIBLE);

                    if (tipo_vuelo.equals("IS")){
                        aux_piloto=Vuelo.getPiloto().toString();
                        aux_copiloto=copiloto.getText().toString();
                    }
                    if (tipo_vuelo.equals("I")){
                        aux_piloto=piloto.getText().toString();
                        aux_copiloto=Vuelo.getCopiloto().toString();
                    }
                }

                en_vuelo=true;

                //GUARDAMOS PROVISIONALMENETE EN _SINCERRAR
                SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("vuelo_sin_cerrar", "SI");
                editor.putString("piloto_sincerrar", aux_piloto);
                editor.putString("piloto_dni_sincerrar", ""+dni_piloto.getText());
                editor.putString("copiloto_sincerrar", aux_copiloto);
                if (dni_copiloto.getText().equals("")){
                    editor.putString("copiloto_dni_sincerrar", "0");
                }else{
                    editor.putString("copiloto_dni_sincerrar", ""+dni_copiloto.getText());
                }

                editor.putString("hora_inicio_sincerrar",hora_origenn.getText().toString());
                Log.e("ControlDeVuelo","tipo_sincerrar " + tipo_vuelo);
                editor.putString("tipo_sincerrar", tipo_vuelo);
                editor.putString("matricula_sincerrar", Vuelo.getAeronave().toString());
                editor.putString("ruta_sincerrar",Vuelo.getRuta().toString());
                editor.putString("comentario_sincerrar", Vuelo.getComentario().toString());
                editor.putString("origen_sincerrar", Vuelo.getOrigen().toString());
                editor.putString("latitudOrigen_sincerrar",Vuelo.getLat_Origen().toString());
                editor.putString("longitudOrigen_sincerrar",Vuelo.getLon_Origen().toString());
                editor.putString("aterrizajes_sincerrar",""+Vuelo.getAterrizajes());
                editor.putString("fecha_sincerrar", aux_fecha);

                editor.commit();

                // anula el resto

                aeronave.setEnabled(false);
                ruta.setEnabled(false);
                piloto.setEnabled(false);
                copiloto.setEnabled(false);
                tipo.setEnabled(false);
                boton_volar.setText("Terminar Vuelo");
                cb_registrar.setVisibility(View.GONE);

                // crea vuelo en la base si quiere registrar la ruta.

                cb_registrar.setEnabled(false);


                if (registrar) {
                    ContentValues vuelo_registrar = new ContentValues();
                    vuelo_registrar.put("comentario", Vuelo.getComentario().toString());
                    vuelo_registrar.put("origen",Vuelo.getOrigen().toString());
                    vuelo_registrar.put("matricula", Vuelo.getAeronave().toString());
                    vuelo_registrar.put("fecha", aux_fecha_registro);
                    id_vuelo_registrado=usdbh.insertar_nuevo_vuelo(vuelo_registrar);
                    Log.e("ControlDeVuelo"," Ultima ID BD"+id_vuelo_registrado);
                    new async_registrar_vuelo().execute();
                }


            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        return builder.create();
    }

    private Dialog crearDialogoconfirmacion_terminar(final View v)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        builder.setTitle("Quiere cerrar el vuelo?");
        builder.setPositiveButton("SI", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                /////ANIMACION
               // ivAnimacion.setVisibility(View.INVISIBLE);
              //  savingAnimation.stop();

                String aux_hora_fin="";

                //tomo la hora para guardarla.
                SimpleDateFormat sf = new SimpleDateFormat("HH:mm:ss");
                Calendar calendari = Calendar.getInstance();
                aux_hora_fin= sf.format(calendari.getTime()).toString();

                hora_destinoo.setText(sf.format(calendari.getTime()).toString());

                boton_volar.setText("Vuelo Terminado");
                boton_volar.setEnabled(false);
                mas_aterrizajes.setEnabled(false);
                menos_aterrizajes.setEnabled(false);
                comentario.setEnabled(false);
                Log.e("ControlDeVuelo"," Si quiero cerrar el vuelo");
                if(tipo.getSelectedItem().toString().equals("N")){
                    aterrizajes=1;
                }
                registrar=false;
                vuelos_pendientes=vuelos_pendientes+1;

                SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString("Vuelo"+vuelos_pendientes+"_piloto", prefs.getString("piloto_dni_sincerrar", "0"));
                editor.putString("Vuelo"+vuelos_pendientes+"_copiloto", prefs.getString("copiloto_dni_sincerrar", "0"));
                editor.putString("Vuelo"+vuelos_pendientes +"_fecha", prefs.getString("fecha_sincerrar", "error fecha"));
                editor.putString("Vuelo"+vuelos_pendientes+"_hora_inicio", prefs.getString("hora_inicio_sincerrar", "Error Hora"));
                editor.putString("Vuelo"+vuelos_pendientes +"_tipo", prefs.getString("tipo_sincerrar", "Error Tipo"));
                editor.putString("Vuelo"+vuelos_pendientes+"_matricula", prefs.getString("matricula_sincerrar", ""));
                editor.putString("Vuelo"+vuelos_pendientes+"_ruta", prefs.getString("ruta_sincerrar", "Error Ruta"));
                editor.putString("Vuelo"+vuelos_pendientes+"_comentario",""+comentario.getText());
                editor.putString("Vuelo"+vuelos_pendientes+"_origen", prefs.getString("origen_sincerrar", "error Origen"));
                editor.putString("Vuelo"+vuelos_pendientes + "_latitudOrigen", prefs.getString("latitudOrigen_sincerrar", "Error Latorigen"));
                editor.putString("Vuelo"+vuelos_pendientes+"_longitudOrigen",prefs.getString("longitudOrigen_sincerrar", "Error Lonorigen"));
                editor.putString("Vuelo"+vuelos_pendientes + "_destino", Vuelo.getDestino());
                editor.putString("Vuelo" + vuelos_pendientes + "_latitudDestino", "" + Vuelo.getLat_Destino());
                editor.putString("Vuelo" + vuelos_pendientes + "_longitudDestino", "" + Vuelo.getLon_Destino());
                editor.putString("Vuelo" + vuelos_pendientes + "_hora_fin", aux_hora_fin);
                editor.putString("Vuelo" + vuelos_pendientes + "_fecha", prefs.getString("fecha_sincerrar", "Error fecha"));
                editor.putString("Vuelo" + vuelos_pendientes + "_aterrizajes", "" + aterrizajes);
                editor.putString("vuelo_sin_cerrar", "NO");
                editor.putString("copiloto_dni_sincerrar", "0");
                editor.commit();

               Log.e("ControlDeVuelo","Vuelos pendientes " + vuelos_pendientes+ " CONEXION: " + verificaConexion(getActivity()));

                if  (verificaConexion(getActivity())) {
                    //hay datos asi que a enviar los vuelos.
                    new async_enviar_vuelos().execute();

                    SharedPreferences prefs2 = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor2 = prefs2.edit();
                    editor2.putString("Vuelos_pendientes", "0");
                    editor2.putString("vuelo_sin_cerrar", "NO");
                    editor2.commit();

                }else {

                    SharedPreferences prefs2 = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor2 = prefs2.edit();
                    editor2.putString("Vuelos_pendientes", "" + vuelos_pendientes);
                    editor2.commit();
                    Toast toast1 =
                            Toast.makeText(getActivity().getApplicationContext(),
                                    "Añadiendo el vuelo pendiente Nº " + vuelos_pendientes, Toast.LENGTH_SHORT);
                    toast1.show();

                }
                terminado=true;
            }
        });

        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();

            }
        });


        return builder.create();
    }

    public static boolean verificaConexion(Context ctx) {

        boolean estaConectado = false;

        try {
            ConnectivityManager cm =
                    (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);

            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
          //  Log.e("ControlDeVuelo", "VERIFICAR DATOS Tiene datos: " + estaConectado);

            return activeNetwork != null && activeNetwork.isConnected();

        } catch (Exception e) {

            return false;
        }

    }
    class async_registrar_vuelo extends AsyncTask< String, String, String > {

        protected void onPreExecute() {
            //para el progress dialog

        }
        protected String doInBackground(String... params) {

            String Aux="";

            Log.e("ControlDeVuelo"," Async registrando vuelo "+registrar);
            while (registrar){


                SimpleDateFormat sf = new SimpleDateFormat("HH:mm:ss");
                Calendar calendari = Calendar.getInstance();

                ContentValues posicion = new ContentValues();
                posicion.put("vuelo", id_vuelo_registrado);
                posicion.put("lat",latitud);
                posicion.put("lon",longitud);
                posicion.put("alt", altitud);
                posicion.put("fecha", sf.format(calendari.getTime()).toString());

                usdbh.insertar_registro_vuelo(posicion);
                SystemClock.sleep(3000);
                Log.e("ControlDeVuelo"," Async registrando vuelo"+latitud +"   "+longitud);

            }

            return Aux;
        }

        protected void onPostExecute(String result) {
            Log.e("ControlDeVuelo"," Async registrando vuelo "+registrar);

        }
    }
    class async_enviar_vuelos extends AsyncTask< String, String, String > {

        protected void onPreExecute() {
            //para el progress dialog
            pDialog = new ProgressDialog(getActivity());
            pDialog.setMessage("Enviando "+ vuelos+"vuelos pendientes ...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        protected String doInBackground(String... params) {

            String Aux="";
            int aux_vuelos=vuelos_pendientes;
            int i;
            Log.e("ControlDeVuelo"," Async enviando vuelo");
            for (i=1;i<=aux_vuelos;i++){

                Aux=registrar_vuelo(i);

            }

            return Aux;

        }

        protected void onPostExecute(String result) {

            pDialog.dismiss();

        }
    }
    class async_campo extends AsyncTask< String, String, String > {

        protected void onPreExecute() {

        }

        protected String doInBackground(String... params) {

            String Aux="";
            Aux=buscar_campo();
            return Aux;

        }

        protected void onPostExecute(String result) {

            if (verificaConexion(getActivity())){

            }else{
                result="SIN DATOS";
            }
            if (en_vuelo){
                destino_t.setText(result);
                Vuelo.setDestino(result);
            }else{
                origen_t.setText(result);
                Vuelo.setOrigen(result);
            }

        }
    }

    public String buscar_campo() {
        String resultado;

        ArrayList<NameValuePair> postparameters2send= new ArrayList<NameValuePair>();

        if (en_vuelo){
            postparameters2send.add(new BasicNameValuePair("latpos",Vuelo.getLat_Destino().toString()));
            postparameters2send.add(new BasicNameValuePair("lonpos",Vuelo.getLon_Destino().toString()));

        }else{
            postparameters2send.add(new BasicNameValuePair("latpos",Vuelo.getLat_Origen().toString()));
            postparameters2send.add(new BasicNameValuePair("lonpos",Vuelo.getLon_Origen().toString()));

        }


        resultado=""+post.getserverString(postparameters2send, URL_connect_campo);

      //  Log.e("ControlDeVuelo","Resultado campo: "+en_vuelo+ ": "+resultado);

            return resultado;



    }

    public String registrar_vuelo(int vuelo) {
        String resultado,campo_ini,campo_fin;

        //Coge el vuelo que le mando.
        SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);
        final String forma = prefs.getString("Vuelo" + vuelo + "_tipo", "Error tipo de vuelo");
        final String fecha = prefs.getString("Vuelo" + vuelo + "_fecha", "Error fecha de vuelo");
        final String matricula= prefs.getString("Vuelo" + vuelo + "_matricula", "Error aeronave");
        final String hora_fin=prefs.getString("Vuelo"+vuelo+"_hora_fin", "Error hora fin");
        final String hora_ini=prefs.getString("Vuelo"+vuelo+"_hora_inicio", "Error hora inicio");
        final String piloto=prefs.getString("Vuelo"+vuelo+"_piloto", "Error piloto");
        final String copiloto=prefs.getString("Vuelo"+vuelo+"_copiloto", "Error copiloto");
        final String comentario=prefs.getString("Vuelo"+vuelo+"_comentario", "Error comentario");
        final String ruta=prefs.getString("Vuelo"+vuelo+"_ruta", "Error ruta");
        final String aterrizajes=prefs.getString("Vuelo"+vuelo+"_aterrizajes", "Error aterrizajes");
        final String lat_ini=prefs.getString("Vuelo"+vuelo+"_latitudOrigen", "Error lat ini");
        final String lon_ini=prefs.getString("Vuelo"+vuelo+"_longitudOrigen", "Error lon ini");
        final String origen=prefs.getString("Vuelo"+vuelo+"_origen", "Error origen");
        final String lat_fin=prefs.getString("Vuelo"+vuelo+"_latitudDestino", "Error lat fin");
        final String lon_fin=prefs.getString("Vuelo"+vuelo+"_longitudDestino", "Error lon fin");
        final String destino=prefs.getString("Vuelo"+vuelo+"_destino", "Error destino");

       // Log.e("ControlDeVuelo","VUELO, Subir vuelo: "+matricula+ " " + hora_ini + " La:"+lat_ini +" Long:"+lon_ini);
        //Creamos un ArrayList del tipo nombre valor para agregar los datos recibidos por los parametros anteriores
        // y enviarlo mediante POST a nuestro sistema para relizar la validacion.

        ArrayList<NameValuePair> postparameters1send= new ArrayList<NameValuePair>();
        postparameters1send.add(new BasicNameValuePair("latpos",lat_ini));
        postparameters1send.add(new BasicNameValuePair("lonpos",lon_ini));

        campo_ini=""+post.getserverString(postparameters1send, URL_connect_campo);

        ArrayList<NameValuePair> postparameters3send= new ArrayList<NameValuePair>();
        postparameters3send.add(new BasicNameValuePair("latpos",lat_fin));
        postparameters3send.add(new BasicNameValuePair("lonpos",lon_fin));

        campo_fin=""+post.getserverString(postparameters3send, URL_connect_campo);


        ArrayList<NameValuePair> postparameters2send= new ArrayList<NameValuePair>();

        postparameters2send.add(new BasicNameValuePair("forma",forma));
        postparameters2send.add(new BasicNameValuePair("matricula",matricula));
        postparameters2send.add(new BasicNameValuePair("fecha",fecha));
        postparameters2send.add(new BasicNameValuePair("hora_ini",hora_ini));
        postparameters2send.add(new BasicNameValuePair("hora_fin",hora_fin));
        postparameters2send.add(new BasicNameValuePair("id_usuario",piloto));
        postparameters2send.add(new BasicNameValuePair("id_copiloto",copiloto));
        postparameters2send.add(new BasicNameValuePair("comentario",comentario));
        postparameters2send.add(new BasicNameValuePair("ruta",ruta));
        postparameters2send.add(new BasicNameValuePair("aterrizajes",aterrizajes));
        postparameters2send.add(new BasicNameValuePair("lat",lat_ini));
        postparameters2send.add(new BasicNameValuePair("lon", lon_ini));
        postparameters2send.add(new BasicNameValuePair("origen", campo_ini));
        postparameters2send.add(new BasicNameValuePair("latfin", lat_fin));
        postparameters2send.add(new BasicNameValuePair("lonfin", lon_fin));
        postparameters2send.add(new BasicNameValuePair("destino", campo_fin));

        resultado=""+post.getserverString(postparameters2send, URL_connect);

       Log.e("ControlDeVuelo","Resultado añadir Vuelo: "+resultado  + " direccion:"+ URL_connect);
        return resultado;

    }

    public void iniciarServicio(){
        //Crea el objeto que gestiona las localizaciones
        //Obtenemos una referencia al LocationManager
        Location loc = null;

        locManager =
                (LocationManager)getActivity().getSystemService(Context.LOCATION_SERVICE);

        //Mostramos la última posición conocida
        //muestraPosicionActual(loc);

        //Nos registramos para recibir actualizaciones de la posición
        LocationListener locListener = new LocationListener() {
            public void onLocationChanged(Location location) {

                muestraPosicionActual(location);
            }
            public void onProviderDisabled(String provider){
             //   Log.e("GPS","Provider OFF");

            }
            public void onProviderEnabled(String provider){
            //    Log.e("GPS","Provider OFF");
                 }

            public void onStatusChanged(String provider, int status, Bundle extras) {
             //   Log.e("GPS","Provider Status: " + status);
            }

        };

        locManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER, 0,0, locListener);
       // Log.e("GPS","Si que lo leooooo");
    }

    public void muestraPosicionActual(Location loc){
        SimpleDateFormat sf = new SimpleDateFormat("HH:mm");
        Calendar calendari = Calendar.getInstance();
       // Log.e("ControlDeVuelo", "GPS Terminado=" + terminado);
        if (terminado) {

        }else {
            if (loc == null) {//Si no se encuentra localización, se mostrará "Buscando"
                longitud = "Buscando..";
                latitud = "Buscando..";
            } else {//Si se encuentra, se mostrará la latitud y longitud
                tengo_coordenadas=true;
                latitud = (String.valueOf(loc.getLatitude()));
                longitud = (String.valueOf(loc.getLongitude()));
                altitud =(String.valueOf(loc.getAltitude()));
                if (en_vuelo) {

                    Vuelo.setLat_Destino(latitud);
                    Vuelo.setLon_Destino(longitud);
                    lat_destino.setText("Lat: " + Vuelo.getLat_Destino().toString());
                    lon_destino.setText("Lon: "+Vuelo.getLon_Destino().toString());
                    hora_destinoo.setText(sf.format(calendari.getTime()));
                    hora_final.setVisibility(View.VISIBLE);
                    Log.e("ControlDeVuelo", "GPS coordenadas de Destino");
                    l_coordenadas_destino.setBackgroundResource(R.drawable.estilo_tipo_vuelo);

                    new async_campo().execute();

                } else {
                    Vuelo.setLat_Origen(latitud);
                    Vuelo.setLon_Origen(longitud);

                    lat_origen.setText("Lat: " + Vuelo.getLat_Origen().toString());
                    lon_origen.setText("Lon: " + Vuelo.getLon_Origen().toString());
                    hora_origenn.setText(sf.format(calendari.getTime()));
                    hora_origen.setVisibility(View.VISIBLE);
                    boton_volar.setEnabled(false);
                    Log.e("ControlDeVuelo", "GPS coordenadas de Origen");
                    l_coordenadas_origen.setBackgroundResource(R.drawable.estilo_tipo_vuelo);
                    //Aqui deberia comprobar el campo
                    new async_campo().execute();

                }

                activar_boton();
              //  Log.e("ControlDeVuelo", "Langitud->" + longitud);
              //  Log.e("ControlDeVuelo", "Latitud->" + latitud);

            }
        }
    }

    private Dialog GPS_apagado(){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("GPS APAGADO¡¡");
        builder.setMessage("Encienda el GPS y reinicia la aplicación");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which)
            {

                cambiar_fragment();

            }
        });

        return builder.create();
    }

    private Dialog aviso_vuelo_pendiente()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("ATENCION");
        builder.setMessage("Hay un vuelo pendiente de la ultima sesion.");

        builder.setPositiveButton("ACEPTAR", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which)
            {

            }
        });

        return builder.create();
    }

    private Dialog invitado(final View v, final String tipo)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        final EditText nuevo = new EditText(getActivity());
        nuevo.setInputType(InputType.TYPE_CLASS_NUMBER);
        nuevo.setText("");

        builder.setView(nuevo);

        builder.setTitle("Introduce " + tipo);
        //builder.setMessage("Introduce el nombre del proyecto.");
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

                invitado=nuevo.getText().toString();

                if (tipo.equals("Piloto")) {
                    dni_piloto.setText(nuevo.getText().toString());
                } else {
                    dni_copiloto.setText(nuevo.getText().toString());

                }

            activar_boton();
            }
        });
        builder.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        return builder.create();
    }

    private void activar_boton(){

        boolean aux =true;

        if (aeronave.getText().toString().equals("Matricula Aeronave")){

            l_matricula.setBackgroundResource(R.drawable.stilo2_error);
            aux=false;
        }else{

            l_matricula.setBackgroundResource(R.drawable.estilo_tipo_vuelo);
        }

        if (tengo_coordenadas){
        }else{
            aux=false;
        }
       // Log.e("ControlDeVuelo"," Activar Boton dni copiloto: "+dni_copiloto.getText()+"tipo de vuelo:"+tipo_vuelo);
        if (tipo_vuelo.equals("N")){

        }else{

            if (dni_copiloto.getText().equals("")){

                l_copiloto.setBackgroundResource(R.drawable.stilo2_error);
                aux=false;
            }else{
                l_copiloto.setBackgroundResource(R.drawable.estilo_tipo_vuelo);
            }

            if (dni_piloto.getText().equals("")){

                l_piloto.setBackgroundResource(R.drawable.stilo2_error);
                aux=false;
            }else{
                l_piloto.setBackgroundResource(R.drawable.estilo_tipo_vuelo);
            }

        }

        if (aux) {
            l_botones.setVisibility(View.VISIBLE);
        }else{
            l_botones.setVisibility(View.GONE);
        }

       // Log.e("ControlDeVuelo", "Activar boton"+aux);
        boton_volar.setEnabled(aux);
    }


}
