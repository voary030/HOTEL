-- =====================================================
-- HISTORIQUE DES MODIFICATIONS - SPRINTS 2 & 3
-- =====================================================
-- Date: 28 février 2026
-- Description: Modifications apportées à la base de données
--              pour les Sprints 2 et 3
-- =====================================================

-- =====================================================
-- SPRINT 2 : Sécurisation API
-- =====================================================

-- Ajout de la table tokens
CREATE TABLE tokens (
    id_token VARCHAR(50),
    token VARCHAR(14) NOT NULL,
    date_expiration TIMESTAMP NOT NULL,
    id_user VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_token),
    UNIQUE (token),
    FOREIGN KEY (id_user) REFERENCES users (id_user)
);

CREATE SEQUENCE seq_tokens START 1;

CREATE OR REPLACE FUNCTION trg_generate_token_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_token IS NULL THEN
      NEW.id_token := 'TOK' || LPAD(nextval('seq_tokens')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_tokens
    BEFORE INSERT ON tokens
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_token_id();

-- =====================================================
-- SPRINT 3 : Assignation Véhicules aux Réservations
-- =====================================================

-- Modification de la table hotels (ajout colonne code)
ALTER TABLE hotels ADD COLUMN code VARCHAR(50) UNIQUE;

-- Modification de la table aeroports (ajout colonne code)
ALTER TABLE aeroports ADD COLUMN code VARCHAR(50) UNIQUE;

-- Ajout de la table parametres
CREATE TABLE parametres (
    id_parametre VARCHAR(50),
    cle VARCHAR(50) NOT NULL,
    valeur VARCHAR(50) NOT NULL,
    unite VARCHAR(20),
    description TEXT,
    PRIMARY KEY (id_parametre),
    UNIQUE (cle)
);

INSERT INTO parametres (id_parametre, cle, valeur, unite, description) VALUES
('PARAM001', 'vitesse_moyenne', '60', 'km/h', 'Vitesse moyenne des véhicules'),
('PARAM002', 'temps_attente', '15', 'minutes', 'Temps d''attente par arrêt');

CREATE SEQUENCE seq_parametres START 1;

CREATE OR REPLACE FUNCTION trg_generate_parametre_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_parametre IS NULL THEN
      NEW.id_parametre := 'PAR' || LPAD(nextval('seq_parametres')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_parametres
    BEFORE INSERT ON parametres
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_parametre_id();

-- Ajout de la table distances
CREATE TABLE distances (
    id_distance VARCHAR(50),
    lieu_from VARCHAR(50) NOT NULL,
    lieu_to VARCHAR(50) NOT NULL,
    distance_km NUMERIC(10, 2) NOT NULL,
    PRIMARY KEY (id_distance),
    UNIQUE (lieu_from, lieu_to),
    CHECK (lieu_from != lieu_to)
);

CREATE SEQUENCE seq_distances START 1;

CREATE OR REPLACE FUNCTION trg_generate_distance_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_distance IS NULL THEN
      NEW.id_distance := 'DIS' || LPAD(nextval('seq_distances')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_distances
    BEFORE INSERT ON distances
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_distance_id();

-- Ajout de la table trajets
CREATE TABLE trajets (
    id_trajet VARCHAR(50),
    id_voiture VARCHAR(50) NOT NULL,
    id_aeroport_depart VARCHAR(50) NOT NULL,
    id_aeroport_retour VARCHAR(50) NOT NULL,
    date_trajet DATE NOT NULL,
    heure_depart TIME NOT NULL,
    heure_arrivee_estimee TIME NOT NULL,
    distance_totale NUMERIC(10, 2),
    nombre_passagers_total INTEGER,
    created_at TIMESTAMP DEFAULT NOW(),
    PRIMARY KEY (id_trajet),
    FOREIGN KEY (id_voiture) REFERENCES voitures (id_voiture),
    FOREIGN KEY (id_aeroport_depart) REFERENCES aeroports (id_aeroport),
    FOREIGN KEY (id_aeroport_retour) REFERENCES aeroports (id_aeroport)
);

CREATE SEQUENCE seq_trajets START 1;

CREATE OR REPLACE FUNCTION trg_generate_trajet_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_trajet IS NULL THEN
      NEW.id_trajet := 'TRA' || LPAD(nextval('seq_trajets')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_trajets
    BEFORE INSERT ON trajets
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_trajet_id();

-- Ajout de la table arrets_trajet
CREATE TABLE arrets_trajet (
    id_arret VARCHAR(50),
    id_trajet VARCHAR(50) NOT NULL,
    id_hotel VARCHAR(50) NOT NULL,
    ordre_passage INTEGER NOT NULL,
    heure_arrivee TIME NOT NULL,
    heure_depart TIME NOT NULL,
    PRIMARY KEY (id_arret),
    FOREIGN KEY (id_trajet) REFERENCES trajets (id_trajet),
    FOREIGN KEY (id_hotel) REFERENCES hotels (id_hotel),
    UNIQUE (id_trajet, ordre_passage)
);

CREATE SEQUENCE seq_arrets_trajet START 1;

CREATE OR REPLACE FUNCTION trg_generate_arret_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_arret IS NULL THEN
      NEW.id_arret := 'ARR' || LPAD(nextval('seq_arrets_trajet')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_arrets_trajet
    BEFORE INSERT ON arrets_trajet
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_arret_id();

-- Ajout de la table reservations_trajets
CREATE TABLE reservations_trajets (
    id_resa_trajet VARCHAR(50),
    id_resa VARCHAR(50) NOT NULL,
    id_trajet VARCHAR(50) NOT NULL,
    id_arret VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_resa_trajet),
    FOREIGN KEY (id_resa) REFERENCES reservations (id_resa),
    FOREIGN KEY (id_trajet) REFERENCES trajets (id_trajet),
    FOREIGN KEY (id_arret) REFERENCES arrets_trajet (id_arret),
    UNIQUE (id_resa)
);

CREATE SEQUENCE seq_reservations_trajets START 1;

CREATE OR REPLACE FUNCTION trg_generate_resa_trajet_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_resa_trajet IS NULL THEN
      NEW.id_resa_trajet := 'RTR' || LPAD(nextval('seq_reservations_trajets')::TEXT, 4, '0');
   END IF;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_reservations_trajets
    BEFORE INSERT ON reservations_trajets
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_resa_trajet_id();
