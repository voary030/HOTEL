<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nouvelle Réservation - Hôtel</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
        }
        
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: white;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.2);
            overflow: hidden;
        }
        
        .header {
            background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
            color: white;
            padding: 25px;
            text-align: center;
        }
        
        .header h1 {
            font-size: 1.8rem;
            margin-bottom: 5px;
        }
        
        .header p {
            opacity: 0.8;
            font-size: 0.9rem;
        }
        
        .form-container {
            padding: 30px;
        }
        
        .form-group {
            margin-bottom: 20px;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 600;
            color: #2c3e50;
        }
        
        .form-group label .required {
            color: #e74c3c;
        }
        
        .form-group input,
        .form-group select {
            width: 100%;
            padding: 12px 15px;
            border: 2px solid #e1e8ed;
            border-radius: 8px;
            font-size: 1rem;
            transition: border-color 0.3s, box-shadow 0.3s;
        }
        
        .form-group input:focus,
        .form-group select:focus {
            outline: none;
            border-color: #667eea;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
        }
        
        .form-row {
            display: flex;
            gap: 15px;
        }
        
        .form-row .form-group {
            flex: 1;
        }
        
        .hotel-search-container {
            position: relative;
        }
        
        .hotel-search-results {
            position: absolute;
            top: 100%;
            left: 0;
            right: 0;
            background: white;
            border: 2px solid #e1e8ed;
            border-top: none;
            border-radius: 0 0 8px 8px;
            max-height: 200px;
            overflow-y: auto;
            display: none;
            z-index: 100;
        }
        
        .hotel-search-results.active {
            display: block;
        }
        
        .hotel-item {
            padding: 12px 15px;
            cursor: pointer;
            border-bottom: 1px solid #f0f0f0;
            transition: background 0.2s;
        }
        
        .hotel-item:hover {
            background: #f8f9fa;
        }
        
        .hotel-item .hotel-name {
            font-weight: 600;
            color: #2c3e50;
        }
        
        .hotel-item .hotel-ville {
            font-size: 0.85rem;
            color: #7f8c8d;
        }
        
        .selected-hotel {
            background: #e8f4fd;
            padding: 10px 15px;
            border-radius: 8px;
            margin-top: 10px;
            display: none;
        }
        
        .selected-hotel.active {
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        
        .selected-hotel .remove-btn {
            background: #e74c3c;
            color: white;
            border: none;
            padding: 5px 10px;
            border-radius: 5px;
            cursor: pointer;
        }
        
        .btn-submit {
            width: 100%;
            padding: 15px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 1.1rem;
            font-weight: 600;
            cursor: pointer;
            transition: transform 0.2s, box-shadow 0.2s;
        }
        
        .btn-submit:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        
        .btn-submit:active {
            transform: translateY(0);
        }
        
        .info-box {
            background: #fff3cd;
            border: 1px solid #ffc107;
            border-radius: 8px;
            padding: 15px;
            margin-bottom: 20px;
        }
        
        .info-box strong {
            color: #856404;
        }
        
        .success-message {
            background: #d4edda;
            border: 1px solid #28a745;
            color: #155724;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            display: none;
        }
        
        .error-message {
            background: #f8d7da;
            border: 1px solid #dc3545;
            color: #721c24;
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            display: none;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Nouvelle Réservation</h1>
            <p>Remplissez les informations pour créer une réservation</p>
        </div>
        
        <div class="form-container">
            <div class="success-message" id="successMessage">
                Réservation enregistrée avec succès !
            </div>
            
            <div class="error-message" id="errorMessage">
                Une erreur est survenue lors de l'enregistrement.
            </div>
            
            <form id="reservationForm" method="POST" action="${pageContext.request.contextPath}/reservation/save">
                
                <!-- Date de réservation -->
                <div class="form-group">
                    <label for="dateResa">Date de Réservation <span class="required">*</span></label>
                    <input type="date" id="dateResa" name="resa.dateResa" required>
                </div>
                
                <!-- Date et heure d'arrivée -->
                <div class="form-group">
                    <label for="dateHeureArrivee">Date et Heure d'Arrivée <span class="required">*</span></label>
                    <input type="datetime-local" id="dateHeureArrivee" name="resa.dateHeureArrivee" required>
                </div>
                
                <!-- Sélection de l'hôtel -->
                <div class="form-group">
                    <label for="hotelSearch">Rechercher un Hôtel <span class="required">*</span></label>
                    <div class="hotel-search-container">
                        <input type="text" id="hotelSearch" placeholder="Tapez pour rechercher un hôtel..." autocomplete="off">
                        <div class="hotel-search-results" id="hotelResults"></div>
                    </div>
                    <input type="hidden" id="idHotel" name="resa.idHotel" required>
                    <div class="selected-hotel" id="selectedHotel">
                        <span id="selectedHotelName"></span>
                        <button type="button" class="remove-btn" onclick="removeSelectedHotel()">✕</button>
                    </div>
                </div>
                
                <!-- Aéroport d'arrivée -->
                <div class="form-group">
                    <label for="idAeroport">Aéroport d'Arrivée <span class="required">*</span></label>
                    <select id="idAeroport" name="resa.idAeroport" required>
                        <option value="">-- Sélectionner un aéroport --</option>
                        <!-- Les options seront chargées dynamiquement -->
                    </select>
                </div>
                
                <!-- Nombre de personnes -->
                <div class="form-group">
                    <label for="nombrePersonne">Nombre de Personnes <span class="required">*</span></label>
                    <input type="number" id="nombrePersonne" name="resa.nombrePersonne" min="1" max="20" value="1" required>
                </div>
                
                <!-- ID Client (caché ou à sélectionner) -->
                <div class="form-group">
                    <label for="idClient">Client <span class="required">*</span></label>
                    <select id="idClient" name="resa.idClient" required>
                        <option value="">-- Sélectionner un client --</option>
                        <!-- Les options seront chargées dynamiquement -->
                    </select>
                </div>
                
                <!-- Bouton Submit -->
                <button type="submit" class="btn-submit">
                    Enregistrer la Réservation
                </button>
            </form>
        </div>
    </div>
    
    <script>
        // Charger les données au démarrage
        document.addEventListener('DOMContentLoaded', function() {
            loadAeroports();
            loadClients();
            
            // Définir la date minimale comme aujourd'hui
            const today = new Date().toISOString().split('T')[0];
            document.getElementById('dateResa').min = today;
            document.getElementById('dateResa').value = today;
        });
        
        // Charger les aéroports
        function loadAeroports() {
            fetch('${pageContext.request.contextPath}/api/aeroports')
                .then(response => response.json())
                .then(data => {
                    const select = document.getElementById('idAeroport');
                    data.forEach(aeroport => {
                        const option = document.createElement('option');
                        option.value = aeroport.idAeroport;
                        option.textContent = aeroport.nom + ' - ' + (aeroport.ville ? aeroport.ville.nomVille : '');
                        select.appendChild(option);
                    });
                })
                .catch(error => console.error('Erreur chargement aéroports:', error));
        }
        
        // Charger les clients
        function loadClients() {
            fetch('${pageContext.request.contextPath}/api/clients')
                .then(response => response.json())
                .then(data => {
                    const select = document.getElementById('idClient');
                    data.forEach(client => {
                        const option = document.createElement('option');
                        option.value = client.idClient;
                        const nomComplet = client.personne ? 
                            (client.personne.prenom + ' ' + client.personne.nom) : 
                            client.idClient;
                        option.textContent = nomComplet;
                        select.appendChild(option);
                    });
                })
                .catch(error => console.error('Erreur chargement clients:', error));
        }
        
        // Recherche d'hôtels
        const hotelSearchInput = document.getElementById('hotelSearch');
        const hotelResults = document.getElementById('hotelResults');
        let searchTimeout;
        
        hotelSearchInput.addEventListener('input', function() {
            clearTimeout(searchTimeout);
            const query = this.value.trim();
            
            if (query.length < 2) {
                hotelResults.classList.remove('active');
                return;
            }
            
            searchTimeout = setTimeout(() => {
                fetch('${pageContext.request.contextPath}/api/hotels/search?q=' + encodeURIComponent(query))
                    .then(response => response.json())
                    .then(data => {
                        hotelResults.innerHTML = '';
                        if (data.length > 0) {
                            data.forEach(hotel => {
                                const div = document.createElement('div');
                                div.className = 'hotel-item';
                                div.innerHTML = `
                                    <div class="hotel-name">${hotel.nomHotel}</div>
                                    <div class="hotel-ville">${hotel.ville ? hotel.ville.nomVille : ''}</div>
                                `;
                                div.onclick = () => selectHotel(hotel);
                                hotelResults.appendChild(div);
                            });
                            hotelResults.classList.add('active');
                        } else {
                            hotelResults.innerHTML = '<div class="hotel-item">Aucun hôtel trouvé</div>';
                            hotelResults.classList.add('active');
                        }
                    })
                    .catch(error => console.error('Erreur recherche hôtels:', error));
            }, 300);
        });
        
        // Sélectionner un hôtel
        function selectHotel(hotel) {
            document.getElementById('idHotel').value = hotel.idHotel;
            document.getElementById('selectedHotelName').textContent = 
                hotel.nomHotel + (hotel.ville ? ' - ' + hotel.ville.nomVille : '');
            document.getElementById('selectedHotel').classList.add('active');
            hotelResults.classList.remove('active');
            hotelSearchInput.value = '';
        }
        
        // Supprimer la sélection d'hôtel
        function removeSelectedHotel() {
            document.getElementById('idHotel').value = '';
            document.getElementById('selectedHotel').classList.remove('active');
        }
        
        // Fermer les résultats si on clique ailleurs
        document.addEventListener('click', function(e) {
            if (!e.target.closest('.hotel-search-container')) {
                hotelResults.classList.remove('active');
            }
        });
        
        // Soumission du formulaire
        document.getElementById('reservationForm').addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Vérifier que l'hôtel est sélectionné
            if (!document.getElementById('idHotel').value) {
                alert('Veuillez sélectionner un hôtel');
                return;
            }
            
            const formData = new FormData(this);
            
            fetch(this.action, {
                method: 'POST',
                body: formData
            })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    document.getElementById('successMessage').style.display = 'block';
                    document.getElementById('errorMessage').style.display = 'none';
                    this.reset();
                    removeSelectedHotel();
                } else {
                    document.getElementById('errorMessage').textContent = data.message || 'Une erreur est survenue';
                    document.getElementById('errorMessage').style.display = 'block';
                    document.getElementById('successMessage').style.display = 'none';
                }
            })
            .catch(error => {
                document.getElementById('errorMessage').style.display = 'block';
                document.getElementById('successMessage').style.display = 'none';
                console.error('Erreur:', error);
            });
        });
    </script>
</body>
</html>
