package tn.esprit.gestionfoyer.control;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationRestController {

    IReservationService reservationService;

    @GetMapping("/retrieve-all-reservations")
    public List<Reservation> retrieveAllReservations(){
        return reservationService.retrieveAllReservations();
    }

    @GetMapping("/retrieve-reservation/{reservation-id}")
    public Reservation retrieveReservationById(@PathVariable("reservation-id") String id){
        return reservationService.retrieveReservation(id);
    }

    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation reservation){
        return reservationService.addReservation(reservation);
    }

    @DeleteMapping("/remove-reservation/{reservation-id}")
    public void deleteReservation(@PathVariable("reservation-id") String id){
        reservationService.removeReservation(id);
    }

    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation reservation){
        return reservationService.modifyReservation(reservation);
    }

    @PutMapping("/assign-Etudiant-To-Reservation/{etudiant-id}/{reservation-id}")
    public Reservation assignOneEtudiantToReservation(@PathVariable("etudiant-id") Long etudiantId, @PathVariable("reservation-id") String reservationId){
        return reservationService.assignOneEtudiantToReservation(reservationId, etudiantId);
    }

    @PutMapping("/assign-Etudiants-To-Reservation/{reservation-id}")
    public Reservation assignMultipleEtudiantsToReservation(@RequestBody List<Long> etudiantIds, @PathVariable("reservation-id") String reservationId){
        return reservationService.assignMultipleEtudiantsToReservation(reservationId, etudiantIds);
    }

}
