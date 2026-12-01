package com.wezen.rigel.controldevuelo;

import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.sql.Time;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

/**
 * Created by Rigel on 15/05/2016.
 */
public class Fragment_Lista_vuelos extends Fragment {

    vuelo[] Lista_gorda_vuelos;
    String php_vuelos="listar_vuelos.php", direccion,dni_usuario,tipo_licencia,modo="Piloto al mando",tiempo="Un año";
    ListView lista_vueloss;
    Httppostaux post;
    boolean lista_cargada=false;
    private String[] vuelos_tipo;
    Spinner tipos_vuelo,tiempos;
    Date fecha_desde;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        final View rootView = inflater.inflate(R.layout.layout_fragment_listado_vuelos, container, false);

        post=new Httppostaux();

        final SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);

        direccion= prefs.getString("licencia_pagina", "Sin Registrar")+ "android/"+php_vuelos;
        dni_usuario = prefs.getString("dni_usuario", "Error");
        tipo_licencia= prefs.getString("tipo", "Sin Tipo");

        lista_vueloss=(ListView) rootView.findViewById(R.id.lista_vuelos);

         new async_actualizar_lista_vuelos().execute();

        tipos_vuelo = (Spinner)rootView.findViewById(R.id.sp_tipos_vuelo);
        tiempos = (Spinner)rootView.findViewById(R.id.sp_tiempo);
        final String[] tiempos_string= new String[]{"Un año", "Seis Meses","Todos"};
        ArrayAdapter<String> adaptador_2 = new ArrayAdapter<String>(getActivity(),android.R.layout.simple_spinner_item, tiempos_string);
        tiempos.setAdapter(adaptador_2);

        tiempos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent,
                                       View v, int position, long id) {
                tiempo=tiempos_string[position];
                actualizar_lista_vuelos();

            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });



        if (tipo_licencia.equals("P")){

            vuelos_tipo = new String[]{"Pilot al mando", "Instrucción: Doble Mando"};
            tipos_vuelo.setEnabled(false);
        }
        if (tipo_licencia.equals("Ins")){
            vuelos_tipo = new String[]{"Piloto al mando","Instructor en Vuelo Solo","Instrucción: Doble Mando","Examinador"};
        }


        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(getActivity(),android.R.layout.simple_spinner_item, vuelos_tipo);
        tipos_vuelo.setAdapter(adaptador);


        tipos_vuelo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent,
                                       View v, int position, long id) {
                modo =vuelos_tipo[position];
                actualizar_lista_vuelos();

            }

            public void onNothingSelected(AdapterView<?> parent) {
            }
        });


        return rootView;

    }


    class async_actualizar_lista_vuelos extends AsyncTask< String, String, String > {


        private ProgressDialog pDialog;

        protected void onPreExecute() {
            //para el progress dialog
            pDialog = new ProgressDialog(getActivity());
            pDialog.setMessage("Actualizando vuelos desde la base de datos....");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        protected String doInBackground(String... params) {


           String Aux = Leer_vuelos(dni_usuario);

            return Aux;
        }
        protected void onPostExecute(String result)
        {
            lista_cargada=true;
            actualizar_lista_vuelos();
            pDialog.dismiss();//ocultamos progess dialog.
        }

    }

    public String Leer_vuelos (String usuario) {

        ArrayList<NameValuePair> postparameters2send = new ArrayList<NameValuePair>();

        postparameters2send.add(new BasicNameValuePair("usuario", usuario));

        JSONArray ultimos_vuelos = post.getserverdata(postparameters2send, direccion);

        JSONObject jsonObj = null;
        //Log.e("ControlDeVuelo", "Lista de vuelos usuario " + usuario);
        //Log.e("ControlDeVuelo", "Lista de vuelos direccion php" + direccion);
        Log.e("ControlDeVuelo", "Lista de vuelos Leidos de " + ultimos_vuelos.length());
        int i=0;

        if (ultimos_vuelos != null) {
            int Aux_N_vuelos=Integer.parseInt(usuario);
            try {
                vuelo[] Lista_vuelos=new vuelo[ultimos_vuelos.length()];
                for (i=0;i<=ultimos_vuelos.length()-1;i++){
                    jsonObj = ultimos_vuelos.getJSONObject(i);

                    //Log.e("ControlDeVuelo", "VUELO "+ i + "  "+ jsonObj.getString("forma"));
                    Lista_vuelos[i]=new vuelo(jsonObj.getString("fecha"),jsonObj.getString("id_usuario"), jsonObj.getString("id_copiloto"), jsonObj.getString("matricula"), "", "", jsonObj.getString("hora_ini"), jsonObj.getString("hora_fin"), dni_usuario, jsonObj.getString("id_copiloto"), jsonObj.getInt("aterrizajes"), jsonObj.getString("forma"), jsonObj.getString("campoini"), jsonObj.getString("campofin"), jsonObj.getString("latini"), jsonObj.getString("lonini"), jsonObj.getString("latfin"), jsonObj.getString("lonfin"),jsonObj.getString("id"));
                }

                Lista_gorda_vuelos=Lista_vuelos;
                if (Lista_gorda_vuelos==null){
                    Log.e("VUELLOOOOO", " Lista de Vuelos vacia" +
                            "");

                }
            } catch (JSONException e) {
                e.printStackTrace();
                Log.e("ControlDeVuelo", "Error al guarda vuelo "+ e);
                //   Log.e("ERROR EVENTO:", "" + e);
            }



        }else{
            Log.e("VUELLOOOOO", " No Hay Vuelossss");

        }



        return "ok";
    }

    public void actualizar_lista_vuelos(){

        vuelo[] Lista_seleccion_vuelos = new vuelo[0];
        int i,aux_normales=0,aux_i=0,aux_is=0,aux_e=0;
        String aux = "N";
        int minutos = 0, horas = 0, aterrizajes = 0;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        Calendar calendari = Calendar.getInstance();
        // Log.e("ControlDeVuelo", "Lista_Vuelos  "+modo + " "+ tiempo) ;

        switch (tiempo) {
            case "Un año":
                calendari.add(Calendar.DATE,-365);
                break;

            case "Seis Meses":
                calendari.add(Calendar.DATE,-180);
                break;

            case "Todos":
                calendari.add(Calendar.DATE,-14000);
                break;

            default:
                break;
        }

        fecha_desde=calendari.getTime();


        if (lista_cargada) {




                Date strDate = null;
                // Log.e("ControlDeVuelo", "Lista_Vuelos lista_gorda: "  + Lista_gorda_vuelos.length );
                //  Log.e("ControlDeVuelo", "Desde "+ fecha_desde );

                for (i = 0; i <= Lista_gorda_vuelos.length - 1; i++) {

                    try {
                        strDate = sdf.parse(Lista_gorda_vuelos[i].getFecha());

                    } catch (ParseException e) {
                          Log.e("ControlDeVuelo", "Lista_Vuelos fecha error: "  + e);
                        e.printStackTrace();
                    }
                    // CONTEOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO
                    //Log.e("ControlDeVuelo", "Lista_Vuelos Nº"+i  + "T:"+Lista_gorda_vuelos[i].getTipo()+  " " +strDate + " ->"+fecha_desde +"    ::"+fecha_desde.compareTo(strDate));
                    if (fecha_desde.compareTo(strDate)<1) {

                        if (Lista_gorda_vuelos[i].getTipo().equals("N")) {
                           if (Lista_gorda_vuelos[i].getPiloto().equals(dni_usuario)) {
                            aux_normales = aux_normales + 1;
                            Log.e("ControlDeVuelo", "Otro N "  + modo +" Nº Vuelo"+ Lista_gorda_vuelos[i].getid()+ "PILOTO:"+ Lista_gorda_vuelos[i].getPiloto());
                            }
                        }
                        if (Lista_gorda_vuelos[i].getTipo().equals("I")) {
                            aux_i = aux_i + 1;
                        }
                        if (Lista_gorda_vuelos[i].getTipo().equals("E")){
                            aux_e=aux_e+1;

                        }
                        if (Lista_gorda_vuelos[i].getTipo().equals("IS")){
                            //Se trata de una IStruccion DOble mando IS
                            aux_is = aux_is + 1;
                        }

                        //SUMATORIO DE COSAS


                    }


                }





            Log.e("ControlDeVuelo", "Lista_Vuelos conteo N:"  + aux_normales + " I:"+aux_i+" IS:"+aux_is+ " TOTALES:"+Lista_gorda_vuelos.length);
            switch (modo) {
                case "Piloto al mando":
                    Lista_seleccion_vuelos = new vuelo[aux_normales];
                    aux = "N";

                    break;

                case "Instrucción: Doble Mando":
                    Lista_seleccion_vuelos = new vuelo[aux_i];
                    aux = "I";
                    break;

                case "Instructor en Vuelo Solo":
                    Lista_seleccion_vuelos = new vuelo[aux_is];
                    aux = "IS";
                    break;

                case "Examinador":
                    Lista_seleccion_vuelos = new vuelo[aux_e];
                    aux = "E";
                    break;
                default:
                    //Codigo a ejecutar si no se cumple ningún caso anterior
                    Lista_seleccion_vuelos = new vuelo[aux_normales];
                    aux = "N";
                    break;
            }
            Log.e("ControlDeVuelo","Tamaño lista :"+Lista_gorda_vuelos.length);
            int a = 0;


            //Log.e("ControlDeVuelo", "Lista_Vuelos "  + Lista_gorda_vuelos.length + "   "+Lista_seleccion_vuelos.length);
            Date strDate2 = null;
            int auxxx=0;
            for (i = 0; i <= Lista_gorda_vuelos.length - 1; i++) {

                if((Lista_gorda_vuelos[i].getTipo().equals(aux))) {

                    if (Lista_gorda_vuelos[i].getTipo().equals("N") && (!Lista_gorda_vuelos[i].getPiloto().equals(dni_usuario))){


                    }else {


                        try {
                            strDate2 = sdf.parse(Lista_gorda_vuelos[i].getFecha());

                        } catch (ParseException e) {
                            Log.e("ControlDeVuelo", "Lista_Vuelos fecha error2: "  + e);
                            e.printStackTrace();
                        }

                        //calcula los valores completos
                        if (fecha_desde.compareTo(strDate2)<1) {

                            aterrizajes = aterrizajes + Lista_gorda_vuelos[i].getAterrizajes();
                            horas=horas+Lista_gorda_vuelos[i].getHoras();
                            minutos=minutos+Lista_gorda_vuelos[i].getMinutos();

                            auxxx=Math.abs(minutos/60);
                            horas=horas+auxxx;

                            minutos=minutos-(auxxx*60);
                            //Log.e("ControlDeVuelo",auxxx+ " "+Lista_gorda_vuelos[i].getFecha()+  Lista_gorda_vuelos[i].getTipo()+" Aterrizajes "  + Lista_gorda_vuelos[i].getAterrizajes());
                            //Log.e("ControlDeVuelo",calculo_minutos(Lista_gorda_vuelos[i].getHora(),Lista_gorda_vuelos[i].getHorafin()) );

                            Lista_seleccion_vuelos[a] = Lista_gorda_vuelos[i];
                            a = a + 1;
                        }
                        //Log.e("ControlDeVuelo", "Lista_Vuelos Contador" +
                    }
                }

            }

            TextView n_vuelos=(TextView)getActivity().findViewById(R.id.text_vuelos_acumulados);
            TextView n_aterrizajes=(TextView)getActivity().findViewById(R.id.text_numero_aterrizajes);
            TextView n_tiempo=(TextView)getActivity().findViewById(R.id.texto_tiempo_acumulado);

            n_aterrizajes.setText("Nº Aterrizajes: " + aterrizajes);
                n_vuelos.setText("Nº de Vuelos: " + Lista_seleccion_vuelos.length);
            n_tiempo.setText("Tiempo Acumulado: " + horas +":"+minutos);

        }


        lista_vueloss.setAdapter(null);
        //Log.e("ControlDeVuelo", "Listado Vuelos N_Vuelos cargados"+Lista_seleccion_vuelos.length);
    if (Lista_seleccion_vuelos.length>0) {

        Adaptervuelo adapter_evento = new Adaptervuelo(getActivity(), Lista_seleccion_vuelos);
        lista_vueloss.setAdapter(adapter_evento);
    }
    }

   }
