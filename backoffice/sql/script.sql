CREATE TABLE voitures (
    id_voiture VARCHAR(50),
    marque VARCHAR(50),
    modele VARCHAR(50),
    immatricule VARCHAR(50),
    capacite_place INTEGER,
    vitesse_max NUMERIC(15, 2),
    vitesse_moyenne NUMERIC(15, 2),
    conso_par_km NUMERIC(15, 2),
    type_carburant VARCHAR(50),
    PRIMARY KEY (id_voiture)
);

CREATE TABLE genres (
    id_genre VARCHAR(50),
    libelle VARCHAR(50),
    code VARCHAR(50),
    PRIMARY KEY (id_genre),
    UNIQUE (code)
);

CREATE TABLE regions (
    id_region VARCHAR(50),
    nom_region VARCHAR(50),
    code VARCHAR(50),
    PRIMARY KEY (id_region),
    UNIQUE (code)
);

CREATE TABLE villes (
    id_ville VARCHAR(50),
    nom_ville VARCHAR(50),
    code VARCHAR(50),
    id_region VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_ville),
    UNIQUE (code),
    FOREIGN KEY (id_region) REFERENCES regions (id_region)
);

CREATE TABLE hotels (
    id_hotel VARCHAR(50),
    nom VARCHAR(50),
    code VARCHAR(50),
    id_ville VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_hotel),
    UNIQUE (code),
    FOREIGN KEY (id_ville) REFERENCES villes (id_ville)
);

CREATE TABLE aeroports (
    id_aeroport VARCHAR(50),
    nom VARCHAR(50),
    code VARCHAR(50),
    id_ville VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_aeroport),
    UNIQUE (code),
    FOREIGN KEY (id_ville) REFERENCES villes (id_ville)
);

CREATE TABLE roles (
    id_role VARCHAR(50),
    libelle VARCHAR(50),
    code VARCHAR(50),
    PRIMARY KEY (id_role),
    UNIQUE (code)
);

CREATE TABLE personnes (
    id_personne VARCHAR(50),
    nom VARCHAR(50),
    prenom VARCHAR(50),
    date_naissance DATE,
    telephone VARCHAR(50),
    email VARCHAR(50),
    id_genre VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_personne),
    UNIQUE (email),
    FOREIGN KEY (id_genre) REFERENCES genres (id_genre)
);

CREATE TABLE chauffeurs (
    id_chauffeur VARCHAR(50),
    date_embauche DATE,
    is_actif BOOLEAN DEFAULT TRUE,
    id_personne VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_chauffeur),
    UNIQUE (id_personne),
    FOREIGN KEY (id_personne) REFERENCES personnes (id_personne)
);

CREATE TABLE clients (
    id_client VARCHAR(50),
    created_at TIMESTAMP,
    id_personne VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_client),
    UNIQUE (id_personne),
    FOREIGN KEY (id_personne) REFERENCES personnes (id_personne)
);

CREATE TABLE users (
    id_user VARCHAR(50),
    username VARCHAR(50),
    password VARCHAR(255),
    is_actif BOOLEAN DEFAULT TRUE,
    id_personne VARCHAR(50) NOT NULL,
    id_role VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_user),
    FOREIGN KEY (id_personne) REFERENCES personnes (id_personne),
    FOREIGN KEY (id_role) REFERENCES roles (id_role)
);

CREATE TABLE reservations (
    id_resa VARCHAR(50),
    date_resa DATE,
    nombre_personne INTEGER,
    heure_arrivee TIME,
    id_client VARCHAR(50) NOT NULL,
    id_aeroport_depart VARCHAR(50) NOT NULL,
    id_hotel_arrivee VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_resa),
    FOREIGN KEY (id_client) REFERENCES clients (id_client),
    FOREIGN KEY (id_aeroport_depart) REFERENCES aeroports (id_aeroport),
    FOREIGN KEY (id_hotel_arrivee) REFERENCES hotels (id_hotel)
);

CREATE TABLE tokens (
    id_token VARCHAR(50),
    token VARCHAR(14) NOT NULL,
    date_expiration TIMESTAMP NOT NULL,
    id_user VARCHAR(50) NOT NULL,
    PRIMARY KEY (id_token),
    UNIQUE (token),
    FOREIGN KEY (id_user) REFERENCES users (id_user)
);

CREATE TABLE parametres (
    id_parametre VARCHAR(50),
    cle VARCHAR(50) NOT NULL,
    valeur VARCHAR(50) NOT NULL,
    unite VARCHAR(20),
    description TEXT,
    PRIMARY KEY (id_parametre),
    UNIQUE (cle)
);

CREATE TABLE distances (
    id_distance VARCHAR(50),
    lieu_from VARCHAR(50) NOT NULL,
    lieu_to VARCHAR(50) NOT NULL,
    distance_km NUMERIC(10, 2) NOT NULL,
    PRIMARY KEY (id_distance),
    UNIQUE (lieu_from, lieu_to),
    CHECK (lieu_from != lieu_to)
);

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