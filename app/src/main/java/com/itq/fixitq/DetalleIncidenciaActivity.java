package com.itq.fixitq;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;

// Actividad para mostrar el detalle completo de una incidencia y permitir la actualización de su estado
public class DetalleIncidenciaActivity extends AppCompatActivity {

    // Componentes gráficos del layout XML
    private ImageView ivDetalleImagen;
    private TextView tvDetalleTitulo;
    private TextView tvDetalleEstado;
    private TextView tvDetalleEdificio;
    private TextView tvDetalleFecha;
    private TextView tvDetalleUsuario;
    private TextView tvDetalleCoordenadas;
    private TextView tvDetalleDescripcion;
    private Spinner spCambiarEstado;
    private Button btnActualizarEstado;
    private ProgressBar pbDetalle;

    // Objeto Incidencia recibido mediante Intent
    private Incidencia incidencia;
    // Instancia de Firestore para actualización de datos
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_incidencia);

        // Inicializar Firestore
        db = FirebaseFirestore.getInstance();

        // Obtener el objeto Incidencia enviado desde MainActivity o MapaIncidenciasActivity
        if (getIntent() != null && getIntent().hasExtra("INCIDENCIA")) {
            incidencia = (Incidencia) getIntent().getSerializableExtra("INCIDENCIA");
        }

        // Si no se recibió una incidencia válida, cerrar la actividad
        if (incidencia == null) {
            Toast.makeText(this, "No se pudo cargar la información de la incidencia", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Vincular vistas de la interfaz gráfica
        ivDetalleImagen = findViewById(R.id.ivDetalleImagen);
        tvDetalleTitulo = findViewById(R.id.tvDetalleTitulo);
        tvDetalleEstado = findViewById(R.id.tvDetalleEstado);
        tvDetalleEdificio = findViewById(R.id.tvDetalleEdificio);
        tvDetalleFecha = findViewById(R.id.tvDetalleFecha);
        tvDetalleUsuario = findViewById(R.id.tvDetalleUsuario);
        tvDetalleCoordenadas = findViewById(R.id.tvDetalleCoordenadas);
        tvDetalleDescripcion = findViewById(R.id.tvDetalleDescripcion);
        spCambiarEstado = findViewById(R.id.spCambiarEstado);
        btnActualizarEstado = findViewById(R.id.btnActualizarEstado);
        pbDetalle = findViewById(R.id.pbDetalle);

        // Cargar los datos de la incidencia en los TextViews
        tvDetalleTitulo.setText(incidencia.getTitulo() != null ? incidencia.getTitulo() : "Sin título");
        tvDetalleEdificio.setText("Edificio / Área: " + (incidencia.getEdificio() != null ? incidencia.getEdificio() : "N/A"));
        tvDetalleUsuario.setText("Reportado por: " + (incidencia.getUsuarioEmail() != null ? incidencia.getUsuarioEmail() : "Anónimo"));
        tvDetalleCoordenadas.setText("Coordenadas: Lat " + incidencia.getLatitud() + ", Lng " + incidencia.getLongitud());
        tvDetalleDescripcion.setText(incidencia.getDescripcion() != null ? incidencia.getDescripcion() : "Sin descripción.");

        // Formatear la fecha
        if (incidencia.getFecha() > 0) {
            CharSequence fechaLegible = DateFormat.format("dd/MM/yyyy hh:mm a", new Date(incidencia.getFecha()));
            tvDetalleFecha.setText("Fecha de reporte: " + fechaLegible);
        } else {
            tvDetalleFecha.setText("Fecha de reporte: No disponible");
        }

        // Intentar cargar la imagen de la evidencia local si existe
        if (incidencia.getImagenUri() != null && !incidencia.getImagenUri().isEmpty()) {
            try {
                Uri uriImagen = Uri.parse(incidencia.getImagenUri());
                ivDetalleImagen.setImageURI(uriImagen);
            } catch (Exception e) {
                ivDetalleImagen.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            ivDetalleImagen.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Configurar estado actual y badge
        actualizarBadgeEstado(incidencia.getEstado());

        // Configurar Spinner para selección de nuevo estado
        String[] opcionesEstado = new String[]{"Pendiente", "En Proceso", "Resuelto"};
        ArrayAdapter<String> adapterEstado = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstado);
        spCambiarEstado.setAdapter(adapterEstado);

        // Seleccionar en el Spinner la opción actual
        if (incidencia.getEstado() != null) {
            for (int i = 0; i < opcionesEstado.length; i++) {
                if (opcionesEstado[i].equalsIgnoreCase(incidencia.getEstado())) {
                    spCambiarEstado.setSelection(i);
                    break;
                }
            }
        }

        // Evento botón actualizar estado
        btnActualizarEstado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarEstadoEnFirestore();
            }
        });
    }

    // Ajustar el color de fondo y texto según el estado de la incidencia
    private void actualizarBadgeEstado(String estado) {
        String estadoTexto = estado != null ? estado : "Pendiente";
        tvDetalleEstado.setText(estadoTexto);

        if ("Resuelto".equalsIgnoreCase(estadoTexto)) {
            tvDetalleEstado.setBackgroundColor(Color.parseColor("#388E3C")); // Verde
        } else if ("En Proceso".equalsIgnoreCase(estadoTexto)) {
            tvDetalleEstado.setBackgroundColor(Color.parseColor("#0288D1")); // Azul
        } else {
            tvDetalleEstado.setBackgroundColor(Color.parseColor("#E65100")); // Naranja
        }
    }

    // Actualizar el campo 'estado' de la incidencia en Cloud Firestore
    private void actualizarEstadoEnFirestore() {
        if (incidencia.getId() == null || incidencia.getId().isEmpty()) {
            Toast.makeText(this, "No se puede actualizar: la incidencia no posee ID válido", Toast.LENGTH_SHORT).show();
            return;
        }

        final String nuevoEstado = spCambiarEstado.getSelectedItem().toString();

        pbDetalle.setVisibility(View.VISIBLE);
        btnActualizarEstado.setEnabled(false);

        // Actualización directa del campo 'estado' en el documento de Firestore
        db.collection("incidencias")
                .document(incidencia.getId())
                .update("estado", nuevoEstado)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        pbDetalle.setVisibility(View.GONE);
                        btnActualizarEstado.setEnabled(true);

                        // Actualizar objeto local y UI
                        incidencia.setEstado(nuevoEstado);
                        actualizarBadgeEstado(nuevoEstado);

                        if ("Resuelto".equalsIgnoreCase(nuevoEstado.trim())) {
                            Toast.makeText(DetalleIncidenciaActivity.this, "¡Incidencia marcada como Resuelta! Se ha removido del mapa y de la lista activa.", Toast.LENGTH_LONG).show();
                            finish(); // Cerrar actividad para regresar al feed o mapa
                        } else {
                            Toast.makeText(DetalleIncidenciaActivity.this, "¡Estado de incidencia actualizado a: " + nuevoEstado + "!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pbDetalle.setVisibility(View.GONE);
                        btnActualizarEstado.setEnabled(true);
                        Toast.makeText(DetalleIncidenciaActivity.this, "Error al actualizar estado: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
