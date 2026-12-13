package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.gestionfoyer.entity.Foyer;
import tn.esprit.gestionfoyer.entity.Universite;
import tn.esprit.gestionfoyer.repository.FoyerRepository;
import tn.esprit.gestionfoyer.repository.UniversiteRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class UniversiteServiceImpl implements IUniversiteService{

    UniversiteRepository universiteRepository;
    FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long id) {
        return universiteRepository.findById(id).get();
    }

    @Override
    public Universite addUniversite(Universite c) {
        return universiteRepository.save(c);
    }

    @Override
    public void removeUniversite(Long id) {
        universiteRepository.deleteById(id);
    }

    @Override
    public Universite modifyUniversite(Universite c) {
        return universiteRepository.save(c);
    }

    @Override
    public Universite affecterFoyerAUniversite(Long universiteId, Long foyerId) {
        Foyer foyer = foyerRepository.findById(foyerId).get();
        Universite universite = universiteRepository.findById(universiteId).get();
        universite.setFoyer(foyer);
        return universiteRepository.save(universite);
    }

    @Override
    public Universite affecterFoyerAUniversite(Long idFoyer, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(idFoyer).orElse(null);
        Universite universite = universiteRepository.findByNomUniversite(nomUniversite);
        if (universite != null && foyer != null) {
            foyer.setUniversite(universite);
            foyerRepository.save(foyer);
            universite.setFoyer(foyer);
            return universiteRepository.save(universite);
        }
        return universite;
    }

    @Override
    public Universite desaffecterFoyerAUniversite(Long universiteId) {
        Universite universite = universiteRepository.findById(universiteId).orElse(null);
        if (universite != null) {
            Foyer foyer = universite.getFoyer();
            if (foyer != null) {
                foyer.setUniversite(null);
                foyerRepository.save(foyer);
            }
            universite.setFoyer(null);
            return universiteRepository.save(universite);
        }
        return null;
    }

    @Override
    public Universite desaffecterFoyerAUniversite(Long idFoyer, Long idUniversite) {
        return desaffecterFoyerAUniversite(idUniversite);
    }
}
