package tn.esprit.gestionfoyer.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.Set;

@Entity
@Data
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String idReservation;
    private Date anneeUniversitaire;
    private boolean estValide;
    @ManyToOne(optional = false)
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    @JoinColumn(name = "idChambre", nullable = false)
    private Chambre chambre;
    @ManyToMany
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private Set<Etudiant> etudiants;
}
