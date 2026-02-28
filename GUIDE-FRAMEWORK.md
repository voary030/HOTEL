# Framework NIRIFRAM (FrontServlet) - Guide complet

> Guide basé sur l'analyse du code source du framework (21 fichiers Java).  
> **Java requis :** 21 | **Serveur :** Apache Tomcat 10.x (Jakarta EE)

---

## Table des matières

1. [Architecture et cycle de vie d'une requête](#1-architecture-et-cycle-de-vie-dune-requête)
2. [Toutes les annotations](#2-toutes-les-annotations)
3. [Structure d'un Controller](#3-structure-dun-controller)
4. [Mapping d'URL et convention de nommage](#4-mapping-durl-et-convention-de-nommage)
5. [Paramètres : @Param, path variables, types](#5-paramètres--param-path-variables-types)
6. [Object Binding (notation pointée)](#6-object-binding-notation-pointée)
7. [Retourner du JSON avec @JSON](#7-retourner-du-json-avec-json)
8. [Retourner une vue JSP avec ModelView](#8-retourner-une-vue-jsp-avec-modelview)
9. [Session avec @Session et SessionMap](#9-session-avec-session-et-sessionmap)
10. [Autorisation : @Authorized et @Role](#10-autorisation--authorized-et-role)
11. [Upload de fichiers (Multipart)](#11-upload-de-fichiers-multipart)
12. [Configuration (application.properties)](#12-configuration-applicationproperties)
13. [Utilisation de Gson pour la sérialisation](#13-utilisation-de-gson-pour-la-sérialisation)
14. [Côté JavaScript - Consommer l'API](#14-côté-javascript---consommer-lapi)
15. [Pièges courants et solutions](#15-pièges-courants-et-solutions)
16. [Structure recommandée d'un projet](#16-structure-recommandée-dun-projet)
17. [Exemple complet d'un Controller](#17-exemple-complet-dun-controller)

---

## 1. Architecture et cycle de vie d'une requête

### Au démarrage (`init()`)
1. `UrlScanner.scan(servletContext)` → scanne **tout** `WEB-INF/classes` récursivement.
2. Seules les classes annotées `@Controller` sont retenues.
3. Deux systèmes de mapping sont construits :
   - **ActionMapping** (principal) : `HashMap<String, List<ActionMapping>>`
   - **UrlMapping** (ancien, fallback) : `List<UrlMapping>`
4. Les mappings sont affichés en console pour debug.

### Traitement d'une requête (`handleRequest`)
```
Requête HTTP
   │
   ├─ Extraction du path : fullUri - contextPath → matchPath
   │  (normalise : supprime le / terminal)
   │
   ├─ Ressource statique ? → servie directement par Tomcat (servlet "default")
   │
   ├─ ActionMapping trouvé ?
   │  ├─ OUI → vérifier auth → instancier controller → invoquer méthode → gérer retour
   │  └─ NON → UrlMapping (fallback) trouvé ?
   │        ├─ OUI → même flux
   │        └─ NON → page HTML basique avec le path
   │
   └─ Gestion du retour :
      ├─ @JSON → sérialise en JSON (enveloppe {status, code, count, data})
      ├─ ModelView → forward vers la JSP avec les attributs
      └─ Autre → text/plain avec toString()
```

### Points clés
- **Un nouveau controller est instancié à chaque requête** (pas de singleton).
- Le controller doit avoir un **constructeur par défaut sans arguments**.
- `doGet()` et `doPost()` délèguent tous les deux à `handleRequest()`.

---

## 2. Toutes les annotations

| Annotation | Cible | Attribut | Description |
|---|---|---|---|
| `@Controller` | Classe | `String value() default ""` | Marque une classe comme contrôleur (obligatoire) |
| `@GetMapping` | Méthode | `String value()` (URL) | Route pour les requêtes GET uniquement |
| `@PostMapping` | Méthode | `String value()` (URL) | Route pour les requêtes POST uniquement |
| `@Url` | Méthode | `String value()` (URL) | Route pour GET **et** POST (httpMethod = ALL) |
| `@JSON` | Méthode | aucun | Sérialise le retour en JSON au lieu de forward JSP |
| `@Param` | Paramètre | `String value()` (nom HTTP) | Lie un paramètre HTTP (query/form/path) à un argument Java |
| `@Session` | Paramètre | aucun | Injecte la session HTTP comme `Map<String, Object>` |
| `@Authorized` | Méthode | aucun | Requiert une session authentifiée |
| `@Role` | Méthode | `String value()` (nom du rôle) | Requiert un rôle spécifique (vérifie aussi l'auth) |

**Import commun :**
```java
import framework.annotations.*;
import framework.views.ModelView;
```

---

## 3. Structure d'un Controller

```java
package test.urlAnnotations;

import framework.annotations.*;
import framework.views.ModelView;
import java.util.*;

@Controller  // OBLIGATOIRE — sans ça, la classe est ignorée au scan
public class MonController {

    // Le framework instancie la classe à chaque requête
    // → constructeur par défaut OBLIGATOIRE (pas de paramètres au constructeur)
    
    @GetMapping("/ma-page")
    public ModelView afficherPage() {
        return new ModelView("/ma-page.jsp");
    }
}
```

---

## 4. Mapping d'URL et convention de nommage

### Convention automatique (UrlScanner)
Le framework dérive le **base path** depuis le nom de la classe :
- `UserController` → `/user` (supprime le suffixe "Controller", met en lowercase)
- `ReservationController` → `/reservation`
- `MonController` → `/mon`

### Avec annotations
```java
@GetMapping("/custom/path")   // GET uniquement
@PostMapping("/custom/path")  // POST uniquement
@Url("/custom/path")          // GET + POST
```
L'URL dans l'annotation est préfixée par `/` si elle ne l'est pas déjà.

### Sans annotation sur une méthode
Les méthodes **non annotées** d'un `@Controller` sont aussi mappées par convention :
- Méthode `index()` → mapped au base path (`/reservation`)
- Méthode `list()` → mapped à `/reservation/list`
- httpMethod = `ALL` (accepte GET et POST)

### ⚠️ Toutes les URLs sont normalisées en LOWERCASE

C'est le comportement du `UrlScanner`. Les patterns d'URL enregistrés sont convertis en minuscules.

---

## 5. Paramètres : @Param, path variables, types

### Résolution des paramètres (`buildMethodArgs`)
Pour chaque paramètre de méthode, le framework suit cet ordre :

1. **`@Session`** → injecte `SessionMap` (voir section 9)
2. **`@Param("name")`** → utilise le nom spécifié ; si absent, utilise le nom Java du paramètre (nécessite compilation avec `-parameters`)
3. **`Map<String, Object>`** (sans @Session) → injecte **tous** les paramètres HTTP non-fichier
4. **`Map<String, byte[]>`** → injecte les fichiers uploadés (multipart)
5. **Objet complexe** → tente `ObjectBinder` d'abord (notation pointée), puis fallback `@Param` + `ParamConverter`

### Paramètres de formulaire / query string
```java
@PostMapping("/save")
@JSON
public Map<String, Object> save(
        @Param("nom") String nom,
        @Param("age") int age,           // conversion automatique
        @Param("actif") boolean actif) {  // conversion automatique
    // ...
}
```

### Path Variables
```java
@GetMapping("/user/{id}")
@JSON
public Map<String, Object> getUser(@Param("id") int id) {
    // URL /user/123 → id = 123
}
```

Les path variables sont extraites par `extractPathParams()` : les segments `{param}` du pattern sont matchés aux segments de l'URL réelle, et stockés via `req.setAttribute()`. Dans `buildMethodArgs`, si `req.getParameter()` retourne null, le framework tente `req.getAttribute()`.

### ⚠️ Path variables et LOWERCASE
Les noms de path variables dans l'URL pattern sont normalisés en lowercase par `UrlScanner`.

```java
// URL pattern : /api/reservation/{idClient}
// → le scanner stocke le pattern comme /api/reservation/{idclient}

@Param("idclient") String idClient   // ✅ Correct
@Param("idClient") String idClient   // ❌ sera null !
```

### Types supportés par ParamConverter
Le `ParamConverter` convertit automatiquement les `String` vers ces types :

| Type Java | Exemple |
|---|---|
| `String` | tel quel |
| `int` / `Integer` | `"42"` → `42` |
| `long` / `Long` | `"123456789"` → `123456789L` |
| `double` / `Double` | `"3.14"` → `3.14` |
| `float` / `Float` | `"1.5"` → `1.5f` |
| `boolean` / `Boolean` | `"true"` → `true` |
| `short` / `Short` | `"10"` → `(short) 10` |
| `byte` / `Byte` | `"1"` → `(byte) 1` |
| `char` / `Character` | `"A"` → `'A'` |

En cas d'erreur de parsing sur un primitif, retourne la **valeur par défaut** (`0`, `false`, `'\0'`).

### Accéder directement à HttpServletRequest
```java
@GetMapping("/debug")
public ModelView debug(jakarta.servlet.http.HttpServletRequest req) {
    // Si la méthode a exactement 1 paramètre de type HttpServletRequest,
    // le framework l'injecte directement
}
```

---

## 6. Object Binding (notation pointée)

Le framework supporte la liaison automatique d'objets complexes via la **notation pointée** dans les noms de paramètres HTTP.

### Quand est-il activé ?
`ObjectBinder.bindParameters()` est appelé pour tout paramètre qui n'est pas `Map`, `@Session`, ni un type primitif/String direct. S'il retourne `null`, le fallback classique (`@Param` + `ParamConverter`) prend le relais.

### Comment ça marche ?
1. Vérifie si des clés commençant par `"paramName."` existent dans les paramètres HTTP.
2. Si oui : instancie la classe via constructeur par défaut, puis pour chaque clé `"paramName.x.y.z"`, navigue dans les sous-objets et appelle le setter final.

### Exemple HTML
```html
<input name="etudiant.nom" value="Jean" />
<input name="etudiant.age" value="22" />
<input name="etudiant.notes.moyenne" value="15.5" />
```

### Côté Java
```java
// Entités
public class Etudiant {
    private String nom;
    private int age;
    private Notes notes;
    // getters + setters obligatoires
}

public class Notes {
    private double moyenne;
    // getter + setter
}

// Controller — le paramètre Java doit s'appeler "etudiant" (= préfixe dans le HTML)
@PostMapping("/save-etudiant")
public ModelView save(Etudiant etudiant) {
    // etudiant.getNom() → "Jean"
    // etudiant.getAge() → 22
    // etudiant.getNotes().getMoyenne() → 15.5
}
```

### Support des tableaux/listes
```html
<input name="items[0]" value="a" />
<input name="items[1]" value="b" />
<!-- ou notation sans index -->
<input name="items[]" value="a" />
<input name="items[]" value="b" />
```

### ⚠️ Quand l'Object Binding NE marche PAS
- Si aucun paramètre HTTP ne commence par `"nomParam."` → retourne `null`, fallback au système classique.
- **Problème courant :** si vous utilisez des noms de champs HTML simples (`dateResa`, `idHotel`) au lieu de la notation pointée (`resa.dateResa`), l'ObjectBinder ne sera pas déclenché. Utilisez alors `@Param` sur chaque paramètre individuel.

---

## 7. Retourner du JSON avec @JSON

### Principe
Annotez la méthode avec `@JSON`. Le framework sérialise le retour avec sa propre classe `JSONResponse` (pas de dépendance Gson/Jackson).

### Enveloppe automatique
Toute réponse JSON est wrappée ainsi :
```json
{
  "status": "OK",
  "code": 200,
  "count": N,
  "data": { ... }
}
```

### Si le retour est un `Map<String, Object>`
La map est utilisée **directement** comme `data` :
```java
@JSON
@GetMapping("/api/info")
public Map<String, Object> info() {
    Map<String, Object> result = new HashMap<>();
    result.put("message", "hello");
    result.put("value", 42);
    return result;
}
```
Réponse :
```json
{"status":"OK","code":200,"count":2,"data":{"message":"hello","value":42}}
```

### Si le retour N'EST PAS un Map
Le framework reconstruit une map depuis `req.getParameterMap()` avec la notation pointée et crochets (`[]`, `[index]`). **Ce n'est PAS l'objet retourné qui est sérialisé**, c'est les paramètres de la requête !

### ⚠️ Pourquoi toujours retourner un Map ?
Si vous retournez un objet (`List`, entité, etc.) directement :
- Le framework ne sait PAS sérialiser des objets arbitraires (pas de Gson/Jackson intégré).
- Il retournera les **paramètres HTTP** au lieu de votre objet.
- Résultat typique : `{"status":"OK","code":200,"count":0,"data":{}}` 

**Solution :** Toujours retourner `Map<String, Object>`.

### Types sérialisés par JSONResponse.appendValue()

| Type Java | Sortie JSON |
|---|---|
| `null` | `null` |
| `Number` (`int`, `double`, etc.) | valeur brute : `123`, `3.14` |
| `Boolean` | `true` ou `false` |
| `String` | `"texte échappé"` |
| `Map<?, ?>` | objet JSON récursif `{...}` |
| `String[]` | tableau JSON `["a","b"]` |
| tout array (via reflection) | tableau JSON `[1,2,3]` |
| `Collection<?>` (`List`, `Set`, etc.) | tableau JSON `[...]` |
| **tout autre objet** | `"obj.toString()"` ← **fallback en String !** |

Le dernier point est critique : une entité Java sera sérialisée comme `"test.entity.Hotel@1a2b3c"` et non comme un objet JSON propre. C'est pour ça qu'il faut convertir en Map avec Gson (voir section 13).

---

## 8. Retourner une vue JSP avec ModelView

### Classe ModelView
```java
package framework.views;

public class ModelView {
    private String view;                    // chemin vers la JSP
    private HashMap<String, Object> data;   // données pour la vue

    public ModelView(String view) { ... }
    public void addData(String key, Object value) { ... }
}
```

### Utilisation
```java
@GetMapping("/formulaire")
public ModelView showForm() {
    ModelView mv = new ModelView("/reservation/insert.jsp");
    mv.addData("titre", "Nouveau formulaire");
    mv.addData("hotels", hotelList);
    return mv;
}
```

### Ce qui se passe dans le framework
1. `mv.getData().forEach(req::setAttribute)` — chaque entrée devient un attribut de requête.
2. `req.getRequestDispatcher(view).forward(req, res)` — forward vers la JSP.

### Dans la JSP
```jsp
<h1>${titre}</h1>
<c:forEach items="${hotels}" var="h">
    <p>${h.nom}</p>
</c:forEach>
```

---

## 9. Session avec @Session et SessionMap

### Comment ça marche
`@Session` s'utilise sur un paramètre de méthode de type `Map<String, Object>`. Le framework injecte un `SessionMap` qui wrappe `HttpSession`.

### SessionMap
`SessionMap` implémente `Map<String, Object>` et toute opération sur la map se répercute immédiatement sur la session HTTP :
- `put(key, value)` → `session.setAttribute(key, value)`
- `get(key)` → lit depuis la session
- `remove(key)` → `session.removeAttribute(key)`
- `clear()` → supprime tous les attributs de session

### Exemple
```java
@GetMapping("/login")
@JSON
public Map<String, Object> login(
        @Param("username") String username,
        @Param("password") String password,
        @Session Map<String, Object> session) {
    
    Map<String, Object> result = new HashMap<>();
    
    // Vérification du login...
    User user = User.findByCredentials(username, password);
    
    if (user != null) {
        session.put("user", user);       // → session.setAttribute("user", user)
        session.put("role", user.getRole());
        result.put("success", true);
    } else {
        result.put("success", false);
    }
    
    return result;
}

@GetMapping("/profile")
public ModelView profile(@Session Map<String, Object> session) {
    Object user = session.get("user");   // → lit depuis la session
    
    ModelView mv = new ModelView("/profile.jsp");
    mv.addData("user", user);
    return mv;
}

@GetMapping("/logout")
public ModelView logout(@Session Map<String, Object> session) {
    session.clear();  // → supprime tout de la session
    return new ModelView("/login.jsp");
}
```

### ⚠️ Le type doit être exactement `Map<String, Object>`
```java
@Session Map<String, Object> session   // ✅
@Session Map<String, String> session   // ❌ RuntimeException
@Session HashMap<String, Object> map   // ❌ RuntimeException
```

---

## 10. Autorisation : @Authorized et @Role

### Configuration requise
Dans `WEB-INF/classes/application.properties` :
```properties
auth.variable=user
role.variable=role
```
- `auth.variable` : nom de l'attribut de session qui contient l'objet utilisateur.
- `role.variable` : nom de l'attribut de session qui contient le rôle.

### @Authorized
Vérifie que `session.getAttribute("user") != null`. Sinon → 401.

```java
@Authorized
@GetMapping("/dashboard")
public ModelView dashboard() {
    // Accessible uniquement si session contient "user"
}
```

### @Role("admin")
Vérifie **d'abord** l'authentification (comme `@Authorized`), **puis** que `session.getAttribute("role").toString().equals("admin")`.

```java
@Authorized
@Role("admin")
@GetMapping("/admin/panel")
public ModelView adminPanel() {
    // Accessible uniquement si role == "admin"
}
```

### Réponse 401
- Si la méthode est `@JSON` : renvoie `{"status":"OK","code":200,"count":1,"data":{"message":"Unauthorized"}}` avec HTTP 401.
- Sinon : renvoie `text/plain` → `"Unauthorized"`.

---

## 11. Upload de fichiers (Multipart)

Le `FrontServlet` est annoté `@MultipartConfig` avec :
- **maxFileSize** = 10 MB par fichier
- **maxRequestSize** = 20 MB total
- **fileSizeThreshold** = 1 MB (au-delà, stocké sur disque temporaire)

### Côté HTML
```html
<form method="POST" action="/monapp/upload" enctype="multipart/form-data">
    <input type="file" name="photo" />
    <input type="text" name="description" />
    <button type="submit">Envoyer</button>
</form>
```

### Côté Controller
Les fichiers sont injectés dans un paramètre de type `Map<String, byte[]>` :
```java
@PostMapping("/upload")
@JSON
public Map<String, Object> upload(
        @Param("description") String description,
        Map<String, byte[]> fichiers) {
    
    Map<String, Object> result = new HashMap<>();
    
    for (Map.Entry<String, byte[]> entry : fichiers.entrySet()) {
        String fileName = entry.getKey();    // nom du fichier soumis
        byte[] fileBytes = entry.getValue();  // contenu binaire
        
        // Sauvegarder le fichier...
        java.nio.file.Files.write(
            java.nio.file.Path.of("/uploads/" + fileName),
            fileBytes
        );
    }
    
    result.put("success", true);
    result.put("filesCount", fichiers.size());
    return result;
}
```

### Recevoir aussi les paramètres texte
Le framework sépare automatiquement :
- `Map<String, byte[]>` → fichiers uniquement
- `Map<String, Object>` → paramètres texte uniquement (sans les fichiers)
- `@Param("name")` → paramètre individuel

---

## 12. Configuration (application.properties)

Le framework charge `application.properties` depuis le classpath au démarrage via `PropertiesUtil`.

Le fichier doit être placé dans `WEB-INF/classes/application.properties`.

### Clés utilisées par le framework
```properties
# Nom de l'attribut de session pour l'authentification
auth.variable=user

# Nom de l'attribut de session pour le rôle
role.variable=role
```

### Accès programmatique
```java
String value = framework.util.PropertiesUtil.get("ma.cle");
```

---

## 13. Utilisation de Gson pour la sérialisation

Puisque `JSONResponse` ne sait pas sérialiser les objets complexes (il fait juste `toString()`), on utilise **Gson** comme bibliothèque intermédiaire pour convertir les entités en `Map`.

### Configuration globale dans le Controller
```java
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

@Controller
public class MonController {
    
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();
    
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>(){}.getType();
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object obj) {
        return gson.fromJson(gson.toJson(obj), MAP_TYPE);
    }
}
```

### Convertir une liste d'entités
```java
@JSON
@GetMapping("/api/hotels")
public Map<String, Object> getAllHotels() {
    List<Map<String, Object>> items = new ArrayList<>();
    
    try (Connection conn = DatabaseUtil.getConnection()) {
        List<Hotel> hotels = Hotel.getAll(conn);
        for (Hotel h : hotels) {
            items.add(toMap(h));  // Hotel → Map<String, Object>
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    
    Map<String, Object> result = new HashMap<>();
    result.put("items", items);
    result.put("count", items.size());
    return result;
}
```

### Pourquoi Gson et pas directement l'entité ?
Sans Gson :
```json
{"status":"OK","code":200,"count":1,"data":{"hotel":"test.entity.Hotel@7a3d45"}}
```
Avec Gson (`toMap()`) :
```json
{"status":"OK","code":200,"count":1,"data":{"items":[{"idHotel":"H001","nom":"Hilton","etoile":5}],"count":1}}
```

---

## 14. Côté JavaScript - Consommer l'API

### Structure de la réponse
Toute réponse `@JSON` a cette structure :
```json
{
  "status": "OK",
  "code": 200,
  "count": N,
  "data": { /* votre Map ici */ }
}
```

### Récupérer des données (GET)
```javascript
fetch('/hotel-backoffice/api/produits')
    .then(response => response.json())
    .then(response => {
        // ⚠️ Les données sont dans response.data
        const items = response.data.items || [];
        items.forEach(p => console.log(p.nom));
    });
```

### Envoyer un formulaire (POST)
```javascript
const formData = new FormData(document.getElementById('monForm'));
fetch('/hotel-backoffice/api/produit/save', {
    method: 'POST',
    body: formData
})
.then(response => response.json())
.then(response => {
    // ⚠️ Toujours lire response.data, pas response directement
    if (response.data.success) {
        alert(response.data.message);
    } else {
        alert('Erreur: ' + response.data.message);
    }
})
.catch(error => {
    console.error('Erreur réseau:', error);
});
```

---

## 15. Pièges courants et solutions

| # | Problème | Cause | Solution |
|---|----------|-------|----------|
| 1 | `count: 0, data: {}` | Retour `List` ou entité au lieu de `Map` | Toujours retourner `Map<String, Object>` |
| 2 | Path variable = `null` | URLs normalisées en lowercase | `@Param("idclient")` et non `@Param("idClient")` |
| 3 | Objet complexe `null` en POST | Noms HTML sans notation pointée | Utiliser `@Param` pour chaque champ **OU** noms HTML avec `objet.champ` |
| 4 | `response.data.success` undefined en JS | Oubli de l'enveloppe `{status,code,count,data}` | Lire `response.data.success` (pas `response.success`) |
| 5 | Entité sérialisée comme `"Hotel@1a2b3c"` | `JSONResponse` fait `toString()` sur les objets inconnus | Convertir en Map avec Gson (`toMap()`) |
| 6 | Dates mal formatées | Gson par défaut | `new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss")` |
| 7 | Erreur 401 inattendue | `@Authorized` sans session | Stocker l'objet user dans la session avec le bon nom (`auth.variable`) |
| 8 | `@Session` lance RuntimeException | Mauvais type de paramètre | Doit être exactement `Map<String, Object>` |
| 9 | Controller non détecté | Pas d'annotation `@Controller` | Ajouter `@Controller` sur la classe |
| 10 | Méthode non mappée | Mauvais import d'annotation | Import `framework.annotations.*` (pas `jakarta.ws.rs.*` etc.) |
| 11 | Fichiers non reçus | Formulaire sans `enctype` | Ajouter `enctype="multipart/form-data"` au `<form>` |
| 12 | `UnsupportedClassVersionError` | Java < 21 | Compiler avec JDK 21 : `"C:\Program Files\Java\jdk-21\bin\javac"` |

---

## 16. Structure recommandée d'un projet

```
backoffice/
├── entity/                    # Classes entités (POJO + méthodes DB)
│   ├── Reservation.java
│   ├── Hotel.java
│   └── Client.java
├── util/                      # Utilitaires
│   └── DatabaseUtil.java
├── urlAnnotations/            # Controllers (package scanné)
│   ├── ReservationController.java
│   └── HotelController.java
├── sql/
│   └── schema.sql             # Script de création de la base
└── webapp/
    ├── WEB-INF/
    │   ├── web.xml            # Configuration FrontServlet
    │   ├── classes/
    │   │   └── application.properties  # Config auth/role
    │   └── lib/               # JARs
    │       ├── FrontServlet.jar
    │       ├── gson-2.10.1.jar
    │       └── postgresql-42.7.1.jar
    └── reservation/
        └── insert.jsp         # Pages JSP
```

### web.xml minimal
```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="https://jakarta.ee/xml/ns/jakartaee" version="6.0">
    <servlet>
        <servlet-name>FrontServlet</servlet-name>
        <servlet-class>framework.FrontServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>FrontServlet</servlet-name>
        <url-pattern>/</url-pattern>
    </servlet-mapping>
</web-app>
```

---

## 17. Exemple complet d'un Controller

```java
package test.urlAnnotations;

import framework.annotations.*;
import framework.views.ModelView;
import test.entity.*;
import test.util.DatabaseUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.sql.*;
import java.util.*;
import java.lang.reflect.Type;

@Controller
public class ReservationController {

    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>(){}.getType();

    // ========== VUES ==========

    // Page de formulaire d'insertion
    @GetMapping("/reservation/insert")
    public ModelView showInsertForm() {
        return new ModelView("/reservation/insert.jsp");
    }

    // ========== APIs JSON ==========

    // Sauvegarder une réservation (POST avec @Param individuels)
    @JSON
    @PostMapping("/reservation/save")
    public Map<String, Object> saveReservation(
            @Param("dateResa") String dateResaStr,
            @Param("idHotel") String idHotel,
            @Param("idClient") String idClient,
            @Param("nombrePersonne") String nombrePersonneStr) {
        
        Map<String, Object> result = new HashMap<>();
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            Reservation resa = new Reservation();
            resa.setDateResa(Date.valueOf(dateResaStr));
            resa.setIdHotel(idHotel);
            resa.setIdClient(idClient);
            resa.setNombrePersonne(Integer.parseInt(nombrePersonneStr));
            resa.save(conn);
            
            result.put("success", true);
            result.put("message", "Réservation enregistrée");
            result.put("idResa", resa.getIdResa());
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    // Lister toutes les réservations
    @JSON
    @GetMapping("/api/reservations")
    public Map<String, Object> getAllReservations() {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            List<Reservation> list = Reservation.getAll(conn);
            for (Reservation r : list) {
                items.add(toMap(r));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // Réservations par client (path variable en LOWERCASE)
    @JSON
    @GetMapping("/api/reservation/{idclient}")
    public Map<String, Object> getAllByClient(@Param("idclient") String idClient) {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            List<Reservation> list = Reservation.getAllByClientId(conn, idClient);
            for (Reservation r : list) {
                items.add(toMap(r));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // Avec session et autorisation
    @Authorized
    @JSON
    @GetMapping("/api/reservation/secured")
    public Map<String, Object> securedEndpoint(@Session Map<String, Object> session) {
        Map<String, Object> result = new HashMap<>();
        result.put("user", session.get("user").toString());
        result.put("message", "Accès autorisé");
        return result;
    }

    // ========== UTILITAIRES ==========

    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object obj) {
        return gson.fromJson(gson.toJson(obj), MAP_TYPE);
    }
}
```

---

**Date de création :** 26 février 2025  
**Dernière mise à jour :** Basé sur l'analyse du code source complet du framework (21 fichiers)  
**Version du framework :** FrontServlet.jar (Java 21, Jakarta EE)  
**Bibliothèques :** Gson 2.10.1, PostgreSQL JDBC 42.7.1
