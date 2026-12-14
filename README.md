# FixITQ — Sistema de Reporte de Incidencias en Campus

## 1. Título y Datos del Proyecto
* **Nombre de la aplicación:** FixITQ (`com.itq.fixitq`)
* **PRD seleccionado:** Opción 2 — *FixITQ: Sistema de Reporte de Incidencias en Campus*
* **Estudiante:** Ana Fernanda Hernandez Herrera
* * **Asignatura:** Tópicos Avanzados de Programación (SCD-1027)
* **Institución:** Tecnológico Nacional de México (TecNM) — Campus Querétaro (ITQ)
* **Periodo escolar:** Agosto – Diciembre 2026
* **Fecha límite de entrega:** Viernes 11 de diciembre de 2026 (23:55 hrs)

---

## 2. Visión General y Roles
**FixITQ** es una aplicación móvil para Android desarrollada en Java que permite reportar y dar seguimiento a incidencias dentro de las instalaciones del TecNM Campus Querétaro. Los usuarios pueden registrar reportes con título, edificio, descripción, evidencia fotográfica y coordenadas de ubicación, consultarlos en un listado y visualizarlos en un mapa interactivo con osmdroid.

### Roles de usuario
* **Estudiante / Usuario reportante:** Inicia sesión, crea reportes de incidencias con ubicación y fotografía, consulta el listado de reportes y explora el mapa para ver los detalles de cada incidencia.
* **Personal de seguimiento / Administrador:** Consulta las incidencias registradas y actualiza su estado para dar seguimiento a su atención.

---

## 3. Matriz de Requisitos Técnicos

| Módulo / Requisito | Estado             | Implementación en FixITQ                                                                                                                                 |
| :--- |:-------------------|:---------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Autenticación** | Implementado       | Control de sesiones y usuarios con **Firebase Authentication**.                                                                                          |
| **Persistencia NoSQL / Storage** | Implementado       | Almacenamiento de incidencias en **Cloud Firestore** (colección `incidencias`) y manejo de imágenes (`imagenUri` / almacenamiento).                      |
| **Ubicación / GPS** | Implementado       | Obtención de coordenadas (`latitud`, `longitud`), constantes del campus en `CampusUtils` y marcadores en **osmdroid** (`MapView`, `Marker`, `GeoPoint`). |
| **Notificaciones FCM** | * No implementado* | * No implementado *                                                                                                                                      |
| **Arquitectura / Código** | Implementado       | Código fuente en **Java** con actividades, modelos (`Incidencia`), utilidades (`CampusUtils`) y layouts XML.                                             |

## 5.Capturas de pantalla
![Captura ](img_1.png)
![Captura 1](img.png)
![Captura 2](img_2.png)

## 4. Instrucciones de Compilación y Ejecución

### Prerrequisitos
* **Android Studio** con soporte para proyectos Android Gradle
* **JDK 17** configurado en el equipo
* Dispositivo físico con **Android 8.0 (API 26)** o superior (o emulador AVD) y conexión a internet

### Pasos para compilar y ejecutar
1. Clona el repositorio público en tu equipo:
   ```bash
git clone 
## 5. Ejecución de Pruebas

* **Pruebas unitarias locales (JUnit 4 — `app/src/test/`):**
  ```bash
  ./gradlew test

## 6. Cuentas de Prueba (Demo Accounts)
Credenciales configuradas para facilitar la revisión docente:

* **Correo electrónico:** `ranaverdeana1@gmail.com`
* **Contraseña:** `holatecnm123`
* **Rol:** `Estudiante / Usuario reportante`