package es.unican.ps.entities;

import java.io.Serializable;
import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Table(name = "CLIENTES")
@Entity
public class Cliente implements Serializable {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id;

    @Column(nullable = false, unique = true)
    private String dni;

    @Column(nullable = false)
    private String nombre;

    @Column(name = "APELL1", nullable = true)
    private String primerApellido;

    @Column(name = "APELL2", nullable = true)
    private String segundoApellido;
    
    @Column(nullable = true)
    private String email;

    @OneToMany (mappedBy = "cliente")
    private List<Reserva> reservas;

    // Constructor con paso de atributos para cliente con segundo apellido
    public Cliente(String dni, String nombre, String primerApellido, String segundoApellido, String email) {
        this.dni = dni;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email = email;
    }

    // Constructor con paso de atributos para cliente sin segundo apellido
    public Cliente(String dni, String nombre, String primerApellido, String email) {
        this.dni = dni;
        this.nombre = nombre;
        this.primerApellido = primerApellido;
        this.email = email;
    }

    // Constructor para la capa web
    public Cliente(String dni, String nombre) {
        this.dni = dni;
        this.nombre = nombre;
    }

}
