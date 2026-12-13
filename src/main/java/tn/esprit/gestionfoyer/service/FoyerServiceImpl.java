package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.gestionfoyer.entity.Universite;
import tn.esprit.gestionfoyer.entity.Foyer;
import tn.esprit.gestionfoyer.repository.UniversiteRepository;
import tn.esprit.gestionfoyer.repository.FoyerRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class FoyerServiceImpl implements IFoyerService {

    FoyerRepository FoyerRepository;
    UniversiteRepository universiteRepository;

    @Override
    public List<Foyer> retrieveAllFoyers() {
        return FoyerRepository.findAll();
    }

    @Override
    public Foyer retrieveFoyer(Long id) {
        return FoyerRepository.findById(id).get();
    }

    @Override
    public Foyer addFoyer(Foyer c) {
        return FoyerRepository.save(c);
    }

    @Override
    public void removeFoyer(Long id) {
        FoyerRepository.deleteById(id);
    }

    @Override
    public Foyer modifyFoyer(Foyer c) {
        return FoyerRepository.save(c);
    }

    @Override
    public Foyer affecterFoyerAUniversite(Long foyerId, Long universiteId) {
        Universite universite = universiteRepository.findById(universiteId).get();
        Foyer foyer = FoyerRepository.findById(foyerId).get();
        foyer.setUniversite(universite);
        return FoyerRepository.save(foyer);
    }

    @Override
    public Foyer desaffecterFoyerAUniversite(Long foyerId) {
        Foyer foyer = FoyerRepository.findById(foyerId).orElse(null);
        if (foyer != null) {
            Universite universite = foyer.getUniversite();
            if (universite != null) {
                universite.setFoyer(null);
                universiteRepository.save(universite);
            }
            foyer.setUniversite(null);
            return FoyerRepository.save(foyer);
        }
        return null;
    }

    @Override
    @Transactional
    public Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, Long idUniversite) {

        Universite universite = universiteRepository.findById(idUniversite)
                .orElseThrow(() -> new IllegalStateException(
                        "Université introuvable avec l'ID: " + idUniversite));

        if (universite.getFoyer() != null) {
            throw new IllegalStateException(
                    "L'université " + idUniversite + " est déja associée à un foyer. ");
        }

        if (foyer.getBlocs() != null)
            foyer.getBlocs().forEach(bloc -> bloc.setFoyer(foyer));

        foyer.setUniversite(universite);
        Foyer savedFoyer = FoyerRepository.save(foyer);
        universite.setFoyer(savedFoyer);
        return savedFoyer;
    }
}
