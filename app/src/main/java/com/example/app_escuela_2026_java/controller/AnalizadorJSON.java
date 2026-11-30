package com.example.app_escuela_2026_java.controller;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class AnalizadorJSON {
    private InputStream is = null;
    private OutputStream os = null;
    private JSONObject jsonObject;
    private HttpURLConnection httpURLConnection;
    private URL url;


//--------- Codigo para la petición (REQUEST) --------

    public JSONObject peticionHTTP(String direccionURL, String metodo, ArrayList<String> datos) {

        String cadenaJSON = "{\"nc\":\"" + datos.get(0) + "\", " +
                "\"n\":\"" + datos.get(1) + "\", " +
                "\"pa\":\"" + datos.get(2) + "\", " +
                "\"sa\":\"" + datos.get(3) + "\", " +
                "\"fn\":\"" + datos.get(4) + "\", " +
                "\"s\":\"" + datos.get(5) + "\", " +
                "\"c\":\"" + datos.get(6) + "\"}";

        try {

            url = new URL(direccionURL);
/*
            httpURLConnection = (HttpURLConnection) url.openConnection();

            httpURLConnection.setDoOutput(true);

            httpURLConnection.setRequestMethod(metodo);

            httpURLConnection.setConnectTimeout(15000);

            httpURLConnection.setReadTimeout(15000);

            httpURLConnection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            httpURLConnection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

 */
            httpURLConnection = (HttpURLConnection) url.openConnection();

            httpURLConnection.setDoOutput(true);

            httpURLConnection.setRequestMethod(metodo);

            httpURLConnection.setUseCaches(false);

            httpURLConnection.setConnectTimeout(15000);

            httpURLConnection.setReadTimeout(15000);

            httpURLConnection.setRequestProperty(
                    "Content-Type",
                    "application/json"
            );

            httpURLConnection.setRequestProperty(
                    "Connection",
                    "close"
            );

            httpURLConnection.setFixedLengthStreamingMode(
                    cadenaJSON.getBytes(StandardCharsets.UTF_8).length
            );

            os = new BufferedOutputStream(httpURLConnection.getOutputStream());

            os.write(cadenaJSON.getBytes(StandardCharsets.UTF_8));

            os.flush();

            os.close();

            os = null;

        } catch (MalformedURLException e) {

            Log.e("AnalizadorJSON", "URL malformada: " + direccionURL, e);

            return null;

        } catch (IOException e) {

            Log.e("AnalizadorJSON", "Error de E/S en peticion HTTP", e);

            return null;

        }


        //--------- Codigo para recibir la respuesta (RESPONSE) --------

        try {

            int codigoRespuesta = httpURLConnection.getResponseCode();

            if (codigoRespuesta >= 200 && codigoRespuesta < 300) {

                is = new BufferedInputStream(httpURLConnection.getInputStream());

            } else {

                is = new BufferedInputStream(httpURLConnection.getErrorStream());

            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );

            StringBuilder cadena = new StringBuilder();

            String fila;

            while ((fila = br.readLine()) != null) {

                cadena.append(fila).append("\n");

            }

            br.close();

            is.close();

            String cad = cadena.toString();

            Log.i("MSJ=> cadena", cad);

            Log.i("HTTP", "Código de respuesta: " + codigoRespuesta);

            jsonObject = new JSONObject(cad);

        } catch (IOException e) {

            Log.e("AnalizadorJSON", "Error al leer respuesta HTTP", e);

            return null;

        } catch (JSONException e) {

            Log.e("AnalizadorJSON", "Error al parsear JSON", e);

            return null;

        } finally {

            if (httpURLConnection != null) {

                httpURLConnection.disconnect();

            }

        }

        return jsonObject;

    } //peticionHTTP para altas


    //--------- Codigo para consultas (REQUEST SIN DATOS) --------

    public JSONObject peticionHTTP(String direccionURL, String metodo) {

        try {

            url = new URL(direccionURL);

            httpURLConnection = (HttpURLConnection) url.openConnection();

            httpURLConnection.setRequestMethod(metodo);

            httpURLConnection.setConnectTimeout(15000);

            httpURLConnection.setReadTimeout(15000);

            httpURLConnection.setRequestProperty("Accept", "application/json");

            int codigoRespuesta = httpURLConnection.getResponseCode();

            if (codigoRespuesta >= 200 && codigoRespuesta < 300) {

                is = new BufferedInputStream(httpURLConnection.getInputStream());

            } else {

                is = new BufferedInputStream(httpURLConnection.getErrorStream());

            }

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(is, StandardCharsets.UTF_8)
            );

            StringBuilder cadena = new StringBuilder();

            String fila;

            while ((fila = br.readLine()) != null) {

                cadena.append(fila).append("\n");

            }

            br.close();

            is.close();

            String cad = cadena.toString();

            Log.i("MSJ=> cadena", cad);

            Log.i("HTTP", "Código de respuesta: " + codigoRespuesta);

            jsonObject = new JSONObject(cad);

        } catch (MalformedURLException e) {

            Log.e("AnalizadorJSON", "URL malformada", e);

            return null;

        } catch (IOException e) {

            Log.e("AnalizadorJSON", "Error de E/S en consultas", e);

            return null;

        } catch (JSONException e) {

            Log.e("AnalizadorJSON", "Error al procesar JSON", e);

            return null;

        } finally {

            if (httpURLConnection != null) {

                httpURLConnection.disconnect();

            }

        }

        return jsonObject;

    }//petición HTTP para consultas

}//class
