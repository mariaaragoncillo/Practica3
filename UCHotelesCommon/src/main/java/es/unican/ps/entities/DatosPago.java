package es.unican.ps.entities;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Embeddable 
public class DatosPago implements Serializable {

    @Column(name = "NUM_TARJ", nullable = true)
    private String numTarjeta;

    @Column(nullable = true)
    private String cvc;

    @Column(name = "MES_CAD", nullable = true)
    private Integer mesCaducidad;
    
    @Column(name = "ANHO_CAD", nullable = true)
    private Integer anhoCaducidad;

    @Enumerated(EnumType.STRING) 
    @Column(nullable = true)
    private TipoTarjeta tipo;

    public DatosPago(String numTarjeta, String cvc, Integer mesCaducidad, Integer anhoCaducidad, TipoTarjeta tipo) {
        this.numTarjeta = numTarjeta;
        this.cvc = cvc;
        this.mesCaducidad = mesCaducidad;
        this.anhoCaducidad = anhoCaducidad;
        this.tipo = tipo;
    }

    // Constructor para la capa web
    public DatosPago(String numTarjeta) {
        this.numTarjeta = numTarjeta;
    }

}
