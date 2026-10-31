package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;
import tn.esprit.gestionfoyer.repository.ReservationRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService{

    ReservationRepository reservationRepository;
    EtudiantRepository etudiantRepository;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(String id) {
        return reservationRepository.findById(id).get();
    }

    @Override
    public void removeReservation(String id) {
        reservationRepository.deleteById(id);
    }

    @Override
    public Reservation addReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation assignOneEtudiantToReservation(String reservationId, Long etudiantId) {
        Reservation reservation = reservationRepository.findById(reservationId).get();
        Etudiant etudiant = etudiantRepository.findById(etudiantId).get();
        reservation.getEtudiants().add(etudiant);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation assignMultipleEtudiantsToReservation(String reservationId, List<Long> etudiantIds) {
        Reservation reservation = reservationRepository.findById(reservationId).get();
        List<Etudiant> etudiants = etudiantRepository.findAllById(etudiantIds);
        Set<Etudiant> etudiantsSet = new HashSet<>(etudiants);
        reservation.getEtudiants().addAll(etudiantsSet);
        return reservationRepository.save(reservation);
    }

}
