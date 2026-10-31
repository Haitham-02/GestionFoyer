package tn.esprit.gestionfoyer.control;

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

    @GetMapping("/retrieve-all-universites")
    public List<Universite> getAllUniversites(){
        return universiteService.retrieveAllUniversites();
    }

    @GetMapping("/retrieve-universite/{universite-id}")
    public Universite retrieveUniversite(@PathVariable("universite-id") Long id) {
        return universiteService.retrieveUniversite(id);
    }

    @PostMapping("/add-universite")
    public Universite addUniversite(@RequestBody Universite universite) {
        return universiteService.addUniversite(universite);
    }

    @DeleteMapping("/remove-universite/{universite-id}")
    public void removeUniversite(@PathVariable("universite-id") Long id) {
        universiteService.removeUniversite(id);
    }

    @PutMapping("/modify-universite")
    public Universite modifyUniversite(@RequestBody Universite universite) {
        return universiteService.modifyUniversite(universite);
    }

    @PutMapping("/assign-foyer-to-universite/{universite-id}/{foyer-id}")
    public Universite assignFoyerToUniversite(@PathVariable("universite-id") Long universiteId, @PathVariable("foyer-id") Long foyerId) {
        return universiteService.assignFoyerToUniversite(universiteId, foyerId);
    }
}
