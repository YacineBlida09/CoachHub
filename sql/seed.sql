USE coachhub;
-- File: /var/home/yacine/Projects/Zed/ProjAppDist/coachhub/sql/seed.sql
-- Seed data for CoachHub application
-- 1 coach and 2 trainees with about a week of sets and meals

-- Insert users (password_hash = bcrypt hash of "password123" for demo)
INSERT INTO users (role, first_name, last_name, email, phone, birth_date, height_cm, password_hash, is_active) VALUES
('COACH', 'Jean', 'Dupont', 'coach@coachhub.fr', '0123456789', '1980-05-15', 180.5, '$2a$10$Ot3VA7YurDX2HEIVkE2OUOBYtTeUMYrNXGGwWHy1KKH9fbSaV.dNW', TRUE),
('TRAINEE', 'Marie', 'Martin', 'marie@coachhub.fr', '0987654321', '1995-03-20', 165.0, '$2a$10$Ot3VA7YurDX2HEIVkE2OUOBYtTeUMYrNXGGwWHy1KKH9fbSaV.dNW', TRUE),
('TRAINEE', 'Pierre', 'Durand', 'pierre@coachhub.fr', '0555123456', '1992-08-10', 178.0, '$2a$10$Ot3VA7YurDX2HEIVkE2OUOBYtTeUMYrNXGGwWHy1KKH9fbSaV.dNW', TRUE);

-- Insert coaching links
-- Marie is linked to Jean (ACTIVE)
-- Pierre has a PENDING link with Jean
INSERT INTO coaching_links (coach_id, trainee_id, status) VALUES
(1, 2, 'ACTIVE'),   -- Jean -> Marie (ACTIVE)
(1, 3, 'PENDING');  -- Jean -> Pierre (PENDING)

-- Insert workout sets (about a week of data)
INSERT INTO workout_sets (trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes) VALUES
-- Marie''s sets (last 7 days)
(2, CURDATE() - INTERVAL 6 DAY, 'Squat', 60.0, 8, 2, FALSE, 'Good form'),
(2, CURDATE() - INTERVAL 5 DAY, 'Squat', 62.5, 8, 2, FALSE, 'Added 2.5kg'),
(2, CURDATE() - INTERVAL 4 DAY, 'Bench Press', 50.0, 10, 3, FALSE, 'Feeling strong'),
(2, CURDATE() - INTERVAL 3 DAY, 'Deadlift', 70.0, 5, 1, FALSE, 'Heavy day'),
(2, CURDATE() - INTERVAL 2 DAY, 'Squat', 65.0, 6, 2, FALSE, 'Progressing well'),
(2, CURDATE() - INTERVAL 1 DAY, 'Overhead Press', 35.0, 8, 3, FALSE, 'Feeling good'),
(2, CURDATE(), 'Squat', 67.5, 5, 1, FALSE, 'Last set of the week'),

-- Pierre''s sets (a few sets)
(3, CURDATE() - INTERVAL 5 DAY, 'Squat', 55.0, 10, 3, FALSE, 'Starting out'),
(3, CURDATE() - INTERVAL 2 DAY, 'Bench Press', 40.0, 12, 4, FALSE, 'Light workout');

-- Insert meal entries (about a week of data)
INSERT INTO meal_entries (trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes) VALUES
-- Marie''s meals
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '18:00:00'), 'LUNCH', 'Poulet riz légumes', 550, 45.0, 60.0, 15.0, 'Repas équilibré'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '08:00:00'), 'BREAKFAST', 'Pain complet oeufs', 400, 20.0, 40.0, 15.0, 'Petit déjeuner'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '12:00:00'), 'LUNCH', 'Pâtes bœuf', 700, 40.0, 80.0, 20.0, 'Repas copieux'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '20:00:00'), 'DINNER', 'Saumon quinoa', 600, 45.0, 50.0, 20.0, 'Saumon sauvage'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '09:00:00'), 'BREAKFAST', 'Smoothie', 350, 25.0, 50.0, 8.0, 'Banane épinards'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '13:00:00'), 'LUNCH', 'Tacos', 800, 35.0, 85.0, 30.0, 'Sortie entre amis'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '20:00:00'), 'DINNER', 'Salade protéinée', 450, 30.0, 30.0, 15.0, 'Sans dressing'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:00:00'), 'LUNCH', 'Riz poulet', 600, 50.0, 70.0, 18.0, 'Repas du dimanche'),
(2, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:00:00'), 'BREAKFAST', 'Yaourt muesli', 300, 15.0, 45.0, 5.0, 'Petit déjeuner rapide'),
(2, TIMESTAMP(CURDATE(), '18:00:00'), 'DINNER', 'Steak frites', 900, 55.0, 80.0, 40.0, 'Repas du soir'),

-- Pierre''s meals
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '13:00:00'), 'LUNCH', 'Sandwich jambon', 650, 30.0, 70.0, 20.0, 'Déjeuner rapide'),
(3, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '19:00:00'), 'DINNER', 'Pâtes sauce tomate', 550, 25.0, 80.0, 12.0, 'Simple et rapide');

-- Insert messages (between coach Jean and trainee Marie)
INSERT INTO messages (link_id, sender_id, body, sent_at, read_at) VALUES
(1, 1, 'Bonjour Marie ! Comment se passent tes entraînements cette semaine ?', NOW(), NULL),
(1, 2, 'Bonjour Monsieur Dupont, tout va bien, j''ai progressé sur le squat !', DATE_SUB(NOW(), INTERVAL 1 DAY), NULL),
(1, 1, 'C''est super ! Continue comme ça. N''hésite pas à augmenter les poids si tu te sens à l''aise.', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());