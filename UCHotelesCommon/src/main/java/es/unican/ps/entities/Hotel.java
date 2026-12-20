package es.unican.ps.entities;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor
@Table(name = "HOTELES") 
@Entity
public class Hotel implements Serializable {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private String direccion;

    @Embedded 
    private Localidad localidad;
    
    @OneToMany
    @JoinColumn(name= "HOTEL_FK")
    private List<Habitacion> habitaciones;

    @OneToMany(mappedBy = "hotel")
    private List<Reserva> reservas;

    
    public Habitacion habitacionPorId(Long id) {
        if (habitaciones != null) {
            for (Habitacion h: habitaciones) {
                if (h.getId().equals(id)) {
                    return h;
                }
            } 
        }  
        return null;
    }

}
