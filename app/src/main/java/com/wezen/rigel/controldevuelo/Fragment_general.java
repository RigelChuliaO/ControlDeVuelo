package com.wezen.rigel.controldevuelo;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import java.util.ArrayList;

/**
 * Created by Rigel on 15/05/2016.
 */
public class Fragment_general extends Fragment {

    ListView lista_pendientes;
    Dialog dialogo;
    private ProgressDialog pDialog;
    Httppostaux post;
    String vuelos="",licencia_pagina,URL_vuelos="",URL_connect_campo;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        final View rootView = inflater.inflate(R.layout.layout_fragment_general, container, false);


        lista_pendientes = (ListView)rootView.findViewById(R.id.lista_pendientes_general);
        post=new Httppostaux();
        TextView mensaje = (TextView) rootView.findViewById(R.id.text_mensaje);
        LinearLayout text_titulo= (LinearLayout) rootView.findViewById(R.id.layaout_lista_vuelos_general);
        Button boton_enviar_vuelos= (Button) rootView.findViewById(R.id.general_boton_enviar_vuelos);

        if (verificaConexion(getActivity())) {
            boton_enviar_vuelos.setVisibility(View.VISIBLE);

        }else{

            boton_enviar_vuelos.setVisibility(View.GONE);
        }


        final SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);

        vuelos = prefs.getString("Vuelos_pendientes", "0");
        licencia_pagina=prefs.getString("licencia_pagina", "Sin Registrar");
        URL_vuelos=licencia_pagina+"android/addhora_completa.php";
        URL_connect_campo=licencia_pagina+"android/pruebacampo.php";
        String[] lista_pendientes_string= new String[Integer.parseInt(vuelos)];
        //Carga el Mensaje de la BAse de datos
        //mensaje.setText("25-5-2017: No tocar el cartel de la entrada es muy bonito");
        //CARGA LOS VUELSO PENDIENTES

        if (vuelos.equals("0")){
            Log.e("ControlDeVuelo","General: No hay vuelos");
            text_titulo.setVisibility(View.GONE);
        }else{

            // comprobamos que hay vuelos pendientes y los enviamos
            Log.e("ControlDeVuelo","General: N Vuelos pendientes"+vuelos);
            text_titulo.setVisibility(View.VISIBLE);
                int i;

                for (i=1;i<=Integer.parseInt(vuelos);i++){


                    final String fecha = prefs.getString("Vuelo" + i + "_fecha", "Error fecha de vuelo");
                    final String matricula= prefs.getString("Vuelo" + i + "_matricula", "Error aeronave");
                    final String hora_fin=prefs.getString("Vuelo"+i +"_hora_fin", "Error hora fin");
                    final String hora_ini=prefs.getString("Vuelo"+i +"_hora_inicio", "Error hora inicio");
                    final String origen=prefs.getString("Vuelo"+i +"_origen", "Error origen");
                    final String destino=prefs.getString("Vuelo"+i +"_destino", "Error destino");


                    lista_pendientes_string[i-1]=fecha +" ->"+ matricula +" "+hora_ini + ":"+origen;
                    Log.e("ControlDeVuelo","General: "+ fecha);

                }

            }

            ArrayAdapter<String> adaptador = new ArrayAdapter<String>(getActivity(), android.R.layout.simple_list_item_1, lista_pendientes_string);
            lista_pendientes.setAdapter(adaptador);

        boton_enviar_vuelos.setOnClickListener(new View.OnClickListener(){



            public void onClick(View v){

                Log.e("ControlDeVuelo","General: Boton enviar  N Vuelos pendientes"+vuelos);

                if (verificaConexion(getActivity())) {
                    //hay datos asi que a enviar los vuelos.
                    dialogo = enviar_vuelos("Enviar vuelos pendientes");
                    dialogo.show();

                }else{

                    dialogo = Dialogo("Es Necesario tener datos ");
                    dialogo.show();

                }






            }});

              return rootView;

    }

    public static boolean verificaConexion(Context ctx) {

        boolean estaConectado=false;
        ConnectivityManager cm =
                (ConnectivityManager)ctx.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
      //  Log.e("ControlDeVuelo", "VERIFICAR DATOS Tiene datos: "+estaConectado);

        return activeNetwork != null && activeNetwork.isConnected();


    }

    private Dialog enviar_vuelos(String texto){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(texto);
        builder.setPositiveButton("ACEPTAR", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which)
            {
                //ENVIAR LOS VUELOS QUE HAY
                new async_enviar_vuelos().execute();

                SharedPreferences prefs2 = getActivity().getSharedPreferences("MisPreferencias2",Context.MODE_PRIVATE);
                SharedPreferences.Editor editor2 = prefs2.edit();
                editor2.putString("Vuelos_pendientes", "0");
                editor2.commit();


            }
        });

        return builder.create();
    }

    class async_enviar_vuelos extends AsyncTask< String, String, String > {

        protected void onPreExecute() {
            //para el progress dialog
            pDialog = new ProgressDialog(getActivity());
            pDialog.setMessage("Enviando "+ vuelos+" pendientes ...");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        protected String doInBackground(String... params) {
            //obtnemos usr y pass
            String Aux="";
            Log.e("ControlDeVuelo", "Vuelos:  vuelos pendientes: "+vuelos);
            int aux_vuelos=Integer.parseInt(vuelos);
            int i=1;

            for (i=1;i<=aux_vuelos;i++){

                Aux=registrar_vuelo(i);
            }

            return Aux;
        }

        protected void onPostExecute(String result) {

            Fragment fragment = null;
            fragment = new Fragment_general();
            actualizar_Fragment(fragment);
            pDialog.dismiss();//ocultamos progess dialog.

        }

    }

    public String registrar_vuelo(int vuelo) {
        String resultado,campo_ini,campo_fin;

        //Coje el vuelo que le mando.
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

     //   Log.e("Vuelo"+vuelo,"F"+forma+"Fe"+fecha+"matricula"+matricula+"hi"+hora_ini+"hf"+hora_fin+"PI"+piloto+"Co"+copiloto+"Or"+origen+"de"+destino);
     //   Log.e("Vuelo" + vuelo, "Latini" + lat_ini + "lon_ini" + lon_ini + "latdes:" + lat_fin + "londes" + lon_fin);
        ArrayList<NameValuePair> postparameters1send= new ArrayList<NameValuePair>();
        postparameters1send.add(new BasicNameValuePair("latpos",lat_ini));
        postparameters1send.add(new BasicNameValuePair("lonpos",lon_ini));

        campo_ini=""+post.getserverString(postparameters1send, URL_connect_campo);

        ArrayList<NameValuePair> postparameters3send= new ArrayList<NameValuePair>();
        postparameters3send.add(new BasicNameValuePair("latpos",lat_fin));
        postparameters3send.add(new BasicNameValuePair("lonpos",lon_fin));

        campo_fin=""+post.getserverString(postparameters3send, URL_connect_campo);


        //Creamos un ArrayList del tipo nombre valor para agregar los datos recibidos por los parametros anteriores
        // y enviarlo mediante POST a nuestro sistema para relizar la validacion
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

        resultado=""+post.getserverString(postparameters2send, URL_vuelos);

        return resultado;

    }
    private Dialog Dialogo(String texto){
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle(texto);
        builder.setPositiveButton("SALIR", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {


            }
        });

        return builder.create();
    }
    public void actualizar_Fragment(Fragment fragment){

        if (fragment != null) {

            FragmentManager fragmentManager = getFragmentManager();
            fragmentManager.beginTransaction()
                    .replace(R.id.content_activiti__principal, fragment).commit();

        } else {

        //    Log.e("ERROR", "No se puede cargar el Fragment");
        }

    }

    public String buscar_campo(String lat,String lon) {
        String resultado;

        ArrayList<NameValuePair> postparameters2send= new ArrayList<NameValuePair>();

        postparameters2send.add(new BasicNameValuePair("latpos",lat));
        postparameters2send.add(new BasicNameValuePair("lonpos",lon));


        resultado=""+post.getserverString(postparameters2send, URL_connect_campo);

        //  Log.e("ControlDeVuelo","Resultado campo: "+en_vuelo+ ": "+resultado);

        return resultado;


    }


}
