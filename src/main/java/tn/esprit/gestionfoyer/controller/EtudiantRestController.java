package tn.esprit.gestionfoyer.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.service.IEtudiantService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/etudiant")
public class EtudiantRestController {
    IEtudiantService etudiantService;

    @GetMapping("/retrieve-all-etudiants")
    public List<Etudiant> getEtudiants() {
        List<Etudiant> listEtudiants = etudiantService.retrieveAllEtudiants();
        return listEtudiants;
    }

    @GetMapping("/retrieve-etudiant/{etudiant-id}")
    public EtudiantResponseDto retrieveEtudiant(@PathVariable("etudiant-id") Long chId) {
        EtudiantResponseDto etudiant = etudiantService.retrieveEtudiant(chId);
        return etudiant;
    }

    @PostMapping("/add-etudiant")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponseDto addEtudiant(@Valid @RequestBody EtudiantRequestDto dto) {
        EtudiantResponseDto etudiant = etudiantService.addEtudiant(dto);
        return etudiant;
    }

    @DeleteMapping("/remove-etudiant/{etudiant-id}")
    public void removeEtudiant(@PathVariable("etudiant-id") Long chId) {
        etudiantService.removeEtudiant(chId);
    }

    @PutMapping("/modify-etudiant")
    public Etudiant modifyEtudiant(@RequestBody Etudiant c) {
        Etudiant etudiant = etudiantService.modifyEtudiant(c);
        return etudiant;
    }

    @PutMapping("/affecter-etudiant-a-reservation/{etudiant-id}/{reservation-id}")
    public Etudiant affecterEtudiantAReservation(
            @PathVariable("etudiant-id") Long etudiantId,
            @PathVariable("reservation-id") String reservationId) {
        return etudiantService.affecterEtudiantAReservation(etudiantId, reservationId);
    }

    @PutMapping("/desaffecter-etudiant-de-reservation/{etudiant-id}/{reservation-id}")
    public Etudiant desaffecterEtudiantDeReservation(
            @PathVariable("etudiant-id") Long etudiantId,
            @PathVariable("reservation-id") String reservationId) {
        return etudiantService.desaffecterEtudiantDeReservation(etudiantId, reservationId);
    }
}