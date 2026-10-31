package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.entity.Bloc;

import java.util.List;

public interface IBlocService {
    public List<Bloc> retrieveAllBlocs();
    public Bloc retrieveBloc(Long id);
    public Bloc addBloc(Bloc bloc);
    public void removeBloc(Long id);
    public Bloc modifyBloc(Bloc bloc);
    public Bloc AssignBlocToFoyer(Long blocId, Long foyerId);
}
