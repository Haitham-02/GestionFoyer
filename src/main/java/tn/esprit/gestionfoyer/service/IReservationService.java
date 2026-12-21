package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.Date;
import java.util.List;

public interface IReservationService {

    public List<ReservationResponseDto> retrieveAllReservations();
    List<ReservationResponseDto> retrieveReservationsByStudentCin(Long cinEtudiant);
    public Reservation retrieveReservation(String id);
    public Reservation addReservation(Reservation c);
    public void removeReservation(String id);
    public Reservation modifyReservation(Reservation c);

    public Reservation affecterEtudiantAReservation(String reservationId, Long etudiantId);
    public Reservation desaffecterEtudiantDeReservation(String reservationId, Long etudiantId);
    public Reservation affecterReservationAChambre(String reservationId, Long chambreId);
    public Reservation desaffecterReservationDeChambre(String reservationId);

    Reservation ajouterReservation(Long idBloc, Long cinEtudiant);
    Reservation annulerReservation(Long cinEtudiant);
    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite);
    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type);
}
