package tn.esprit.gestionfoyer.service;

import tn.esprit.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprit.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprit.gestionfoyer.entity.Etudiant;

import java.util.List;

public interface IEtudiantService {

    public List<Etudiant> retrieveAllEtudiants();
    public EtudiantResponseDto retrieveEtudiant(Long id);
    public EtudiantResponseDto addEtudiant(EtudiantRequestDto dto);
    public void removeEtudiant(Long id);
    public Etudiant modifyEtudiant(Etudiant c);

    public Etudiant affecterEtudiantAReservation(Long etudiantId, String reservationId);
    public Etudiant desaffecterEtudiantDeReservation(Long etudiantId, String reservationId);

}
