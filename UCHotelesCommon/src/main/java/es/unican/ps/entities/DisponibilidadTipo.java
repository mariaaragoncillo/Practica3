package es.unican.ps.entities;

import java.io.Serializable;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
public class DisponibilidadTipo implements Serializable {

    private TipoHabitacion tipo;
    private int libres;
    private double precioPorNoche;

    // constructor con paso de atributos
    public DisponibilidadTipo(TipoHabitacion tipo, int libres, double precioPorNoche) {
        this.tipo = tipo;
        this.libres = libres;
        this.precioPorNoche = precioPorNoche;
    }

}
