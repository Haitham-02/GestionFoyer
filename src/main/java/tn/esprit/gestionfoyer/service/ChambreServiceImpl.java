package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.entity.Bloc;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.repository.BlocRepository;
import tn.esprit.gestionfoyer.repository.ChambreRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class ChambreServiceImpl implements IChambreService{

    ChambreRepository chambreRepository;
    BlocRepository blocRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long id) {
        return chambreRepository.findById(id).get();
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long id) {
        chambreRepository.deleteById(id);
    }

    @Override
    public Chambre modifyChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    @Transactional
    public Chambre affecterChambreABloc(Long chambreId, Long blocId) {
        Bloc bloc = blocRepository.findById(blocId).get();
        Chambre chambre = chambreRepository.findById(chambreId).get();
        if (chambre.getBloc() != null
                && Objects.equals(chambre.getBloc().getIdBloc(), bloc.getIdBloc())) {
            return chambre;
        }
        if (bloc.getCapaciteBloc() != null && nbChambres(bloc) >= bloc.getCapaciteBloc()) {
            throw new IllegalStateException("Bloc " + blocId + " has reached its room capacity.");
        }
        chambre.setBloc(bloc);
        if (bloc.getChambres() == null) {
            bloc.setChambres(new HashSet<>());
        }
        bloc.getChambres().add(chambre);
        return chambreRepository.save(chambre);
    }

    @Override
    public Chambre desaffecterChambreABloc(Long chambreId) {
        Chambre chambre = chambreRepository.findById(chambreId).orElse(null);
        if (chambre != null) {
            chambre.setBloc(null);
            return chambreRepository.save(chambre);
        }
        return null;
    }

    private long nbChambres(Bloc bloc) {
        return bloc.getChambres() == null ? 0 : bloc.getChambres().size();
    }
}
