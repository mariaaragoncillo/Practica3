package es.unican.ps.entities;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Table(name = "RESERVAS")
@Entity
public class Reserva implements Serializable {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;

    @Column(name = "ENTRADA", nullable = false)
    private LocalDate fechaEntrada;

    @Column(name = "SALIDA", nullable = false)
    private LocalDate fechaSalida;

    @Column(nullable = true)
    private double importe;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "RESERVA_FK", nullable = false)
    private List<ReservaTipoHabitacion> reserva;

    @ManyToOne 
    @JoinColumn(name = "HOTEL_FK", nullable = false)
    private Hotel hotel;

    @ManyToOne
    @JoinColumn(name = "CLIENTE_FK", nullable = true)
    private Cliente cliente;

    @Embedded
    private DatosPago datosPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado;

    public Reserva(LocalDate fechaEntrada, LocalDate fechaSalida, 
                   List<ReservaTipoHabitacion> reserva, Hotel hotel) {
        this.fechaEntrada = fechaEntrada;
        this.fechaSalida = fechaSalida;
        this.reserva = reserva;
        this.hotel = hotel;
    }

    public double importe() {
        double total = 0;
        long numNoches = ChronoUnit.DAYS.between(fechaEntrada, fechaSalida);
        
        for (ReservaTipoHabitacion r: reserva) {
            Habitacion h = r.getReservaPorTipo();
            total += r.getNumHabitaciones() * h.getPrecioPorNoche() * numNoches;
        }

        return total;
    }
}
