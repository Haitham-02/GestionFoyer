package tn.esprit.gestionfoyer.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.Date;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationMapperTest {
    private final ReservationMapper mapper = Mappers.getMapper(ReservationMapper.class);

    @Test
    void mapsReservationAndRelatedEntitiesToDtoAndJsonContainsNoEntityObjects() throws JsonProcessingException {
        Etudiant etudiant = new Etudiant();
        etudiant.setNomEt("Lovelace");
        etudiant.setPrenomEt("Ada");

        Bloc bloc = new Bloc();
        bloc.setNomBloc("Bloc A");

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(101L);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setBloc(bloc);

        Reservation reservation = new Reservation();
        reservation.setIdReservation("reservation-id");
        reservation.setAnneeUniversitaire(new Date(0));
        reservation.setEstValide(true);
        reservation.setChambre(chambre);
        reservation.setEtudiants(Set.of(etudiant));

        ReservationResponseDto dto = mapper.toResponseDto(reservation);
        String json = new ObjectMapper().writeValueAsString(dto);

        assertEquals("reservation-id", dto.idReservation());
        assertEquals(new Date(0), dto.anneeUniversitaire());
        assertTrue(dto.estValide());
        assertEquals(101L, dto.numeroChambre());
        assertEquals(TypeChambre.SIMPLE, dto.typeChambre());
        assertEquals("Bloc A", dto.nomBloc());
        assertEquals("Lovelace Ada", dto.etudiants().getFirst());
        assertTrue(json.contains("\"etudiants\":[\"Lovelace Ada\"]"));
        assertFalse(json.contains("\"chambre\":"));
        assertFalse(json.contains("\"etudiant\":"));
    }
}