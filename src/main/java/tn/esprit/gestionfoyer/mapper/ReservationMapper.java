package tn.esprit.gestionfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ReservationMapper {
    @Mapping(target = "numeroChambre", source = "chambre.numeroChambre")
    @Mapping(target = "typeChambre", source = "chambre.typeC")
    @Mapping(target = "nomBloc", source = "chambre.bloc.nomBloc")
    @Mapping(target = "etudiants", expression = "java(mapEtudiants(reservation.getEtudiants()))")
    ReservationResponseDto toResponseDto(Reservation reservation);

    default List<String> mapEtudiants(Set<Etudiant> etudiants) {
        return etudiants == null
                ? List.of()
                : etudiants.stream().map(this::mapEtudiant).toList();
    }

    default String mapEtudiant(Etudiant etudiant) {
        if (etudiant == null) {
            return null;
        }
        String nom = etudiant.getNomEt() == null ? "" : etudiant.getNomEt();
        String prenom = etudiant.getPrenomEt() == null ? "" : etudiant.getPrenomEt();
        return (nom + " " + prenom).trim();
    }
}