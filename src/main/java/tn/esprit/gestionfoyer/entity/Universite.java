package tn.esprit.gestionfoyer.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;

@Entity
@Data
public class Universite implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idUniversite;
    private String nomUniversite;
    private String address;
    @JsonManagedReference("universite")
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    @OneToOne
    private Foyer foyer;
}
