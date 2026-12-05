# Guide complet du TP Vehicule

Ce guide explique l'implementation du TP « DTO Vehicule avec MapStruct, méthodes Keywords, jointures et validation » : organisation, annotations, conversions, requêtes, API, lancement et vérifications.

> **Périmètre de cette version.** Le projet fourni au départ ne contenait que le modèle `Vehicule` et un POM Maven minimal. Une base XAMPP/MariaDB AutoLoc existante a été détectée et cette application s'y connecte maintenant, en respectant les noms des tables, colonnes et enums existants. Les tests gardent leur H2 isolé.

## 1. Résultat attendu du TP

Le parcours d'une requête est organisé en couches :

```text
Client / Swagger UI
        |
        v
VehiculeController       HTTP, chemins, corps JSON, codes de réponse
        |
        v
VehiculeServiceImpl      règles métier et transaction
        |
        +---- VehiculeMapper (MapStruct) : entité <-> DTO
        |
        v
VehiculeRepository       Spring Data : Keywords et requêtes JPQL
        |
        v
JPA / Hibernate          relations objet-relationnel
        |
        v
Base MySQL/MariaDB       base AutoLoc administrée avec phpMyAdmin
```

Le contrôleur ne renvoie pas les entités JPA directement : il renvoie des DTO, objets de transfert conçus pour l'API. Cette séparation protège le modèle interne, contrôle les champs exposés et permet d'avoir des représentations différentes pour le détail, les listes et les créations.

## 2. Organisation des packages

Sous `src/main/java/com/autoloc/vehicule` :

| Package / classe | Responsabilité |
|---|---|
| `VehiculeApplication` | Point d'entrée Spring Boot. |
| `model` | Entités JPA (`Vehicule`, `Agence`, `Equipement`, `Reservation`, `Client`, `Maintenance`) et enums. |
| `repository` | Accès aux données avec `JpaRepository`, méthodes Keywords et JPQL. |
| `service` | Contrat et orchestration métier, mapping et transactions. |
| `web.dto` | Objets JSON exposés ou reçus par l'API. |
| `web.mapper` | Conversion MapStruct entre entités et DTO. |
| `web.controller` | Endpoints HTTP `/api/vehicules`. |
| `web.exception` | Conversion centralisée des erreurs en réponses HTTP. |
| `service.exception` | Exceptions métier : ressource absente et immatriculation dupliquée. |
| `config` | Chargement facultatif des données d'exemple dans la base isolée des tests. |

Les tests d'intégration sont dans `src/test/java/com/autoloc/vehicule`.

## 3. Maven et dépendances

`pom.xml` sélectionne Spring Boot `3.4.5`, Java `17` et MapStruct `1.6.3`. Le parent Spring Boot gère les versions compatibles de ses dépendances.

| Dépendance | Utilité |
|---|---|
| `spring-boot-starter-web` | API REST, contrôleurs et JSON avec Spring MVC/Jackson. |
| `spring-boot-starter-data-jpa` | Entités JPA, Hibernate et repositories Spring Data. |
| `spring-boot-starter-validation` | Contraintes Jakarta Validation sur le DTO de création. |
| `mapstruct` | Annotations déclaratives pour les conversions entre objets. |
| `mapstruct-processor` | Génère `VehiculeMapperImpl` à la compilation. |
| `springdoc-openapi-starter-webmvc-ui` | Document OpenAPI et Swagger UI. |
| `mysql-connector-j` | Connexion JDBC du runtime à MySQL/MariaDB dans XAMPP. |
| `h2` | Base SQL en mémoire réservée aux tests isolés. |
| `spring-boot-starter-test` | JUnit, tests Spring et assertions ; portée limitée aux tests. |

Le `maven-compiler-plugin` fixe la cible Java 17 et déclare le processeur MapStruct. Lombok et `lombok-mapstruct-binding` ne sont pas ajoutés, car ces classes n'utilisent pas Lombok : le mapper n'a donc besoin que du processeur MapStruct. Le plugin Spring Boot fournit le lancement de l'application.

## 4. Entités, relations et annotations JPA

Les annotations JPA indiquent à Hibernate comment transformer les objets Java en tables et associations relationnelles.

### `Vehicule`

- `@Entity` rend la classe persistable ; `@Table(name = "vehicules")` nomme explicitement sa table.
- `@Id` désigne la clé primaire ; `@GeneratedValue(strategy = GenerationType.IDENTITY)` laisse la base créer l'identifiant.
- `@Column` configure les colonnes : `nullable = false` rend le champ obligatoire en base, `unique = true` interdit deux immatriculations identiques, `length` fixe une taille et `precision`/`scale` décrivent le montant décimal.
- `@Enumerated(EnumType.STRING)` stocke le texte de l'enum, par exemple `CITADINE`, et non un numéro ordinal fragile si l'ordre des constantes change.
- `@ManyToOne` relie plusieurs véhicules à une agence ; `@JoinColumn(name = "agence_id")` définit la clé étrangère. `FetchType.LAZY` retarde le chargement de l'agence jusqu'à son accès.
- `@ManyToMany` relie véhicules et équipements. `@JoinTable` définit la table d'association `vehicule_equipement`, ses deux colonnes de clés étrangères et le côté propriétaire de l'association.
- `@OneToMany(mappedBy = "vehicule")` décrit les listes de réservations et maintenances. `mappedBy` indique que la clé étrangère est portée par le champ `vehicule` de l'entité associée.
- Le constructeur sans argument `protected` est nécessaire à JPA ; le constructeur métier simplifie la création d'un véhicule sans identifiant généré.
- `setAgence` et `addEquipement` synchronisent les deux côtés en mémoire. La relation reste donc cohérente dans les deux objets Java avant sauvegarde.

`Agence` possède une collection `vehicules` et `@OneToMany(mappedBy = "agence")` : c'est `Vehicule.agence` qui détient réellement la clé étrangère. `Equipement.vehicules` utilise `@ManyToMany(mappedBy = "equipements")` pour déclarer le côté inverse. `Reservation` référence obligatoirement un véhicule et un client par `@ManyToOne` et `@JoinColumn(nullable = false)`. `Maintenance` référence de la même façon le véhicule qu'elle concerne. `Client` expose la relation inverse vers ses réservations. Les champs de date utilisent `LocalDate`, adapté à des dates sans heure.

Les constructeurs sans argument protégés satisfont JPA sans les exposer comme API publique. Les collections sont initialisées afin que les méthodes d'ajout et le code métier n'aient pas à traiter de valeurs `null`.

### Enums

`CategorieVehicule` contient `CITADINE`, `BERLINE`, `SUV`, `UTILITAIRE`. `StatutVehicule` contient `DISPONIBLE`, `LOUE`, `MAINTENANCE`, conformément aux enums stockés dans la base AutoLoc utilisée. Les noms doivent correspondre exactement aux valeurs transmises dans JSON et les chemins de recherche.

## 5. DTO : contrat JSON de l'API

Les DTO sont des `record` Java : leurs composants sont immuables et Java génère le constructeur, les accesseurs et les méthodes usuelles.

### `VehiculeRequestDTO`

Représente uniquement les champs qu'un client peut fournir pour créer un véhicule : immatriculation, marque, modèle, catégorie, tarif journalier et `agenceId`. Il n'inclut ni `id` généré par la base, ni statut que le serveur fixe à `DISPONIBLE`, ni objets JPA imbriqués.

Contraintes de Bean Validation :

| Annotation | Règle |
|---|---|
| `@NotBlank` | La chaîne existe et n'est pas vide ou composée d'espaces. |
| `@Pattern` | L'immatriculation respecte `^[0-9]{3}[A-Z]{2}[0-9]{4}$`, comme l'exemple `120TU1001`. |
| `@Size(max = 30)` | La marque et le modèle ont au plus 30 caractères. |
| `@NotNull` | La catégorie, le tarif et l'agence sont fournis. |
| `@DecimalMin(value = "0.0", inclusive = false)` | Le tarif est strictement supérieur à zéro. |
| `@Positive` | L'identifiant de l'agence est supérieur à zéro. |

`@NotBlank` n'est pas adapté aux nombres ni aux enums ; on utilise `@NotNull`, puis éventuellement `@Positive` ou une contrainte numérique pour préciser la règle. Ces contraintes sont mises sur le DTO d'entrée pour valider la saisie API sans confondre les règles du contrat HTTP avec les règles de persistance de l'entité.

### DTO de sortie

- `VehiculeResponseDTO` expose les données du véhicule, `agenceNom` et une liste de chaînes `equipements`. Il n'expose ni l'objet `Agence`, ni les objets `Equipement`, ni les réservations ou maintenances.
- `VehiculeResumeDTO` limite les listes aux quatre champs nécessaires pour reconnaître un véhicule : id, immatriculation, marque et modèle. Réduire les champs évite de transférer des données inutiles dans les résultats de recherche.
- `NbVehiculesAgenceDTO` est une projection des statistiques : le nom d'agence et le nombre de véhicules, calculés directement par JPQL.

## 6. MapStruct et conversions

`@Mapper(componentModel = "spring")` demande à MapStruct de générer une implémentation du mapper qui est aussi un bean Spring injectable. Le code est généré pendant la compilation ; il n'y a pas de conversion réfléchie à écrire manuellement.

- `toDto(Vehicule)` convertit une entité en réponse détaillée. `@Mapping(target = "agenceNom", source = "agence.nom")` extrait une valeur imbriquée plutôt que d'inclure tout l'objet agence. `@Mapping(target = "equipements", source = "equipements")` indique que la collection doit être convertie.
- `toLibelle(Equipement)` est la conversion d'un équipement en chaîne. MapStruct l'applique à chaque élément de la liste d'équipements.
- `toResumeDto` copie automatiquement les champs de même nom ; `toResumeDtoList` convertit chaque élément de la liste.
- `toEntity(VehiculeRequestDTO)` construit l'entité à partir de la saisie. `@Mapping(target = "id", ignore = true)` laisse la base générer l'id ; `@Mapping(target = "statut", constant = "DISPONIBLE")` fixe le statut côté serveur. Les relations `agence`, `equipements`, `reservations` et `maintenances` sont ignorées, car elles ne proviennent pas du DTO et ne doivent pas être inventées par le mapper. Le service charge et attache l'agence.

Le mapper du détail est appelé dans une méthode transactionnelle du service. L'entité détaillée est chargée avec `JOIN FETCH` et la conversion se fait pendant que la session de persistance est ouverte ; les relations lazy nécessaires au DTO restent donc accessibles. Le contrôleur ne porte pas la transaction et ne doit pas recevoir la responsabilité de charger ces relations.

## 7. Repository : les 10 méthodes Keywords (K1–K10)

Les Keywords sont des mots réservés que Spring Data interprète dans le nom de la méthode. Il analyse ce nom et génère le SQL sans qu'une requête manuelle soit écrite. Les résultats retournés ici sont ensuite convertis par le service en `VehiculeResumeDTO`.

| Étape | Méthode repository | Interprétation et route HTTP |
|---|---|---|
| K1 | `findByMarqueIgnoreCase` | Marque égale, sans tenir compte de la casse. `GET /api/vehicules/recherche/marque/{marque}` |
| K2 | `findByCategorieAndStatut` | Catégorie **et** statut. `GET /api/vehicules/recherche/categorie/{categorie}/statut/{statut}` |
| K3 | `findByTarifJournalierBetweenOrderByTarifJournalierAsc` | Tarif compris entre les deux bornes et tri croissant. `GET /api/vehicules/recherche/tarif/{min}/{max}` |
| K4 | `findByModeleContainingIgnoreCase` | Modèle contenant le mot-clé, sans tenir compte de la casse. `GET /api/vehicules/recherche/modele/{motCle}` |
| K5 | `findByCategorieIn` | Catégorie présente dans la liste donnée. `GET /api/vehicules/recherche/categories/{categories}` avec une liste séparée par des virgules, par exemple `CITADINE,SUV`. |
| K6 | `existsByImmatriculationIgnoreCase` | Renvoie un booléen d'existence ; le service l'utilise avant insertion. `GET /api/vehicules/recherche/immatriculation/{immatriculation}/existe` |
| K7 | `countByStatut` | Compte les véhicules d'un statut. `GET /api/vehicules/recherche/statut/{statut}/count` |
| K8 | `findTop3ByOrderByTarifJournalierAsc` | Sélectionne au plus les trois tarifs les plus bas. `GET /api/vehicules/recherche/tarif/moins-chers` |
| K9 | `findByAgence_Id` | Cherche par id de l'agence associée (`_` sépare le chemin de propriété). `GET /api/vehicules/recherche/agence/{agenceId}` |
| K10 | `findByAgenceIsNull` | Véhicules sans agence associée. `GET /api/vehicules/recherche/sans-agence` |

`Between` inclut les valeurs des bornes. `And`, `In`, `IsNull`, `IgnoreCase`, `Containing`, `OrderBy` et `Top3` déterminent les conditions ou la forme de la recherche. Les exemples ci-dessus associent chaque route de ce projet à sa méthode ; les routes constituent une adaptation REST du sujet, qui demandait notamment des paramètres par `@PathVariable`.

## 8. Repository : les 8 jointures JPQL (J1–J8)

JPQL requête les entités et leurs propriétés Java, pas directement les noms de colonnes SQL. `@Query` permet d'écrire ces requêtes ; `@Param` relie explicitement un paramètre nommé, comme `:ville`, à l'argument Java.

| Étape | Logique JPQL | Pourquoi |
|---|---|---|
| J1 `findByVilleAgence` | `JOIN v.agence a`, puis ville égale à `:ville` sans tenir compte de la casse. Route `GET /api/vehicules/ville/{ville}`. | Ne garde que les véhicules qui ont une agence dans cette ville. |
| J2 `findByEquipement` | `JOIN v.equipements e`, puis libellé égal à `:libelle`, sans tenir compte de la casse ; `DISTINCT` évite les doublons dus à la jointure. Route `GET /api/vehicules/equipement/{libelle}`. | Trouve les véhicules possédant un équipement précis. |
| J3 `findAvecAuMoinsNEquipements` | Jointure sur `equipements`, groupe par véhicule, filtre `HAVING COUNT(DISTINCT e.id) >= :n`. Route `GET /api/vehicules/equipements/minimum/{n}`. | `HAVING` filtre des groupes après le comptage, contrairement à `WHERE` qui filtre des lignes. |
| J4 `findReservesParClient` | Jointure véhicule → réservations → client, filtre sur `c.id = :clientId`, résultat `DISTINCT`. Route `GET /api/vehicules/client/{clientId}/reservations`. | Une réservation peut produire plusieurs lignes ; `DISTINCT` rend chaque véhicule une seule fois. |
| J5 `findJamaisReserves` | `LEFT JOIN v.reservations r`, puis `WHERE r.id IS NULL`. Route `GET /api/vehicules/sans-reservation`. | La jointure gauche garde aussi les véhicules sans réservation ; `NULL` identifie ces véhicules. |
| J6 `findEnMaintenanceLe` | Jointure maintenance, puis `:date BETWEEN m.dateDebut AND m.dateFin`, résultat `DISTINCT`. Route `GET /api/vehicules/maintenance/{date}` (`YYYY-MM-DD`). | Teste si la date est dans l'intervalle de maintenance, bornes incluses. |
| J7 `findByIdAvecEquipements` | Recherche par id avec `LEFT JOIN FETCH` sur l'agence et les équipements. | Charge le graphe requis pour la réponse détaillée dans une requête, tout en conservant un véhicule même si une association facultative manque. Le service transforme le résultat en DTO dans la transaction. |
| J8 `compterParAgence` | `LEFT JOIN a.vehicules`, `COUNT(v)`, groupement par agence et construction directe de `NbVehiculesAgenceDTO`. Route `GET /api/vehicules/agences/statistiques`. | La jointure gauche conserve les agences sans véhicule ; la projection ne charge pas d'entités complètes pour les statistiques. |

`FETCH` ne constitue pas une jointure SQL différente : il indique à JPA de charger l'association avec l'entité. Pour J8, l'expression `new com.autoloc.vehicule.web.dto.NbVehiculesAgenceDTO(...)` est une projection JPQL et le nom de classe doit être son nom qualifié complet.

## 9. Service et transactions

`@Service` enregistre `VehiculeServiceImpl` comme composant métier Spring. Les dépendances (`VehiculeRepository`, `AgenceRepository`, `VehiculeMapper`) sont injectées par constructeur : le service peut orchestrer le travail sans construire lui-même ces objets.

`@Transactional(readOnly = true)` marque les opérations de lecture et `@Transactional` la création. Une transaction délimite l'accès cohérent à la base. Pour le détail, elle garde le contexte JPA disponible pendant la conversion MapStruct ; pour la création, elle couvre la vérification d'immatriculation, la résolution de l'agence, l'enregistrement et la conversion finale.

Création, dans l'ordre :

1. Le contrôleur désérialise le JSON en `VehiculeRequestDTO` et `@Valid` déclenche Bean Validation.
2. Le service vérifie que l'immatriculation n'est pas déjà utilisée (K6).
3. MapStruct crée un véhicule sans id ni agence, et définit `DISPONIBLE`.
4. Le service charge l'agence par `agenceId`. Si elle n'existe pas, une `ResourceNotFoundException` est levée.
5. Le service associe l'agence au véhicule, sauvegarde via le repository et convertit le résultat en `VehiculeResponseDTO`.
6. Le contrôleur répond `201 Created` avec le DTO et l'en-tête `Location`.

L'immatriculation est vérifiée dans le service pour fournir un message métier clair ; la contrainte `unique = true` en base reste importante car une contrainte en base protège aussi contre deux créations concurrentes. Le conflit d'intégrité est converti en `409 Conflict`.

## 10. Contrôleur et contrat HTTP

`@RestController` combine le comportement contrôleur MVC et la sérialisation des retours en JSON. `@RequestMapping("/api/vehicules")` donne le préfixe commun. `@GetMapping` et `@PostMapping` associent les méthodes aux verbes HTTP. `@PathVariable` lie un segment d'URL à un paramètre Java ; `@RequestBody` lit le corps JSON ; `@Valid` lance les contraintes du DTO.

| Requête | Résultat nominal |
|---|---|
| `GET /api/vehicules` | `200 OK`, liste `VehiculeResumeDTO`. |
| `GET /api/vehicules/{id}` | `200 OK`, détail `VehiculeResponseDTO`; `404` si l'id est inconnu. |
| `POST /api/vehicules` | `201 Created`, réponse détaillée et `Location`; `400` si validation invalide ; `404` si l'agence manque ; `409` si l'immatriculation existe déjà. |
| Les routes K1–K10 et J1–J8 du tableau précédent | `200 OK` avec la liste DTO, le booléen ou le nombre correspondant. |

Exemple de corps valide :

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

Exemple conceptuel de réponse détaillée :

```json
{
  "id": 1,
  "immatriculation": "120TU1001",
  "marque": "Renault",
  "modele": "Clio",
  "categorie": "CITADINE",
  "tarifJournalier": 45.00,
  "statut": "DISPONIBLE",
  "agenceNom": "AutoLoc Tunis Centre",
  "equipements": ["Climatisation", "GPS"]
}
```

La réponse est plate : pas d'objet `agence` imbriqué, ni de réservations, de maintenances ou d'entités JPA. Le résumé renvoie seulement `id`, `immatriculation`, `marque` et `modele`.

## 11. Gestion centralisée des erreurs

`@RestControllerAdvice` applique `GlobalExceptionHandler` aux contrôleurs REST. Chaque méthode `@ExceptionHandler` associe un type d'exception à une réponse adaptée :

- `MethodArgumentNotValidException` : collecte les erreurs de champs et répond `400 Bad Request` avec une map `champ -> message`.
- `ResourceNotFoundException` : répond `404 Not Found` avec le message, par exemple véhicule ou agence introuvable.
- `DuplicateImmatriculationException` : répond `409 Conflict`.
- `DataIntegrityViolationException` : répond aussi `409 Conflict` avec un message générique pour une contrainte de persistance.

Une map conserve un seul message par champ avec `putIfAbsent`, ce qui rend le JSON de validation court et prévisible même si plusieurs contraintes concernent le même champ.

## 12. Base MySQL/MariaDB administrée par phpMyAdmin

`application.properties` configure la connexion à la base AutoLoc existante `autoloc_db_dev` sur `localhost:3306`. Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` permettent d'utiliser une autre adresse ou des identifiants personnalisés. La configuration par défaut `root` sans mot de passe correspond à une installation XAMPP locale standard ; adapte-la à ta propre installation.

- `jdbc:mysql://localhost:3306/autoloc_db_dev` : connexion au schéma existant de l'application AutoLoc.
- `spring.jpa.hibernate.ddl-auto=none` : l'application ne crée, ne supprime et ne modifie pas le schéma d'une base existante.
- `spring.jpa.show-sql=true` et `hibernate.format_sql=true` : affichage du SQL généré et formaté pour observer les requêtes des étapes Keywords et JPQL.
- phpMyAdmin fournit l'interface navigateur pour consulter les tables et données.
- La route Swagger UI configurée par Springdoc.

Vérifie dans phpMyAdmin que la base `autoloc_db_dev` et les tables AutoLoc existent. La base détectée contient déjà les véhicules, agences, équipements et réservations ; une maintenance de démonstration a été ajoutée pour le véhicule `DEMO-TN-005`, afin que J6 ait un résultat correspondant à la date courante. Le chargement de données par `DemoDataConfiguration` est désactivé dans l'application normale et n'est activé que par les propriétés de tests, où H2 est isolée. Ainsi, démarrer l'application n'insère pas de faux véhicules ou d'autres données supplémentaires dans la base AutoLoc.

Connexion :

| Champ | Valeur |
|---|---|
| URL JDBC | `jdbc:mysql://localhost:3306/autoloc_db_dev?serverTimezone=UTC` |
| User | `root` par défaut sous XAMPP |
| Password | vide par défaut sous XAMPP ; à adapter si nécessaire |

Les tests ont leur propre `src/test/resources/application.properties` : ils remplacent l'URL par `jdbc:h2:mem:autoloc-test` et utilisent `create-drop`. Ils sont donc isolés et ne lisent ni n'écrivent dans MySQL.

> **Attention :** ne configure pas `create-drop` sur la base AutoLoc si tu veux conserver ses tables et données.

## 13. Utiliser Swagger UI pour vérifier le TP

1. Démarrer l'application avec `mvn spring-boot:run`.
2. Ouvrir <http://localhost:8082/swagger-ui/index.html>.
3. Déplier l'API, choisir un endpoint puis **Try it out** et **Execute**.
4. Vérifier le code HTTP et le JSON de réponse. Les SQL exécutés apparaissent dans la console Maven.

Vérifications utiles :

1. `GET /api/vehicules` doit renvoyer les résumés.
2. `GET /api/vehicules/1` doit renvoyer l'agence et les libellés, mais aucune entité ou collection de réservations/maintenances.
3. `POST /api/vehicules` avec le JSON valide ci-dessus doit renvoyer `201` et `statut: DISPONIBLE`.
4. Refaire le POST avec `immatriculation: "bad"` ou un tarif négatif : le serveur doit renvoyer `400` et les noms de champs en erreur.
5. Utiliser un `agenceId` inexistant : réponse `404`.
6. Refaire la création avec une immatriculation déjà utilisée : réponse `409`.
7. Essayer `/api/vehicules/ville/Tunis`, `/api/vehicules/equipement/GPS`, `/api/vehicules/equipements/minimum/2`, `/api/vehicules/sans-reservation` et `/api/vehicules/agences/statistiques` pour observer les jointures.
8. Essayer les endpoints sous `/api/vehicules/recherche/` pour K1 à K10.
9. Pour comparer J7, observer les requêtes lors de `GET /api/vehicules/1` ; cette lecture passe par `findByIdAvecEquipements`, qui précharge agence et équipements.

## 14. Compilation et tests

Prérequis : JDK 17 et Maven. Depuis la racine du projet :

```shell
mvn clean compile
mvn test
mvn spring-boot:run
```

`VehiculeApiIntegrationTest` démarre une vraie instance Spring Boot sur un port aléatoire avec H2. Il vérifie le DTO détaillé et ses relations, une recherche jointe, les erreurs de validation et d'agence absente, la création `201`, ainsi que la disponibilité du document OpenAPI `/v3/api-docs`.

## 15. Questions de compréhension du TP

**Pourquoi le DTO de réponse contient-il l'id et le statut, mais pas le DTO de création ?** L'id est produit par la base et le statut est déterminé par la règle métier lors d'une création ; laisser le client choisir l'un ou l'autre permettrait des valeurs incohérentes ou non autorisées. Le DTO de requête ne contient donc que les données saisissables et l'identifiant de l'agence à rattacher.

**Pourquoi convertir le détail dans le service transactionnel ?** La conversion lit des relations JPA qui peuvent être lazy. Elle doit se faire dans la portée où le contexte JPA est ouvert. En outre, le service est la couche qui connaît le chargement requis, tandis que le contrôleur ne devrait gérer que HTTP.

**Pourquoi valider le DTO au lieu de l'entité ?** Les contraintes demandées portent sur les données reçues à la création. Le DTO exprime le contrat de cette opération ; l'entité est aussi créée ou modifiée par d'autres traitements et porte les règles de persistance. Séparer les deux évite de confondre validation d'entrée, stockage et règles métier.

**Pourquoi utiliser des DTO dans les réponses et JPQL ?** Les DTO contrôlent les données publiques et allègent les listes. Une projection JPQL comme `NbVehiculesAgenceDTO` permet en plus de ne charger que le résultat calculé nécessaire, sans récupérer toutes les entités pour ensuite les compter en Java.

## 16. Limites et adaptation à un vrai projet AutoLoc

Ce dépôt est maintenant configuré pour utiliser la base locale `autoloc_db_dev`. La configuration s'attend à retrouver les tables AutoLoc existantes et ne crée pas ni ne supprime leur schéma.

- conserver les DTO, mapper, service, contrôleur, recherches repository et handler utiles ;
- adapter les noms des propriétés, enums et associations aux vraies entités de ce projet ;
- conserver la configuration MySQL adaptée au serveur et au schéma disponibles ;
- ne pas activer `create-drop` sur une base à conserver ;
- vérifier les dates et cardinalités de `Reservation`/`Maintenance` avec le modèle réel.

Les associations métier et jeux de données de cette version servent d'exemple pédagogique ; ils ne prétendent pas reproduire tous les champs de l'application AutoLoc antérieure.
