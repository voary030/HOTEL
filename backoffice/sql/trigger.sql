-- ===============================
-- VOITURES
-- ===============================
CREATE SEQUENCE seq_voitures START 1;

CREATE OR REPLACE FUNCTION trg_generate_voiture_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_voiture IS NULL THEN
      NEW.id_voiture := 'VOI' || LPAD(nextval('seq_voitures')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_voitures
    BEFORE INSERT ON voitures
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_voiture_id();


-- ===============================
-- GENRES
-- ===============================
CREATE SEQUENCE seq_genres START 1;

CREATE OR REPLACE FUNCTION trg_generate_genre_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_genre IS NULL THEN
      NEW.id_genre := 'GEN' || LPAD(nextval('seq_genres')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_genres
    BEFORE INSERT ON genres
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_genre_id();


-- ===============================
-- REGIONS
-- ===============================
CREATE SEQUENCE seq_regions START 1;

CREATE OR REPLACE FUNCTION trg_generate_region_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_region IS NULL THEN
      NEW.id_region := 'REG' || LPAD(nextval('seq_regions')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_regions
    BEFORE INSERT ON regions
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_region_id();


-- ===============================
-- VILLES
-- ===============================
CREATE SEQUENCE seq_villes START 1;

CREATE OR REPLACE FUNCTION trg_generate_ville_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_ville IS NULL THEN
      NEW.id_ville := 'VIL' || LPAD(nextval('seq_villes')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_villes
    BEFORE INSERT ON villes
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_ville_id();


-- ===============================
-- HOTELS
-- ===============================
CREATE SEQUENCE seq_hotels START 1;

CREATE OR REPLACE FUNCTION trg_generate_hotel_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_hotel IS NULL THEN
      NEW.id_hotel := 'HOT' || LPAD(nextval('seq_hotels')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_hotels
    BEFORE INSERT ON hotels
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_hotel_id();


-- ===============================
-- AEROPORTS
-- ===============================
CREATE SEQUENCE seq_aeroports START 1;

CREATE OR REPLACE FUNCTION trg_generate_aeroport_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_aeroport IS NULL THEN
      NEW.id_aeroport := 'AER' || LPAD(nextval('seq_aeroports')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_aeroports
    BEFORE INSERT ON aeroports
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_aeroport_id();


-- ===============================
-- ROLES
-- ===============================
CREATE SEQUENCE seq_roles START 1;

CREATE OR REPLACE FUNCTION trg_generate_role_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_role IS NULL THEN
      NEW.id_role := 'ROL' || LPAD(nextval('seq_roles')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_roles
    BEFORE INSERT ON roles
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_role_id();


-- ===============================
-- PERSONNES
-- ===============================
CREATE SEQUENCE seq_personnes START 1;

CREATE OR REPLACE FUNCTION trg_generate_personne_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_personne IS NULL THEN
      NEW.id_personne := 'PER' || LPAD(nextval('seq_personnes')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_personnes
    BEFORE INSERT ON personnes
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_personne_id();


-- ===============================
-- CHAUFFEURS
-- ===============================
CREATE SEQUENCE seq_chauffeurs START 1;

CREATE OR REPLACE FUNCTION trg_generate_chauffeur_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_chauffeur IS NULL THEN
      NEW.id_chauffeur := 'CHA' || LPAD(nextval('seq_chauffeurs')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_chauffeurs
    BEFORE INSERT ON chauffeurs
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_chauffeur_id();


-- ===============================
-- CLIENTS
-- ===============================
CREATE SEQUENCE seq_clients START 1;

CREATE OR REPLACE FUNCTION trg_generate_client_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_client IS NULL THEN
      NEW.id_client := 'CLI' || LPAD(nextval('seq_clients')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_clients
    BEFORE INSERT ON clients
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_client_id();


-- ===============================
-- USERS
-- ===============================
CREATE SEQUENCE seq_users START 1;

CREATE OR REPLACE FUNCTION trg_generate_user_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_user IS NULL THEN
      NEW.id_user := 'USE' || LPAD(nextval('seq_users')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_users
    BEFORE INSERT ON users
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_user_id();


-- ===============================
-- RESERVATIONS
-- ===============================
CREATE SEQUENCE seq_reservations START 1;

CREATE OR REPLACE FUNCTION trg_generate_reservation_id()
RETURNS TRIGGER AS $$
BEGIN
   IF NEW.id_resa IS NULL THEN
      NEW.id_resa := 'RES' || LPAD(nextval('seq_reservations')::TEXT, 4, '0');
END IF;
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER before_insert_reservations
    BEFORE INSERT ON reservations
    FOR EACH ROW
    EXECUTE FUNCTION trg_generate_reservation_id();


-- =====================================================
-- SPRINT 2 : Sécurisation API
-- =====================================================

-- ===============================
-- TOKENS
-- ===============================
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

-- ===============================
-- PARAMETRES
-- ===============================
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


-- ===============================
-- DISTANCES
-- ===============================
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


-- ===============================
-- TRAJETS
-- ===============================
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


-- ===============================
-- ARRETS_TRAJET
-- ===============================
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


-- ===============================
-- RESERVATIONS_TRAJETS
-- ===============================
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
