# TP Vehicule : DTO, validation, Keywords et jointures

Application Spring Boot 3 / Java 17 qui met en pratique les étapes du TP : DTO dédiés, mapping MapStruct, validation Jakarta, recherches Spring Data par Keywords et jointures JPQL. L'application utilise la base MySQL/MariaDB `autoloc_db_dev` déjà gérée par phpMyAdmin/XAMPP.

## Lancer l'application

Avec XAMPP (MySQL/MariaDB démarré), un JDK 17 et Maven :

```shell
mvn spring-boot:run
```

L'application se connecte à `jdbc:mysql://localhost:3306/autoloc_db_dev` avec l'utilisateur `root` et un mot de passe vide (configuration XAMPP par défaut). Le schéma existant est conservé : Hibernate ne crée ni ne supprime de tables. Si tes identifiants sont différents, configure les variables d'environnement `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` avant de lancer l'application. Par exemple dans PowerShell :

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/autoloc_db_dev?serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "ton-mot-de-passe"
mvn spring-boot:run
```

Dans phpMyAdmin (<http://localhost/phpmyadmin>), vérifie que la base `autoloc_db_dev` et ses tables `vehicule`, `agence`, `equipement`, `reservation`, `maintenance` existent. Le projet est adapté au schéma AutoLoc existant (colonnes et enums compris), ne crée ni ne modifie les tables et ne charge pas de faux véhicules. La base locale vérifiée contient 23 véhicules, 2 agences, 4 équipements et 18 réservations ; j'ai ajouté une maintenance de démonstration pour le véhicule `DEMO-TN-005` afin de tester la recherche J6. `GET /api/vehicules` permet de voir les véhicules existants ; les requêtes SQL générées apparaissent dans la console Maven.

Swagger UI : <http://localhost:8082/swagger-ui/index.html>

## API

- `GET /api/vehicules` renvoie les véhicules sous forme résumée.
- `GET /api/vehicules/{id}` renvoie le détail avec le nom de l'agence et les libellés des équipements.
- `POST /api/vehicules` crée un véhicule ; statut `201`, valide le corps et initialise son statut à `DISPONIBLE`.
- Les routes `/api/vehicules/recherche/**` exposent K1 à K10.
- `/api/vehicules/ville/{ville}`, `/equipement/{libelle}`, `/equipements/minimum/{n}`, `/client/{clientId}/reservations`, `/sans-reservation`, `/maintenance/{date}` et `/agences/statistiques` exposent J1 à J8.

Exemple de création :

```json
{
  "immatriculation": "120TU1004",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "CITADINE",
  "tarifJournalier": 45.00,
  "agenceId": 1
}
```

Le format d'immatriculation des nouveaux véhicules suit l'exemple du TP (`3 chiffres + 2 lettres majuscules + 4 chiffres`). Les valeurs d'énumération conformes à la base AutoLoc sont `CITADINE`, `BERLINE`, `SUV`, `UTILITAIRE` et `DISPONIBLE`, `LOUE`, `MAINTENANCE`.

## Vérification

```shell
mvn test
```

Les tests d'intégration démarrent l'application sur une base H2 en mémoire isolée, sans accéder à la base MySQL locale, et vérifient les DTO, les jointures, la validation, la création et le document OpenAPI.

## Réponses aux questions théoriques du TP

### Question 1 — Pourquoi le DTO de réponse contient-il l'id et le statut, mais pas le DTO de création ?

L'id est généré par la base de données : le client ne doit donc ni le choisir ni pouvoir créer un véhicule avec un identifiant arbitraire. Le statut initial est une règle métier définie par le serveur (`DISPONIBLE`) ; si le client pouvait le fournir, il pourrait créer directement un véhicule dans un état incohérent ou interdit. Le DTO de requête ne contient que les informations saisissables et l'identifiant de l'agence à rattacher. En revanche, la réponse inclut l'id effectivement attribué et le statut réel après création.

### Question 2 — Pourquoi convertir `Vehicule` en DTO dans la méthode transactionnelle du service plutôt que dans le contrôleur ?

L'agence et les équipements peuvent être chargés en différé par JPA (`FetchType.LAZY`). Le mapper doit lire leurs propriétés pour produire le nom de l'agence et les libellés des équipements. La conversion dans le service, pendant la transaction, garantit que le contexte de persistance est encore ouvert et évite une erreur de chargement différé après la fermeture de la session. De plus, le service est responsable des règles métier et du chargement des données ; le contrôleur doit rester concentré sur HTTP et la sérialisation des DTO.

### Question 3 — Pourquoi placer les contraintes de validation sur le DTO de requête plutôt que sur l'entité `Vehicule` ?

Le DTO représente les données reçues lors d'une opération API précise, ici la création : c'est à cette frontière que l'on valide les saisies, par exemple l'immatriculation, le tarif positif et l'agence requise. L'entité représente l'état persistant et peut être créée ou modifiée par d'autres traitements qui n'ont pas nécessairement les mêmes règles. Séparer les contraintes du DTO et les contraintes de persistance évite de confondre validation d'entrée, règles métier et structure de la base ; le service et la base gardent en complément leurs propres protections.

Pour les explications détaillées sur l'architecture, les annotations, les méthodes K1–K10, les jointures J1–J8 et les essais Swagger, voir [GUIDE_TP.md](GUIDE_TP.md).
