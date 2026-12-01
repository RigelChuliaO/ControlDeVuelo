package com.wezen.rigel.controldevuelo;

import android.graphics.Color;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

public class Activity_maps extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    public Sqlclass_controlvuelo usdbh ;
    public registro[] lista_registros;
    public Integer vuelo;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_maps);
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);


        usdbh =new Sqlclass_controlvuelo(this);
        Bundle datos = this.getIntent().getExtras();
        vuelo = datos.getInt("vuelo");



    }


    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        Integer i;
        LatLng aux = null;

        mMap.setMapType(mMap.MAP_TYPE_HYBRID);

        lista_registros=usdbh.lista_registros(""+vuelo);

        PolylineOptions vuelo_pol=new PolylineOptions();


        for(i = 0; i <= lista_registros.length-1; i++) {
            aux = new LatLng(Double.parseDouble(lista_registros[i].getlat()), Double.parseDouble(lista_registros[i].getLon()));

            mMap.addMarker(new MarkerOptions().position(aux).title(""+lista_registros[i].getAlt()));

            vuelo_pol.add(aux);

        }

        mMap.addPolyline(vuelo_pol);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(aux,10));
        mMap.getUiSettings().setZoomControlsEnabled(true);
        /*PolygonOptions rectangulo = new PolygonOptions()
                .add(new LatLng(45.0, -12.0),
                        new LatLng(45.0, 5.0),
                        new LatLng(34.5, 5.0),
                        new LatLng(34.5, -12.0),
                        new LatLng(45.0, -12.0));

        rectangulo.strokeWidth(8);
        rectangulo.strokeColor(Color.RED);

        mMap.addPolygon(rectangulo);*/

        /*Polyline line = mMap.addPolyline(new PolylineOptions()
                .add(new LatLng(51.5, -0.1), new LatLng(40.7, -74.0))
                .width(5)
                .color(Color.RED));*/

        /*mMap.moveCamera(CameraUpdateFactory.newLatLng(aux));


        /*Polyline line2 = mMap.addPolyline(new PolylineOptions()
                .add(new LatLng(-37.81319, 144.96298), new LatLng(-31.95285, 115.85734))
                .width(25)
                .color(Color.BLUE)
                .geodesic(true));*/


        // Add a marker in Sydney and move the camera
        /*LatLng sydney = new LatLng(-34, 151);

        mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));*/
    }
}
