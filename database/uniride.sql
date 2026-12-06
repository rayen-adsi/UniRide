-- =====================================================================
--  UniRide - Script de création de la base MySQL + jeu de données de test
--  Utilisation :  mysql -u root -p < database/uniride.sql
--  Mot de passe de TOUS les comptes de test : uniride123
-- =====================================================================

SET NAMES utf8mb4;
DROP DATABASE IF EXISTS uniride;
CREATE DATABASE uniride CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE uniride;

-- ---------------------------------------------------------------------
-- Étudiant : un compte UniRide. Les informations d'identité (nom, genre,
-- établissement...) viennent du service SOAP RegistreUniversite.
-- ---------------------------------------------------------------------
CREATE TABLE etudiant (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    num_inscription    CHAR(8)      NOT NULL UNIQUE,
    nom                VARCHAR(40)  NOT NULL,
    prenom             VARCHAR(40)  NOT NULL,
    email              VARCHAR(100) NOT NULL UNIQUE,
    mot_de_passe       VARCHAR(120) NOT NULL,          -- "sel:hash" (SHA-256), jamais en clair
    telephone          VARCHAR(20),
    genre              ENUM('F','M') NOT NULL,
    niveau             VARCHAR(10),
    filiere            VARCHAR(60),
    etablissement_code VARCHAR(6)   NOT NULL,
    etablissement_nom  VARCHAR(120) NOT NULL,
    est_conducteur     BOOLEAN      NOT NULL DEFAULT FALSE,
    voiture            VARCHAR(80),                    -- ex. "Peugeot 208 rouge"
    bio                VARCHAR(255),
    date_inscription   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Jeton de session (créé à la connexion, envoyé dans l'en-tête Authorization)
-- ---------------------------------------------------------------------
CREATE TABLE jeton (
    token          CHAR(36) PRIMARY KEY,
    etudiant_id    INT      NOT NULL,
    date_creation  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_expiration DATETIME NOT NULL,
    CONSTRAINT fk_jeton_etudiant FOREIGN KEY (etudiant_id) REFERENCES etudiant(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Trajet : annonce publiée par un conducteur
-- ---------------------------------------------------------------------
CREATE TABLE trajet (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    conducteur_id      INT          NOT NULL,
    ville_depart       VARCHAR(50)  NOT NULL,
    destination        VARCHAR(50)  NOT NULL,
    point_rdv          VARCHAR(120),
    date_depart        DATE         NOT NULL,
    heure_depart       TIME         NOT NULL,
    places_total       TINYINT      NOT NULL,
    places_disponibles TINYINT      NOT NULL,
    prix               DECIMAL(6,2),                   -- NULL = gratuit / à discuter
    prix_conseille     DECIMAL(6,2),                   -- calculé par le service SOAP Tarification
    distance_km        INT,
    description        VARCHAR(500),
    entre_etudiantes   BOOLEAN      NOT NULL DEFAULT FALSE,  -- trajet réservé aux étudiantes
    statut             ENUM('ACTIF','ANNULE','TERMINE') NOT NULL DEFAULT 'ACTIF',
    date_creation      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trajet_conducteur FOREIGN KEY (conducteur_id) REFERENCES etudiant(id) ON DELETE CASCADE,
    CONSTRAINT ck_trajet_places CHECK (places_total BETWEEN 1 AND 8),
    CONSTRAINT ck_trajet_dispo  CHECK (places_disponibles >= 0 AND places_disponibles <= places_total),
    CONSTRAINT ck_trajet_prix   CHECK (prix IS NULL OR prix >= 0),
    CONSTRAINT ck_trajet_villes CHECK (ville_depart <> destination),
    INDEX idx_recherche (ville_depart, destination, date_depart)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Demande : un passager demande une ou plusieurs places dans un trajet.
-- Une demande ACCEPTEE = une réservation (pas de table séparée).
-- ---------------------------------------------------------------------
CREATE TABLE demande (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    trajet_id     INT      NOT NULL,
    passager_id   INT      NOT NULL,
    nb_places     TINYINT  NOT NULL DEFAULT 1,
    message       VARCHAR(300),
    statut        ENUM('EN_ATTENTE','ACCEPTEE','REFUSEE','ANNULEE') NOT NULL DEFAULT 'EN_ATTENTE',
    date_demande  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_reponse  DATETIME,
    CONSTRAINT fk_demande_trajet   FOREIGN KEY (trajet_id)   REFERENCES trajet(id)   ON DELETE CASCADE,
    CONSTRAINT fk_demande_passager FOREIGN KEY (passager_id) REFERENCES etudiant(id) ON DELETE CASCADE,
    CONSTRAINT ck_demande_places CHECK (nb_places BETWEEN 1 AND 8),
    CONSTRAINT uq_demande UNIQUE (trajet_id, passager_id)   -- une seule demande par trajet et par passager
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Message privé : rattaché à une demande ACCEPTEE (= la conversation)
-- ---------------------------------------------------------------------
CREATE TABLE message (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    demande_id     INT           NOT NULL,
    expediteur_id  INT           NOT NULL,
    contenu        VARCHAR(1000) NOT NULL,
    date_envoi     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lu             BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_message_demande    FOREIGN KEY (demande_id)    REFERENCES demande(id)  ON DELETE CASCADE,
    CONSTRAINT fk_message_expediteur FOREIGN KEY (expediteur_id) REFERENCES etudiant(id) ON DELETE CASCADE,
    INDEX idx_conversation (demande_id, id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Notification interne
-- ---------------------------------------------------------------------
CREATE TABLE notification (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    destinataire_id INT          NOT NULL,
    type            ENUM('NOUVELLE_DEMANDE','DEMANDE_ACCEPTEE','DEMANDE_REFUSEE','DEMANDE_ANNULEE',
                         'NOUVEAU_MESSAGE','TRAJET_MODIFIE','TRAJET_ANNULE','BIENVENUE') NOT NULL,
    titre           VARCHAR(100) NOT NULL,
    contenu         VARCHAR(300) NOT NULL,
    reference_id    INT,                               -- id du trajet ou de la demande concernée
    lue             BOOLEAN      NOT NULL DEFAULT FALSE,
    date_creation   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_destinataire FOREIGN KEY (destinataire_id) REFERENCES etudiant(id) ON DELETE CASCADE,
    INDEX idx_notif (destinataire_id, lue)
) ENGINE=InnoDB;


-- =====================================================================
--  JEU DE DONNÉES DE TEST (cohérent avec uniride-soap/.../universite.xml)
--  Les dates sont relatives à aujourd'hui pour que la démo marche toujours.
-- =====================================================================

INSERT INTO etudiant (id, num_inscription, nom, prenom, email, mot_de_passe, telephone, genre, niveau, filiere,
                      etablissement_code, etablissement_nom, est_conducteur, voiture, bio) VALUES
(1, '20230001', 'Ben Salah', 'Yasmine', 'yasmine.bensalah@fss.usf.tn',
 'VW5pUmlkZVNlbDAxIyMjIw==:QMTDuxVPqICJ3NaeaVvWLpo2cgJIqujPu6tW8KSaSQw=', '22 145 870', 'F', 'L3', 'LSI',
 'FSS', 'Faculté des Sciences de Sfax', TRUE, 'Peugeot 208 rouge', 'Playlist rap tunisien garantie 🎧'),
(2, '20230002', 'Trabelsi', 'Ahmed', 'ahmed.trabelsi@fss.usf.tn',
 'VW5pUmlkZVNlbDAyIyMjIw==:6ca0fmt03PmCSgFHrAwu60TYw8H55WpWUrYtrSipPe8=', '55 302 118', 'M', 'L3', 'LSI',
 'FSS', 'Faculté des Sciences de Sfax', TRUE, 'Kia Picanto grise', 'Je rentre à Tunis presque chaque week-end.'),
(3, '20230003', 'Gargouri', 'Mariem', 'mariem.gargouri@fss.usf.tn',
 'VW5pUmlkZVNlbDAzIyMjIw==:PMtj4bqwcYULJy2fkvjwETxrf0EcaJEjPCPldFk7zJg=', '98 440 271', 'F', 'L3', 'LSI',
 'FSS', 'Faculté des Sciences de Sfax', FALSE, NULL, 'Toujours à l''heure ⏰'),
(4, '20220004', 'Kammoun', 'Omar', 'omar.kammoun@enis.tn',
 'VW5pUmlkZVNlbDA0IyMjIw==:S09x3iQyyGlhzvJytZwqcbviP4UuG7Pq187f95GM5GU=', '29 870 533', 'M', 'ING2', 'Génie Informatique',
 'ENIS', 'École Nationale d''Ingénieurs de Sfax', TRUE, 'Volkswagen Polo blanche', NULL),
(5, '20240005', 'Chaabane', 'Rania', 'rania.chaabane@fsegs.usf.tn',
 'VW5pUmlkZVNlbDA1IyMjIw==:8rNqPuWR85cxCzKSUaFfIqJRyyVU4hXcNppQEbRNiJ0=', '50 612 904', 'F', 'L2', 'Gestion',
 'FSEGS', 'Faculté des Sciences Économiques et de Gestion de Sfax', FALSE, NULL, NULL),
(6, '20230006', 'Ellouze', 'Skander', 'skander.ellouze@isims.usf.tn',
 'VW5pUmlkZVNlbDA2IyMjIw==:bqfbnxi8ahd1SJ10aIy8+fXTAJlGlBe1cpj59eALvWk=', '24 777 016', 'M', 'L3', 'Multimédia',
 'ISIMS', 'Institut Supérieur d''Informatique et de Multimédia de Sfax', FALSE, NULL, NULL);

INSERT INTO trajet (id, conducteur_id, ville_depart, destination, point_rdv, date_depart, heure_depart,
                    places_total, places_disponibles, prix, prix_conseille, distance_km, description, entre_etudiantes, statut) VALUES
(1, 1, 'Sakiet Ezzit', 'Sfax', 'Rond-point de Sakiet Ezzit', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:30',
 3, 1, 1.50, 1.00, 9, 'Direction la FSS pour le cours de 8h. Entre filles uniquement 💜', TRUE, 'ACTIF'),
(2, 2, 'Sfax', 'Tunis', 'Gare SNCFT de Sfax', DATE_ADD(CURDATE(), INTERVAL 3 DAY), '14:00',
 3, 2, 12.00, 12.00, 270, 'Retour week-end, une pause café à El Jem.', FALSE, 'ACTIF'),
(3, 4, 'Sfax', 'Sousse', 'ENIS - route de Soukra', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '17:30',
 4, 4, 8.50, 5.00, 128, 'Coffre spacieux, valises acceptées.', FALSE, 'ACTIF'),
(4, 2, 'Thyna', 'Sfax', 'Centre de Thyna', DATE_ADD(CURDATE(), INTERVAL 1 DAY), '07:45',
 2, 2, 1.00, 1.00, 11, 'Dépôt devant la FSS puis la FSEGS.', FALSE, 'ACTIF'),
(5, 1, 'Sfax', 'Mahdia', 'Faculté des Sciences - entrée principale', DATE_ADD(CURDATE(), INTERVAL 5 DAY), '16:00',
 3, 3, 7.00, 5.00, 105, 'Je vais voir ma famille, ambiance chill.', FALSE, 'ACTIF'),
(6, 4, 'Sfax', 'Gabès', 'Place Hédi Chaker', DATE_ADD(CURDATE(), INTERVAL 4 DAY), '18:00',
 3, 3, NULL, 6.50, 137, 'Prix libre, on partage l''essence comme on veut.', FALSE, 'ACTIF'),
(7, 2, 'Sfax', 'Kairouan', 'Bab Bhar', DATE_SUB(CURDATE(), INTERVAL 5 DAY), '09:00',
 3, 1, 6.00, 6.00, 136, 'Trajet passé (historique).', FALSE, 'TERMINE');

INSERT INTO demande (id, trajet_id, passager_id, nb_places, message, statut, date_demande, date_reponse) VALUES
(1, 1, 3, 1, 'Salut ! Je peux monter au rond-point ?', 'ACCEPTEE', NOW() - INTERVAL 20 HOUR, NOW() - INTERVAL 19 HOUR),
(2, 1, 5, 1, 'Une place pour moi stp 🙏', 'ACCEPTEE', NOW() - INTERVAL 10 HOUR, NOW() - INTERVAL 9 HOUR),
(3, 2, 6, 1, 'Je descends à Bab Saadoun si possible.', 'ACCEPTEE', NOW() - INTERVAL 30 HOUR, NOW() - INTERVAL 28 HOUR),
(4, 2, 3, 1, 'Je rentre chez moi à Tunis ce week-end.', 'EN_ATTENTE', NOW() - INTERVAL 2 HOUR, NULL),
(5, 3, 5, 2, 'Pour moi et ma cousine.', 'EN_ATTENTE', NOW() - INTERVAL 1 HOUR, NULL),
(6, 4, 6, 1, NULL, 'REFUSEE', NOW() - INTERVAL 15 HOUR, NOW() - INTERVAL 14 HOUR),
(7, 7, 3, 2, NULL, 'ACCEPTEE', NOW() - INTERVAL 8 DAY, NOW() - INTERVAL 8 DAY);

INSERT INTO message (demande_id, expediteur_id, contenu, date_envoi, lu) VALUES
(1, 1, 'Hello Mariem ! Demande acceptée 🎉', NOW() - INTERVAL 19 HOUR, TRUE),
(1, 3, 'Merci beaucoup ! Je serai devant la station Agil.', NOW() - INTERVAL 18 HOUR, TRUE),
(1, 1, 'Parfait, je passe à 7h30 pile. Peugeot 208 rouge 🚗', NOW() - INTERVAL 18 HOUR, FALSE),
(3, 2, 'Salut Skander, ok pour Bab Saadoun.', NOW() - INTERVAL 28 HOUR, TRUE),
(3, 6, 'Top ! Je prends juste un sac à dos.', NOW() - INTERVAL 27 HOUR, FALSE);

INSERT INTO notification (destinataire_id, type, titre, contenu, reference_id, lue, date_creation) VALUES
(1, 'NOUVELLE_DEMANDE', 'Nouvelle demande', 'Mariem Gargouri demande 1 place pour Sakiet Ezzit → Sfax.', 1, TRUE,  NOW() - INTERVAL 20 HOUR),
(3, 'DEMANDE_ACCEPTEE', 'Demande acceptée 🎉', 'Yasmine a accepté ta demande pour Sakiet Ezzit → Sfax.', 1, TRUE, NOW() - INTERVAL 19 HOUR),
(3, 'NOUVEAU_MESSAGE', 'Nouveau message', 'Yasmine : Parfait, je passe à 7h30 pile.', 1, FALSE, NOW() - INTERVAL 18 HOUR),
(1, 'NOUVELLE_DEMANDE', 'Nouvelle demande', 'Rania Chaabane demande 1 place pour Sakiet Ezzit → Sfax.', 2, TRUE, NOW() - INTERVAL 10 HOUR),
(5, 'DEMANDE_ACCEPTEE', 'Demande acceptée 🎉', 'Yasmine a accepté ta demande pour Sakiet Ezzit → Sfax.', 2, FALSE, NOW() - INTERVAL 9 HOUR),
(2, 'NOUVELLE_DEMANDE', 'Nouvelle demande', 'Skander Ellouze demande 1 place pour Sfax → Tunis.', 3, TRUE, NOW() - INTERVAL 30 HOUR),
(6, 'DEMANDE_ACCEPTEE', 'Demande acceptée 🎉', 'Ahmed a accepté ta demande pour Sfax → Tunis.', 3, TRUE, NOW() - INTERVAL 28 HOUR),
(2, 'NOUVEAU_MESSAGE', 'Nouveau message', 'Skander : Top ! Je prends juste un sac à dos.', 3, FALSE, NOW() - INTERVAL 27 HOUR),
(2, 'NOUVELLE_DEMANDE', 'Nouvelle demande', 'Mariem Gargouri demande 1 place pour Sfax → Tunis.', 4, FALSE, NOW() - INTERVAL 2 HOUR),
(4, 'NOUVELLE_DEMANDE', 'Nouvelle demande', 'Rania Chaabane demande 2 places pour Sfax → Sousse.', 5, FALSE, NOW() - INTERVAL 1 HOUR),
(6, 'DEMANDE_REFUSEE', 'Demande refusée', 'Ahmed a refusé ta demande pour Thyna → Sfax.', 6, TRUE, NOW() - INTERVAL 14 HOUR);

-- Quelques requêtes utiles pour vérifier le jeu de test :
-- SELECT t.id, CONCAT(e.prenom,' ',e.nom) AS conducteur, t.ville_depart, t.destination, t.places_disponibles FROM trajet t JOIN etudiant e ON e.id = t.conducteur_id;
-- SELECT d.id, d.statut, p.prenom AS passager, t.ville_depart, t.destination FROM demande d JOIN etudiant p ON p.id = d.passager_id JOIN trajet t ON t.id = d.trajet_id;
