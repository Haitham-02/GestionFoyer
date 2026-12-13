package tn.esprit.gestionfoyer.service;

import org.junit.jupiter.api.Test;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.mapper.EtudiantMapper;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;
import tn.esprit.gestionfoyer.repository.FoyerRepository;
import tn.esprit.gestionfoyer.repository.ReservationRepository;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RelatedCapacityChecksTest {

    @Test
    void assigningRoomsToFullBlockIsRejected() {
        FoyerRepository foyerRepository = mock(FoyerRepository.class);
        BlocRepository blocRepository = mock(BlocRepository.class);
        ChambreRepository chambreRepository = mock(ChambreRepository.class);
        BlocServiceImpl service = new BlocServiceImpl(foyerRepository, blocRepository, chambreRepository);

        Bloc bloc = new Bloc();
        bloc.setIdBloc(1L);
        bloc.setCapaciteBloc(1L);
        bloc.setChambres(new HashSet<>());
        bloc.getChambres().add(new Chambre());

        Chambre newChambre = new Chambre();
        when(blocRepository.findById(1L)).thenReturn(Optional.of(bloc));
        when(chambreRepository.findByNumeroChambre(101L)).thenReturn(newChambre);

        assertThrows(IllegalStateException.class,
                () -> service.affecterChambresABloc(List.of(101L), 1L));
    }

    @Test
    void assigningSingleRoomToFullBlockIsRejected() {
        BlocRepository blocRepository = mock(BlocRepository.class);
        ChambreRepository chambreRepository = mock(ChambreRepository.class);
        ChambreServiceImpl service = new ChambreServiceImpl(chambreRepository, blocRepository);

        Bloc bloc = new Bloc();
        bloc.setIdBloc(1L);
        bloc.setCapaciteBloc(1L);
        bloc.setChambres(new HashSet<>());
        bloc.getChambres().add(new Chambre());

        when(blocRepository.findById(1L)).thenReturn(Optional.of(bloc));
        when(chambreRepository.findById(101L)).thenReturn(Optional.of(new Chambre()));

        assertThrows(IllegalStateException.class,
                () -> service.affecterChambreABloc(101L, 1L));
    }

    @Test
    void assigningAnotherStudentToFullRoomIsRejected() {
        EtudiantRepository etudiantRepository = mock(EtudiantRepository.class);
        ReservationRepository reservationRepository = mock(ReservationRepository.class);
        EtudiantServiceImpl service = new EtudiantServiceImpl(
                etudiantRepository, reservationRepository, mock(EtudiantMapper.class));

        Date academicYear = new Date(0);
        Etudiant existingStudent = new Etudiant();
        Reservation existingReservation = new Reservation();
        existingReservation.setAnneeUniversitaire(academicYear);
        existingReservation.setEtudiants(new HashSet<>());
        existingReservation.getEtudiants().add(existingStudent);

        Chambre chambre = new Chambre();
        chambre.setIdChambre(1L);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setReservations(new HashSet<>());
        chambre.getReservations().add(existingReservation);

        Reservation newReservation = new Reservation();
        newReservation.setAnneeUniversitaire(academicYear);
        newReservation.setEtudiants(new HashSet<>());
        newReservation.setChambre(chambre);
        chambre.getReservations().add(newReservation);

        when(etudiantRepository.findById(2L)).thenReturn(Optional.of(new Etudiant()));
        when(reservationRepository.findById("new")).thenReturn(Optional.of(newReservation));

        assertThrows(IllegalStateException.class,
                () -> service.affecterEtudiantAReservation(2L, "new"));
    }
}
