-- ═══════════════════════════════════════════════════════════════
--  Script d'initialisation — Gestion Sécurité Sociale
--  PostgreSQL — ENSPY 3GI 2026
--  Usage : psql -U postgres -d securite_sociale -f init.sql
-- ═══════════════════════════════════════════════════════════════

-- Créer la base si elle n'existe pas (exécuter en dehors de la DB)
-- CREATE DATABASE securite_sociale;

-- ── Tables ──────────────────────────────────────────────────────

-- Agents de sécurité sociale
CREATE TABLE IF NOT EXISTS agents_ss (
    id           SERIAL PRIMARY KEY,
    login        VARCHAR(50)  UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,          -- BCrypt hash
    created_at   TIMESTAMP DEFAULT NOW()
);

-- Médecins (généralistes et spécialistes)
CREATE TABLE IF NOT EXISTS medecins (
    num_medecin    SERIAL PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    email          VARCHAR(150),
    date_naissance DATE,
    sexe           VARCHAR(10),
    login          VARCHAR(50)  UNIQUE NOT NULL,
    mot_de_passe   VARCHAR(255) NOT NULL,         -- BCrypt hash
    type_medecin   VARCHAR(20)  CHECK (type_medecin IN ('GENERALISTE','SPECIALISTE')),
    type_formation VARCHAR(100),                  -- Généraliste uniquement
    nom_specialite VARCHAR(100),                  -- Spécialiste uniquement
    actif          BOOLEAN DEFAULT TRUE,
    created_at     TIMESTAMP DEFAULT NOW()
);

-- Assurés
CREATE TABLE IF NOT EXISTS assures (
    num_assure            SERIAL PRIMARY KEY,
    nom                   VARCHAR(100) NOT NULL,
    prenom                VARCHAR(100) NOT NULL,
    email                 VARCHAR(150),
    date_naissance        DATE,
    sexe                  VARCHAR(10),
    num_compte_bancaire   VARCHAR(50),
    num_medecin_traitant  INT REFERENCES medecins(num_medecin) ON DELETE SET NULL,
    created_at            TIMESTAMP DEFAULT NOW()
);

-- Consultations
CREATE TABLE IF NOT EXISTS consultations (
    num_consultation SERIAL PRIMARY KEY,
    date_consult     DATE NOT NULL DEFAULT CURRENT_DATE,
    motif            TEXT,
    diagnostic       TEXT,
    num_medecin      INT NOT NULL REFERENCES medecins(num_medecin),
    num_assure       INT NOT NULL REFERENCES assures(num_assure),
    created_at       TIMESTAMP DEFAULT NOW()
);

-- Feuilles de maladie
CREATE TABLE IF NOT EXISTS feuilles_maladie (
    num_feuille      SERIAL PRIMARY KEY,
    date_emission    DATE NOT NULL DEFAULT CURRENT_DATE,
    statut           VARCHAR(20) DEFAULT 'EN_ATTENTE'
                     CHECK (statut IN ('EN_ATTENTE','VALIDEE','REJETEE')),
    num_consultation INT NOT NULL REFERENCES consultations(num_consultation),
    created_at       TIMESTAMP DEFAULT NOW()
);

-- Prescriptions (médicaments ou consultation spécialiste)
CREATE TABLE IF NOT EXISTS prescriptions (
    num_prescription  SERIAL PRIMARY KEY,
    date_prescription DATE NOT NULL DEFAULT CURRENT_DATE,
    type              VARCHAR(30) NOT NULL
                      CHECK (type IN ('MEDICAMENT','CONSULTATION_SPECIALISTE')),
    contenu           TEXT,
    num_consultation  INT NOT NULL REFERENCES consultations(num_consultation),
    -- Prescription médicament
    code_medicament   VARCHAR(50),
    nom_medicament    VARCHAR(100),
    posologie         VARCHAR(200),
    -- Prescription consultation spécialiste
    type_examen       VARCHAR(100),
    motif_medical     TEXT,
    num_specialiste   INT REFERENCES medecins(num_medecin),
    created_at        TIMESTAMP DEFAULT NOW()
);

-- Remboursements
CREATE TABLE IF NOT EXISTS remboursements (
    num_remboursement SERIAL PRIMARY KEY,
    nature            VARCHAR(100),
    taux              NUMERIC(5,2)  NOT NULL,
    montant           NUMERIC(10,2) NOT NULL,
    mode_reglement    VARCHAR(20)
                      CHECK (mode_reglement IN ('VIREMENT','CASH')),
    statut            VARCHAR(20) DEFAULT 'EN_ATTENTE'
                      CHECK (statut IN ('EN_ATTENTE','EFFECTUE')),
    num_feuille       INT NOT NULL REFERENCES feuilles_maladie(num_feuille),
    created_at        TIMESTAMP DEFAULT NOW()
);

-- Journal d'audit — Traçabilité complète
CREATE TABLE IF NOT EXISTS logs (
    id          SERIAL PRIMARY KEY,
    utilisateur VARCHAR(100),
    action      VARCHAR(100),    -- ex: LOGIN_SUCCESS, CREATE_ASSURE, etc.
    details     TEXT,
    created_at  TIMESTAMP DEFAULT NOW()
);

-- ── Index de performance ─────────────────────────────────────────
CREATE INDEX IF NOT EXISTS idx_assures_nom         ON assures(nom, prenom);
CREATE INDEX IF NOT EXISTS idx_medecins_login      ON medecins(login);
CREATE INDEX IF NOT EXISTS idx_consultations_date  ON consultations(date_consult);
CREATE INDEX IF NOT EXISTS idx_remboursements_stat ON remboursements(statut);
CREATE INDEX IF NOT EXISTS idx_logs_created_at     ON logs(created_at);
CREATE INDEX IF NOT EXISTS idx_feuilles_statut     ON feuilles_maladie(statut);

-- ═══════════════════════════════════════════════════════════════
--  DONNÉES DE DÉMONSTRATION
-- ═══════════════════════════════════════════════════════════════

-- Agent SS admin (password: Admin@2026)
-- Hash BCrypt de 'Admin@2026'
INSERT INTO agents_ss (login, mot_de_passe) VALUES
    ('admin', '$2a$12$8UOaCOgb7sBLwHgRwhkk6.xqSm4I1/mgXPBDXwxf5mm7wEuWGGvsm')
ON CONFLICT (login) DO NOTHING;

-- Médecins généralistes (password: Medecin@2026)
-- Hash BCrypt de 'Medecin@2026'
INSERT INTO medecins (nom, prenom, email, date_naissance, sexe, login, mot_de_passe, type_medecin, type_formation, actif) VALUES
    ('MVONDO', 'Jean-Pierre', 'jp.mvondo@oss.cm', '1975-03-15', 'M', 'jmvondo',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'GENERALISTE', 'Médecine Générale', TRUE),
    ('BIYONG', 'Marie-Claire', 'mc.biyong@oss.cm', '1980-07-22', 'F', 'mbiyong',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'GENERALISTE', 'Médecine Familiale', TRUE),
    ('NKOA', 'Samuel', 's.nkoa@oss.cm', '1968-11-10', 'M', 'snkoa',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'GENERALISTE', 'Médecine Générale', TRUE)
ON CONFLICT (login) DO NOTHING;

-- Médecins spécialistes (password: Medecin@2026)
INSERT INTO medecins (nom, prenom, email, date_naissance, sexe, login, mot_de_passe, type_medecin, nom_specialite, actif) VALUES
    ('ABENA', 'Hélène', 'h.abena@oss.cm', '1972-05-08', 'F', 'habena',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'SPECIALISTE', 'Cardiologie', TRUE),
    ('ONANA', 'Paul', 'p.onana@oss.cm', '1965-09-30', 'M', 'ponana',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'SPECIALISTE', 'Radiologie', TRUE),
    ('MENGUE', 'Isabelle', 'i.mengue@oss.cm', '1978-01-25', 'F', 'imengue',
     '$2a$12$j.qNDTu5IfxzseTohT.cJe8anRuy7BGhkZ52g7.L3uunlyfHmncbu', 'SPECIALISTE', 'Pédiatrie', TRUE)
ON CONFLICT (login) DO NOTHING;

-- Assurés de démonstration
INSERT INTO assures (nom, prenom, email, date_naissance, sexe, num_compte_bancaire, num_medecin_traitant) VALUES
    ('ESSOMBA', 'Thomas', 't.essomba@gmail.com', '1990-06-12', 'M', 'CM21 0001 1234 5678 9012 3456 7', 1),
    ('NGONO', 'Christelle', 'c.ngono@gmail.com', '1985-09-18', 'F', 'CM21 0001 2345 6789 0123 4567 8', 2),
    ('FOUDA', 'Gilles', 'g.fouda@gmail.com', '1970-02-28', 'M', 'CM21 0002 3456 7890 1234 5678 9', 1),
    ('MEKONGO', 'Nadège', 'n.mekongo@yahoo.fr', '1995-11-05', 'F', 'CM21 0003 4567 8901 2345 6789 0', 3),
    ('BEBEY', 'Arnaud', 'a.bebey@gmail.com', '1988-04-20', 'M', 'CM21 0001 5678 9012 3456 7890 1', 2),
    ('ETOUNDI', 'Pauline', 'p.etoundi@gmail.com', '1978-08-14', 'F', 'CM21 0004 6789 0123 4567 8901 2', 1)
ON CONFLICT DO NOTHING;

-- Consultations de démonstration
INSERT INTO consultations (date_consult, motif, diagnostic, num_medecin, num_assure) VALUES
    ('2026-05-10', 'Fièvre persistante et maux de tête', 'Paludisme simple — prescription antipaludéens', 1, 1),
    ('2026-05-12', 'Douleurs thoraciques', 'Suspicion trouble cardiaque — orientation cardiologue', 2, 2),
    ('2026-05-15', 'Toux chronique depuis 3 semaines', 'Bronchite aiguë — antibiotiques prescrits', 1, 3),
    ('2026-05-18', 'Mal de ventre intense', 'Gastro-entérite aiguë — traitement symptomatique', 3, 4),
    ('2026-05-20', 'Contrôle de routine annuel', 'Bilan de santé satisfaisant', 2, 5),
    ('2026-05-22', 'Douleurs articulaires', 'Arthrite — orientation rhumatologue', 1, 6)
ON CONFLICT DO NOTHING;

-- Feuilles de maladie de démonstration
INSERT INTO feuilles_maladie (date_emission, statut, num_consultation) VALUES
    ('2026-05-10', 'VALIDEE', 1),
    ('2026-05-12', 'EN_ATTENTE', 2),
    ('2026-05-15', 'VALIDEE', 3),
    ('2026-05-18', 'EN_ATTENTE', 4),
    ('2026-05-20', 'VALIDEE', 5),
    ('2026-05-22', 'EN_ATTENTE', 6)
ON CONFLICT DO NOTHING;

-- Prescriptions de démonstration
INSERT INTO prescriptions (date_prescription, type, contenu, num_consultation, code_medicament, nom_medicament, posologie) VALUES
    ('2026-05-10', 'MEDICAMENT', 'Traitement antipaludéen complet', 1, 'ACT-001', 'Artéméther/Luméfantrine 80/480mg', '4 cp matin et soir pendant 3 jours'),
    ('2026-05-15', 'MEDICAMENT', 'Antibiothérapie bronchite', 3, 'AMX-500', 'Amoxicilline 500mg', '1 gélule 3 fois/jour pendant 7 jours'),
    ('2026-05-18', 'MEDICAMENT', 'Traitement gastro-entérite', 4, 'SME-500', 'Smectite + Métoclopramide', '1 sachet 3x/j + 1cp 3x/j 5 jours')
ON CONFLICT DO NOTHING;

INSERT INTO prescriptions (date_prescription, type, contenu, num_consultation, type_examen, motif_medical, num_specialiste) VALUES
    ('2026-05-12', 'CONSULTATION_SPECIALISTE', 'Orientation urgente cardiologue', 2, 'ECG + Échocardiographie', 'Douleurs thoraciques récurrentes, exclure cardiopathie', 4)
ON CONFLICT DO NOTHING;

-- Remboursements de démonstration
INSERT INTO remboursements (nature, taux, montant, mode_reglement, statut, num_feuille) VALUES
    ('Consultation généraliste', 100.00, 10000.00, 'VIREMENT', 'EFFECTUE', 1),
    ('Consultation généraliste', 100.00, 10000.00, 'VIREMENT', 'EN_ATTENTE', 3),
    ('Consultation généraliste', 100.00, 10000.00, 'CASH', 'EFFECTUE', 5)
ON CONFLICT DO NOTHING;

-- Logs initiaux
INSERT INTO logs (utilisateur, action, details) VALUES
    ('SYSTEM', 'DATABASE_INIT', 'Initialisation de la base de données — données de démonstration chargées'),
    ('admin', 'LOGIN_SUCCESS', 'Première connexion agent SS — compte de démonstration')
ON CONFLICT DO NOTHING;
