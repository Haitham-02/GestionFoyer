package tn.esprit.gestionfoyer.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.service.IBlocService;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/bloc")
public class BlocRestController {
    IBlocService blocService;
    // http://localhost:8089/tpfoyer/bloc/retrieve-all-blocs
    @GetMapping("/retrieve-all-blocs")
    public List<Bloc> getBlocs() {

        List<Bloc> listBlocs = blocService.retrieveAllBlocs();
        return listBlocs;
    }
    // http://localhost:8089/tpfoyer/bloc/retrieve-bloc/8
    @GetMapping("/retrieve-bloc/{bloc-id}")
    public Bloc retrieveBloc(@PathVariable("bloc-id") Long bId) {
        Bloc bloc = blocService.retrieveBloc(bId);
        return bloc;
    }
    // http://localhost:8089/tpfoyer/bloc/add-bloc
    @PostMapping("/add-bloc")
    public Bloc addBloc(@RequestBody Bloc c) {
        Bloc bloc = blocService.addBloc(c);
        return bloc;
    }
    // http://localhost:8089/tpfoyer/bloc/remove-bloc/{bloc-id}
    @DeleteMapping("/remove-bloc/{bloc-id}")
    public void removeBloc(@PathVariable("bloc-id") Long bId) {
        blocService.removeBloc(bId);
    }
    // http://localhost:8089/tpfoyer/bloc/modify-bloc
    @PutMapping("/modify-bloc")
    public Bloc modifyBloc(@RequestBody Bloc c) {
        Bloc bloc = blocService.modifyBloc(c);
        return bloc;
    }

    @PutMapping("/affecter-bloc-a-foyer/{bloc-id}/{foyer-id}")
    public Bloc affecterBlocAFoyer(
            @PathVariable("bloc-id") Long blocId,
            @PathVariable("foyer-id") Long foyerId) {
        return blocService.affecterBlocAFoyer(blocId, foyerId);
    }
    // http://localhost:8089/tpfoyer/bloc/affecter-chambres-a-bloc/1
    @PutMapping("/affecter-chambres-a-bloc/{blocId}")
    public Bloc affecterChambresABloc(
            @RequestBody List<Long> numChambre,
            @PathVariable("blocId") Long blocId) {
        return blocService.affecterChambresABloc(numChambre, blocId);
    }

    @PutMapping("/desaffecter-bloc-a-foyer/{bloc-id}")
    public Bloc desaffecterBlocAFoyer(@PathVariable("bloc-id") Long blocId) {
        return blocService.desaffecterBlocAFoyer(blocId);
    }

    @PutMapping("/desaffecter-chambres-de-bloc/{blocId}")
    public Bloc desaffecterChambresDeBloc(
            @RequestBody List<Long> numChambre,
            @PathVariable("blocId") Long blocId) {
        return blocService.desaffecterChambresDeBloc(numChambre, blocId);
    }
}