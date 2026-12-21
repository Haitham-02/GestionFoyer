package tn.esprit.gestionfoyer.service;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.gestionfoyer.dto.ReservationResponseDto;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.TypeChambre;
import tn.esprit.gestionfoyer.mapper.ReservationMapper;
import tn.esprit.gestionfoyer.repository.ChambreRepository;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;
import tn.esprit.gestionfoyer.repository.ReservationRepository;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    ReservationRepository reservationRepository;
    EtudiantRepository etudiantRepository;
    ChambreRepository chambreRepository;
    ReservationMapper reservationMapper;

    @Override
    public List<ReservationResponseDto> retrieveAllReservations() {
        return reservationRepository.findAll().stream()
                .map(reservationMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<ReservationResponseDto> retrieveReservationsByStudentCin(Long cinEtudiant) {
        return reservationRepository.findDistinctByEtudiants_Cin(cinEtudiant).stream()
                .map(reservationMapper::toResponseDto)
                .toList();
    }

    @Override
    public Reservation retrieveReservation(String id) {
        return reservationRepository.findById(id).get();
    }

    @Override
    public Reservation addReservation(Reservation c) {
        return reservationRepository.save(c);
    }

    @Override
    public void removeReservation(String id) {
        reservationRepository.deleteById(id);
    }

    @Override
    public Reservation modifyReservation(Reservation c) {
        return reservationRepository.save(c);
    }

    @Override
    public Reservation affecterEtudiantAReservation(String reservationId, Long etudiantId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            etudiant = etudiantRepository.findByCin(etudiantId);
        }
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        if (reservation != null && etudiant != null) {
            if (reservation.getEtudiants() == null) {
                reservation.setEtudiants(new HashSet<>());
            }
            reservation.getEtudiants().add(etudiant);
            if (etudiant.getReservations() == null) {
                etudiant.setReservations(new HashSet<>());
            }
            etudiant.getReservations().add(reservation);
            etudiantRepository.save(etudiant);
            return reservationRepository.save(reservation);
        }
        return reservation;
    }

    @Override
    @Transactional
    public Reservation affecterReservationAChambre(String reservationId, Long chambreId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        Chambre chambre = chambreRepository.findById(chambreId).orElse(null);
        if (reservation != null && chambre != null) {
            if (reservation.getChambre() != null
                    && Objects.equals(reservation.getChambre().getIdChambre(), chambre.getIdChambre())) {
                return reservation;
            }
            if (nbReservations(chambre, reservation.getAnneeUniversitaire()) >= chambre.getTypeC().getCapacite()) {
                throw new IllegalStateException("Chambre " + chambreId + " has reached its reservation capacity.");
            }
            reservation.setChambre(chambre);
            return reservationRepository.save(reservation);
        }
        return reservation;
    }

    @Override
    public Reservation desaffecterEtudiantDeReservation(String reservationId, Long etudiantId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        Etudiant etudiant = etudiantRepository.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            etudiant = etudiantRepository.findByCin(etudiantId);
        }
        if (reservation != null && etudiant != null) {
            if (reservation.getEtudiants() != null) {
                reservation.getEtudiants().remove(etudiant);
            }
            if (etudiant.getReservations() != null) {
                etudiant.getReservations().remove(reservation);
            }
            etudiantRepository.save(etudiant);
            return reservationRepository.save(reservation);
        }
        return reservation;
    }

    @Override
    public Reservation desaffecterReservationDeChambre(String reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        if (reservation != null) {
            reservation.setChambre(null);
            return reservationRepository.save(reservation);
        }
        return null;
    }

    @Override
    @Transactional
    public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Aucun étudiant trouvé pour le CIN " + cinEtudiant);
        }

        LocalDate dateDebutAnnee = anneeUniversitaireActuelle();
        Date anneeUniversitaire = Date.from(
                dateDebutAnnee.atStartOfDay(ZoneId.systemDefault()).toInstant());
        List<Chambre> chambres = chambreRepository.findByBloc_IdBlocOrderByIdChambreAsc(idBloc);
        Chambre chambreDisponible = chambres.stream()
                .filter(chambre -> chambre.getTypeC() != null
                        && reservationRepository.countByChambre_IdChambreAndAnneeUniversitaireAndEstValideTrue(
                        chambre.getIdChambre(), anneeUniversitaire) < chambre.getTypeC().getCapacite())
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "Aucune chambre disponible dans le bloc " + idBloc));

        Reservation reservation = new Reservation();
        reservation.setNumReservation(chambreDisponible.getNumeroChambre() + "-"
                + chambreDisponible.getBloc().getNomBloc() + "-"
                + dateDebutAnnee.getYear());
        reservation.setAnneeUniversitaire(anneeUniversitaire);
        reservation.setEstValide(true);
        reservation.setChambre(chambreDisponible);
        reservation.setEtudiants(new HashSet<>(Set.of(etudiant)));

        if (etudiant.getReservations() == null) {
            etudiant.setReservations(new HashSet<>());
        }
        etudiant.getReservations().add(reservation);
        reservation = reservationRepository.save(reservation);
        etudiantRepository.save(etudiant);
        return reservation;
    }

    @Override
    @Transactional
    public Reservation annulerReservation(Long cinEtudiant) {
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Aucun étudiant trouvé pour le CIN " + cinEtudiant);
        }

        Reservation reservation = reservationRepository
                .findByEtudiants_CinAndEstValideTrueOrderByAnneeUniversitaireDesc(cinEtudiant)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aucune réservation valide trouvée pour le CIN " + cinEtudiant));

        reservation.setEstValide(false);
        reservation.setChambre(null);
        if (reservation.getEtudiants() != null) {
            reservation.getEtudiants().remove(etudiant);
        }
        if (etudiant.getReservations() != null) {
            etudiant.getReservations().remove(reservation);
        }
        etudiantRepository.save(etudiant);
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite) {
        return reservationRepository.findByAcademicYearAndUniversity(anneeUniversite, nomUniversite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type) {
        return chambreRepository.findNonReservedByUniversityAndType(
                nomUniversite, type, Date.from(anneeUniversitaireActuelle()
                        .atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    private LocalDate anneeUniversitaireActuelle() {
        LocalDate today = LocalDate.now();
        int academicYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return LocalDate.of(academicYear, 9, 1);
    }

    private long nbReservations(Chambre chambre, Date anneeUniversitaire) {
        if (chambre.getReservations() == null) {
            return 0;
        }
        return chambre.getReservations().stream()
                .filter(r -> r.isEstValide()
                        && Objects.equals(anneeUniversitaire, r.getAnneeUniversitaire()))
                .count();
    }
}