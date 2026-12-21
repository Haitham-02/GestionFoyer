package tn.esprit.gestionfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.gestionfoyer.entity.Reservation;

import java.util.Date;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    long countByChambre_IdChambreAndAnneeUniversitaireAndEstValideTrue(
            Long idChambre, Date anneeUniversitaire);

    List<Reservation> findDistinctByEtudiants_Cin(Long cin);

    List<Reservation> findByEtudiants_CinAndEstValideTrueOrderByAnneeUniversitaireDesc(Long cin);

    @Query("select r from Reservation r join r.chambre c join c.bloc b join b.foyer f join f.universite u " +
            "where r.anneeUniversitaire = :anneeUniversitaire and u.nomUniversite = :nomUniversite " +
            "and r.estValide = true")
    List<Reservation> findByAcademicYearAndUniversity(
            @Param("anneeUniversitaire") Date anneeUniversitaire,
            @Param("nomUniversite") String nomUniversite);
}
