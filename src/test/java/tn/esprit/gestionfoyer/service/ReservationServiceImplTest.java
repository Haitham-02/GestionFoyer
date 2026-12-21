package tn.esprit.gestionfoyer.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.mapper.ReservationMapper;
import tn.esprit.gestionfoyer.repository.ChambreRepository;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;
import tn.esprit.gestionfoyer.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReservationServiceImplTest {

    private final ReservationRepository reservationRepository = mock(ReservationRepository.class);
    private final EtudiantRepository etudiantRepository = mock(EtudiantRepository.class);
    private final ChambreRepository chambreRepository = mock(ChambreRepository.class);
    private final ReservationMapper reservationMapper = mock(ReservationMapper.class);
    private final ReservationServiceImpl service =
            new ReservationServiceImpl(reservationRepository, etudiantRepository, chambreRepository, reservationMapper);

    @Test
    void retrieveAllReservationsMapsReservationsToResponseDtos() {
        Reservation reservation = new Reservation();
        ReservationResponseDto response = new ReservationResponseDto(
                "reservation-id", new Date(0), true, 101L, TypeChambre.SIMPLE, "Bloc A", List.of("Nom Prenom"));
        when(reservationRepository.findAll()).thenReturn(List.of(reservation));
        when(reservationMapper.toResponseDto(reservation)).thenReturn(response);

        assertEquals(List.of(response), service.retrieveAllReservations());
        verify(reservationMapper).toResponseDto(reservation);
    }

    @Test
    void retrieveReservationsByStudentCinMapsMatchingReservationsToResponseDtos() {
        Reservation reservation = new Reservation();
        ReservationResponseDto response = new ReservationResponseDto(
                "reservation-id", new Date(0), true, 101L, TypeChambre.SIMPLE, "Bloc A", List.of("Nom Prenom"));
        when(reservationRepository.findDistinctByEtudiants_Cin(12345678L)).thenReturn(List.of(reservation));
        when(reservationMapper.toResponseDto(reservation)).thenReturn(response);

        assertEquals(List.of(response), service.retrieveReservationsByStudentCin(12345678L));
        verify(reservationRepository).findDistinctByEtudiants_Cin(12345678L);
        verify(reservationMapper).toResponseDto(reservation);
    }

    @Test
    void affecterReservationAChambreAllowsCapacityForAnotherAcademicYear() {
        Date academicYear = new Date(0);
        Reservation existingReservation = new Reservation();
        existingReservation.setAnneeUniversitaire(new Date(86_400_000));

        Chambre chambre = new Chambre();
        chambre.setIdChambre(1L);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setReservations(new HashSet<>());
        chambre.getReservations().add(existingReservation);

        Reservation reservation = new Reservation();
        reservation.setAnneeUniversitaire(academicYear);

        when(reservationRepository.findById("new")).thenReturn(Optional.of(reservation));
        when(chambreRepository.findById(1L)).thenReturn(Optional.of(chambre));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        Reservation assigned = service.affecterReservationAChambre("new", 1L);

        assertSame(chambre, assigned.getChambre());
        verify(reservationRepository).save(reservation);
    }

    @Test
    void affecterReservationAChambreRejectsFullRoomForSameAcademicYear() {
        Date academicYear = new Date(0);
        Reservation existingReservation = new Reservation();
        existingReservation.setAnneeUniversitaire(academicYear);
        existingReservation.setEstValide(true);

        Chambre chambre = new Chambre();
        chambre.setIdChambre(1L);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setReservations(new HashSet<>());
        chambre.getReservations().add(existingReservation);

        Reservation reservation = new Reservation();
        reservation.setAnneeUniversitaire(academicYear);

        when(reservationRepository.findById("new")).thenReturn(Optional.of(reservation));
        when(chambreRepository.findById(1L)).thenReturn(Optional.of(chambre));

        assertThrows(IllegalStateException.class,
                () -> service.affecterReservationAChambre("new", 1L));
    }

    @Test
    void ajouterReservationCreatesValidReservationAndAssociatesStudent() {
        Etudiant etudiant = new Etudiant();
        etudiant.setCin(12345678L);
        etudiant.setReservations(new HashSet<>());

        Chambre chambre = new Chambre();
        chambre.setIdChambre(4L);
        chambre.setNumeroChambre(201L);
        chambre.setTypeC(TypeChambre.DOUBLE);
        Bloc bloc = new Bloc();
        bloc.setNomBloc("Bloc B");
        chambre.setBloc(bloc);

        when(etudiantRepository.findByCin(12345678L)).thenReturn(etudiant);
        when(chambreRepository.findByBloc_IdBlocOrderByIdChambreAsc(2L)).thenReturn(List.of(chambre));
        when(reservationRepository.countByChambre_IdChambreAndAnneeUniversitaireAndEstValideTrue(
                eq(4L), any(Date.class))).thenReturn(0L);
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Reservation reservation = service.ajouterReservation(2L, 12345678L);

        int academicYear = LocalDate.now().getMonthValue() >= 9
                ? LocalDate.now().getYear() : LocalDate.now().getYear() - 1;
        assertEquals("201-Bloc B-" + academicYear, reservation.getNumReservation());
        assertTrue(reservation.isEstValide());
        assertSame(chambre, reservation.getChambre());
        assertEquals(1, etudiant.getReservations().size());
        verify(etudiantRepository).save(etudiant);
    }

    @Test
    void ajouterReservationRejectsWhenAllRoomsInBlockAreAtCapacity() {
        Etudiant etudiant = new Etudiant();
        Chambre chambre = new Chambre();
        chambre.setIdChambre(4L);
        chambre.setTypeC(TypeChambre.SIMPLE);

        when(etudiantRepository.findByCin(12345678L)).thenReturn(etudiant);
        when(chambreRepository.findByBloc_IdBlocOrderByIdChambreAsc(2L)).thenReturn(List.of(chambre));
        when(reservationRepository.countByChambre_IdChambreAndAnneeUniversitaireAndEstValideTrue(
                eq(4L), any(Date.class))).thenReturn(1L);

        assertThrows(ResponseStatusException.class, () -> service.ajouterReservation(2L, 12345678L));
    }

    @Test
    void annulerReservationInvalidatesReservationAndDetachesStudentAndRoom() {
        Etudiant etudiant = new Etudiant();
        etudiant.setCin(12345678L);
        Reservation reservation = new Reservation();
        reservation.setEstValide(true);
        reservation.setEtudiants(new HashSet<>(List.of(etudiant)));
        reservation.setChambre(new Chambre());
        etudiant.setReservations(new HashSet<>(List.of(reservation)));

        when(etudiantRepository.findByCin(12345678L)).thenReturn(etudiant);
        when(reservationRepository.findByEtudiants_CinAndEstValideTrueOrderByAnneeUniversitaireDesc(
                12345678L)).thenReturn(List.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        Reservation cancelled = service.annulerReservation(12345678L);

        assertFalse(cancelled.isEstValide());
        assertNull(cancelled.getChambre());
        assertFalse(etudiant.getReservations().contains(reservation));
        assertFalse(cancelled.getEtudiants().contains(etudiant));
        verify(etudiantRepository).save(etudiant);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void getReservationParAnneeUniversitaireDelegatesUniversityAndYearFilter() {
        Date academicYear = new Date(0);
        when(reservationRepository.findByAcademicYearAndUniversity(academicYear, "ESPRIT"))
                .thenReturn(List.of(new Reservation()));

        assertEquals(1, service.getReservationParAnneeUniversitaireEtNomUniversite(
                academicYear, "ESPRIT").size());
        verify(reservationRepository).findByAcademicYearAndUniversity(academicYear, "ESPRIT");
    }

    @Test
    void getChambresNonReserveParNomUniversiteEtTypeChambreDelegatesCurrentAcademicYear() {
        Chambre chambre = new Chambre();
        when(chambreRepository.findNonReservedByUniversityAndType(
                eq("ESPRIT"), eq(TypeChambre.SIMPLE), any(Date.class)))
                .thenReturn(List.of(chambre));

        assertSame(chambre, service.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "ESPRIT", TypeChambre.SIMPLE).get(0));
        verify(chambreRepository).findNonReservedByUniversityAndType(
                eq("ESPRIT"), eq(TypeChambre.SIMPLE), any(Date.class));
    }
}
