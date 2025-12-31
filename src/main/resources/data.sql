-- 1. UTILISATEURS (Table: users) - Passwords hashés (Password123)
INSERT INTO users (nom, prenom, email, password, role, date_inscription, actif, telephone) VALUES
('Admin', 'Super', 'admin@event.ma', '$2a$12$fTfyj.aA3ICL0dWHJESNve3axVUvL1tpUDQyCt7y/cqLUMLFmsNZS', 'ADMIN', CURRENT_TIMESTAMP, true, '0611223344'),
('Event', 'Pro', 'organizer1@event.ma', '$2a$12$fTfyj.aA3ICL0dWHJESNve3axVUvL1tpUDQyCt7y/cqLUMLFmsNZS', 'ORGANIZER', CURRENT_TIMESTAMP, true, '0622334455'),
('Atlas', 'Spectacles', 'organizer2@event.ma', '$2a$12$fTfyj.aA3ICL0dWHJESNve3axVUvL1tpUDQyCt7y/cqLUMLFmsNZS', 'ORGANIZER', CURRENT_TIMESTAMP, true, '0633445566'),
('Alami', 'Ahmed', 'client1@event.ma', '$2a$12$fTfyj.aA3ICL0dWHJESNve3axVUvL1tpUDQyCt7y/cqLUMLFmsNZS', 'CLIENT', CURRENT_TIMESTAMP, true, '0644556677'),
('Moussaoui', 'Sara', 'client2@event.ma', '$2a$12$fTfyj.aA3ICL0dWHJESNve3axVUvL1tpUDQyCt7y/cqLUMLFmsNZS', 'CLIENT', CURRENT_TIMESTAMP, true, '0655667788');

-- 2. ÉVÉNEMENTS (Table: event_entity) - LIENS TESTÉS ET VALIDES
INSERT INTO event_entity (titre, description, categorie, date_debut, date_fin, lieu, ville, capacite_max, prix_unitaire, statut, organisateur_id, date_creation, imageurl) VALUES
-- CONCERTS
('Gnaoua Festival', 'Le meilleur du Gnaoua', 'CONCERT', '2026-06-15 20:00:00', '2026-06-15 23:30:00', 'Place El Mechouar', 'Casablanca', 500, 250.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?q=80&w=800'),
('Jazz Stars', 'Soirée Jazz détente', 'CONCERT', '2026-07-20 21:00:00', '2026-07-20 23:00:00', 'Théâtre National', 'Rabat', 200, 150.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?q=80&w=800'),
('Rap Night', 'Concert Rap local', 'CONCERT', '2026-05-10 19:00:00', '2026-05-10 22:00:00', 'Zone Franche', 'Tanger', 1000, 100.0, 'BROUILLON', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1493225255756-d9584f8606e9?q=80&w=800'),

-- THEATRE (Images 4, 5, 6 vérifiées)
('Hdidane Live', 'Comédie familiale', 'THEATRE', '2026-04-12 18:30:00', '2026-04-12 20:30:00', 'Cinéma Rex', 'Fès', 300, 80.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1503095396549-80705a68390d?q=80&w=800'),
('Molière Arabe', 'Classique revisité', 'THEATRE', '2026-04-15 20:00:00', '2026-04-15 22:00:00', 'Studio des Arts', 'Casablanca', 150, 120.0, 'PUBLIE', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1507676184212-d03ab07a01bf?q=80&w=800'),
('Impro Show', 'Spectacle interactif', 'THEATRE', '2026-08-01 19:00:00', '2026-08-01 21:00:00', 'Palais Bahia', 'Marrakech', 100, 50.0, 'ANNULE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1514525253361-b83f859b73c0?q=80&w=800'),

-- CONFERENCE (Images 7, 8, 9 vérifiées)
('Devoxx Morocco', 'Conférence Tech internationale', 'CONFERENCE', '2026-11-12 09:00:00', '2026-11-14 18:00:00', 'Hôtel Hyatt', 'Agadir', 1000, 500.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1540575861501-7ad0582373f2?q=80&w=800'),
('Startup Day', 'Pitch et coaching', 'CONFERENCE', '2026-03-20 09:00:00', '2026-03-20 17:00:00', 'Technopark', 'Tanger', 50, 200.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1475721027187-402ad2989a3b?q=80&w=800'),
('Web Summit Casa', 'L''avenir du digital', 'CONFERENCE', '2026-09-10 10:00:00', '2026-09-10 16:00:00', 'Sofitel', 'Casablanca', 300, 0.0, 'BROUILLON', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1515187029135-18ee286d815b?q=80&w=800'),

-- SPORT (Images 10, 11, 12 vérifiées)
('Marathon Casa', 'Course 10km et 21km', 'SPORT', '2026-10-05 08:00:00', '2026-10-05 14:00:00', 'Corniche', 'Casablanca', 5000, 100.0, 'PUBLIE', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1452626038306-9aae5e071dd3?q=80&w=800'),
('Open Tennis', 'Tournoi Junior', 'SPORT', '2026-05-22 10:00:00', '2026-05-22 18:00:00', 'Club RTC', 'Rabat', 400, 50.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1595435064212-36263f689945?q=80&w=800'),
('Derby RCA/WAC', 'Match historique', 'SPORT', '2025-12-30 16:00:00', '2025-12-30 18:00:00', 'Stade Mohamed V', 'Casablanca', 40000, 50.0, 'TERMINE', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=800'),

-- AUTRE (Images 13, 14, 15 vérifiées)
('Salon de l''Auto', 'Exposition véhicules', 'AUTRE', '2026-06-01 10:00:00', '2026-06-10 20:00:00', 'Foire Internationale', 'Casablanca', 10000, 30.0, 'PUBLIE', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?q=80&w=800'),
('Festival Cinéma', 'Cinéma international', 'AUTRE', '2025-12-05 18:00:00', '2025-12-12 23:00:00', 'Palais des Congrès', 'Marrakech', 2000, 150.0, 'PUBLIE', 3, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1485846234645-a62644f84728?q=80&w=800'),
('Atelier Cuisine', 'Cuisine marocaine', 'AUTRE', '2026-04-20 14:00:00', '2026-04-20 17:00:00', 'Villa des Arts', 'Rabat', 15, 450.0, 'PUBLIE', 2, CURRENT_TIMESTAMP, 'https://images.unsplash.com/photo-1556910103-1c02745aae4d?q=80&w=800');

-- 3. RÉSERVATIONS (Table: reservation_entity)
INSERT INTO reservation_entity (user_id, event_id, nombre_places, montant_total, date_reservation, statut, code_reservation) VALUES
(4, 1, 2, 500.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-A1B2C'),
(5, 1, 4, 1000.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-D3E4F'),
(4, 2, 1, 150.0, CURRENT_TIMESTAMP, 'EN_ATTENTE', 'EVT-G5H6I'),
(5, 7, 2, 1000.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-J7K8L'),
(4, 4, 3, 240.0, CURRENT_TIMESTAMP, 'ANNULEE', 'EVT-M9N0P'),
(4, 10, 1, 100.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-Q1R2S'),
(5, 11, 2, 100.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-T3U4V'),
(4, 13, 10, 300.0, CURRENT_TIMESTAMP, 'EN_ATTENTE', 'EVT-W5X6Y'),
(5, 14, 2, 300.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-Z7A8B'),
(4, 1, 1, 250.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-C9D0E'),
(5, 2, 3, 450.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-F1G2H'),
(4, 5, 2, 240.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-I3J4K'),
(5, 7, 1, 500.0, CURRENT_TIMESTAMP, 'EN_ATTENTE', 'EVT-L5M6N'),
(4, 8, 4, 800.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-O7P8Q'),
(5, 10, 2, 200.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-R9S0T'),
(4, 11, 1, 50.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-U1V2W'),
(5, 13, 5, 150.0, CURRENT_TIMESTAMP, 'ANNULEE', 'EVT-X3Y4Z'),
(4, 14, 2, 300.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-A5B6C'),
(5, 1, 1, 250.0, CURRENT_TIMESTAMP, 'CONFIRMEE', 'EVT-D7E8F'),
(4, 4, 2, 160.0, CURRENT_TIMESTAMP, 'EN_ATTENTE', 'EVT-G9H0I');