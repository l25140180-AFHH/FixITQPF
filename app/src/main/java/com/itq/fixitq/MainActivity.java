package com.itq.fixitq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

// Actividad Principal que muestra el listado / feed en tiempo real de las incidencias activas reportadas en el campus ITQ
public class MainActivity extends AppCompatActivity implements IncidenciaAdapter.OnIncidenciaClickListener {

    // Componentes del layout XML
    private TextView tvUsuarioActual;
    private Button btnCerrarSesion;
    private Button btnNuevoReporte;
    private Button btnVerMapa;
    private RecyclerView rvIncidencias;
    private TextView tvSinIncidencias;
    private ProgressBar pbMain;

    // Adaptador y lista de incidencias
    private IncidenciaAdapter adapter;
    private List<Incidencia> listaIncidencias;

    // Instancias de Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ListenerRegistration snapshotListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar Firebase Auth y Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Verificar autenticación de usuario
        FirebaseUser usuario = mAuth.getCurrentUser();
        if (usuario == null) {
            // Si no hay usuario en sesión, regresar a LoginActivity
            irALogin();
            return;
        }

        // Vincular vistas de la interfaz de usuario
        tvUsuarioActual = findViewById(R.id.tvUsuarioActual);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnNuevoReporte = findViewById(R.id.btnNuevoReporte);
        btnVerMapa = findViewById(R.id.btnVerMapa);
        rvIncidencias = findViewById(R.id.rvIncidencias);
        tvSinIncidencias = findViewById(R.id.tvSinIncidencias);
        pbMain = findViewById(R.id.pbMain);

        // Mostrar el correo del usuario logueado en la cabecera
        if (usuario.getEmail() != null) {
            tvUsuarioActual.setText("Usuario: " + usuario.getEmail());
        }

        // Configurar RecyclerView
        listaIncidencias = new ArrayList<>();
        adapter = new IncidenciaAdapter(this, listaIncidencias, this);
        rvIncidencias.setLayoutManager(new LinearLayoutManager(this));
        rvIncidencias.setAdapter(adapter);

        // Evento para cerrar sesión
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Toast.makeText(MainActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                irALogin();
            }
        });

        // Evento para navegar a la pantalla de crear nuevo reporte
        btnNuevoReporte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, NuevoReporteActivity.class);
                startActivity(intent);
            }
        });

        // Evento para navegar a la pantalla del mapa de incidencias
        btnVerMapa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, MapaIncidenciasActivity.class);
                startActivity(intent);
            }
        });

        // Cargar y escuchar cambios en tiempo real desde Cloud Firestore
        escucharIncidenciasEnTiempoReal();
    }

    // Método para escuchar las incidencias de Firestore en tiempo real utilizando addSnapshotListener
    private void escucharIncidenciasEnTiempoReal() {
        pbMain.setVisibility(View.VISIBLE);

        // Consulta ordenada por fecha descendente (las más recientes primero)
        snapshotListener = db.collection("incidencias")
                .orderBy("fecha", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        pbMain.setVisibility(View.GONE);

                        if (e != null) {
                            Toast.makeText(MainActivity.this, "Error al escuchar datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            return;
                        }

                        if (snapshots != null) {
                            listaIncidencias.clear();

                            // Iterar sobre los documentos usando tipos explícitos de Java 8
                            for (QueryDocumentSnapshot doc : snapshots) {
                                Incidencia incidencia = doc.toObject(Incidencia.class);
                                incidencia.setId(doc.getId()); // Asignar el ID del documento

                                // Ocultar reportes con estado 'Resuelto' para mostrar únicamente incidencias activas
                                if (incidencia.getEstado() != null && "Resuelto".equalsIgnoreCase(incidencia.getEstado().trim())) {
                                    continue; // Omitir incidencias resueltas
                                }

                                listaIncidencias.add(incidencia);
                            }

                            // Actualizar adaptador y vistas
                            adapter.setListaIncidencias(listaIncidencias);

                            if (listaIncidencias.isEmpty()) {
                                tvSinIncidencias.setVisibility(View.VISIBLE);
                                rvIncidencias.setVisibility(View.GONE);
                            } else {
                                tvSinIncidencias.setVisibility(View.GONE);
                                rvIncidencias.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                });
    }

    // Evento al hacer clic en un elemento de la lista del RecyclerView
    @Override
    public void onIncidenciaClick(Incidencia incidencia) {
        // Abrir DetalleIncidenciaActivity pasando el objeto Incidencia seleccionado
        Intent intent = new Intent(MainActivity.this, DetalleIncidenciaActivity.class);
        intent.putExtra("INCIDENCIA", incidencia);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remover listener de Firestore al destruir la actividad para evitar fugas de memoria
        if (snapshotListener != null) {
            snapshotListener.remove();
        }
    }

    // Redirigir a la pantalla de Login
    private void irALogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
