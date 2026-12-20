package es.unican.ps.entities;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Table(name = "HABITACIONES")
@Entity
public class Habitacion implements Serializable {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "DISP", nullable = false)
    private int disponibles;

    @Enumerated(EnumType.STRING)
    private TipoHabitacion tipo;
    
    @Column(name = "PRECIO", nullable = false)
    private double precioPorNoche;

    public Habitacion (int disponibles, TipoHabitacion tipo, double precioPorNoche) {
        this.disponibles = disponibles;
        this.tipo = tipo;
        this.precioPorNoche = precioPorNoche;
    }

}
