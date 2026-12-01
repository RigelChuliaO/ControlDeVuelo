package com.wezen.rigel.controldevuelo;

import android.app.AlertDialog;
import android.app.Dialog;
import android.app.Fragment;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.Location;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import jxl.*;
import jxl.format.*;
import jxl.write.WritableCell;
import jxl.write.WritableCellFormat;
import jxl.write.WritableSheet;
import jxl.write.WritableWorkbook;
import jxl.write.WriteException;

/**
 * Created by Rigel on 15/05/2016.
 */public class Fragment_Registro_Vuelos extends Fragment {
    ListView lista_vueloss;
    public Sqlclass_controlvuelo usdbh ;
    Dialog dialogo;
    String nombre_registro, vuelo_seleccionado;
    private ProgressDialog pDialog;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        final View rootView = inflater.inflate(R.layout.layout_fragment_registro, container, false);
        usdbh =new Sqlclass_controlvuelo(rootView.getContext());
        lista_vueloss=(ListView) rootView.findViewById(R.id.lista_vuelos_registrados);

        //vuelo_registro[] Lista_vuelos_registrados = new vuelo_registro[usdbh.numero_vuelos_registrados()];

        Log.e("ControlDeVuelo", " Numero de vuelos registrados BD"+usdbh.numero_vuelos_registrados());


        vuelo_registro[] Lista_vuelos_registrados=usdbh.lista_vuelos_registro();
        lista_vueloss.setAdapter(null);
        try{
            if (Lista_vuelos_registrados.length > 0) {
                Log.e("ControlDeVuelo", " Vuelos registrados" + Lista_vuelos_registrados);
                Adaptervuelo_registro adapter_evento = new Adaptervuelo_registro(getActivity(), Lista_vuelos_registrados);
                lista_vueloss.setAdapter(adapter_evento);
            }
        }catch (Exception e){

            Toast toast2 =
                    Toast.makeText(getActivity(), "NO hay vuelos Registrados" +
                            "", Toast.LENGTH_SHORT);

            toast2.setGravity(Gravity.CENTER | Gravity.LEFT, 0, 0);

            toast2.show();

        }

        lista_vueloss.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> a, View v, int position, long id) {

                Log.e("ControlDeVuelo", " Vuelos registrados"+((vuelo_registro) a.getAdapter().getItem(position)).getId());

                /*editor.putString("Nombre_emplazamiento", ""+((Proyecto) a.getAdapter().getItem(position)).getNombre());
                editor.putString("Emplazamiento", ""+((Proyecto) a.getAdapter().getItem(position)).getCodigo());
                editor.putString("orientacion", ""+((Proyecto) a.getAdapter().getItem(position)).getOrientacion());
                editor.putString("TS_codigo", ""+((Proyecto) a.getAdapter().getItem(position)).getTorre());*/
                Intent i = new Intent(v.getContext(),Activity_maps.class);
                i.putExtra("vuelo",((vuelo_registro) a.getAdapter().getItem(position)).getId() );
                startActivityForResult(i, 0);

            }
        });

        lista_vueloss.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener()
        {

            public boolean onItemLongClick(AdapterView<?> arg0, View v,
                                           int index, long arg3)
            {
                // TODO Auto-generated method stub

                nombre_registro=""+((vuelo_registro) arg0.getAdapter().getItem(index)).getOrigen() + " " +(((vuelo_registro) arg0.getAdapter().getItem(index)).getFecha()).substring(0,10);
                vuelo_seleccionado=((vuelo_registro) arg0.getAdapter().getItem(index)).getId().toString();

                Log.e("ControlDeVuelo", " Vuelos registrados pulsacion lagra" +
                        ""+nombre_registro);
                dialogo = crearDialogoconfirmacion(v);
                dialogo.show();
                return true;
            }
        });

        return rootView;

    }
    class async_generar_informe extends AsyncTask< String, String, String > {


        protected void onPreExecute() {
            //para el progress dialog
            pDialog = new ProgressDialog(getActivity());
            pDialog.setMessage("CREANDO INFORMES...... ");
            pDialog.setIndeterminate(false);
            pDialog.setCancelable(false);
            pDialog.show();
        }

        protected String doInBackground(String... params) {


            String Aux="";

            int i=0;

            Log.e("CREANDO ARCHIVO EXCEL......", "");

            File nuevaCarpeta2 = new File(Environment.getExternalStorageDirectory(), "ControlDeVuelo/"+nombre_registro);
            nuevaCarpeta2.mkdirs();

            try
            {

                registro Lista_general[]=usdbh.lista_registros(vuelo_seleccionado);
                WorkbookSettings ws = new WorkbookSettings();
                ws.setLocale(new Locale("en", "EN"));
                Log.e("CREANDO ARCHIVO EXCEL......", "ControlDeVuelo/"+nombre_registro + "/" + nombre_registro + ".xls");
                WritableWorkbook workbook = Workbook.createWorkbook(new File(Environment.getExternalStorageDirectory()+"/ControlDeVuelo/"+nombre_registro + "/informe.xls"), ws);
                WritableSheet s = workbook.createSheet("Resumen", 1);
                WritableSheet q = workbook.createSheet("Datos",0);

                String aux_fecha="";
                SimpleDateFormat sf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
                Calendar calendari = Calendar.getInstance();
                aux_fecha=sf.format(calendari.getTime());




                Integer dato_control=0;
                float distancia_total=0;
                Date tiempo_total;
                float suma_altura=0;
                float suma_velocidad=0;
                float altura_maxima=0;
                float velocidad_maxima=0;

                for(i=0;i<=Lista_general.length-1;i++) {

                    s.addCell(new jxl.write.Label(1, 1+i, Lista_general[i].getlat()));
                    s.addCell(new jxl.write.Label(2, 1 + i, Lista_general[i].getLon()));
                    s.addCell(new jxl.write.Label(3, 1 + i, Lista_general[i].getAlt()));
                    s.addCell(new jxl.write.Label(0, 1 + i, Lista_general[i].getFecha()));
                    suma_altura=suma_altura+Float.parseFloat(Lista_general[i].getAlt());

                    if(Float.parseFloat(Lista_general[i].getAlt())>altura_maxima){
                        altura_maxima=Float.parseFloat(Lista_general[i].getAlt());
                    }

                    if (i>0) {

                            Location punto1 = new Location("Origen");
                            punto1.setLatitude(Double.parseDouble(Lista_general[i - 1].getlat()));
                            punto1.setLongitude(Double.parseDouble(Lista_general[i - 1].getLon()));
                            Location punto2 = new Location("Destino");
                            punto2.setLatitude(Double.parseDouble(Lista_general[i].getlat()));
                            punto2.setLongitude(Double.parseDouble(Lista_general[i].getLon()));
                            distancia_total=distancia_total+punto2.distanceTo(punto1);


                            //Log.e("ControlDeVuelo", "Origen "+ punto1 +"  Destino:"+ punto2 + " Distancia:"+punto1.distanceTo(punto2));

                            SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");

                            try {
                                Date date_punto1 = format.parse(Lista_general[i - 1].getFecha());
                                Date date_punto2 = format.parse(Lista_general[i].getFecha());

                                long diff = date_punto2.getTime() - date_punto1.getTime();

                                suma_velocidad=suma_velocidad+(punto2.distanceTo(punto1)/(diff / 1000) );
                                if((punto2.distanceTo(punto1)/(diff / 1000)>velocidad_maxima)){
                                    velocidad_maxima=(punto2.distanceTo(punto1)/(diff / 1000));
                                }

                                Log.e("ControlDeVuelo", "Milis 1:" + date_punto1.getTime() + " Milis 2:" + date_punto2.getTime() + "  Diff:" + diff + " Velocidad:" + diff / 1000);
                                s.addCell(new jxl.write.Label(5, 1 + i, (punto2.distanceTo(punto1)/(diff / 1000) )/0.278 + " km/h"));
                            } catch (ParseException e) {
                                e.printStackTrace();
                            }


                            s.addCell(new jxl.write.Label(6, 1 + i, "" + punto2.distanceTo(punto1)));


                        /*if (dato_control==3) {
                            dato_control=0;
                        }
                        dato_control=dato_control+1;*/
                    }




                }


                q.addCell(new jxl.write.Label(1, 1, "Velocidad Media: "+(suma_velocidad/0.278)/Lista_general.length+" km/s"));
                q.addCell(new jxl.write.Label(1, 2 , "Altura Media: "+(suma_altura/Lista_general.length)));
                q.addCell(new jxl.write.Label(1, 3 , "Distancia: "+distancia_total/1000+" Km"));
                q.addCell(new jxl.write.Label(1, 4 , "Tiempo"));
                q.addCell(new jxl.write.Label(1, 6 , "Velocidad Maxima: "+velocidad_maxima/0.278+" km/s"));
                q.addCell(new jxl.write.Label(1, 7,  "Altura Maxima: "+altura_maxima+" m"));

                s.addCell(new jxl.write.Label(1, 0, "Latitud"));
                s.addCell(new jxl.write.Label(2, 0 , "Longitud"));
                s.addCell(new jxl.write.Label(3, 0 , "Altura"));
                s.addCell(new jxl.write.Label(0, 0 , "Hora"));



                /*for(i=0;i<=Lista_general.length-1;i++){

                    s.addCell(new jxl.write.Label(3, 12 + i, Lista_general[i].getNombre()));
                    s.addCell(new jxl.write.Label(1, 12 + i, Lista_general[i].getCodigo()));
                    s.addCell(new jxl.write.Label(4, 12 + i, Lista_general[i].getAltura().substring(0, 4)));
                    s.addCell(new jxl.write.Label(5, 12 + i, Lista_general[i].getSup()));
                    s.addCell(new jxl.write.Label(2, 12 + i, Lista_general[i].getNumero()));
                    s.addCell(new jxl.write.Label(9, 12 +i, Lista_general[i].getNota()));
                    s.addCell(new jxl.write.Label(7, 12 + i, Lista_general[i].getCara()));

                    if (Float.parseFloat(Lista_general[i].getAltura())>Float.parseFloat(torre_seleccionada.geth1()))
                    {
                        s.addCell(new jxl.write.Label(6, 12 + i, "X"));

                    }else{

                        s.addCell(new jxl.write.Label(6, 12 + i, "----"));
                    }

                }*/

                //WritableSheet q = workbook.createSheet("Elementos Torre", 1);

               /* WritableCellFormat b = new WritableCellFormat();
                b.setBackground(Colour.GRAY_50);

                int aux,aux2;
                for(aux=1;aux<=5;aux++){
                    for(aux2=1;aux2<=4;aux2++){
                        WritableCell cell = s.getWritableCell(aux2, aux);
                        cell.setCellFormat(b);

                    }

                }*/

                workbook.write();
                workbook.close();
            }
            catch (IOException e)
            {
                e.printStackTrace();
                Log.e("ERROR CREADNDO EL ARCHIVO", "" + e);
            }
            catch (WriteException e)
            {
                e.printStackTrace();
                Log.e("ERROR ESCRIBIENDO LA CELDA", "" + e);
            }

            return Aux;

        }

        protected void onPostExecute(String result) {

            pDialog.dismiss();//ocultamos progess dialog.



        }

    }
    private Dialog crearDialogoconfirmacion(final View v)
    {

        File nuevaCarpeta = new File(Environment.getExternalStorageDirectory(), "ControlDeVuelo");
        nuevaCarpeta.mkdirs();

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        builder.setTitle("Generar informe");
        builder.setPositiveButton("SI", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {

                new async_generar_informe().execute(vuelo_seleccionado);



            }
        });
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();

            }
        });
        return builder.create();
}}
