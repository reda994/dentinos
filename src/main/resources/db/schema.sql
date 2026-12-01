-- =============================================================================
-- SUPPRESSION DES TABLES (Ordre inverse des dépendances de clés étrangères)
-- =============================================================================
DROP TABLE IF EXISTS paiements;
DROP TABLE IF EXISTS lignes_facture;
DROP TABLE IF EXISTS factures;
DROP TABLE IF EXISTS comptes_patients;
DROP TABLE IF EXISTS certificats_medicaux;
DROP TABLE IF EXISTS lignes_ordonnance;
DROP TABLE IF EXISTS ordonnances;
DROP TABLE IF EXISTS medicaments;
DROP TABLE IF EXISTS interventions_medicales;
DROP TABLE IF EXISTS dents;
DROP TABLE IF EXISTS consultations;
DROP TABLE IF EXISTS actes;
DROP TABLE IF EXISTS rendez_vous;
DROP TABLE IF EXISTS preinscriptions;
DROP TABLE IF EXISTS patient_antecedents;
DROP TABLE IF EXISTS antecedents;
DROP TABLE IF EXISTS dossiers_medicaux;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS medecins;
DROP TABLE IF EXISTS secretaires;
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS administrateurs;
DROP TABLE IF EXISTS role_privileges;
DROP TABLE IF EXISTS utilisateur_roles;
DROP TABLE IF EXISTS privileges;
DROP TABLE IF EXISTS utilisateurs;
DROP TABLE IF EXISTS roles;

-- =============================================================================
-- 1. MODULE D'AUTHENTIFICATION ET D'AUTORISATION (Base Prof + Rôle PATIENT)
-- =============================================================================

CREATE TABLE roles (
                       id_role BIGINT NOT NULL AUTO_INCREMENT,
                       libelle VARCHAR(100) NOT NULL,
                       type ENUM('ADMIN', 'MEDECIN', 'SECRETAIRE', 'PATIENT') NOT NULL,
                       description VARCHAR(255),
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT pk_roles PRIMARY KEY (id_role),
                       CONSTRAINT uk_roles_libelle UNIQUE (libelle),
                       CONSTRAINT uk_roles_type UNIQUE (type)
) ENGINE=InnoDB;

CREATE TABLE privileges (
                            id_privilege BIGINT NOT NULL AUTO_INCREMENT,
                            code VARCHAR(100) NOT NULL,
                            libelle VARCHAR(150) NOT NULL,
                            CONSTRAINT pk_privileges PRIMARY KEY (id_privilege),
                            CONSTRAINT uk_privileges_code UNIQUE (code)
) ENGINE=InnoDB;

CREATE TABLE utilisateurs (
                              id_utilisateur BIGINT NOT NULL AUTO_INCREMENT,
                              nom VARCHAR(100) NOT NULL,
                              prenom VARCHAR(100) NOT NULL,
                              email VARCHAR(190) NOT NULL,
                              adresse VARCHAR(255),
                              cin VARCHAR(30),
                              tel VARCHAR(30),
                              sexe ENUM('Homme', 'Femme'),
                              login VARCHAR(60) NOT NULL,
                              mot_de_passe VARCHAR(255) NOT NULL,
                              actif BOOLEAN NOT NULL DEFAULT TRUE,
                              last_login_date DATETIME,
                              date_naissance DATE,
                              avatar VARCHAR(500),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                              CONSTRAINT pk_utilisateurs PRIMARY KEY (id_utilisateur),
                              CONSTRAINT uk_utilisateurs_email UNIQUE (email),
                              CONSTRAINT uk_utilisateurs_login UNIQUE (login),
                              CONSTRAINT uk_utilisateurs_cin UNIQUE (cin)
) ENGINE=InnoDB;

CREATE TABLE staff (
                       id_utilisateur BIGINT NOT NULL,
                       salaire DECIMAL(12, 2),
                       prime DECIMAL(12, 2),
                       date_recrutement DATE,
                       solde_conge INT NOT NULL DEFAULT 0,
                       matricule VARCHAR(40) NOT NULL,
                       fonction VARCHAR(120),
                       actif BOOLEAN NOT NULL DEFAULT TRUE,
                       CONSTRAINT pk_staff PRIMARY KEY (id_utilisateur),
                       CONSTRAINT uk_staff_matricule UNIQUE (matricule),
                       CONSTRAINT fk_staff_utilisateur FOREIGN KEY (id_utilisateur)
                           REFERENCES utilisateurs (id_utilisateur) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE medecins (
                          id_utilisateur BIGINT NOT NULL,
                          specialite VARCHAR(150) NOT NULL,
                          numero_ordre VARCHAR(80) NOT NULL,
                          grade VARCHAR(100),
                          CONSTRAINT pk_medecins PRIMARY KEY (id_utilisateur),
                          CONSTRAINT uk_medecins_numero_ordre UNIQUE (numero_ordre),
                          CONSTRAINT fk_medecins_staff FOREIGN KEY (id_utilisateur)
                              REFERENCES staff (id_utilisateur) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE secretaires (
                             id_utilisateur BIGINT NOT NULL,
                             poste VARCHAR(120) NOT NULL,
                             niveau_etude VARCHAR(120),
                             langues VARCHAR(255),
                             CONSTRAINT pk_secretaires PRIMARY KEY (id_utilisateur),
                             CONSTRAINT fk_secretaires_staff FOREIGN KEY (id_utilisateur)
                                 REFERENCES staff (id_utilisateur) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE administrateurs (
                                 id_utilisateur BIGINT NOT NULL,
                                 niveau_acces VARCHAR(80) NOT NULL,
                                 perimetre_administration VARCHAR(255),
                                 date_nomination DATE,
                                 CONSTRAINT pk_administrateurs PRIMARY KEY (id_utilisateur),
                                 CONSTRAINT fk_administrateurs_utilisateur FOREIGN KEY (id_utilisateur)
                                     REFERENCES utilisateurs (id_utilisateur) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE utilisateur_roles (
                                   id_utilisateur BIGINT NOT NULL,
                                   id_role BIGINT NOT NULL,
                                   CONSTRAINT pk_utilisateur_roles PRIMARY KEY (id_utilisateur, id_role),
                                   CONSTRAINT fk_utilisateur_roles_utilisateur FOREIGN KEY (id_utilisateur)
                                       REFERENCES utilisateurs (id_utilisateur) ON DELETE CASCADE ON UPDATE CASCADE,
                                   CONSTRAINT fk_utilisateur_roles_role FOREIGN KEY (id_role)
                                       REFERENCES roles (id_role) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE role_privileges (
                                 id_role BIGINT NOT NULL,
                                 id_privilege BIGINT NOT NULL,
                                 CONSTRAINT pk_role_privileges PRIMARY KEY (id_role, id_privilege),
                                 CONSTRAINT fk_role_privileges_role FOREIGN KEY (id_role)
                                     REFERENCES roles (id_role) ON DELETE CASCADE ON UPDATE CASCADE,
                                 CONSTRAINT fk_role_privileges_privilege FOREIGN KEY (id_privilege)
                                     REFERENCES privileges (id_privilege) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_utilisateurs_nom ON utilisateurs (nom, prenom);
CREATE INDEX idx_utilisateur_roles_role ON utilisateur_roles (id_role);
CREATE INDEX idx_role_privileges_privilege ON role_privileges (id_privilege);

-- =============================================================================
-- 2. MODULE PATIENT, PRÉINSCRIPTION & DOSSIER MÉDICAL
-- =============================================================================

CREATE TABLE patients (
                          id_patient                 BIGINT NOT NULL AUTO_INCREMENT,
                          id_utilisateur             BIGINT, -- Optionnel : lié si le patient a un compte d'accès
                          nom                        VARCHAR(100) NOT NULL,
                          prenom                     VARCHAR(100) NOT NULL,
                          age                        INT,
                          date_naissance             DATE,
                          sexe                       ENUM('Homme', 'Femme'),
                          cin                        VARCHAR(30),
                          telephone                  VARCHAR(30),
                          email                      VARCHAR(190),
                          adresse                    VARCHAR(255),
                          profession                 VARCHAR(120),
                          groupe_sanguin             ENUM(
                              'A_POSITIF', 'A_NEGATIF',
                              'B_POSITIF', 'B_NEGATIF',
                              'AB_POSITIF', 'AB_NEGATIF',
                              'O_POSITIF', 'O_NEGATIF',
                              'INCONNU'
                              ) NOT NULL DEFAULT 'INCONNU',
                          mutuelle                   VARCHAR(150),
                          numero_assurance           VARCHAR(100),
                          contact_urgence_nom        VARCHAR(200),
                          contact_urgence_telephone  VARCHAR(30),
                          archive                    BOOLEAN NOT NULL DEFAULT FALSE,
                          date_archivage             DATETIME,
                          created_at                 TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at                 TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          CONSTRAINT pk_patients PRIMARY KEY (id_patient),
                          CONSTRAINT uk_patients_utilisateur UNIQUE (id_utilisateur),
                          CONSTRAINT uk_patients_cin UNIQUE (cin),
                          CONSTRAINT uk_patients_email UNIQUE (email),
                          CONSTRAINT chk_patients_age CHECK (age IS NULL OR age BETWEEN 0 AND 130),
                          CONSTRAINT fk_patients_utilisateur FOREIGN KEY (id_utilisateur)
                              REFERENCES utilisateurs (id_utilisateur) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_patients_nom_prenom ON patients (nom, prenom);
CREATE INDEX idx_patients_telephone ON patients (telephone);
CREATE INDEX idx_patients_archive ON patients (archive, nom, prenom);

-- Votre table d'ajout : Préinscriptions en ligne
CREATE TABLE preinscriptions (
                                 id_preinscription BIGINT NOT NULL AUTO_INCREMENT,
                                 nom VARCHAR(100) NOT NULL,
                                 prenom VARCHAR(100) NOT NULL,
                                 telephone VARCHAR(30) NOT NULL,
                                 email VARCHAR(190),
                                 motif TEXT,
                                 statut ENUM('NOUVELLE', 'TRAITEE', 'REJETEE') NOT NULL DEFAULT 'NOUVELLE',
                                 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 CONSTRAINT pk_preinscriptions PRIMARY KEY (id_preinscription)
) ENGINE=InnoDB;

-- Dossier médical (Fusion Prof + vos champs de notes)
CREATE TABLE dossiers_medicaux (
                                   id_dossier BIGINT NOT NULL AUTO_INCREMENT,
                                   numero_dossier VARCHAR(30) NOT NULL,
                                   id_patient BIGINT NOT NULL,
                                   id_medecin_createur BIGINT,
                                   notes_generales TEXT,
                                   date_creation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   date_derniere_mise_a_jour DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   CONSTRAINT pk_dossiers_medicaux PRIMARY KEY (id_dossier),
                                   CONSTRAINT uk_dossiers_medicaux_numero UNIQUE (numero_dossier),
                                   CONSTRAINT uk_dossiers_medicaux_patient UNIQUE (id_patient),
                                   CONSTRAINT fk_dossiers_medicaux_patient FOREIGN KEY (id_patient)
                                       REFERENCES patients (id_patient) ON DELETE CASCADE ON UPDATE CASCADE,
                                   CONSTRAINT fk_dossiers_medicaux_medecin FOREIGN KEY (id_medecin_createur)
                                       REFERENCES medecins (id_utilisateur) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Référentiel des antécédents (Structure du prof conservée)
CREATE TABLE antecedents (
                             id_antecedent BIGINT NOT NULL AUTO_INCREMENT,
                             code VARCHAR(80) NOT NULL,
                             type ENUM(
                                 'CONTRE_INDICATION',
                                 'ALLERGIE',
                                 'MALADIE_CHRONIQUE',
                                 'MALADIE_HEREDITAIRE',
                                 'TRAITEMENT_EN_COURS',
                                 'CHIRURGIE_ANTERIEURE',
                                 'HABITUDE_A_RISQUE',
                                 'AUTRE'
                                 ) NOT NULL,
                             libelle VARCHAR(200) NOT NULL,
                             description VARCHAR(500),
                             priorite ENUM('CRITIQUE', 'ELEVEE', 'MOYENNE', 'FAIBLE') NOT NULL DEFAULT 'MOYENNE',
                             actif BOOLEAN NOT NULL DEFAULT TRUE,
                             CONSTRAINT pk_antecedents PRIMARY KEY (id_antecedent),
                             CONSTRAINT uk_antecedents_code UNIQUE (code)
) ENGINE=InnoDB;

CREATE TABLE patient_antecedents (
                                     id_patient BIGINT NOT NULL,
                                     id_antecedent BIGINT NOT NULL,
                                     date_ajout TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     commentaire VARCHAR(255), -- Petit ajout utile pour préciser l'antécédent du patient
                                     CONSTRAINT pk_patient_antecedents PRIMARY KEY (id_patient, id_antecedent),
                                     CONSTRAINT fk_patient_antecedents_patient FOREIGN KEY (id_patient)
                                         REFERENCES patients (id_patient) ON DELETE CASCADE ON UPDATE CASCADE,
                                     CONSTRAINT fk_patient_antecedents_antecedent FOREIGN KEY (id_antecedent)
                                         REFERENCES antecedents (id_antecedent) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_antecedents_priorite ON antecedents (priorite, actif);
CREATE INDEX idx_antecedents_type ON antecedents (type, actif);
CREATE INDEX idx_patient_antecedents_antecedent ON patient_antecedents (id_antecedent);

-- =============================================================================
-- 3. MODULE AGENDA / RENDEZ-VOUS (Vos ajouts normalisés)
-- =============================================================================

CREATE TABLE rendez_vous (
                             id_rdv BIGINT NOT NULL AUTO_INCREMENT,
                             id_patient BIGINT NOT NULL,
                             id_medecin BIGINT NOT NULL,
                             date_rdv DATE NOT NULL,
                             heure_debut TIME NOT NULL,
                             heure_fin TIME NOT NULL,
                             motif VARCHAR(255),
                             statut ENUM('EN_ATTENTE', 'CONFIRME', 'TERMINE', 'ANNULE') NOT NULL DEFAULT 'EN_ATTENTE',
                             notes TEXT,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             CONSTRAINT pk_rendez_vous PRIMARY KEY (id_rdv),
                             CONSTRAINT fk_rendez_vous_patient FOREIGN KEY (id_patient)
                                 REFERENCES patients (id_patient) ON DELETE CASCADE ON UPDATE CASCADE,
                             CONSTRAINT fk_rendez_vous_medecin FOREIGN KEY (id_medecin)
                                 REFERENCES medecins (id_utilisateur) ON DELETE RESTRICT ON UPDATE CASCADE,
                             CONSTRAINT chk_rendez_vous_heure CHECK (heure_fin > heure_debut)
) ENGINE=InnoDB;

CREATE INDEX idx_rendez_vous_medecin_date ON rendez_vous (id_medecin, date_rdv);
CREATE INDEX idx_rendez_vous_patient ON rendez_vous (id_patient);

-- =============================================================================
-- 4. MODULE MÉDICAL : CONSULTATIONS, ACTES, ORDONNANCES (Vos ajouts normalisés)
-- =============================================================================

CREATE TABLE actes (
                       id_acte BIGINT NOT NULL AUTO_INCREMENT,
                       code VARCHAR(20) NOT NULL,
                       libelle VARCHAR(150) NOT NULL,
                       prix_base DECIMAL(10, 2) NOT NULL,
                       duree_min INT NOT NULL DEFAULT 30,
                       actif BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT pk_actes PRIMARY KEY (id_acte),
                       CONSTRAINT uk_actes_code UNIQUE (code),
                       CONSTRAINT chk_actes_prix CHECK (prix_base >= 0),
                       CONSTRAINT chk_actes_duree CHECK (duree_min > 0)
) ENGINE=InnoDB;

CREATE TABLE consultations (
                               id_consultation BIGINT NOT NULL AUTO_INCREMENT,
                               id_dossier BIGINT NOT NULL,
                               id_medecin BIGINT NOT NULL,
                               id_rdv BIGINT,
                               date_consultation DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               motif VARCHAR(255),
                               diagnostic TEXT,
                               observations TEXT,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                               CONSTRAINT pk_consultations PRIMARY KEY (id_consultation),
                               CONSTRAINT uk_consultations_rdv UNIQUE (id_rdv),
                               CONSTRAINT fk_consultations_dossier FOREIGN KEY (id_dossier)
                                   REFERENCES dossiers_medicaux (id_dossier) ON DELETE RESTRICT ON UPDATE CASCADE,
                               CONSTRAINT fk_consultations_medecin FOREIGN KEY (id_medecin)
                                   REFERENCES medecins (id_utilisateur) ON DELETE RESTRICT ON UPDATE CASCADE,
                               CONSTRAINT fk_consultations_rdv FOREIGN KEY (id_rdv)
                                   REFERENCES rendez_vous (id_rdv) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE dents (
                       id_dent BIGINT NOT NULL AUTO_INCREMENT,
                       numero INT NOT NULL,
                       quadrant INT NOT NULL,
                       nom_dent VARCHAR(100),
                       CONSTRAINT pk_dents PRIMARY KEY (id_dent),
                       CONSTRAINT uk_dents_numero UNIQUE (numero),
                       CONSTRAINT chk_dents_numero CHECK (numero BETWEEN 11 AND 48),
                       CONSTRAINT chk_dents_quadrant CHECK (quadrant BETWEEN 1 AND 4)
) ENGINE=InnoDB;

CREATE TABLE interventions_medicales (
                                         id_intervention BIGINT NOT NULL AUTO_INCREMENT,
                                         id_consultation BIGINT NOT NULL,
                                         id_dent BIGINT,
                                         id_acte BIGINT NOT NULL,
                                         prix_applique DECIMAL(10, 2) NOT NULL,
                                         remarque TEXT,
                                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                         CONSTRAINT pk_interventions_medicales PRIMARY KEY (id_intervention),
                                         CONSTRAINT chk_interventions_prix CHECK (prix_applique >= 0),
                                         CONSTRAINT fk_interventions_consultation FOREIGN KEY (id_consultation)
                                             REFERENCES consultations (id_consultation) ON DELETE CASCADE ON UPDATE CASCADE,
                                         CONSTRAINT fk_interventions_dent FOREIGN KEY (id_dent)
                                             REFERENCES dents (id_dent) ON DELETE SET NULL ON UPDATE CASCADE,
                                         CONSTRAINT fk_interventions_acte FOREIGN KEY (id_acte)
                                             REFERENCES actes (id_acte) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE medicaments (
                             id_medicament BIGINT NOT NULL AUTO_INCREMENT,
                             nom VARCHAR(100) NOT NULL,
                             dosage VARCHAR(50),
                             forme VARCHAR(50),
                             description TEXT,
                             actif BOOLEAN NOT NULL DEFAULT TRUE,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             CONSTRAINT pk_medicaments PRIMARY KEY (id_medicament)
) ENGINE=InnoDB;

CREATE TABLE ordonnances (
                             id_ordonnance BIGINT NOT NULL AUTO_INCREMENT,
                             id_consultation BIGINT NOT NULL,
                             date_ordonnance DATE NOT NULL,
                             remarques TEXT,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             CONSTRAINT pk_ordonnances PRIMARY KEY (id_ordonnance),
                             CONSTRAINT uk_ordonnances_consultation UNIQUE (id_consultation),
                             CONSTRAINT fk_ordonnances_consultation FOREIGN KEY (id_consultation)
                                 REFERENCES consultations (id_consultation) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE lignes_ordonnance (
                                   id_ligne_ordonnance BIGINT NOT NULL AUTO_INCREMENT,
                                   id_ordonnance BIGINT NOT NULL,
                                   id_medicament BIGINT NOT NULL,
                                   posologie VARCHAR(255) NOT NULL,
                                   duree VARCHAR(50),
                                   quantite INT NOT NULL DEFAULT 1,
                                   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                   CONSTRAINT pk_lignes_ordonnance PRIMARY KEY (id_ligne_ordonnance),
                                   CONSTRAINT chk_lignes_ordonnance_quantite CHECK (quantite > 0),
                                   CONSTRAINT fk_lignes_ordonnance_ordonnance FOREIGN KEY (id_ordonnance)
                                       REFERENCES ordonnances (id_ordonnance) ON DELETE CASCADE ON UPDATE CASCADE,
                                   CONSTRAINT fk_lignes_ordonnance_medicament FOREIGN KEY (id_medicament)
                                       REFERENCES medicaments (id_medicament) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE certificats_medicaux (
                                      id_certificat BIGINT NOT NULL AUTO_INCREMENT,
                                      id_consultation BIGINT,
                                      id_patient BIGINT NOT NULL,
                                      date_emission DATE NOT NULL,
                                      contenu TEXT NOT NULL,
                                      duree_repos_jours INT DEFAULT 0,
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                      CONSTRAINT pk_certificats_medicaux PRIMARY KEY (id_certificat),
                                      CONSTRAINT chk_certificats_repos CHECK (duree_repos_jours >= 0),
                                      CONSTRAINT fk_certificats_consultation FOREIGN KEY (id_consultation)
                                          REFERENCES consultations (id_consultation) ON DELETE SET NULL ON UPDATE CASCADE,
                                      CONSTRAINT fk_certificats_patient FOREIGN KEY (id_patient)
                                          REFERENCES patients (id_patient) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =============================================================================
-- 5. MODULE FINANCE : FACTURES, PAIEMENTS & COMPTE PATIENT (Vos ajouts normalisés)
-- =============================================================================

CREATE TABLE factures (
                          id_facture BIGINT NOT NULL AUTO_INCREMENT,
                          numero_facture VARCHAR(50) NOT NULL,
                          id_patient BIGINT NOT NULL,
                          id_consultation BIGINT,
                          date_facture DATE NOT NULL,
                          montant_total DECIMAL(10, 2) NOT NULL,
                          montant_paye DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                          statut ENUM('IMPAYEE', 'PARTIELLE', 'PAYEE', 'ANNULEE') NOT NULL DEFAULT 'IMPAYEE',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          CONSTRAINT pk_factures PRIMARY KEY (id_facture),
                          CONSTRAINT uk_factures_numero UNIQUE (numero_facture),
                          CONSTRAINT uk_factures_consultation UNIQUE (id_consultation),
                          CONSTRAINT chk_factures_montants CHECK (montant_total >= 0 AND montant_paye >= 0 AND montant_paye <= montant_total),
                          CONSTRAINT fk_factures_patient FOREIGN KEY (id_patient)
                              REFERENCES patients (id_patient) ON DELETE RESTRICT ON UPDATE CASCADE,
                          CONSTRAINT fk_factures_consultation FOREIGN KEY (id_consultation)
                              REFERENCES consultations (id_consultation) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_factures_statut ON factures (statut);

CREATE TABLE lignes_facture (
                                id_ligne_facture BIGINT NOT NULL AUTO_INCREMENT,
                                id_facture BIGINT NOT NULL,
                                description VARCHAR(255) NOT NULL,
                                quantite INT NOT NULL DEFAULT 1,
                                prix_unitaire DECIMAL(10, 2) NOT NULL,
                                montant_ligne DECIMAL(10, 2) NOT NULL,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                CONSTRAINT pk_lignes_facture PRIMARY KEY (id_ligne_facture),
                                CONSTRAINT chk_lignes_facture_valeurs CHECK (quantite > 0 AND prix_unitaire >= 0 AND montant_ligne >= 0),
                                CONSTRAINT fk_lignes_facture_facture FOREIGN KEY (id_facture)
                                    REFERENCES factures (id_facture) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE paiements (
                           id_paiement BIGINT NOT NULL AUTO_INCREMENT,
                           id_facture BIGINT NOT NULL,
                           date_paiement DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           montant DECIMAL(10, 2) NOT NULL,
                           mode_paiement ENUM('ESPECES', 'CARTE_BANCAIRE', 'CHEQUE', 'VIREMENT', 'CREDIT_PATIENT') NOT NULL,
                           reference VARCHAR(100),
                           created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           CONSTRAINT pk_paiements PRIMARY KEY (id_paiement),
                           CONSTRAINT chk_paiements_montant CHECK (montant > 0),
                           CONSTRAINT fk_paiements_facture FOREIGN KEY (id_facture)
                               REFERENCES factures (id_facture) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE comptes_patients (
                                  id_compte BIGINT NOT NULL AUTO_INCREMENT,
                                  id_patient BIGINT NOT NULL,
                                  solde_credit DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                                  plafond_credit DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  CONSTRAINT pk_comptes_patients PRIMARY KEY (id_compte),
                                  CONSTRAINT uk_comptes_patients_patient UNIQUE (id_patient),
                                  CONSTRAINT chk_comptes_patients_solde CHECK (solde_credit >= 0 AND plafond_credit >= 0),
                                  CONSTRAINT fk_comptes_patients_patient FOREIGN KEY (id_patient)
                                      REFERENCES patients (id_patient) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =============================================================================
-- JEU DE DONNÉES INITIAL (Compatible avec le code du prof + nouveaux privilèges)
-- =============================================================================

INSERT INTO roles (id_role, libelle, type, description)
VALUES
    (1, 'Administrateur', 'ADMIN', 'Gestion technique et paramétrage'),
    (2, 'Médecin dentiste', 'MEDECIN', 'Gestion médicale et consultations'),
    (3, 'Secrétaire', 'SECRETAIRE', 'Accueil, RDV et facturation'),
    (4, 'Patient', 'PATIENT', 'Accès portail patient');

INSERT INTO privileges (id_privilege, code, libelle)
VALUES
    (1, 'AUTH_SESSION_MANAGE', 'Se connecter et se déconnecter'),
    (2, 'PROFILE_SELF_MANAGE', 'Consulter et modifier son propre profil et son mot de passe'),
    (9, 'PATIENT_CREATE', 'Créer une fiche patient'),
    (10, 'PATIENT_READ', 'Rechercher et consulter les informations administratives des patients'),
    (11, 'PATIENT_UPDATE', 'Modifier les informations administratives des patients'),
    (14, 'MEDICAL_RECORD_CREATE', 'Créer un dossier médical'),
    (15, 'MEDICAL_RECORD_READ', 'Consulter un dossier médical'),
    (16, 'MEDICAL_ANTECEDENT_MANAGE', 'Gérer les antécédents médicaux'),
    -- Nouveaux privilèges pour vos modules :
    (17, 'RDV_MANAGE', 'Planifier, modifier et annuler des rendez-vous'),
    (18, 'CONSULTATION_MANAGE', 'Réaliser des consultations, ordonnances et certificats'),
    (19, 'FINANCE_MANAGE', 'Gérer les factures, paiements et crédits patients');

INSERT INTO role_privileges (id_role, id_privilege)
VALUES
    -- Admin
    (1, 1), (1, 2), (1, 9), (1, 10), (1, 11), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18), (1, 19),
    -- Médecin
    (2, 1), (2, 2), (2, 9), (2, 10), (2, 11), (2, 14), (2, 15), (2, 16), (2, 17), (2, 18), (2, 19),
    -- Secrétaire (Pas de gestion des consultations médicales directes)
    (3, 1), (3, 2), (3, 9), (3, 10), (3, 11), (3, 14), (3, 15), (3, 17), (3, 19);

-- Comptes de démonstration du prof (Admin@2025, Medecin@2025, Secretariat@2025)
INSERT INTO utilisateurs (
    id_utilisateur, nom, prenom, email, adresse, cin, tel, sexe,
    login, mot_de_passe, last_login_date, date_naissance, avatar
)
VALUES
    (1, 'Omar', 'Admin', 'admin.omar@dentalpro.ma', 'Casablanca',
     'ADMIN001', '0600000001', 'Homme', 'admin.omar',
     '$2a$10$0/hyu1W9iF68gLrkwd4//uzF7J8xOgbklfjNLnY7ajG41vbA.Q01y',
     NULL, '1990-05-10', NULL),
    (2, 'Amine', 'Dentiste', 'dr.amine@dentalpro.ma', 'Casablanca',
     'MED001', '0600000002', 'Homme', 'dr.amine',
     '$2a$10$GAKoXkOb.13cAw8NrlwTauahMDR4AmTOBzFS6VT.mMMghaygFMEPC',
     NULL, '1988-03-20', NULL),
    (3, 'Amina', 'Secrétaire', 'amina@dentalpro.ma', 'Casablanca',
     'SEC001', '0600000003', 'Femme', 'amina.secretariat',
     '$2a$10$VXtRZHMzE1Rrjt2SOOZb/OsYUTncHgJwpswqjebr/0mL2ss476ieS',
     NULL, '1995-09-15', NULL);

INSERT INTO utilisateur_roles (id_utilisateur, id_role) VALUES (1, 1), (2, 2), (3, 3);

INSERT INTO staff (id_utilisateur, salaire, prime, date_recrutement, solde_conge, matricule, fonction, actif)
VALUES
    (2, 18000.00, 2500.00, '2022-01-10', 24, 'MED-0001', 'Médecin dentiste', TRUE),
    (3, 7500.00, 800.00, '2023-06-01', 18, 'SEC-0001', 'Secrétaire médicale', TRUE);

INSERT INTO medecins (id_utilisateur, specialite, numero_ordre, grade)
VALUES (2, 'Chirurgie dentaire et odontologie conservatrice', 'ODM-CASA-45821', 'Médecin dentiste principal');

INSERT INTO secretaires (id_utilisateur, poste, niveau_etude, langues)
VALUES (3, 'Secrétaire médicale', 'Bac+2 - Secrétariat médical', 'Arabe, Français, Anglais');

INSERT INTO administrateurs (id_utilisateur, niveau_acces, perimetre_administration, date_nomination)
VALUES (1, 'SUPER_ADMIN', 'Configuration, sécurité et gestion globale des utilisateurs', '2026-01-01');

-- Patients du prof
INSERT INTO patients (
    id_patient, nom, prenom, age, date_naissance, sexe, cin,
    telephone, email, adresse, profession, groupe_sanguin,
    mutuelle, numero_assurance, contact_urgence_nom, contact_urgence_telephone
)
VALUES
    (1, 'Alami', 'Sara', 20, '2006-04-12', 'Femme', 'PA001001', '0611000001', 'sara.alami@example.ma', '12 rue Al Massira, Casablanca', 'Étudiante', 'A_POSITIF', 'CNSS', 'ASS-PAT-001', 'Khadija Alami', '0621000001'),
    (2, 'Badri', 'Youssef', 22, '2004-02-18', 'Homme', 'PA001002', '0611000002', 'youssef.badri@example.ma', '8 avenue Mohammed V, Rabat', 'Technicien informatique', 'O_POSITIF', 'CNSS', 'ASS-PAT-002', 'Ahmed Badri', '0621000002'),
    (4, 'Kamil', 'Mehdi', 23, '2003-07-09', 'Homme', 'PA001004', '0611000004', 'mehdi.kamil@example.ma', '24 quartier Agdal, Rabat', 'Ingénieur', 'B_POSITIF', 'CNOPS', 'ASS-PAT-004', 'Nadia Kamil', '0621000004');

INSERT INTO dossiers_medicaux (numero_dossier, id_patient, id_medecin_createur)
SELECT CONCAT('DM-', LPAD(id_patient, 8, '0')), id_patient, 2 FROM patients;

-- Antécédents du prof
INSERT INTO antecedents (id_antecedent, code, type, libelle, description, priorite)
VALUES
    (1, 'ALLERGIE_ANESTHESIQUE', 'ALLERGIE', 'Allergie aux anesthésiques locaux', 'Risque de réaction grave pendant une anesthésie dentaire.', 'CRITIQUE'),
    (2, 'ALLERGIE_PENICILLINE', 'ALLERGIE', 'Allergie à la pénicilline ou aux antibiotiques', 'À vérifier avant toute prescription antibiotique.', 'CRITIQUE'),
    (9, 'DIABETE', 'MALADIE_CHRONIQUE', 'Diabète', 'Peut modifier la cicatrisation et le risque infectieux.', 'ELEVEE');
