# Sprints 2 & 3 - To-Do Lists

## Liste des Membres:
- ETU003659 (TL)
- ETU003248 (Dev)
- ETU003301 (Dev)

---

## Sprint 2 : CRUD Véhicules et Sécurisation API

### Type de changement
**Nouvelles fonctionnalités** - Aucune modification du code Sprint 1

---

### Back-Office:

#### Base: 
- Création des tables nécessaires:
  - Table `tokens`:
    ```sql
    CREATE TABLE tokens (
        id_token VARCHAR(50),
        token VARCHAR(14) NOT NULL,
        date_expiration TIMESTAMP NOT NULL,
        id_user VARCHAR(50) NOT NULL,
        PRIMARY KEY (id_token),
        UNIQUE (token),
        FOREIGN KEY (id_user) REFERENCES users (id_user)
    );
    ```
  
  - Table `voitures` déjà existante (pas de modification)
  
- Programme main Java pour insérer des tokens de test

#### Métier:
- Création des classes nécessaires avec les attributs et constructeurs:
  - `Voiture` (attributs: id_voiture, marque, modele, immatricule, capacite_place, vitesse_max, vitesse_moyenne, conso_par_km, type_carburant)
  - `Token` (attributs: id_token, token, date_expiration, id_user)

- Création fonctions CRUD dans la classe Voiture:
  - `save(Connection c)` - INSERT
  - `update(Connection c)` - UPDATE
  - `delete(Connection c, String id)` - DELETE
  - `findAll(Connection c)` - SELECT ALL
  - `findById(Connection c, String id)` - SELECT BY ID

- Création fonctions dans la classe Token:
  - `findByToken(Connection c, String token)` - recherche par token
  - `isValid()` - vérification date expiration

#### Affichage:
- Création de pages pour CRUD véhicules:
  - `/voiture/list.jsp`:
    - Tableau listant tous les véhicules
    - Colonnes: référence, marque, modèle, nb places, type carburant, actions
    - Boutons: Modifier, Supprimer, Ajouter nouveau
  
  - `/voiture/insert.jsp`:
    - Formulaire d'ajout avec tous les champs
    - Liste déroulante pour type_carburant (D=Diesel, Es=Essence, H=Hybride, El=Électrique)
    - Bouton Submit
  
  - `/voiture/update.jsp`:
    - Formulaire pré-rempli pour modification
    - Même structure que insert.jsp

- Ajout de CSS minimaliste

#### Sécurité:
- Création d'un filtre `TokenValidationFilter`:
  - Intercepte tous les appels aux API `/api/*`
  - Vérifie la présence du token dans le header `Authorization: Bearer {token}`
  - Valide le token et sa date d'expiration
  - Retourne 401 (Unauthorized) si invalide

- Sécurisation de l'API existante `/api/reservation/{idClient}`

#### Controller:
- Création de `VoitureController` exposé pour:
  - `/voiture/list` - afficher la liste
  - `/voiture/insert` - afficher formulaire ajout
  - `/voiture/update` - afficher formulaire modification
  - `/voiture/delete` - supprimer un véhicule
  - `/voiture/save` - enregistrer (POST)

---

### Front-Office:

#### Configuration:
- Création de fichier `config.js`:
  - Constante `TOKEN` (14 caractères)
  - Constante `BASE_URL` pour les API

- Création de fonction utilitaire `fetchWithToken(url)`:
  - Ajoute automatiquement le token dans le header
  - Gestion des erreurs 401 (token invalide/expiré)

#### Affichage:
- Modification de `/reservation/list.html`:
  - Utilisation de `fetchWithToken()` pour les appels API
  - Header: `Authorization: Bearer ${API_CONFIG.TOKEN}`

---

## Sprint 3 : Assignation Véhicules aux Réservations (Aller-Retour)

### Type de changement
**Nouvelle fonctionnalité majeure** - Extension du système avec calcul de trajets

---

### Back-Office:

#### Base:
- Création des tables nécessaires:

  - Table `parametres` (insertion de paramètres, pas de CRUD):
    ```sql
    CREATE TABLE parametres (
        id_parametre VARCHAR(50),
        cle VARCHAR(50) NOT NULL,
        valeur VARCHAR(50) NOT NULL,
        unite VARCHAR(20),
        description TEXT,
        PRIMARY KEY (id_parametre),
        UNIQUE (cle)
    );
    ```
    - Insérer: `vitesse_moyenne` (en km/h)
    - Insérer: `temps_attente` (en minutes)

  - Table `distances`:
    ```sql
    CREATE TABLE distances (
        id_distance VARCHAR(50),
        lieu_from VARCHAR(50) NOT NULL, -- code_aeroport ou code_hotel
        lieu_to VARCHAR(50) NOT NULL,
        distance_km NUMERIC(10, 2) NOT NULL,
        PRIMARY KEY (id_distance),
        UNIQUE (lieu_from, lieu_to),
        CHECK (lieu_from != lieu_to)
    );
    ```
    - Script d'insertion des distances entre aéroports et hôtels

  - Table `trajets`:
    ```sql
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
    ```

  - Table `arrets_trajet`:
    ```sql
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
    ```

  - Table `reservations_trajets`:
    ```sql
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
    ```

- Modification de la table hotels:
  - Ajouter colonne `code VARCHAR(50) UNIQUE`
  - Mise à jour des codes existants

#### Métier:
- Création des classes nécessaires avec les attributs et constructeurs:
  - `Parametre` (attributs: id_parametre, cle, valeur, unite, description)
  - `Distance` (attributs: id_distance, lieu_from, lieu_to, distance_km)
  - `Trajet` (attributs: id_trajet, voiture, aeroport_depart, aeroport_retour, date_trajet, heure_depart, heure_arrivee_estimee, distance_totale, nombre_passagers_total, List<ArretTrajet> arrets, List<Reservation> reservations)
  - `ArretTrajet` (attributs: id_arret, id_trajet, hotel, ordre_passage, heure_arrivee, heure_depart)

- Création fonction `save(Connection c)` dans les classes:
  - `Trajet.save(Connection c)`
  - `ArretTrajet.save(Connection c)`

- Création fonctions utilitaires dans les classes:
  - `Parametre.getValueByCle(Connection c, String cle)`
  - `Distance.getDistance(Connection c, String from, String to)`
  - `Reservation.findByDate(Connection c, Date date)`

#### Service d'Assignation:
- Création de la classe `AssignationService` avec les méthodes:

  1. **`assignerVehicules(Connection c, Date dateResa)`**:
     - Récupère toutes les réservations pour une date
     - Récupère tous les véhicules disponibles
     - Groupe les réservations par aéroport de départ
     - Applique l'algorithme d'assignation
     - Retourne: Liste de trajets générés + Liste de réservations non assignées

  2. **`choisirVehicule(List<Voiture> disponibles, int nbrPassagers)`**:
     - **Règle 1**: Capacité >= nombre passagers (minimum d'écart)
     - **Règle 2**: Si égalité, privilégier type_carburant = 'D' (Diesel)
     - **Règle 3**: Sinon, choix aléatoire

  3. **`organiserParDistance(Connection c, List<Reservation> resas, String aeroportCode)`**:
     - Trie les réservations par distance croissante depuis l'aéroport
     - Utilise la table `distances`
     - Retourne: Liste ordonnée (le plus proche en premier)

  4. **`calculerDistance(Connection c, List<String> lieux)`**:
     - Calcule la distance totale: aéroport → hotel1 → hotel2 → ... → aéroport
     - Somme des distances entre chaque lieu consécutif

  5. **`calculerHeureArrivee(Time heureDepart, double distance, double vitesseMoyenne, int tempsAttenteMin)`**:
     - Temps de trajet = distance / vitesse_moyenne
     - Ajoute temps d'attente par arrêt
     - Retourne l'heure d'arrivée calculée

  6. **`grouperParAeroport(List<Reservation> reservations)`**:
     - Groupe les réservations par aéroport de départ

  7. **`grouperParHeureSimilaire(List<Reservation> reservations)`**:
     - Groupe les réservations par fenêtre horaire (ex: 30 minutes)

#### Affichage:
- Création de page pour lancer l'assignation:
  - `/assignation/interface.jsp`:
    - Formulaire avec un seul champ: Date
    - Bouton "Générer les trajets"

- Création de page pour afficher les résultats:
  - `/assignation/resultat.jsp`:
    - **Section 1: Trajets générés**
      - Tableau des trajets avec véhicule assigné
      - Colonnes: Véhicule (marque/modèle), Lieu départ (aéroport), Heure départ, Lieu arrivée (aéroport), Heure arrivée estimée
      - Pour chaque trajet:
        - Liste des arrêts intermédiaires (hôtels) avec heures
        - Liste des réservations associées
        - Distance totale parcourue
    
    - **Section 2: Réservations non assignées**
      - Tableau des réservations sans véhicule
      - Colonnes: ID réservation, Client, Nombre de personnes, Hôtel, Heure
      - Message: "Aucun véhicule disponible avec capacité suffisante"

- Ajout de CSS pour la présentation

#### Controller:
- Création de `AssignationController` exposé pour:
  - GET `/assignation/interface` - afficher le formulaire
  - POST `/assignation/generer` - générer les trajets
    - Paramètre: date
    - Appelle `AssignationService.assignerVehicules()`
    - Sauvegarde les trajets en base
    - Sauvegarde les associations reservations_trajets
    - Redirige vers `/assignation/resultat.jsp`

---

### Front-Office (si nécessaire):

#### Affichage:
- Création de page pour afficher les trajets d'un client:
  - `/trajet/list.html`:
    - Affiche les trajets associés aux réservations du client
    - Informations: véhicule, heure départ, heure arrivée, distance

#### Métier:
- Création de controller pour récupérer les trajets via API:
  - `/api/trajets/{idClient}`:
    - Retourne: `List<Trajet>` avec les trajets du client
    - Protégé par token (utilise `fetchWithToken()`)

---

## Règles de Gestion - Sprint 3

### Assignation de véhicule:
1. Le véhicule doit avoir une capacité >= nombre de passagers
2. Choisir le véhicule avec la capacité la plus proche (minimum d'écart)
3. Si plusieurs véhicules ont la même capacité minimale, privilégier le Diesel (type_carburant = 'D')
4. Sinon, choix aléatoire parmi les véhicules de même capacité

### Organisation des arrêts:
1. Si plusieurs réservations pour le même aéroport, les grouper par heure similaire
2. Organiser les arrêts par distance croissante depuis l'aéroport
3. Le lieu le plus proche est visité en premier
4. Retour à l'aéroport après avoir déposé tous les clients

### Calcul des horaires:
1. Temps de trajet = distance (km) / vitesse_moyenne (km/h)
2. Ajouter temps_attente (minutes) à chaque arrêt
3. Heure d'arrivée = heure_depart + temps_trajet + (nombre_arrets × temps_attente)

---

## Notes Importantes

### Sprint 2:
- Les tokens ont une durée de validité limitée (date_expiration)
- Le token est transmis dans le header: `Authorization: Bearer {token}`
- Types de carburant: D=Diesel, Es=Essence, H=Hybride, El=Électrique

### Sprint 3:
- Les paramètres (vitesse_moyenne, temps_attente) sont insérés manuellement, pas de CRUD
- Les distances doivent être symétriques: si distance(A→B) = 25km, alors distance(B→A) = 25km
- Un trajet est toujours un aller-retour: aéroport → hôtels → aéroport
- Si aucun véhicule ne peut accueillir une réservation, elle reste non assignée

---

**Document généré le 28 février 2026**
