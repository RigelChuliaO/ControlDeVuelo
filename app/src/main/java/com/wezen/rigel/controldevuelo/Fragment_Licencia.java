package com.wezen.rigel.controldevuelo;

import android.app.Fragment;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Created by Rigel on 15/05/2016.
 */
public class Fragment_Licencia extends Fragment {

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        final View rootView = inflater.inflate(R.layout.layout_fragment_licencia, container, false);

        final TextView propietario_=(TextView) rootView.findViewById(R.id.t_licencencia_propietario);
        final TextView fechaini=(TextView) rootView.findViewById(R.id.t_licencia_fecha_ini);
        final TextView fechafin=(TextView) rootView.findViewById(R.id.t_licencia_fecha_fin);
        final TextView campo=(TextView) rootView.findViewById(R.id.t_licencia_aerodromo);
        final TextView pagina=(TextView) rootView.findViewById(R.id.t_licencia_pagina);
        final TextView tipo=(TextView) rootView.findViewById(R.id.t_licencia_tipo);
        final TextView fehca_actualizacion=(TextView) rootView.findViewById(R.id.text_actualizacion);

        final SharedPreferences prefs = getActivity().getSharedPreferences("MisPreferencias2", Context.MODE_PRIVATE);

        propietario_.setText(prefs.getString("nombre_usuario", "Sin Registrar"));
        fechaini.setText(prefs.getString("licencia_fecha_ini", "Sin Registrar"));
        fechafin.setText(prefs.getString("licencia_fecha_fin", "Sin Registrar"));
        campo.setText(prefs.getString("licencia_campo", "Sin Registrar"));
        pagina.setText(prefs.getString("licencia_pagina", "Sin Registrar"));
        tipo.setText(prefs.getString("tipo", "Sin Tipo"));
        fehca_actualizacion.setText(prefs.getString("fecha_actualizacion", "00:00"));

        return rootView;

    }


}
