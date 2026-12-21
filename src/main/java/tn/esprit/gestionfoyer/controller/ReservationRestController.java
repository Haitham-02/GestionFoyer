package tn.esprit.gestionfoyer.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.mapper.ReservationMapper;
import tn.esprit.gestionfoyer.service.IReservationService;

import java.util.Date;
import java.util.List;

@RestController
@AllArgsConstructor
public class ReservationRestController {
    private final IReservationService reservationService;
    private final ReservationMapper reservationMapper;
    @GetMapping({"/retrieve-all-reservations", "/reservation/retrieve-all-reservations"})
    public List<ReservationResponseDto> getReservations() {
        return reservationService.retrieveAllReservations();
    }
    @GetMapping("/reservations/etudiant/{cinEtudiant}")
    public List<ReservationResponseDto> getReservationsByStudentCin(@PathVariable Long cinEtudiant) {
        return reservationService.retrieveReservationsByStudentCin(cinEtudiant);
    }

    @GetMapping("/reservation/retrieve-reservation/{reservation-id}")
    public ReservationResponseDto retrieveReservation(@PathVariable("reservation-id") String resId) {
        return reservationMapper.toResponseDto(reservationService.retrieveReservation(resId));
    }
    @PostMapping("/reservation/add-reservation")
    public ReservationResponseDto addReservation(@RequestBody Reservation c) {
        return reservationMapper.toResponseDto(reservationService.addReservation(c));
    }
    @DeleteMapping("/reservation/remove-reservation/{reservation-id}")
    public void removeReservation(@PathVariable("reservation-id") String resId) {
        reservationService.removeReservation(resId);
    }
    @PutMapping("/reservation/modify-reservation")
    public ReservationResponseDto modifyReservation(@RequestBody Reservation c) {
        return reservationMapper.toResponseDto(reservationService.modifyReservation(c));
    }

    @PutMapping("/reservation/affecter-etudiant-a-reservation/{reservation-id}/{etudiant-id}")
    public ReservationResponseDto affecterEtudiantAReservation(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("etudiant-id") Long etudiantId) {
        return reservationMapper.toResponseDto(
                reservationService.affecterEtudiantAReservation(reservationId, etudiantId));
    }

    @PutMapping("/reservation/affecter-reservation-a-chambre/{reservation-id}/{chambre-id}")
    public ReservationResponseDto affecterReservationAChambre(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("chambre-id") Long chambreId) {
        return reservationMapper.toResponseDto(
                reservationService.affecterReservationAChambre(reservationId, chambreId));
    }

    @PutMapping("/reservation/desaffecter-etudiant-de-reservation/{reservation-id}/{etudiant-id}")
    public ReservationResponseDto desaffecterEtudiantDeReservation(
            @PathVariable("reservation-id") String reservationId,
            @PathVariable("etudiant-id") Long etudiantId) {
        return reservationMapper.toResponseDto(
                reservationService.desaffecterEtudiantDeReservation(reservationId, etudiantId));
    }

    @PutMapping("/reservation/desaffecter-reservation-de-chambre/{reservation-id}")
    public ReservationResponseDto desaffecterReservationDeChambre(
            @PathVariable("reservation-id") String reservationId) {
        return reservationMapper.toResponseDto(
                reservationService.desaffecterReservationDeChambre(reservationId));
    }

    @PostMapping("/reservation/ajouter-reservation/{idBloc}/{cinEtudiant}")
    public ReservationResponseDto ajouterReservation(
            @PathVariable Long idBloc, @PathVariable Long cinEtudiant) {
        return reservationMapper.toResponseDto(reservationService.ajouterReservation(idBloc, cinEtudiant));
    }

    @PutMapping("/reservation/annuler-reservation/{cinEtudiant}")
    public ReservationResponseDto annulerReservation(@PathVariable Long cinEtudiant) {
        return reservationMapper.toResponseDto(reservationService.annulerReservation(cinEtudiant));
    }

    @GetMapping("/reservation/reservations-par-annee-universitaire-et-universite")
    public List<ReservationResponseDto> getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date anneeUniversite,
            @RequestParam String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                        anneeUniversite, nomUniversite)
                .stream()
                .map(reservationMapper::toResponseDto)
                .toList();
    }

    @GetMapping("/reservation/chambres-non-reservees-par-universite-et-type")
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            @RequestParam String nomUniversite, @RequestParam TypeChambre type) {
        return reservationService.getChambresNonReserveParNomUniversiteEtTypeChambre(nomUniversite, type);
    }
}