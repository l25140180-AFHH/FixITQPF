package com.itq.fixitq;

// Modelo de datos para representar la información del usuario guardada en Firestore
public class Usuario {

    // Identificador único de usuario generado por Firebase Authentication
    private String uid;
    // Nombre completo del usuario
    private String nombre;
    // Correo electrónico del usuario
    private String correo;
    // Rol del usuario dentro del sistema (ejemplo: "Estudiante", "Docente", "Administrador")
    private String rol;
    // Marca de tiempo de cuándo se registró el usuario (en milisegundos)
    private long fechaRegistro;

    // Constructor vacío obligatorio para que Cloud Firestore pueda deserializar el objeto automáticamente
    public Usuario() {
    }

    // Constructor completo para instanciar manualmente el objeto Usuario
    public Usuario(String uid, String nombre, String correo, String rol, long fechaRegistro) {
        this.uid = uid;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.fechaRegistro = fechaRegistro;
    }

    // Métodos Getter y Setter con tipos explícitos compatibles con Java 8

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public long getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(long fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
}
