package es.unican.ps.web;

import java.io.Serializable;

import es.unican.ps.entities.TipoHabitacion;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@NoArgsConstructor
@Getter @Setter
public class SolicitudTipoHabitacion implements Serializable {

    private TipoHabitacion tipo;
    private int libres;
    private double precioPorNoche;
    private int numHabitaciones;

    public SolicitudTipoHabitacion(TipoHabitacion tipo, int libres, double precioPorNoche) {
        this.tipo = tipo;
        this.libres = libres;
        this.precioPorNoche = precioPorNoche;
        this.numHabitaciones = 0;
    }
}
