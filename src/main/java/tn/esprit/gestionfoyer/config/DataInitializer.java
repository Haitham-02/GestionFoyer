package tn.esprit.gestionfoyer.config;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.gestionfoyer.entity.*;
import tn.esprit.gestionfoyer.repository.*;

import java.text.SimpleDateFormat;
import java.util.HashSet;

@Component
@AllArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    UniversiteRepository universiteRepository;
    FoyerRepository foyerRepository;
    BlocRepository blocRepository;
    ChambreRepository chambreRepository;
    EtudiantRepository etudiantRepository;
    ReservationRepository reservationRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (universiteRepository.count() > 0) {
            log.info("Database already contains data, skipping initialization.");
            return;
        }

        log.info("Initializing sample data for GestionFoyer...");

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // 1. Universites
        Universite esprit = new Universite();
        esprit.setNomUniversite("ESPRIT");
        esprit.setAdresse("Pole Technologique El Ghazela, Ariana");
        esprit = universiteRepository.save(esprit);

        Universite uTunis = new Universite();
        uTunis.setNomUniversite("Universite de Tunis El Manar");
        uTunis.setAdresse("Campus Universitaire Farhat Hached, El Manar, Tunis");
        uTunis = universiteRepository.save(uTunis);

        // 2. Foyers
        Foyer foyerEsprit = new Foyer();
        foyerEsprit.setNomFoyer("Foyer ESPRIT Ghazela");
        foyerEsprit.setCapaciteFoyer(300L);
        foyerEsprit.setUniversite(esprit);
        foyerEsprit = foyerRepository.save(foyerEsprit);
        esprit.setFoyer(foyerEsprit);

        Foyer foyerElManar = new Foyer();
        foyerElManar.setNomFoyer("Foyer Universitaire El Manar");
        foyerElManar.setCapaciteFoyer(500L);
        foyerElManar.setUniversite(uTunis);
        foyerElManar = foyerRepository.save(foyerElManar);
        uTunis.setFoyer(foyerElManar);

        // 3. Blocs
        Bloc blocA = new Bloc();
        blocA.setNomBloc("Bloc A");
        blocA.setCapaciteBloc(100L);
        blocA.setFoyer(foyerEsprit);
        blocA = blocRepository.save(blocA);

        Bloc blocB = new Bloc();
        blocB.setNomBloc("Bloc B");
        blocB.setCapaciteBloc(100L);
        blocB.setFoyer(foyerEsprit);
        blocB = blocRepository.save(blocB);

        Bloc blocC = new Bloc();
        blocC.setNomBloc("Bloc C");
        blocC.setCapaciteBloc(100L);
        blocC.setFoyer(foyerEsprit);
        blocC = blocRepository.save(blocC);

        // 4. Chambres
        Chambre ch101 = new Chambre();
        ch101.setNumeroChambre(101L);
        ch101.setTypeC(TypeChambre.SIMPLE);
        ch101.setBloc(blocA);
        chambreRepository.save(ch101);

        Chambre ch102 = new Chambre();
        ch102.setNumeroChambre(102L);
        ch102.setTypeC(TypeChambre.DOUBLE);
        ch102.setBloc(blocA);
        chambreRepository.save(ch102);

        Chambre ch103 = new Chambre();
        ch103.setNumeroChambre(103L);
        ch103.setTypeC(TypeChambre.TRIPLE);
        ch103.setBloc(blocA);
        chambreRepository.save(ch103);

        Chambre ch201 = new Chambre();
        ch201.setNumeroChambre(201L);
        ch201.setTypeC(TypeChambre.SIMPLE);
        ch201.setBloc(blocB);
        chambreRepository.save(ch201);

        Chambre ch202 = new Chambre();
        ch202.setNumeroChambre(202L);
        ch202.setTypeC(TypeChambre.DOUBLE);
        ch202.setBloc(blocB);
        chambreRepository.save(ch202);

        // 5. Etudiants
        Etudiant etudiant1 = new Etudiant();
        etudiant1.setNomEt("Ben Salah");
        etudiant1.setPrenomEt("Ahmed");
        etudiant1.setCin(12345678L);
        etudiant1.setEcole("ESPRIT");
        etudiant1.setDateNaissance(dateFormat.parse("2002-05-14"));
        etudiant1.setReservations(new HashSet<>());
        etudiant1 = etudiantRepository.save(etudiant1);

        Etudiant etudiant2 = new Etudiant();
        etudiant2.setNomEt("Trabelsi");
        etudiant2.setPrenomEt("Sarra");
        etudiant2.setCin(87654321L);
        etudiant2.setEcole("ESPRIT");
        etudiant2.setDateNaissance(dateFormat.parse("2001-11-20"));
        etudiant2.setReservations(new HashSet<>());
        etudiant2 = etudiantRepository.save(etudiant2);

        Etudiant etudiant3 = new Etudiant();
        etudiant3.setNomEt("Gharbi");
        etudiant3.setPrenomEt("Youssef");
        etudiant3.setCin(11223344L);
        etudiant3.setEcole("ENIT");
        etudiant3.setDateNaissance(dateFormat.parse("2003-02-10"));
        etudiant3.setReservations(new HashSet<>());
        etudiantRepository.save(etudiant3);

        // 6. Reservations
        Reservation res1 = new Reservation();
        res1.setNumReservation("101-Bloc A-2026");
        res1.setAnneeUniversitaire(dateFormat.parse("2026-09-01"));
        res1.setEstValide(true);
        res1.setChambre(ch101);
        res1.setEtudiants(new HashSet<>());
        res1 = reservationRepository.save(res1);

        etudiant1.getReservations().add(res1);
        res1.getEtudiants().add(etudiant1);
        etudiantRepository.save(etudiant1);
        reservationRepository.save(res1);

        Reservation res2 = new Reservation();
        res2.setNumReservation("102-Bloc A-2026");
        res2.setAnneeUniversitaire(dateFormat.parse("2026-09-01"));
        res2.setEstValide(true);
        res2.setChambre(ch102);
        res2.setEtudiants(new HashSet<>());
        res2 = reservationRepository.save(res2);

        etudiant2.getReservations().add(res2);
        res2.getEtudiants().add(etudiant2);
        etudiantRepository.save(etudiant2);
        reservationRepository.save(res2);

        log.info("Sample data initialized successfully!");
    }
}
