package com.itq.fixitq;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

// Actividad para Iniciar Sesión y Registrar Usuarios en Firebase Authentication y Cloud Firestore
public class LoginActivity extends AppCompatActivity {

    // Componentes del layout XML
    private EditText etNombre;
    private EditText etCorreo;
    private EditText etContrasena;
    private Button btnIniciarSesion;
    private Button btnRegistrarse;
    private ProgressBar pbLogin;

    // Instancias de Firebase Authentication y Cloud Firestore
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar instancias de Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Verificar si el usuario ya inició sesión previamente
        FirebaseUser usuarioActual = mAuth.getCurrentUser();
        if (usuarioActual != null) {
            // Si ya hay sesión activa, redirigir directamente al Feed Principal
            irAMainActivity();
            return;
        }

        // Vincular los elementos del layout XML con las variables Java
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);
        pbLogin = findViewById(R.id.pbLogin);

        // Evento al presionar el botón de Iniciar Sesión
        btnIniciarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarSesion();
            }
        });

        // Evento al presionar el botón de Registrarse
        btnRegistrarse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarUsuario();
            }
        });
    }

    // Método para autenticar un usuario existente con correo y contraseña
    private void iniciarSesion() {
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        // Validación de campos vacíos
        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("Ingrese su correo electrónico");
            etCorreo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contrasena)) {
            etContrasena.setError("Ingrese su contraseña");
            etContrasena.requestFocus();
            return;
        }

        // Mostrar indicador de carga y deshabilitar botones
        mostrarCarga(true);

        // Llamada a la API de Firebase Authentication para iniciar sesión
        mAuth.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        mostrarCarga(false);
                        if (task.isSuccessful()) {
                            // Inicio de sesión exitoso
                            Toast.makeText(LoginActivity.this, "¡Bienvenido a FixITQ!", Toast.LENGTH_SHORT).show();
                            irAMainActivity();
                        } else {
                            // Error al iniciar sesión
                            String mensajeError = task.getException() != null ? task.getException().getMessage() : "Error al iniciar sesión";
                            Toast.makeText(LoginActivity.this, "Error: " + mensajeError, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Método para crear una nueva cuenta de usuario y guardar su perfil en Cloud Firestore
    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        // Validación de campos vacíos para registro
        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("Ingrese su nombre completo");
            etNombre.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("Ingrese su correo electrónico");
            etCorreo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(contrasena) || contrasena.length() < 6) {
            etContrasena.setError("La contraseña debe contener al menos 6 caracteres");
            etContrasena.requestFocus();
            return;
        }

        // Mostrar indicador de carga
        mostrarCarga(true);

        // Llamada a la API de Firebase Authentication para crear el usuario
        mAuth.createUserWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Registro en Auth exitoso, obtener el usuario creado
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                String uid = user.getUid();
                                long fechaActual = System.currentTimeMillis();

                                // Crear el objeto de modelo Usuario
                                Usuario nuevoUsuario = new Usuario(uid, nombre, correo, "Estudiante", fechaActual);

                                // Guardar el perfil en la colección 'usuarios' de Cloud Firestore de forma segura
                                db.collection("usuarios")
                                        .document(uid)
                                        .set(nuevoUsuario)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void aVoid) {
                                                mostrarCarga(false);
                                                Toast.makeText(LoginActivity.this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                                                irAMainActivity();
                                            }
                                        })
                                        .addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                mostrarCarga(false);
                                                // Si falla Firestore, de todos modos se permite avanzar al MainActivity
                                                Toast.makeText(LoginActivity.this, "Usuario creado, pero hubo un detalle guardando el perfil: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                                irAMainActivity();
                                            }
                                        });
                            } else {
                                mostrarCarga(false);
                                irAMainActivity();
                            }
                        } else {
                            mostrarCarga(false);
                            String mensajeError = task.getException() != null ? task.getException().getMessage() : "Error al registrar usuario";
                            Toast.makeText(LoginActivity.this, "Error de registro: " + mensajeError, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Método auxilar para visibilidad de carga y habilitar o deshabilitar la UI
    private void mostrarCarga(boolean cargando) {
        pbLogin.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnIniciarSesion.setEnabled(!cargando);
        btnRegistrarse.setEnabled(!cargando);
    }

    // Navegar hacia MainActivity y finalizar LoginActivity para evitar regresar con el botón atrás
    private void irAMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
