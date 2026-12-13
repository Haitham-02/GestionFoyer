package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Foyer;

import java.util.List;

public interface IFoyerService {

    public List<Foyer> retrieveAllFoyers();
    public Foyer retrieveFoyer(Long id);
    public Foyer addFoyer(Foyer c);
    public void removeFoyer(Long id);
    public Foyer modifyFoyer(Foyer c);

    public Foyer affecterFoyerAUniversite(Long foyerId, Long universiteId);
    public Foyer desaffecterFoyerAUniversite(Long foyerId);
    public Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, Long idUniversite);

}
