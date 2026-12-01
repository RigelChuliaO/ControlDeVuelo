package com.wezen.rigel.controldevuelo;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;


public class Adaptervuelo_registro extends ArrayAdapter {

    Activity context;
    vuelo_registro[] lista_vuelos;

    Adaptervuelo_registro(Activity context, vuelo_registro[] vuelos) {
        super(context, R.layout.tipo_vuelo, vuelos);
        lista_vuelos = vuelos;

        this.context = context;


    }



    public View getView(int position, View convertView, ViewGroup parent) {


        LayoutInflater inflater = context.getLayoutInflater();
        View item = inflater.inflate(R.layout.tipo_vuelo_registro, null);



        final TextView origen = (TextView) item.findViewById(R.id.text_origen_registro);
        //final TextView comentario = (TextView) item.findViewById(R.id.text_comentario_registro);
        final TextView fecha = (TextView) item.findViewById(R.id.text_fecha_registro);
        final TextView matricula = (TextView) item.findViewById(R.id.text_matricula_registro);
        final TextView destino = (TextView) item.findViewById(R.id.text_destino_registro);
        final TextView tiempo = (TextView) item.findViewById(R.id.text_tiempo_registro);
        final TextView distancia = (TextView) item.findViewById(R.id.text_distancia_registro);


        try{
            fecha.setText(lista_vuelos[position].getFecha());
            matricula.setText(lista_vuelos[position].getMAtricula());
            origen.setText(lista_vuelos[position].getOrigen());
            destino.setText(lista_vuelos[position].getDestino());
            tiempo.setText(lista_vuelos[position].getTiempo());
            distancia.setText(lista_vuelos[position].getDistancia());


        }catch (Exception e){

        }

        return (item);

    }


}
