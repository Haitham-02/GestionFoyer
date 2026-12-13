package tn.esprit.gestionfoyer.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.TypeChambre;

import java.util.Date;
import java.util.List;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    Chambre findByNumeroChambre(Long numeroChambre);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Chambre> findByBloc_IdBlocOrderByIdChambreAsc(Long idBloc);

    @Query("select c from Chambre c join c.bloc b join b.foyer f join f.universite u " +
            "where u.nomUniversite = :nomUniversite and c.typeC = :type " +
            "and not exists (select r.idReservation from Reservation r " +
            "where r.chambre = c and r.anneeUniversitaire = :anneeUniversitaire and r.estValide = true)")
    List<Chambre> findNonReservedByUniversityAndType(
            @Param("nomUniversite") String nomUniversite,
            @Param("type") TypeChambre type,
            @Param("anneeUniversitaire") Date anneeUniversitaire);
}
