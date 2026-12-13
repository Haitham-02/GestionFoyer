package tn.esprit.gestionfoyer.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionfoyer.entity.Universite;
import tn.esprit.gestionfoyer.service.IUniversiteService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/universite")
public class UniversiteRestController {
    IUniversiteService universiteService;
    // http://localhost:8089/tpfoyer/universite/retrieve-all-universites
    @GetMapping("/retrieve-all-universites")
    public List<Universite> getUniversites() {
        List<Universite> listUniversites = universiteService.retrieveAllUniversites();
        return listUniversites;
    }
    // http://localhost:8089/tpfoyer/universite/retrieve-universite/8
    @GetMapping("/retrieve-universite/{universite-id}")
    public Universite retrieveUniversite(@PathVariable("universite-id") Long uId) {
        Universite universite = universiteService.retrieveUniversite(uId);
        return universite;
    }
    // http://localhost:8089/tpfoyer/universite/add-universite
    @PostMapping("/add-universite")
    public Universite addUniversite(@RequestBody Universite c) {
        Universite universite = universiteService.addUniversite(c);
        return universite;
    }
    // http://localhost:8089/tpfoyer/universite/remove-universite/{universite-id}
    @DeleteMapping("/remove-universite/{universite-id}")
    public void removeUniversite(@PathVariable("universite-id") Long uId) {
        universiteService.removeUniversite(uId);
    }
    // http://localhost:8089/tpfoyer/universite/modify-universite
    @PutMapping("/modify-universite")
    public Universite modifyUniversite(@RequestBody Universite c) {
        Universite universite = universiteService.modifyUniversite(c);
        return universite;
    }

    @PutMapping("/affecter-foyer-a-universite/{universite-id}/{foyer-id}")
    public Universite affecterFoyerAUniversite(
            @PathVariable("universite-id") Long universiteId,
            @PathVariable("foyer-id") Long foyerId) {
        return universiteService.affecterFoyerAUniversite(universiteId, foyerId);
    }

    @PutMapping("/affecter-foyer-a-universite-nom/{foyer-id}/{nom-universite}")
    public Universite affecterFoyerAUniversiteNom(
            @PathVariable("foyer-id") Long foyerId,
            @PathVariable("nom-universite") String nomUniversite) {
        return universiteService.affecterFoyerAUniversite(foyerId, nomUniversite);
    }

    @PutMapping("/desaffecter-foyer-de-universite/{universite-id}")
    public Universite desaffecterFoyerAUniversite(
            @PathVariable("universite-id") Long universiteId) {
        return universiteService.desaffecterFoyerAUniversite(universiteId);
    }

    @PutMapping("/desaffecter-foyer-a-universite/{foyer-id}/{universite-id}")
    public Universite desaffecterFoyerAUniversite(
            @PathVariable("foyer-id") Long foyerId,
            @PathVariable("universite-id") Long universiteId) {
        return universiteService.desaffecterFoyerAUniversite(foyerId, universiteId);
    }
}