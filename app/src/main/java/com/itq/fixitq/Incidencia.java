package com.itq.fixitq;

import java.io.Serializable;

// Modelo de datos para representar una Incidencia en el campus ITQ guardada en Cloud Firestore
public class Incidencia implements Serializable {

    // Identificador único de la incidencia en la colección 'incidencias' de Firestore
    private String id;
    // Título descriptivo del reporte
    private String titulo;
    // Explicación detallada del problema o fallo
    private String descripcion;
    // Edificio o área dentro del campus ITQ (ejemplo: "Edificio A", "Biblioteca", "Cafetería")
    private String edificio;
    // Estado actual del reporte: "Pendiente", "En Proceso", "Resuelto"
    private String estado;
    // Coordenada de latitud de la incidencia
    private double latitud;
    // Coordenada de longitud de la incidencia
    private double longitud;
    // Fecha y hora del registro expresada en milisegundos desde el epoch
    private long fecha;
    // Correo electrónico del usuario que creó la incidencia
    private String usuarioEmail;
    // UID de Firebase Authentication del usuario creador
    private String usuarioUid;
    // Referencia o URI de la imagen local de evidencia (Sin usar Firebase Storage ni servicios de pago)
    private String imagenUri;

    // Constructor vacío obligatorio para la conversión automática desde Cloud Firestore
    public Incidencia() {
    }

    // Constructor parametrizado para instanciar manualmente objetos de tipo Incidencia
    public Incidencia(String id, String titulo, String descripcion, String edificio, String estado,
                      double latitud, double longitud, long fecha, String usuarioEmail,
                      String usuarioUid, String imagenUri) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.edificio = edificio;
        this.estado = estado;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fecha = fecha;
        this.usuarioEmail = usuarioEmail;
        this.usuarioUid = usuarioUid;
        this.imagenUri = imagenUri;
    }

    // Métodos Getter y Setter con tipos explícitos compatibles con Java 8

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEdificio() {
        return edificio;
    }

    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public long getFecha() {
        return fecha;
    }

    public void setFecha(long fecha) {
        this.fecha = fecha;
    }

    public String getUsuarioEmail() {
        return usuarioEmail;
    }

    public void setUsuarioEmail(String usuarioEmail) {
        this.usuarioEmail = usuarioEmail;
    }

    public String getUsuarioUid() {
        return usuarioUid;
    }

    public void setUsuarioUid(String usuarioUid) {
        this.usuarioUid = usuarioUid;
    }

    public String getImagenUri() {
        return imagenUri;
    }

    public void setImagenUri(String imagenUri) {
        this.imagenUri = imagenUri;
    }
}
