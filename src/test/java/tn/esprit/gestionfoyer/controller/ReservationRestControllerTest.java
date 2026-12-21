package tn.esprit.gestionfoyer.controller;

import org.junit.jupiter.api.Test;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.mapper.ReservationMapper;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReservationRestControllerTest {
    private final IReservationService reservationService = mock(IReservationService.class);
    private final ReservationMapper reservationMapper = mock(ReservationMapper.class);
    private final ReservationRestController controller =
            new ReservationRestController(reservationService, reservationMapper);

    @Test
    void retrieveReservationReturnsResponseDto() {
        Reservation reservation = new Reservation();
        ReservationResponseDto response = responseDto("reservation-id");
        when(reservationService.retrieveReservation("reservation-id")).thenReturn(reservation);
        when(reservationMapper.toResponseDto(reservation)).thenReturn(response);

        assertEquals(response, controller.retrieveReservation("reservation-id"));
        verify(reservationMapper).toResponseDto(reservation);
    }

    @Test
    void filteredReservationsAreMappedToResponseDtos() {
        Date academicYear = new Date(0);
        Reservation firstReservation = new Reservation();
        Reservation secondReservation = new Reservation();
        ReservationResponseDto firstResponse = responseDto("first-id");
        ReservationResponseDto secondResponse = responseDto("second-id");
        when(reservationService.getReservationParAnneeUniversitaireEtNomUniversite(academicYear, "Esprit"))
                .thenReturn(List.of(firstReservation, secondReservation));
        when(reservationMapper.toResponseDto(firstReservation)).thenReturn(firstResponse);
        when(reservationMapper.toResponseDto(secondReservation)).thenReturn(secondResponse);

        assertEquals(List.of(firstResponse, secondResponse),
                controller.getReservationParAnneeUniversitaireEtNomUniversite(academicYear, "Esprit"));
        verify(reservationMapper).toResponseDto(firstReservation);
        verify(reservationMapper).toResponseDto(secondReservation);
    }

    private ReservationResponseDto responseDto(String id) {
        return new ReservationResponseDto(id, new Date(0), true, 101L,
                TypeChambre.SIMPLE, "Bloc A", List.of("Nom Prenom"));
    }
}