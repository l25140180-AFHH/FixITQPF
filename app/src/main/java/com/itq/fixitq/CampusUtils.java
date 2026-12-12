package com.itq.fixitq;

import android.location.Location;

// Clase utilitaria para manejar la ubicación y validación del perímetro del campus ITQ Querétaro
public class CampusUtils {

    // Coordenadas fijas del centro del campus ITQ (Instituto Tecnológico de Querétaro)
    public static final double ITQ_LAT = 20.593661;
    public static final double ITQ_LNG = -100.405719;

    // Radio máximo en metros permitido alrededor del campus para registrar reportes (500 metros)
    public static final double MAX_DISTANCIA_METROS = 500.0;

    // Método para verificar si una coordenada geográfica dada se encuentra dentro del campus ITQ
    public static boolean isInsideCampus(double latitud, double longitud) {
        // Se calcula la distancia en metros entre el punto ingresado y el centro del campus
        float distanciaMetros = calcularDistancia(latitud, longitud, ITQ_LAT, ITQ_LNG);
        // Retorna true si la distancia es menor o igual al radio máximo permitido
        return distanciaMetros <= MAX_DISTANCIA_METROS;
    }

    // Método auxilar para calcular la distancia en metros entre dos coordenadas usando Android Location
    public static float calcularDistancia(double lat1, double lng1, double lat2, double lng2) {
        // Se crea un arreglo de floats para almacenar el resultado de la distancia
        float[] resultados = new float[1];
        // Método nativo de Android para calcular la distancia geodésica en metros
        Location.distanceBetween(lat1, lng1, lat2, lng2, resultados);
        // El primer elemento del arreglo contiene la distancia calculada en metros
        return resultados[0];
    }
}
