package com.wezen.rigel.controldevuelo;

public class vuelo_registro
{


	private String comentario,origen,destino;
	private String fecha,matricula,tiempo,distancia;
	private Integer id;


	public vuelo_registro(String fecha, String comentario, String origen, String matricula, Integer id,String destino,String tiempo,String distancia)
	{

		this.fecha=fecha;
	   this.matricula=matricula;
	   this.comentario=comentario;
        this.origen=origen;
		this.destino=destino;
		this.id=id;
		this.distancia=distancia;
		this.tiempo=tiempo;


	}

	public String getFecha() { return fecha; }
	public void setOrigen(String origen) { this.origen = origen; }
	public String getOrigen() { return origen; }
	public void setComentario(String comentario) { this.comentario = comentario; }
	public String getComentario() { return comentario; }
	public void setMatricula(String matricula) { this.matricula = matricula; }
	public String getMAtricula() { return matricula; }
	public Integer getId() { return id; }
	public String getDestino() { return destino; }
	public String getTiempo() { return tiempo; }
	public String getDistancia() { return distancia; }
}
