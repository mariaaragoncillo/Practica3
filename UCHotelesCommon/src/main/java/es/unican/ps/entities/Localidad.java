package es.unican.ps.entities;

import java.io.Serializable;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@SuppressWarnings("serial")
@Getter @Setter @NoArgsConstructor 
@Embeddable 
public class Localidad implements Serializable {

    @Column(name = "NOM_LOC", nullable = false)
    private String nombre;

    @Column(name = "PROV", nullable = false)
    private String provincia;
    
    @Column(name = "CA", nullable = false)
    private String ca;

}
