package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Reservation;

import java.util.List;

public interface IReservationService {
    public List<Reservation> retrieveAllReservations();
    public Reservation retrieveReservation(String id);
    public void removeReservation(String id);
    public Reservation addReservation(Reservation reservation);
    public Reservation modifyReservation(Reservation reservation);
    public Reservation assignOneEtudiantToReservation(String reservationId, Long etudiantId);
    public Reservation assignMultipleEtudiantsToReservation(String reservationId, List<Long> etudiantIds);
}
