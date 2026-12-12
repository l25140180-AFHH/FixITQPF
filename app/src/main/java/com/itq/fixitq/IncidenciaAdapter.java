package com.itq.fixitq;

import android.content.Context;
import android.graphics.Color;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Date;
import java.util.List;

// Adaptador personalizado para inflar y gestionar la lista de incidencias en el RecyclerView
public class IncidenciaAdapter extends RecyclerView.Adapter<IncidenciaAdapter.IncidenciaViewHolder> {

    // Contexto de la aplicación o actividad
    private final Context context;
    // Lista de incidencias obtenidas desde Cloud Firestore
    private List<Incidencia> listaIncidencias;
    // Interfaz para manejar el evento de clic en cada elemento de la lista
    private final OnIncidenciaClickListener listener;

    // Interfaz pública para notificar a la actividad el clic sobre una incidencia
    public interface OnIncidenciaClickListener {
        void onIncidenciaClick(Incidencia incidencia);
    }

    // Constructor del adaptador
    public IncidenciaAdapter(Context context, List<Incidencia> listaIncidencias, OnIncidenciaClickListener listener) {
        this.context = context;
        this.listaIncidencias = listaIncidencias;
        this.listener = listener;
    }

    // Método para actualizar la lista de incidencias y refrescar la vista
    public void setListaIncidencias(List<Incidencia> nuevasIncidencias) {
        this.listaIncidencias = nuevasIncidencias;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IncidenciaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar la vista del elemento individual item_incidencia.xml
        View vista = LayoutInflater.from(context).inflate(R.layout.item_incidencia, parent, false);
        return new IncidenciaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull IncidenciaViewHolder holder, int position) {
        // Obtener el objeto Incidencia en la posición actual
        Incidencia incidencia = listaIncidencias.get(position);

        // Asignar el título de la incidencia
        holder.tvTitulo.setText(incidencia.getTitulo() != null ? incidencia.getTitulo() : "Sin título");

        // Asignar el edificio o área
        holder.tvEdificio.setText("Edificio: " + (incidencia.getEdificio() != null ? incidencia.getEdificio() : "N/A"));

        // Asignar la descripción corta
        holder.tvDescripcion.setText(incidencia.getDescripcion() != null ? incidencia.getDescripcion() : "");

        // Formatear la fecha en formato legible (dd/MM/yyyy HH:mm)
        if (incidencia.getFecha() > 0) {
            CharSequence fechaFormateada = DateFormat.format("dd/MM/yyyy HH:mm", new Date(incidencia.getFecha()));
            holder.tvFecha.setText(fechaFormateada);
        } else {
            holder.tvFecha.setText("Fecha N/A");
        }

        // Asignar el estado y cambiar el color de fondo según corresponda
        String estado = incidencia.getEstado() != null ? incidencia.getEstado() : "Pendiente";
        holder.tvEstado.setText(estado);

        // Ajustar color según el estado de la incidencia
        if ("Resuelto".equalsIgnoreCase(estado)) {
            holder.tvEstado.setBackgroundColor(Color.parseColor("#388E3C")); // Verde
        } else if ("En Proceso".equalsIgnoreCase(estado)) {
            holder.tvEstado.setBackgroundColor(Color.parseColor("#0288D1")); // Azul
        } else {
            holder.tvEstado.setBackgroundColor(Color.parseColor("#E65100")); // Naranja (Pendiente)
        }

        // Configurar el evento clic en todo el CardView de la incidencia
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onIncidenciaClick(incidencia);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaIncidencias != null ? listaIncidencias.size() : 0;
    }

    // ViewHolder interno que contiene las referencias a las vistas de item_incidencia.xml
    public static class IncidenciaViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitulo;
        TextView tvEdificio;
        TextView tvEstado;
        TextView tvFecha;
        TextView tvDescripcion;

        public IncidenciaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tvItemTitulo);
            tvEdificio = itemView.findViewById(R.id.tvItemEdificio);
            tvEstado = itemView.findViewById(R.id.tvItemEstado);
            tvFecha = itemView.findViewById(R.id.tvItemFecha);
            tvDescripcion = itemView.findViewById(R.id.tvItemDescripcion);
        }
    }
}
