package com.wezen.rigel.controldevuelo;


import android.util.Log;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.json.JSONArray;
import org.json.JSONException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;


/*CLASE AUXILIAR PARA EL ENVIO DE PETICIONES A NUESTRO SISTEMA
 * Y MANEJO DE RESPUESTA.*/
public class Httppostaux {
    
	  InputStream is = null;
	  String result = "";
	  String result_2="";
        String result_3="";
	  public JSONArray getserverdata(ArrayList<NameValuePair> parameters, String urlwebserver ){
	
		  //conecta via http y envia un post.
	  httppostconnect(parameters,urlwebserver);
		  
	  if (is!=null){//si obtuvo una respuesta
	  
		  getpostresponse();
		  
		 return getjsonarray();
	  
	  }else{
		  
	      return null;

	  }
		  
	  }
	  
	  public String getserverString(ArrayList<NameValuePair> parameters, String urlwebserver ){
			
		  //conecta via http y envia un post.
	  httppostconnect(parameters,urlwebserver);
		  
	  if (is!=null){//si obtuvo una respuesta
	  
		  getpostresponse();
		  
		 return result;

	  
	  }else{
		  
	      return null;

	  }
		  
	  }
    public String getserverString2(ArrayList<NameValuePair> parameters, String urlwebserver ){

        //conecta via http y envia un post.
        httppostconnect(parameters,urlwebserver);

        if (is!=null){//si obtuvo una respuesta

            getpostresponse();

            return result_3;

        }else{

            return null;

        }

    }
	   
	  //peticion HTTP
    private void httppostconnect(ArrayList<NameValuePair> parametros, String urlwebserver){
   	
  	//
  	try{
  	        HttpClient httpclient = new DefaultHttpClient();
  	        HttpPost httppost = new HttpPost(urlwebserver);
  	        httppost.setEntity(new UrlEncodedFormEntity(parametros));
  	        //ejecuto peticion enviando datos por POST
  	        HttpResponse response = httpclient.execute(httppost);
  	        HttpEntity entity = response.getEntity();
  	         is = entity.getContent();
  	         
  	}catch(Exception e){
  	      //  Log.e("log_tag", "Error in http connection "+e.toString());
  	}
  	
  }
  
  public void getpostresponse(){
  
  	//Convierte respuesta a String
  	try{
  	        BufferedReader reader = new BufferedReader(new InputStreamReader(is,"iso-8859-1"),8);
  	        StringBuilder sb = new StringBuilder();
  	        String line = null;
  	        while ((line = reader.readLine()) != null) {
  	                sb.append(line );
  	              result_2=line;
  	        }
  	        is.close();
  	 
  	        result=sb.toString();
  	        Log.e("ControlDeVuelo","getpostresponse result= "+sb.toString());
  	}catch(Exception e){
  	        Log.e("ControlDeVuelo", "Error converting result "+e.toString());
  	}
 }
  
  public JSONArray getjsonarray(){
  	//parse json data
  	try{
          JSONArray jArray = new JSONArray(result);
          
          return jArray;
  	}
  	catch(JSONException e){
  	      //  Log.e("log_tag", "Error parsing data "+e.toString());
  	        return null;
  	}
		
  }
  	
  	
  }	
  