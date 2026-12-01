package com.wezen.rigel.controldevuelo;

public class registro
{


	private String vuelo,lat,lon,alt,fecha;
	private Integer id;


	public registro( Integer id,String vuelo, String lat, String lon, String alt,String fecha)
	{

		this.fecha=fecha;
	   this.vuelo=vuelo;
	   this.lat=lat;
        this.lon=lon;
		this.alt=alt;
		this.id=id;
	}

	public String getFecha() { return fecha; }
	public String getVuelo() { return vuelo; }
	public String getlat() { return lat; }
	public String getLon() { return lon; }
	public String getAlt() { return alt; }

}
