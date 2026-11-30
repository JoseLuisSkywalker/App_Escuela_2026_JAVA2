package com.example.app_escuela_2026_java.controller;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.app_escuela_2026_java.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;


public class ActivityConsultas extends Activity {

    RecyclerView recyclerView;
    RecyclerView.Adapter adapter;
    RecyclerView.LayoutManager layoutManager;

    EditText cajaBusqueda;

    ArrayList<String> registros = new ArrayList<>();
    ArrayList<String> registrosFiltrados = new ArrayList<>();

    private static final int CODIGO_PERMISO_RED = 100;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_consultas);

        // Inicializar componentes
        cajaBusqueda = findViewById(R.id.cajaBusqueda);

        recyclerView = findViewById(R.id.recyclerview_alumnos);

        recyclerView.setHasFixedSize(true);

        layoutManager = new LinearLayoutManager(this);

        recyclerView.setLayoutManager(layoutManager);

        registros.clear();
        registrosFiltrados.clear();

        adapter = new AdaptadorRegistros(registrosFiltrados);

        recyclerView.setAdapter(adapter);


        // Implementar TextWatcher
        cajaBusqueda.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable editable) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                filtrarRegistros(s.toString());

            }

        });


        // Verificar permiso antes de consultar
        verificarPermisoRed();

    }


    // ==========================================
    // VERIFICAR PERMISO DE ACCESO A RED LOCAL
    // ==========================================

    private void verificarPermisoRed() {

        if (checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK)
                != PackageManager.PERMISSION_GRANTED) {

            requestPermissions(
                    new String[]{Manifest.permission.ACCESS_LOCAL_NETWORK},
                    CODIGO_PERMISO_RED
            );

            return;

        }

        consultarAlumnos();

    }


    // ==========================================
    // RESULTADO DE SOLICITUD DE PERMISO
    // ==========================================

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CODIGO_PERMISO_RED) {

            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(
                        getBaseContext(),
                        "Permiso de red local concedido",
                        Toast.LENGTH_SHORT
                ).show();

                consultarAlumnos();

            } else {

                Toast.makeText(
                        getBaseContext(),
                        "Se necesita permiso para acceder a la red local",
                        Toast.LENGTH_LONG
                ).show();

            }

        }

    }


    // ==========================================
    // CONSULTAR CONECTIVIDAD
    // ==========================================

    private boolean verificarConectividad() {

        ConnectivityManager cm = (ConnectivityManager)
                getSystemService(Context.CONNECTIVITY_SERVICE);

        Network network = cm != null ? cm.getActiveNetwork() : null;

        if (network != null && cm.getNetworkCapabilities(network) != null) {

            NetworkCapabilities capacidades = cm.getNetworkCapabilities(network);

            return capacidades.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_INTERNET
            );

        }

        return false;

    }


    // ==========================================
    // CONSULTAR ALUMNOS EN PHP / MYSQL
    // ==========================================

    private void consultarAlumnos() {

        if (!verificarConectividad()) {

            Log.e("MSJ=>", "Error en conectividad de red");

            Toast.makeText(
                    getBaseContext(),
                    "No existe conexión de red",
                    Toast.LENGTH_LONG
            ).show();

            return;

        }


        registros.clear();

        registrosFiltrados.clear();


        new Thread(new Runnable() {

            @Override
            public void run() {

                String url = "http://10.0.2.2:81/Practicas_PHP/App_ABCC_Escolares/api_php_mysql/api_mysql_consultas.php";

                String metodo = "GET";

                AnalizadorJSON analizadorJSON = new AnalizadorJSON();

                try {

                    JSONObject jsonObject = analizadorJSON.peticionHTTP(url, metodo);

                    if (jsonObject != null && jsonObject.has("alumnos")) {

                        JSONArray datos = jsonObject.getJSONArray("alumnos");

                        Log.i("MSJ=>", "JSON RECIBIDO: " + jsonObject.toString());

                        Log.i("MSJ=>", "TOTAL DE ALUMNOS: " + datos.length());

                        Log.i("MSJ=>", datos.toString());


                        for (int i = 0; i < datos.length(); i++) {

                            JSONObject alumno = datos.getJSONObject(i);

                            String numeroControl = alumno.getString("nc");

                            String nombre = alumno.getString("n");

                            String primerApellido = alumno.getString("pa");

                            String segundoApellido = alumno.getString("sa");

                            String fechaNacimiento = alumno.getString("fn");

                            String semestre = alumno.getString("s");

                            String carrera = alumno.getString("c");

                            StringBuilder cadena = new StringBuilder();

                            cadena.append("Número de control: ");

                            cadena.append(numeroControl);

                            cadena.append("\nNombre: ");

                            cadena.append(nombre);

                            cadena.append(" ");

                            cadena.append(primerApellido);

                            cadena.append(" ");

                            cadena.append(segundoApellido);

                            cadena.append("\nFecha de nacimiento: ");

                            cadena.append(fechaNacimiento);

                            cadena.append("\nSemestre: ");

                            cadena.append(semestre);

                            cadena.append("\nCarrera: ");

                            cadena.append(carrera);

                            registros.add(cadena.toString());

                        }


                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                registrosFiltrados.clear();

                                registrosFiltrados.addAll(registros);

                                adapter.notifyDataSetChanged();

                                Log.i("RECYCLERVIEW", "Registros cargados: " + registrosFiltrados.size());

                                Toast.makeText(
                                        getBaseContext(),
                                        "Consulta realizada correctamente",
                                        Toast.LENGTH_SHORT
                                ).show();

                            }

                        });


                    } else {

                        Log.e("MSJ=>", "Respuesta nula o sin arreglo alumnos");

                        runOnUiThread(new Runnable() {

                            @Override
                            public void run() {

                                Toast.makeText(
                                        getBaseContext(),
                                        "No se recibieron datos del servidor",
                                        Toast.LENGTH_LONG
                                ).show();

                            }

                        });

                    }


                } catch (JSONException e) {

                    Log.e("MSJ=>", "Error al procesar JSON", e);

                } catch (Exception e) {

                    Log.e("MSJ=>", "Error inesperado en consulta HTTP", e);

                }

            }

        }).start();

    }


    // ==========================================
    // FILTRAR REGISTROS CON TEXTWATCHER
    // ==========================================

    private void filtrarRegistros(String texto) {

        registrosFiltrados.clear();

        String busqueda = texto.toLowerCase().trim();

        for (int i = 0; i < registros.size(); i++) {

            String alumno = registros.get(i);

            if (alumno.toLowerCase().contains(busqueda)) {

                registrosFiltrados.add(alumno);

            }

        }

        if (adapter != null) {

            adapter.notifyDataSetChanged();

        }

        Log.i("FILTRO", "Texto buscado: " + busqueda);

        Log.i("FILTRO", "Registros originales: " + registros.size());

        Log.i("FILTRO", "Registros encontrados: " + registrosFiltrados.size());

    }


}


// ==========================================
// ADAPTADOR DEL RECYCLERVIEW
// ==========================================

class AdaptadorRegistros extends RecyclerView.Adapter<AdaptadorRegistros.MyViewHolder> {

    private ArrayList<String> datos;


    public AdaptadorRegistros(ArrayList<String> datos) {

        this.datos = datos;

    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        TextView textView = (TextView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.textview_recyclerview, parent, false);

        MyViewHolder myViewHolder = new MyViewHolder(textView);

        return myViewHolder;

    }


    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        holder.textView.setText(datos.get(position));

    }


    @Override
    public int getItemCount() {

        return datos.size();

    }


    // Clase interna MyViewHolder

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView textView;


        public MyViewHolder(TextView t) {

            super(t);

            textView = t;

        }

    }

}