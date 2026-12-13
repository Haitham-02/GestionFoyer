package tn.esprit.gestionfoyer.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Chambre;
import tn.esprit.gestionfoyer.entity.Reservation;
import tn.esprit.gestionfoyer.entity.Etudiant;
import tn.esprit.gestionfoyer.mapper.EtudiantMapper;
import tn.esprit.gestionfoyer.repository.ReservationRepository;
import tn.esprit.gestionfoyer.repository.EtudiantRepository;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class EtudiantServiceImpl implements IEtudiantService{

    EtudiantRepository etudiantRepository;
    ReservationRepository reservationRepository;

    @Autowired
    private EtudiantMapper etudiantMapper;

    @Override
    public List<Etudiant> retrieveAllEtudiants() {
        return etudiantRepository.findAll();
    }

    @Override
    public EtudiantResponseDto retrieveEtudiant(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Etudiant introuvable : " + id)
        );
        return etudiantMapper.toResponseDto(etudiant);
    }

    @Override
    public EtudiantResponseDto addEtudiant(EtudiantRequestDto dto) {
        Etudiant etudiant = etudiantMapper.toEntity(dto);

        Etudiant saved = etudiantRepository.save(etudiant);
        return etudiantMapper.toResponseDto(saved);
    }

    @Override
    public void removeEtudiant(Long id) {
        etudiantRepository.deleteById(id);
    }

    @Override
    public Etudiant modifyEtudiant(Etudiant c) {
        return etudiantRepository.save(c);
    }

    @Override
    @Transactional
    public Etudiant affecterEtudiantAReservation(Long etudiantId, String reservationId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            etudiant = etudiantRepository.findByCin(etudiantId);
        }
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        if (etudiant != null && reservation != null) {
            boolean dejaAffecte = reservation.getEtudiants() != null
                    && reservation.getEtudiants().contains(etudiant);
            Chambre chambre = reservation.getChambre();
            if (!dejaAffecte && chambre != null
                    && nbEtudiants(chambre, reservation.getAnneeUniversitaire()) >= chambre.getTypeC().getCapacite()) {
                throw new IllegalStateException("Chambre " + chambre.getIdChambre()
                        + " has reached its student capacity for this academic year.");
            }
            if (etudiant.getReservations() == null) {
                etudiant.setReservations(new HashSet<>());
            }
            etudiant.getReservations().add(reservation);
            if (reservation.getEtudiants() == null) {
                reservation.setEtudiants(new HashSet<>());
            }
            reservation.getEtudiants().add(etudiant);
            reservationRepository.save(reservation);
            return etudiantRepository.save(etudiant);
        }
        return etudiant;
    }

    @Override
    public Etudiant desaffecterEtudiantDeReservation(Long etudiantId, String reservationId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId).orElse(null);
        if (etudiant == null) {
            etudiant = etudiantRepository.findByCin(etudiantId);
        }
        Reservation reservation = reservationRepository.findById(reservationId).orElse(null);
        if (etudiant != null && reservation != null) {
            if (etudiant.getReservations() != null) {
                etudiant.getReservations().remove(reservation);
            }
            if (reservation.getEtudiants() != null) {
                reservation.getEtudiants().remove(etudiant);
            }
            reservationRepository.save(reservation);
            return etudiantRepository.save(etudiant);
        }
        return etudiant;
    }

    private long nbEtudiants(Chambre chambre, Date anneeUniversitaire) {
        if (chambre.getReservations() == null) {
            return 0;
        }
        return chambre.getReservations().stream()
                .filter(reservation -> Objects.equals(anneeUniversitaire, reservation.getAnneeUniversitaire()))
                .mapToLong(reservation -> reservation.getEtudiants() == null
                        ? 0
                        : reservation.getEtudiants().size())
                .sum();
    }

}
