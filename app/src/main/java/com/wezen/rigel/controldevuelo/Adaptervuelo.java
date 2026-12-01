package com.wezen.rigel.controldevuelo;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;


public class Adaptervuelo extends ArrayAdapter {

    Activity context;
    vuelo[] lista_vuelos;
    vuelo_registro[] lista_vuelos2;

    Adaptervuelo(Activity context, vuelo[] vuelos) {
        super(context, R.layout.tipo_vuelo, vuelos);
        lista_vuelos = vuelos;

        this.context = context;


    }


    public View getView(int position, View convertView, ViewGroup parent) {


        LayoutInflater inflater = context.getLayoutInflater();
        View item = inflater.inflate(R.layout.tipo_vuelo, null);



        final TextView ini = (TextView) item.findViewById(R.id.text_inicio);
        final TextView fin = (TextView) item.findViewById(R.id.text_fin);
        final TextView fecha = (TextView) item.findViewById(R.id.text_fecha);
        final TextView matricula = (TextView) item.findViewById(R.id.text_matricula);
        final TextView tiempo = (TextView) item.findViewById(R.id.text_tiempo);


        try{
            fecha.setText(lista_vuelos[position].getFecha());
            matricula.setText(lista_vuelos[position].getAeronave());
            ini.setText(lista_vuelos[position].getHora() +"  "+ lista_vuelos[position].getOrigen());
            fin.setText(lista_vuelos[position].getHorafin() +"  "+ lista_vuelos[position].getDestino());
            tiempo.setText("Tiempo: "+ lista_vuelos[position].getHoras() +":"+ lista_vuelos[position].getMinutos());

        }catch (Exception e){

        }

        return (item);

    }


}
