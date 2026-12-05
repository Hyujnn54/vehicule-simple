# TP Vehicule : DTO, validation, Keywords et jointures

Application autonome Spring Boot 3 / Java 17 qui met en pratique les étapes du TP : DTO dédiés, mapping MapStruct, validation Jakarta, recherches Spring Data par Keywords et jointures JPQL.

## Lancer l'application

Avec un JDK 17 et Maven :

```shell
mvn spring-boot:run
```

La base H2 persistante est créée dans le dossier `data/` du projet et reçoit des données de démonstration au premier démarrage. Les données restent disponibles après l'arrêt de l'application. La console SQL est disponible sur `http://localhost:8082/h2-console` avec l'URL JDBC `jdbc:h2:file:./data/autoloc`, utilisateur `sa` et mot de passe vide. Le SQL JPA est affiché dans les logs.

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

Le format d'immatriculation suit l'exemple du TP (`3 chiffres + 2 lettres majuscules + 4 chiffres`). Les valeurs d'énumération fournies sont `CITADINE`, `BERLINE`, `SUV`, `UTILITAIRE`, `MONOSPACE` et `DISPONIBLE`, `LOUE`, `EN_MAINTENANCE`.

## Vérification

```shell
mvn test
```

Les tests d'intégration démarrent l'application sur une base H2 en mémoire isolée, sans modifier la base persistante locale, et vérifient les DTO, les jointures, la validation, la création et le document OpenAPI.

Pour les explications détaillées sur l'architecture, les annotations, les méthodes K1–K10, les jointures J1–J8 et les essais Swagger, voir [GUIDE_TP.md](GUIDE_TP.md).
