-- File: /var/home/yacine/Projects/Zed/ProjAppDist/coachhub/sql/schema.sql
-- MariaDB Schema for CoachHub Application
-- Database: coachhub, utf8mb4

CREATE DATABASE IF NOT EXISTS coachhub
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE coachhub;

DROP TABLE IF EXISTS messages;
DROP TABLE IF EXISTS meal_entries;
DROP TABLE IF EXISTS workout_sets;
DROP TABLE IF EXISTS coaching_links;
DROP TABLE IF EXISTS users;

-- -----------------------------------------------------
-- Table: users
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    role ENUM('COACH', 'TRAINEE') NOT NULL DEFAULT 'TRAINEE',
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    birth_date DATE,
    height_cm DECIMAL(5,2),
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table: coaching_links
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS coaching_links (
    id INT AUTO_INCREMENT PRIMARY KEY,
    coach_id INT NOT NULL,
    trainee_id INT NOT NULL,
    status ENUM('PENDING', 'ACTIVE', 'ENDED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (coach_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (trainee_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY unique_link (coach_id, trainee_id),
    INDEX idx_links_coach (coach_id),
    INDEX idx_links_trainee (trainee_id),
    INDEX idx_links_status (status),
    CONSTRAINT chk_no_self_link CHECK (coach_id <> trainee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table: workout_sets
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS workout_sets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    trainee_id INT NOT NULL,
    performed_on DATE NOT NULL,
    exercise_name VARCHAR(100) NOT NULL,
    weight_kg DECIMAL(5,2) NOT NULL,
    reps INT NOT NULL,
    rir TINYINT DEFAULT NULL CHECK (rir BETWEEN 0 AND 5),
    unilateral BOOLEAN DEFAULT FALSE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trainee_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sets_trainee (trainee_id),
    INDEX idx_sets_exercise (exercise_name),
    INDEX idx_sets_performed (performed_on)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table: meal_entries
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS meal_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    trainee_id INT NOT NULL,
    eaten_at DATETIME NOT NULL,
    meal_type ENUM('BREAKFAST', 'LUNCH', 'DINNER', 'SNACK') NOT NULL,
    description VARCHAR(255),
    calories INT DEFAULT 0,
    protein_g DECIMAL(5,2) DEFAULT 0,
    carbs_g DECIMAL(5,2) DEFAULT 0,
    fat_g DECIMAL(5,2) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (trainee_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_meals_trainee (trainee_id),
    INDEX idx_meals_type (meal_type),
    INDEX idx_meals_eaten (eaten_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Table: messages
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    link_id INT NOT NULL,
    sender_id INT NOT NULL,
    body TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (link_id) REFERENCES coaching_links(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_link (link_id),
    INDEX idx_messages_sender (sender_id),
    INDEX idx_messages_read (read_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- -----------------------------------------------------
-- Indexes and Constraints
-- -----------------------------------------------------
-- Ensure coach_id != trainee_id in coaching_links
-- ALTER TABLE coaching_links ADD CONSTRAINT chk_no_self_link CHECK (coach_id != trainee_id);

-- Comment: Schema supports all domain entities for CoachHub project
-- See AGENTS.md for full requirements and constraints