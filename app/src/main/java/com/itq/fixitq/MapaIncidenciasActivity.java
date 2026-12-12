package com.itq.fixitq;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Actividad que despliega un mapa interactivo con OpenStreetMap (osmdroid) centrado en el campus ITQ
public class MapaIncidenciasActivity extends AppCompatActivity {

    // Componente principal de mapa de osmdroid y Firestore
    private MapView mapView;
    private FirebaseFirestore db;
    private ProgressBar pbMapa;

    // Mapa auxiliar para asociar cada Marker de osmdroid con su objeto Incidencia correspondiente
    private Map<Marker, Incidencia> mapaMarcadoresIncidencias;

    // Lista global de incidencias activas en memoria para agrupar reportes cercanos al hacer clic
    private List<Incidencia> listaIncidenciasActivas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuración requerida por osmdroid para manejo de memoria caché y agente de usuario (User Agent)
        Configuration.getInstance().load(
                getApplicationContext(),
                PreferenceManager.getDefaultSharedPreferences(getApplicationContext())
        );
        Configuration.getInstance().setUserAgentValue(getPackageName());

        // Establecer la vista del layout
        setContentView(R.layout.activity_mapa_incidencias);

        // Inicializar componentes de la vista y servicios de Firestore
        mapView = findViewById(R.id.mapView);
        pbMapa = findViewById(R.id.pbMapa);
        db = FirebaseFirestore.getInstance();
        mapaMarcadoresIncidencias = new HashMap<>();
        listaIncidenciasActivas = new ArrayList<>();

        // Configuración visual y gestos del mapa de OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK); // Fuente de mapas estándar
        mapView.setMultiTouchControls(true); // Habilitar zoom táctil con dos dedos

        // Centrar el mapa en la ubicación del campus ITQ Querétaro
        GeoPoint puntoCampusITQ = new GeoPoint(CampusUtils.ITQ_LAT, CampusUtils.ITQ_LNG);
        mapView.getController().setZoom(16.5); // Nivel de zoom adecuado para el campus
        mapView.getController().setCenter(puntoCampusITQ);

        // Cargar las incidencias desde Cloud Firestore y colocarlas como marcadores en el mapa
        cargarMarcadoresIncidencias();
    }

    // Consulta las incidencias registradas en Firestore y crea marcadores de osmdroid
    private void cargarMarcadoresIncidencias() {
        pbMapa.setVisibility(View.VISIBLE);

        // Consultar la colección 'incidencias' en Firestore
        db.collection("incidencias")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot querySnapshot) {
                        pbMapa.setVisibility(View.GONE);

                        if (querySnapshot != null) {
                            // Limpiar las capas (overlays) anteriores del mapa y listas locales
                            mapView.getOverlays().clear();
                            mapaMarcadoresIncidencias.clear();
                            listaIncidenciasActivas.clear();

                            // Lista para rastrear las posiciones visuales de los marcadores ya agregados y evitar traslapes
                            List<GeoPoint> puntosVisiblesColocados = new ArrayList<>();

                            // Iterar sobre cada documento recuperado usando tipos explícitos de Java 8
                            for (QueryDocumentSnapshot document : querySnapshot) {
                                Incidencia incidencia = document.toObject(Incidencia.class);
                                incidencia.setId(document.getId());

                                // Ocultar/quitar del mapa los reportes marcados como "Resuelto"
                                if (incidencia.getEstado() != null && "Resuelto".equalsIgnoreCase(incidencia.getEstado().trim())) {
                                    continue; // Omitir marcadores resueltos
                                }

                                // Guardar en la lista de incidencias activas
                                listaIncidenciasActivas.add(incidencia);

                                // Validar que las coordenadas sean válidas antes de agregarlas al mapa
                                if (incidencia.getLatitud() != 0.0 && incidencia.getLongitud() != 0.0) {
                                    double latBase = incidencia.getLatitud();
                                    double lngBase = incidencia.getLongitud();

                                    // Contar marcadores colocados en coordenadas muy cercanas (distancia < 0.00008 grados)
                                    int coincidenciasCercanas = 0;
                                    for (GeoPoint puntoExistente : puntosVisiblesColocados) {
                                        double difLat = Math.abs(puntoExistente.getLatitude() - latBase);
                                        double difLng = Math.abs(puntoExistente.getLongitude() - lngBase);
                                        if (difLat < 0.00008 && difLng < 0.00008) {
                                            coincidenciasCercanas++;
                                        }
                                    }

                                    // Aplicar desplazamiento radial ligero si existe traslape o alta cercanía
                                    double latVisual = latBase;
                                    double lngVisual = lngBase;
                                    if (coincidenciasCercanas > 0) {
                                        double radioOffset = 0.00012 * Math.ceil((double) coincidenciasCercanas / 6.0);
                                        double angulo = coincidenciasCercanas * (2.0 * Math.PI / 6.0);
                                        latVisual = latBase + (radioOffset * Math.cos(angulo));
                                        lngVisual = lngBase + (radioOffset * Math.sin(angulo));
                                    }

                                    GeoPoint posicionVisual = new GeoPoint(latVisual, lngVisual);
                                    puntosVisiblesColocados.add(posicionVisual);

                                    // Instanciar el marcador de osmdroid para esta vista de mapa
                                    Marker marker = new Marker(mapView);
                                    marker.setPosition(posicionVisual);

                                    // Formatear el título y descripción que se mostrará en el marcador
                                    String estadoStr = incidencia.getEstado() != null ? incidencia.getEstado() : "Pendiente";
                                    marker.setTitle(incidencia.getTitulo() + " [" + estadoStr + "]");
                                    marker.setSnippet(incidencia.getEdificio() + " - " + incidencia.getDescripcion());

                                    // Asignar un ícono visible para resaltar el marcador sobre el mapa
                                    marker.setIcon(ContextCompat.getDrawable(MapaIncidenciasActivity.this, android.R.drawable.ic_menu_mylocation));

                                    // Anclar la parte inferior central del marcador a la coordenada dada
                                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

                                    // Listener de evento de clic sobre el marcador de osmdroid
                                    marker.setOnMarkerClickListener(new Marker.OnMarkerClickListener() {
                                        @Override
                                        public boolean onMarkerClick(Marker m, MapView mapViewParam) {
                                            manejarClicEnMarcador(m);
                                            return true; // Indica que el evento de clic fue manejado
                                        }
                                    });

                                    // Agregar el marcador a la lista de capas del mapa
                                    mapView.getOverlays().add(marker);
                                    mapaMarcadoresIncidencias.put(marker, incidencia);
                                }
                            }

                            // Forzar el redibujado de las capas en la vista del mapa
                            mapView.invalidate();

                            Toast.makeText(MapaIncidenciasActivity.this, "Incidencias activas en el mapa: " + listaIncidenciasActivas.size(), Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pbMapa.setVisibility(View.GONE);
                        Toast.makeText(MapaIncidenciasActivity.this, "Error al cargar incidencias en el mapa: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Maneja el clic en un marcador, detectando si existen múltiples reportes en esa ubicación cercana
    private void manejarClicEnMarcador(Marker markerTocado) {
        Incidencia incidenciaAsociada = mapaMarcadoresIncidencias.get(markerTocado);

        // Buscar todos los reportes activos dentro de un radio muy cercano (menor a 0.00020 grados en lat/lng)
        List<Incidencia> incidenciasCercanas = new ArrayList<>();

        if (incidenciaAsociada != null) {
            double latReferencia = incidenciaAsociada.getLatitud();
            double lngReferencia = incidenciaAsociada.getLongitud();

            for (Incidencia inc : listaIncidenciasActivas) {
                double difLat = Math.abs(inc.getLatitud() - latReferencia);
                double difLng = Math.abs(inc.getLongitud() - lngReferencia);

                // Si está dentro de 0.00020 grados (~15-20 metros), se considera reporte cercano o en el mismo punto
                if (difLat < 0.00020 && difLng < 0.00020) {
                    incidenciasCercanas.add(inc);
                }
            }
        }

        // Si la lista resulta vacía por algún motivo, agregar al menos la incidencia directa del marcador
        if (incidenciasCercanas.isEmpty() && incidenciaAsociada != null) {
            incidenciasCercanas.add(incidenciaAsociada);
        }

        // Si solo hay 1 reporte en la zona, abrir directamente su pantalla de detalle
        if (incidenciasCercanas.size() <= 1) {
            Incidencia seleccionada = incidenciasCercanas.isEmpty() ? incidenciaAsociada : incidenciasCercanas.get(0);
            if (seleccionada != null) {
                abrirDetalleIncidencia(seleccionada);
            }
        } else {
            // Si hay 2 o más reportes en el mismo punto/zona, mostrar el diálogo con la lista seleccionable
            mostrarDialogoListaIncidencias(incidenciasCercanas);
        }
    }

    // Muestra un diálogo flotante con una lista desplegable conteniendo todas las incidencias cercanas
    private void mostrarDialogoListaIncidencias(final List<Incidencia> incidenciasCercanas) {
        // Crear un arreglo de Strings con la información resumida de cada reporte
        String[] opcionesMenu = new String[incidenciasCercanas.size()];
        for (int i = 0; i < incidenciasCercanas.size(); i++) {
            Incidencia inc = incidenciasCercanas.get(i);
            String estadoStr = inc.getEstado() != null ? inc.getEstado() : "Pendiente";
            String edificioStr = inc.getEdificio() != null ? inc.getEdificio() : "Área General";
            opcionesMenu[i] = (i + 1) + ". " + inc.getTitulo() + "\n   [" + estadoStr + "] - " + edificioStr;
        }

        // Construir el diálogo de alerta seleccionable
        AlertDialog.Builder builder = new AlertDialog.Builder(MapaIncidenciasActivity.this);
        builder.setTitle("Reportes en esta ubicación (" + incidenciasCercanas.size() + ")");
        builder.setItems(opcionesMenu, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // Obtener el reporte seleccionado por el usuario en el menú desplegable
                Incidencia incidenciaSeleccionada = incidenciasCercanas.get(which);
                abrirDetalleIncidencia(incidenciaSeleccionada);
            }
        });
        builder.setNegativeButton("Cerrar", null);
        builder.show();
    }

    // Método auxilar para lanzar DetalleIncidenciaActivity enviando la incidencia seleccionada
    private void abrirDetalleIncidencia(Incidencia incidencia) {
        Intent intent = new Intent(MapaIncidenciasActivity.this, DetalleIncidenciaActivity.class);
        intent.putExtra("INCIDENCIA", incidencia);
        startActivity(intent);
    }

    // Métodos del ciclo de vida de Android para gestionar la memoria de osmdroid
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume(); // Reanudar osmdroid al volver a primer plano
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause(); // Pausar osmdroid al pasar a segundo plano
        }
    }
}
