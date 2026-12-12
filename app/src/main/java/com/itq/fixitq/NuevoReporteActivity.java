package com.itq.fixitq;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Actividad para capturar y registrar un nuevo reporte de incidencia dentro del campus ITQ
public class NuevoReporteActivity extends AppCompatActivity {

    private static final int REQUEST_CAMERA_PERMISSION = 101;
    private static final int REQUEST_LOCATION_PERMISSION = 102;
    private static final int REQUEST_IMAGE_CAPTURE = 201;
    private static final int REQUEST_IMAGE_PICK = 202;

    // Elementos de la interfaz gráfica
    private EditText etTitulo;
    private Spinner spEdificio;
    private EditText etDescripcion;
    private ImageView ivEvidencia;
    private Button btnCamara;
    private Button btnGaleria;
    private CheckBox cbSimularUbicacion;
    private TextView tvCoordenadas;
    private Button btnObtenerUbicacion;
    private Button btnGuardarReporte;
    private ProgressBar pbGuardando;

    // Firebase Auth y Firestore
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FusedLocationProviderClient fusedLocationClient;

    // Variables de estado
    private double latitudActual = CampusUtils.ITQ_LAT;
    private double longitudActual = CampusUtils.ITQ_LNG;
    private Uri uriFotoSeleccionada = null;
    private String rutaFotoLocal = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo_reporte);

        // Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Vincular componentes de la vista XML
        etTitulo = findViewById(R.id.etTitulo);
        spEdificio = findViewById(R.id.spEdificio);
        etDescripcion = findViewById(R.id.etDescripcion);
        ivEvidencia = findViewById(R.id.ivEvidencia);
        btnCamara = findViewById(R.id.btnCamara);
        btnGaleria = findViewById(R.id.btnGaleria);
        cbSimularUbicacion = findViewById(R.id.cbSimularUbicacion);
        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion);
        btnGuardarReporte = findViewById(R.id.btnGuardarReporte);
        pbGuardando = findViewById(R.id.pbGuardando);

        // Configurar Spinner cargando el catálogo completo de edificios (A-K y áreas del campus ITQ)
        String[] opcionesEdificio = getResources().getStringArray(R.array.opciones_edificios);
        ArrayAdapter<String> adapterEdificio = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, opcionesEdificio
        );
        spEdificio.setAdapter(adapterEdificio);

        // Evento CheckBox simular ubicación
        cbSimularUbicacion.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    latitudActual = CampusUtils.ITQ_LAT;
                    longitudActual = CampusUtils.ITQ_LNG;
                    tvCoordenadas.setText("Coordenadas simuladas: Lat " + latitudActual + ", Lng " + longitudActual);
                }
            }
        });

        // Evento botón obtener ubicación real
        btnObtenerUbicacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cbSimularUbicacion.setChecked(false);
                obtenerUbicacionGPS();
            }
        });

        // Evento tomar foto con cámara
        btnCamara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verificarPermisoCamaraYTomarFoto();
            }
        });

        // Evento seleccionar imagen de galería
        btnGaleria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirGaleria();
            }
        });

        // Evento guardar reporte
        btnGuardarReporte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarReporteEnFirestore();
            }
        });
    }

    // Método para obtener las coordenadas GPS actuales usando FusedLocationProviderClient
    private void obtenerUbicacionGPS() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, new OnSuccessListener<Location>() {
            @Override
            public void onSuccess(Location location) {
                if (location != null) {
                    latitudActual = location.getLatitude();
                    longitudActual = location.getLongitude();
                    tvCoordenadas.setText("GPS Actual: Lat " + latitudActual + ", Lng " + longitudActual);

                    // Verificar si está dentro del perímetro del campus ITQ usando la clase utilitaria
                    boolean dentroCampus = CampusUtils.isInsideCampus(latitudActual, longitudActual);
                    if (!dentroCampus) {
                        Toast.makeText(NuevoReporteActivity.this, "Aviso: Su ubicación GPS actual parece estar fuera del perímetro del campus ITQ.", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(NuevoReporteActivity.this, "Ubicación verificada dentro del campus ITQ.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(NuevoReporteActivity.this, "No se pudo obtener la ubicación GPS actual. Usando coordenadas predeterminadas del campus.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // Verificar permisos de cámara y lanzar la captura con FileProvider
    private void verificarPermisoCamaraYTomarFoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        } else {
            tomarFotoConCamara();
        }
    }

    // Crear un archivo de imagen temporal y lanzar la aplicación de cámara
    private void tomarFotoConCamara() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = crearArchivoImagen();
            } catch (IOException ex) {
                Toast.makeText(this, "Error al crear archivo de imagen: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }
            if (photoFile != null) {
                uriFotoSeleccionada = FileProvider.getUriForFile(
                        this,
                        "com.itq.fixitq.fileprovider",
                        photoFile
                );
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, uriFotoSeleccionada);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        } else {
            Toast.makeText(this, "No se encontró aplicación de cámara disponible", Toast.LENGTH_SHORT).show();
        }
    }

    // Crear archivo temporal para guardar la imagen de la cámara
    private File crearArchivoImagen() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        rutaFotoLocal = image.getAbsolutePath();
        return image;
    }

    // Abrir la galería de imágenes del dispositivo
    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_IMAGE_CAPTURE) {
                // Se tomó foto con la cámara
                ivEvidencia.setImageURI(uriFotoSeleccionada);
            } else if (requestCode == REQUEST_IMAGE_PICK && data != null && data.getData() != null) {
                // Se seleccionó imagen desde la galería
                uriFotoSeleccionada = data.getData();
                rutaFotoLocal = uriFotoSeleccionada.toString();
                ivEvidencia.setImageURI(uriFotoSeleccionada);
            }
        }
    }

    // Validar datos y guardar la incidencia en la colección 'incidencias' de Cloud Firestore
    private void guardarReporteEnFirestore() {
        String titulo = etTitulo.getText().toString().trim();
        String edificio = spEdificio.getSelectedItem().toString();
        String descripcion = etDescripcion.getText().toString().trim();

        // Validar campos obligatorios
        if (TextUtils.isEmpty(titulo)) {
            etTitulo.setError("Ingrese un título para la incidencia");
            etTitulo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(descripcion)) {
            etDescripcion.setError("Ingrese una descripción detallada");
            etDescripcion.requestFocus();
            return;
        }

        // Obtener usuario actualmente autenticado
        FirebaseUser user = mAuth.getCurrentUser();
        String usuarioEmail = user != null && user.getEmail() != null ? user.getEmail() : "Anonimo";
        String usuarioUid = user != null ? user.getUid() : "";

        // Preparar URI/referencia de imagen (Sin usar Firebase Storage ni servicios de pago)
        String imagenUriStr = uriFotoSeleccionada != null ? uriFotoSeleccionada.toString() : (rutaFotoLocal.isEmpty() ? "" : rutaFotoLocal);

        // Mostrar barra de progreso y deshabilitar botón de guardado
        pbGuardando.setVisibility(View.VISIBLE);
        btnGuardarReporte.setEnabled(false);

        // Crear objeto Incidencia con fecha y estado inicial "Pendiente"
        Incidencia nuevaIncidencia = new Incidencia(
                null,
                titulo,
                descripcion,
                edificio,
                "Pendiente",
                latitudActual,
                longitudActual,
                System.currentTimeMillis(),
                usuarioEmail,
                usuarioUid,
                imagenUriStr
        );

        // Guardar documento en la colección 'incidencias' de Firestore
        db.collection("incidencias")
                .add(nuevaIncidencia)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        pbGuardando.setVisibility(View.GONE);
                        Toast.makeText(NuevoReporteActivity.this, "¡Incidencia registrada exitosamente en el campus!", Toast.LENGTH_SHORT).show();
                        finish(); // Cerrar actividad y regresar al feed principal
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        pbGuardando.setVisibility(View.GONE);
                        btnGuardarReporte.setEnabled(true);
                        Toast.makeText(NuevoReporteActivity.this, "Error al guardar la incidencia: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tomarFotoConCamara();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUbicacionGPS();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
