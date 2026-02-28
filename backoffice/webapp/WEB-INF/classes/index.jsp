<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Hotel Back-Office - Accueil</title>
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
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        
        .container {
            background: white;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
            max-width: 800px;
            width: 100%;
            overflow: hidden;
        }
        
        .header {
            background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
            color: white;
            padding: 40px;
            text-align: center;
        }
        
        .header h1 {
            font-size: 2.5rem;
            margin-bottom: 10px;
        }
        
        .header p {
            opacity: 0.9;
            font-size: 1.1rem;
        }
        
        .content {
            padding: 40px;
        }
        
        .section {
            margin-bottom: 35px;
        }
        
        .section h2 {
            color: #2c3e50;
            font-size: 1.5rem;
            margin-bottom: 20px;
            padding-bottom: 10px;
            border-bottom: 3px solid #667eea;
        }
        
        .links {
            display: flex;
            flex-direction: column;
            gap: 12px;
        }
        
        .link-item {
            display: flex;
            align-items: center;
            padding: 15px 20px;
            background: #f8f9fa;
            border-radius: 10px;
            text-decoration: none;
            color: #2c3e50;
            transition: all 0.3s;
            border-left: 4px solid #667eea;
        }
        
        .link-item:hover {
            background: #667eea;
            color: white;
            transform: translateX(5px);
            box-shadow: 0 5px 15px rgba(102, 126, 234, 0.3);
        }
        
        .link-item .icon {
            font-size: 1.5rem;
            margin-right: 15px;
        }
        
        .link-item .text {
            flex: 1;
        }
        
        .link-item .title {
            font-weight: 600;
            font-size: 1rem;
            margin-bottom: 3px;
        }
        
        .link-item .desc {
            font-size: 0.85rem;
            opacity: 0.7;
        }
        
        .badge {
            background: #e8f4fd;
            color: #3498db;
            padding: 4px 12px;
            border-radius: 20px;
            font-size: 0.75rem;
            font-weight: 600;
        }
        
        .link-item:hover .badge {
            background: white;
            color: #667eea;
        }
        
        .info-box {
            background: #fff3cd;
            border: 1px solid #ffc107;
            border-radius: 10px;
            padding: 15px 20px;
            margin-top: 30px;
        }
        
        .info-box strong {
            color: #856404;
        }
        
        @media (max-width: 600px) {
            .header h1 {
                font-size: 1.8rem;
            }
            
            .content {
                padding: 25px;
            }
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>🏨 Hotel Back-Office</h1>
            <p>Système de Gestion des Réservations - Sprint 1</p>
        </div>
        
        <div class="content">
            <!-- Pages Web -->
            <div class="section">
                <h2>📱 Pages Web</h2>
                <div class="links">
                    <a href="${pageContext.request.contextPath}/reservation/insert" class="link-item">
                        <span class="icon">📝</span>
                        <div class="text">
                            <div class="title">Nouvelle Réservation</div>
                            <div class="desc">Formulaire d'insertion de réservation</div>
                        </div>
                        <span class="badge">JSP</span>
                    </a>
                </div>
            </div>
            
            <!-- APIs REST -->
            <div class="section">
                <h2>🔌 APIs REST (JSON)</h2>
                <div class="links">
                    <a href="${pageContext.request.contextPath}/api/hotels" class="link-item" target="_blank">
                        <span class="icon">🏨</span>
                        <div class="text">
                            <div class="title">Liste des Hôtels</div>
                            <div class="desc">GET /api/hotels</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/api/hotels/search?q=carlton" class="link-item" target="_blank">
                        <span class="icon">🔍</span>
                        <div class="text">
                            <div class="title">Recherche d'Hôtels</div>
                            <div class="desc">GET /api/hotels/search?q=keyword</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/api/aeroports" class="link-item" target="_blank">
                        <span class="icon">✈️</span>
                        <div class="text">
                            <div class="title">Liste des Aéroports</div>
                            <div class="desc">GET /api/aeroports</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/api/clients" class="link-item" target="_blank">
                        <span class="icon">👥</span>
                        <div class="text">
                            <div class="title">Liste des Clients</div>
                            <div class="desc">GET /api/clients</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/api/reservation/CLI001" class="link-item" target="_blank">
                        <span class="icon">📋</span>
                        <div class="text">
                            <div class="title">Réservations d'un Client</div>
                            <div class="desc">GET /api/reservation/{idClient}</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                    
                    <a href="${pageContext.request.contextPath}/api/reservation/CLI001/filter?dateResa=2026-02-10" class="link-item" target="_blank">
                        <span class="icon">📅</span>
                        <div class="text">
                            <div class="title">Réservations par Date</div>
                            <div class="desc">GET /api/reservation/{idClient}/filter?dateResa=YYYY-MM-DD</div>
                        </div>
                        <span class="badge">JSON</span>
                    </a>
                </div>
            </div>
            
            <!-- Informations -->
            <div class="info-box">
                <strong>ℹ️ Note :</strong> Les APIs REST retournent des données au format JSON. 
                Utilisez un client REST (Postman, Thunder Client) ou le Front-Office pour une meilleure visualisation.
            </div>
        </div>
    </div>
</body>
</html>
