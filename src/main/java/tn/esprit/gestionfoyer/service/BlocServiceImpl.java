package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Foyer;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;
import tn.esprit.gestionfoyer.repository.FoyerRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class BlocServiceImpl implements IBlocService{

    FoyerRepository foyerRepository;
    BlocRepository blocRepository;
    ChambreRepository chambreRepository;

    @Override
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long id) {
        return blocRepository.findById(id).get();
    }

    @Override
    public Bloc addBloc(Bloc c) {
        return blocRepository.save(c);
    }

    @Override
    public void removeBloc(Long id) {
        blocRepository.deleteById(id);
    }

    @Override
    public Bloc modifyBloc(Bloc c) {
        return blocRepository.save(c);
    }

    @Override
    public Bloc affecterBlocAFoyer(Long blocId, Long foyerId) {
        Bloc bloc = blocRepository.findById(blocId).get();
        Foyer foyer = foyerRepository.findById(foyerId).get();
        bloc.setFoyer(foyer);
        return blocRepository.save(bloc);
    }

    @Override
    public Bloc desaffecterBlocAFoyer(Long blocId) {
        Bloc bloc = blocRepository.findById(blocId).orElse(null);
        if (bloc != null) {
            bloc.setFoyer(null);
            return blocRepository.save(bloc);
        }
        return null;
    }

    @Override
    @Transactional
    public Bloc affecterChambresABloc(List<Long> numChambre, Long idBloc) {
        Bloc bloc = blocRepository.findById(idBloc).orElse(null);
        return affecterChambresABloc(numChambre, bloc);
    }

    @Override
    @Transactional
    public Bloc affecterChambresABloc(List<Long> numChambre, String nomBloc) {
        Bloc bloc = blocRepository.findByNomBloc(nomBloc);
        return affecterChambresABloc(numChambre, bloc);
    }

    @Override
    public Bloc desaffecterChambresDeBloc(List<Long> numChambre, Long idBloc) {
        Bloc bloc = blocRepository.findById(idBloc).orElse(null);
        if (bloc != null && numChambre != null) {
            for (Long num : numChambre) {
                Chambre chambre = chambreRepository.findByNumeroChambre(num);
                if (chambre == null) {
                    chambre = chambreRepository.findById(num).orElse(null);
                }
                if (chambre != null && chambre.getBloc() != null && chambre.getBloc().getIdBloc().equals(idBloc)) {
                    chambre.setBloc(null);
                    chambreRepository.save(chambre);
                }
            }
        }
        return bloc;
    }

    private Bloc affecterChambresABloc(List<Long> numChambre, Bloc bloc) {
        if (bloc == null || numChambre == null) {
            return bloc;
        }
        for (Long numero : numChambre) {
            Chambre chambre = trouverChambre(numero);
            if (chambre == null || estAffecteeAuBloc(chambre, bloc)) {
                continue;
            }
            verifierCapaciteBloc(bloc);
            chambre.setBloc(bloc);
            if (bloc.getChambres() == null) {
                bloc.setChambres(new HashSet<>());
            }
            bloc.getChambres().add(chambre);
            chambreRepository.save(chambre);
        }
        return bloc;
    }

    private Chambre trouverChambre(Long numero) {
        Chambre chambre = chambreRepository.findByNumeroChambre(numero);
        return chambre != null ? chambre : chambreRepository.findById(numero).orElse(null);
    }

    private boolean estAffecteeAuBloc(Chambre chambre, Bloc bloc) {
        return chambre.getBloc() != null
                && Objects.equals(chambre.getBloc().getIdBloc(), bloc.getIdBloc());
    }

    private void verifierCapaciteBloc(Bloc bloc) {
        if (bloc.getCapaciteBloc() != null && nbChambres(bloc) >= bloc.getCapaciteBloc()) {
            throw new IllegalStateException("Bloc " + bloc.getIdBloc() + " has reached its room capacity.");
        }
    }

    private long nbChambres(Bloc bloc) {
        return bloc.getChambres() == null ? 0 : bloc.getChambres().size();
    }
}
