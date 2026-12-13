-- SQL script to insert sample data into gestionfoyer database

USE gestionfoyer;

-- 1. Universites
INSERT INTO universite (id_universite, nom_universite, adresse) VALUES
(1, 'ESPRIT', 'Pole Technologique El Ghazela, Ariana'),
(2, 'Universite de Tunis El Manar', 'Campus Universitaire Farhat Hached, El Manar, Tunis');

-- 2. Foyers
INSERT INTO foyer (id_foyer, nom_foyer, capacite_foyer, universite_id_universite) VALUES
(1, 'Foyer ESPRIT Ghazela', 300, 1),
(2, 'Foyer Universitaire El Manar', 500, 2);

-- 3. Blocs
INSERT INTO bloc (id_bloc, nom_bloc, capacite_bloc, foyer_id_foyer) VALUES
(1, 'Bloc A', 100, 1),
(2, 'Bloc B', 100, 1),
(3, 'Bloc C', 100, 1);

-- 4. Chambres
INSERT INTO chambre (id_chambre, numero_chambre, typec, bloc_id_bloc) VALUES
(1, 101, 'SIMPLE', 1),
(2, 102, 'DOUBLE', 1),
(3, 103, 'TRIPLE', 1),
(4, 201, 'SIMPLE', 2),
(5, 202, 'DOUBLE', 2);

-- 5. Etudiants
INSERT INTO etudiant (id_etudiant, nom_et, prenom_et, cin, ecole, date_naissance) VALUES
(1, 'Ben Salah', 'Ahmed', 12345678, 'ESPRIT', '2002-05-14'),
(2, 'Trabelsi', 'Sarra', 87654321, 'ESPRIT', '2001-11-20'),
(3, 'Gharbi', 'Youssef', 11223344, 'ENIT', '2003-02-10');

-- 6. Reservations
INSERT INTO reservation (id_reservation, annee_universitaire, est_valide, chambre_id_chambre) VALUES
('res-0001-2026', '2026-09-01', true, 1),
('res-0002-2026', '2026-09-01', true, 2);

-- 7. Etudiant - Reservation ManyToMany join table
INSERT INTO etudiant_reservations (etudiant_id_etudiant, reservations_id_reservation) VALUES
(1, 'res-0001-2026'),
(2, 'res-0002-2026');
