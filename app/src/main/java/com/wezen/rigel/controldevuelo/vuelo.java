package com.wezen.rigel.controldevuelo;

import android.text.format.DateFormat;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class vuelo
{


	private String id_piloto,id_copiloto,aeronave,ruta,comentario,nombre_piloto,nombre_copiloto,origen,destino,id;
	private String hora_ini,hora_fin,tipo, lat_origen,lat_destino,lon_origen,lon_destino,fecha;
	private int aterrizajes,minutos,horas;

	public vuelo(String fecha,String piloto, String copiloto, String aeronave, String comentario, String ruta, String hora_ini, String hora_fin, String nombre_piloto, String nombre_copiloto, int aterrizajes, String tipo, String origen, String destino, String lat_origen, String lon_origen, String lat_destino, String lon_destino,String id)
	{
        this.id=id;
		this.fecha=fecha;
		this.id_piloto=piloto;
	   this.id_copiloto = copiloto;
	   this.aeronave=aeronave;
	   this.ruta=ruta;
	   this.comentario=comentario;
	   this.hora_ini=hora_ini;
	   this.hora_fin=hora_fin;
	   this.nombre_piloto=nombre_piloto;
	   this.nombre_copiloto=nombre_copiloto;
	   this.tipo=tipo;
	   	this.aterrizajes=aterrizajes;
        this.origen=origen;
        this.destino=destino;
        this.lat_origen=lat_origen;
        this.lon_origen=lon_origen;
        this.lat_destino=lat_destino;
        this.lon_destino=lon_destino;


		SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		int aux;

		try {
			Date date_ini = dateFormat.parse(hora_ini);
			Date date_fin = dateFormat.parse(hora_fin);
			horas=(int)(date_fin.getTime()-date_ini.getTime())/(60*60*1000);

			minutos=(int)(date_fin.getTime()-date_ini.getTime())/(60*1000);
			if (minutos>60){

				aux=Math.abs(minutos/60);
				//horas=aux+horas;
				minutos=minutos-(aux*60);

			}





			Log.e("ControlDeVuelo", "Vuelo  " +horas+":"+minutos + " "+fecha );


		} catch (ParseException e) {
			e.printStackTrace();
		}

		this.minutos=minutos;
		this.horas=horas;

	}
	public void setFecha(String fecha) { this.fecha = fecha; }
    public String getid() { return id; }
	public String getFecha() { return fecha; }
	public void setPiloto(String piloto) { this.id_piloto = piloto; }
	public String getPiloto() { return id_piloto; }
	public void setCopiloto(String copiloto) { this.id_copiloto = copiloto; }
	public String getCopiloto() { return id_copiloto; }
	public void setAeronave(String aeronave) { this.aeronave = aeronave; }
	public String getAeronave() { return aeronave; }
	public void setComentario(String comentario) { this.comentario = comentario; }
	public String getComentario() { return comentario; }
	public void setRuta(String ruta) { this.ruta = ruta; }
	public String getRuta() { return ruta; }
	public void setTipo(String tipo) { this.tipo = tipo; }
	public String getTipo() { return tipo; }
	public void setHora(String hora_ini) { this.hora_ini = hora_ini; }
	public String getHora() { return hora_ini; }
	public void setHorafin(String hora_fin) { this.hora_fin = hora_fin; }
	public String getHorafin() { return hora_fin; }
	public void setNombre_Piloto(String nombre_piloto) { this.nombre_piloto = nombre_piloto; }
	public String getNombre_Piloto() { return nombre_piloto; }
	public void setNombre_Copiloto(String nombre_copiloto) { this.nombre_copiloto = nombre_copiloto; }
	public String getNombre_Copiloto() { return nombre_copiloto; }
	public void setAterrizajes(int aterrizajes) { this.aterrizajes = aterrizajes; }
	public int getAterrizajes() { return aterrizajes; }
	public void setHoras(int horas) { this.horas = horas; }
	public int getHoras() { return horas; }
	public void setMinutos(int minutos) { this.minutos = minutos; }
	public int getMinutos() { return minutos; }


    public void setOrigen(String origen) { this.origen = origen; }
    public String getOrigen() { return origen; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getDestino() { return destino; }

    public void setLat_Origen(String lat_origen) { this.lat_origen = lat_origen; }
    public String getLat_Origen() { return lat_origen; }
    public void setLat_Destino(String lat_destino) { this.lat_destino = lat_destino; }
    public String getLat_Destino() { return lat_destino; }

    public void setLon_Origen(String lon_origen) { this.lon_origen = lon_origen; }
    public String getLon_Origen() { return lon_origen; }
    public void setLon_Destino(String lon_destino) { this.lon_destino = lon_destino; }
    public String getLon_Destino() { return lon_destino; }
}
