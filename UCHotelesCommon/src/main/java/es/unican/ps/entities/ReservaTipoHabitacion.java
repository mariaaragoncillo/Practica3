package es.unican.ps.entities;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Table(name = "RESERVAS_TIPO_HABITACION")
@Entity
public class ReservaTipoHabitacion implements Serializable {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NUM_HABS", nullable = false)
    private int numHabitaciones;
    
    @ManyToOne 
    @JoinColumn(name = "HABITACION_FK")
    private Habitacion reservaPorTipo;

    public ReservaTipoHabitacion(int numHabitaciones, Habitacion reservaPorTipo) {
        this.numHabitaciones = numHabitaciones;
        this.reservaPorTipo = reservaPorTipo;
    }

}
