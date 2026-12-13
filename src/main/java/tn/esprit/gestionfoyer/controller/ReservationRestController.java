package tn.esprit.gestionfoyer.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationRestController {
    IReservationService reservationService;
    // http://localhost:8089/tpfoyer/reservation/retrieve-all-reservations
    @GetMapping("/retrieve-all-reservations")
    public List<Reservation> getReservations() {
        List<Reservation> listReservations = reservationService.retrieveAllReservations();
        return listReservations;
    }
    // http://localhost:8089/tpfoyer/reservation/retrieve-reservation/8
    @GetMapping("/retrieve-reservation/{reservation-id}")
    public Reservation retrieveReservation(@PathVariable("reservation-id") String resId) {
        Reservation reservation = reservationService.retrieveReservation(resId);
        return reservation;
    }
    // http://localhost:8089/tpfoyer/reservation/add-reservation
    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation c) {
        Reservation reservation = reservationService.addReservation(c);
        return reservation;
    }
    // http://localhost:8089/tpfoyer/reservation/remove-reservation/{reservation-id}
    @DeleteMapping("/remove-reservation/{reservation-id}")
    public void removeReservation(@PathVariable("reservation-id") String resId) {
        reservationService.removeReservation(resId);
    }
    // http://localhost:8089/tpfoyer/reservation/modify-reservation
    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation c) {
        Reservation reservation = reservationService.modifyReservation(c);
        return reservation;
    }

    @PutMapping("/affecter-etudiant-a-reservation/{reservation-id}/{etudiant-id}")
    public Reservation affecterEtudiantAReservation(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("etudiant-id") Long etudiantId) {
        return reservationService.affecterEtudiantAReservation(reservationId, etudiantId);
    }

    @PutMapping("/affecter-reservation-a-chambre/{reservation-id}/{chambre-id}")
    public Reservation affecterReservationAChambre(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("chambre-id") Long chambreId) {
        return reservationService.affecterReservationAChambre(reservationId, chambreId);
    }

    @PutMapping("/desaffecter-etudiant-de-reservation/{reservation-id}/{etudiant-id}")
    public Reservation desaffecterEtudiantDeReservation(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("etudiant-id") Long etudiantId) {
        return reservationService.desaffecterEtudiantDeReservation(reservationId, etudiantId);
    }

    @PutMapping("/desaffecter-reservation-de-chambre/{reservation-id}")
    public Reservation desaffecterReservationDeChambre(
            @PathVariable("reservation-id") String reservationId) {
        return reservationService.desaffecterReservationDeChambre(reservationId);
    }

    @PostMapping("/ajouter-reservation/{idBloc}/{cinEtudiant}")
    public Reservation ajouterReservation(
            @PathVariable Long idBloc, @PathVariable Long cinEtudiant) {
        return reservationService.ajouterReservation(idBloc, cinEtudiant);
    }

    @PutMapping("/annuler-reservation/{cinEtudiant}")
    public Reservation annulerReservation(@PathVariable Long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @GetMapping("/reservations-par-annee-universitaire-et-universite")
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date anneeUniversite,
            @RequestParam String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                anneeUniversite, nomUniversite);
    }

    @GetMapping("/chambres-non-reservees-par-universite-et-type")
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            @RequestParam String nomUniversite, @RequestParam TypeChambre type) {
        return reservationService.getChambresNonReserveParNomUniversiteEtTypeChambre(nomUniversite, type);
    }
}