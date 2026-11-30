package com.example.app_escuela_2026_java.controller;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.app_escuela_2026_java.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class ActivityAltas extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_altas);
    }

    public void agregarAlumno(View v){

        AnalizadorJSON analizadorJSON = new AnalizadorJSON();

        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        Network network = cm != null ? cm.getActiveNetwork() : null;

        if (network != null && cm.getNetworkCapabilities(network) != null) {

            //String url = "http://10.0.2.2:81/Practicas_PHP/App_ABCC_Escolares/api_php_mysql/api_mysql_altas.php";
            String url = "http://10.0.2.2:81/Prueba/prueba_post.php";
            String metodo = "POST";
            ArrayList<String> datos = new ArrayList<>();

            datos.add("100");
            datos.add("C3PO");
            datos.add("-");
            datos.add("-");
            datos.add("2000-10-10");
            datos.add("1");
            datos.add("ISC");

            new Thread(new Runnable(){

                @Override
                public void run() {
                    try {
                        JSONObject jsonObject = analizadorJSON.peticionHTTP(url, metodo, datos);

                        if (jsonObject != null && jsonObject.has("alta")) {
                            boolean resultado = jsonObject.getBoolean("alta");
                            if (resultado) {
                                //Log.i("MSJ=>", "Exito!!!!");

                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Toast.makeText(getBaseContext(), "EXITO en la Inserción",
                                                Toast.LENGTH_LONG).show();
                                    }
                                });

                            } else {
                                Log.i("MSJ=>", "='(");
                            }
                        } else {
                            Log.e("MSJ=>", "Respuesta nula o formato incorrecto");
                        }
                    } catch (JSONException e) {
                        Log.e("MSJ=>", "Error al procesar la peticion JSON", e);
                    } catch (Exception e) {
                        Log.e("MSJ=>", "Error inesperado", e);
                    }
                }
            }).start();

        } else {
            Log.e("MSJ=>", "Error en conectividad wifi");
        }
    }

    public void probarConexion(View v) {

        new Thread(new Runnable() {

            @Override
            public void run() {

                AnalizadorJSON analizadorJSON = new AnalizadorJSON();

                String url = "http://10.0.2.2:81/Prueba/prueba.php";

                JSONObject respuesta = analizadorJSON.peticionHTTP(url, "GET");

                if (respuesta != null) {

                    Log.i("PRUEBA_CONEXION", "Conexión exitosa: " + respuesta);

                } else {

                    Log.e("PRUEBA_CONEXION", "No fue posible establecer la conexión");

                }

            }

        }).start();

    }

}
