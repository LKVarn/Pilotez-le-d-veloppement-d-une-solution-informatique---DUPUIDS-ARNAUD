# DataShare --- Documentation technique

------------------------------------------------------------------------

## 1. Présentation du projet

DataShare est une plateforme web de partage de fichiers permettant aux utilisateurs de déposer, gérer et partager des fichiers de manière simple et sécurisée.

Le projet repose sur plusieurs fonctionnalités principales : la gestion des comptes utilisateurs, le dépôt et l'administration des fichiers, la définition de durées d'expiration, la protection des téléchargements par mot de passe et un tableau de bord personnel.

L'objectif est de proposer un espace centralisé permettant à chaque utilisateur de garder le contrôle sur ses fichiers, leur disponibilité et leurs conditions d'accès.

Les responsabilités sont réparties entre plusieurs couches :

-   **Controller** : reçoit les requêtes HTTP, valide les entrées et
    construit les réponses.
-   **DTO** : définit les données échangées avec l'API.
-   **Mapper** : convertit les DTO en objets métier ou entités, et
    inversement.
-   **Service** : contient les règles métier et orchestre les
    opérations.
-   **Repository** : communique avec la base de données.
-   **Entity** : représente les données persistées, généralement avec
    JPA.
-   **Configuration / Security** : configure l'application,
    l'authentification et les autorisations.

Le principe central est de séparer le transport HTTP, les règles métier
et la persistance.

## 2. Technologies et dépendances

Le projet utilise ou prévoit d'utiliser les technologies suivantes (à
confirmer avec le `pom.xml` réel) :

### Dépendances principales

| Technologie | Version / configuration | Rôle |
|---|---|---|
| Java | 21 | Langage de développement |
| Spring Boot | 4.2.0 | Framework principal |
| Spring Data JPA | Version gérée par Spring Boot | Persistance et accès aux données |
| PostgreSQL | Version gérée par Spring Boot | Base de données relationnelle |
| Spring Security | Version gérée par Spring Boot | Sécurité et authentification |
| OAuth2 Resource Server | Version gérée par Spring Boot | Validation des tokens Bearer / JWT |
| Spring WebMVC | Version gérée par Spring Boot | Création de l'API REST |
| Jakarta Validation | Version gérée par Spring Boot | Validation des DTO et des requêtes |
| MapStruct | 1.6.3 | Conversion entre DTO et entités |
| Lombok | Version gérée par Spring Boot | Génération de code Java |
| Docker Compose | Intégration Spring Boot | Intégration avec l'environnement Docker |

### Dépendances de tests

| Dépendance | Version / configuration | Rôle |
|---|---|---|
| `spring-boot-starter-data-jpa-test` | 4.2.0 (gérée par Spring Boot) | Tests liés à la persistance et aux repositories |
| `spring-boot-starter-security-test` | 4.2.0 (gérée par Spring Boot) | Tests liés à la sécurité et à l'authentification |
| `spring-boot-starter-webmvc-test` | 4.2.0 (gérée par Spring Boot) | Tests des Controllers et des endpoints HTTP |

## 3. Organisation du code

``` text
src/
└── main/
    ├── java/
    │   └── com/datashare/backend/
    │       ├── controller/
    │       ├── dto/
    │       ├── entities/
    │       ├── mapper/
    │       ├── repository/
    │       ├── service/
    │       ├── security/
    │       └── config/
    └── resources/
        └── application.yml
```

Les noms exacts des packages peuvent varier. En revanche, les sources
Java doivent se trouver sous `src/main/java` et la déclaration `package`
ne doit pas contenir `main.java`.

## 4. Classes, records et DTO

### 4.1 À quoi sert un DTO ?

Un DTO (*Data Transfer Object*) définit les données reçues ou renvoyées
par l'API. Il ne doit pas nécessairement reproduire tous les champs
d'une entité de base de données.

Il est recommandé d'utiliser des DTO distincts selon l'opération lorsque
les besoins diffèrent, par exemple :

-   `RegisterRequestDTO` pour l'inscription ;
-   `LoginRequestDTO` pour la connexion ;
-   `FileDTO` pour la création d'un fichier ;
-   `FileDTOModify` pour sa modification ;
-   `FileResponseDTO` pour les informations renvoyées au client.

Éviter de renvoyer directement les entités JPA limite l'exposition
accidentelle de données internes, de mots de passe hachés, de chemins
physiques ou de relations persistantes.

### 4.2 Quand utiliser un `record` ?

Un `record` convient bien aux objets de données principalement
immuables, notamment aux DTO :

``` java
public record LoginRequestDTO(
    @NotBlank String username,
    @NotBlank String password
) {}
```

Les accesseurs d'un record portent le nom du composant :

``` java
request.username();
request.password();
```

Ils ne s'appellent pas `getUsername()` ou `getPassword()`.

### 4.3 Quand utiliser une classe ?

Une classe classique est appropriée lorsqu'un objet doit être mutable,
gérer un cycle de vie, contenir une logique interne ou être utilisé
comme entité JPA. Lombok peut générer des getters/setters, constructeurs
et méthodes utilitaires, selon les annotations choisies.

Exemple :

``` java
@Data
public class ExampleDTO {
    private String label;
}
```

Dans cet exemple, l'accesseur généré est `getLabel()`.

### 4.4 Choisir les validations adaptées

  -----------------------------------------------------------------------
  Annotation                          Usage courant
  ----------------------------------- -----------------------------------
  `@NotBlank`                         Chaîne non nulle, non vide et
                                      contenant autre chose que des
                                      espaces

  `@NotNull`                          Objet ou valeur de référence
                                      obligatoire

  `@NotEmpty`                         Chaîne, collection ou tableau non
                                      vide

  `@Positive`                         Nombre strictement positif

  `@Email`                            Adresse e-mail au format attendu
  -----------------------------------------------------------------------

`@NotBlank` est réservé aux chaînes de caractères. Pour un `Integer`,
utiliser par exemple `@NotNull` et `@Positive`.

Les validations sont déclenchées dans un Controller avec `@Valid` sur le
corps de la requête :

``` java
public ResponseEntity<?> create(@Valid @RequestBody CreateRequest request) {
    // ...
}
```

Pour un champ facultatif, ne pas appliquer une contrainte qui le rend
obligatoire. La règle métier doit également traiter explicitement les
valeurs absentes.

## 5. Rôle des couches

### Controller

Le Controller : 1. déclare les routes HTTP ; 2. lit les paramètres de
route, query params, headers et corps de requête ; 3. déclenche la
validation ; 4. appelle le service ; 5. transforme le résultat en
réponse HTTP.

Il doit rester léger. Les règles métier, les accès aux fichiers
physiques et les requêtes de persistance appartiennent normalement au
service ou à des composants spécialisés.

### Service

Le service porte les règles métier. Il vérifie notamment : - l'existence
de la ressource ; - les droits de l'utilisateur connecté ; - l'état
actif ou expiré d'un fichier ; - les contraintes de modification ; - le
traitement sécurisé des mots de passe ; - la cohérence entre la base de
données et le stockage physique.

### Repository

Le repository fournit les opérations de persistance. Avec Spring Data
JPA, il étend généralement `JpaRepository` ou une interface adaptée.

### Mapper

Le mapper convertit les objets d'une couche à l'autre. Avec MapStruct,
les conversions peuvent être générées à la compilation. Vérifier les
mappings explicitement, en particulier pour les relations et les champs
qui ne doivent jamais être exposés.

## 6. Analyse du `FileController` fourni

Le Controller fourni expose les routes suivantes :

  Méthode    Route                   Fonction
  ---------- ----------------------- ----------------------------------------
  `POST`     `/file`                 Créer un fichier
  `GET`      `/file/list`            Lister tous les fichiers
  `GET`      `/file/list/{id}`       Lister les fichiers d'un utilisateur
  `GET`      `/file/{id}`            Obtenir les informations d'un fichier
  `PUT`      `/file/{id}`            Modifier les informations d'un fichier
  `DELETE`   `/file/{id}`            Supprimer un fichier
  `GET`      `/file/download/{id}`   Télécharger le contenu physique

### 6.1 Injection des dépendances

Le Controller utilise :

``` java
@RequiredArgsConstructor
public class FileController {
    private final FileService fileService;
    private final FileDtoMapper fileDtoMapper;
}
```

L'annotation Lombok `@RequiredArgsConstructor` génère un constructeur
pour les champs `final`. Spring utilise ce constructeur pour injecter
les dépendances.

### 6.2 Création

Le endpoint `POST /file` reçoit un `FileDTO`, le valide, le convertit en
entité avec `FileDtoMapper`, puis délègue la création à `FileService`.

**Point à vérifier :** le code fourni reçoit actuellement un
`@RequestBody FileDTO`, donc un corps JSON. Si l'API doit téléverser le
contenu binaire d'un fichier, le endpoint devra généralement utiliser
`multipart/form-data` avec `MultipartFile` et `@RequestPart` /
`@RequestParam`, selon le contrat retenu. Le DTO JSON seul ne transporte
pas automatiquement le fichier physique.

### 6.3 Consultation

Les routes de consultation appellent le service puis renvoient le
résultat.

**Amélioration recommandée :** remplacer les retours directs de `File`
par un DTO de réponse. Une entité peut contenir des champs internes ou
des relations qui ne doivent pas être exposés à l'API.

### 6.4 Modification

Le endpoint `PUT /file/{id}` reçoit `FileDTOModify` et transmet les
valeurs au service :

``` java
fileService.updateFile(
    id,
    request.name(),
    request.password(),
    request.expirationDelay()
);
```

Comme `FileDTOModify` est un record, les accesseurs sont `name()`,
`password()` et `expirationDelay()`.

Le service doit vérifier que l'utilisateur authentifié est propriétaire
du fichier avant de modifier celui-ci. Il doit également appliquer les
règles d'expiration. Si le mot de passe est modifié, il doit être haché
avec le mécanisme prévu par l'application ; ne jamais stocker un mot de
passe en clair.

### 6.5 Suppression

Le endpoint `DELETE /file/{id}` délègue la suppression au service et
renvoie `204 No Content` en cas de succès.

Le service doit vérifier les droits du propriétaire et gérer de façon
cohérente la suppression de l'enregistrement en base et du fichier
physique.

### 6.6 Téléchargement

Le endpoint `GET /file/download/{id}` appelle
`fileService.downloadFile(id)` et renvoie un `byte[]` avec le type de
contenu binaire et un header `Content-Disposition`.

Le service fourni : - recherche les métadonnées en base ; - récupère le
dossier de stockage ; - construit le chemin à partir du nom ; -
normalise le chemin et vérifie qu'il reste dans le dossier autorisé ; -
vérifie que le fichier physique existe ; - lit le contenu avec
`Files.readAllBytes`.

Pour un stockage local, conserver les protections contre les chemins
malveillants. Le dossier de stockage devrait être résolu en chemin
absolu et normalisé avant les vérifications. Le nom physique stocké
devrait idéalement être généré côté serveur et distinct du nom original
fourni par l'utilisateur.

Pour les fichiers volumineux, `Files.readAllBytes` charge tout le
fichier en mémoire. Envisager un flux (`Resource`, `InputStreamResource`
ou `StreamingResponseBody`) afin d'éviter une consommation mémoire
excessive.

Le nom envoyé dans `Content-Disposition` devrait être le nom original
contrôlé et correctement encodé, plutôt qu'un nom générique construit
uniquement avec l'identifiant.

## 7. Sécurité et règles métier DataShare

Les règles ci-dessous reprennent les exigences fonctionnelles évoquées
pour le projet. Elles doivent être implémentées et testées dans les
services et la configuration de sécurité ; la documentation seule ne les
applique pas.

### Authentification et autorisation

-   Les routes privées doivent exiger une authentification valide.
-   Les opérations de modification et de suppression doivent vérifier
    que l'utilisateur connecté est propriétaire de la ressource.
-   Ne pas faire confiance à un identifiant de propriétaire fourni par
    le client pour déterminer les droits.
-   Le téléchargement peut être public selon le contrat API, mais un
    fichier protégé par mot de passe doit alors exiger une vérification
    dédiée.
-   Les jetons et secrets ne doivent jamais être consignés dans les logs
    ni renvoyés dans des réponses non prévues.

### Mots de passe

-   Hacher les mots de passe utilisateur avec un algorithme adapté, par
    exemple BCrypt via `PasswordEncoder`.
-   Hacher également les mots de passe de fichiers s'ils doivent être
    vérifiés ultérieurement.
-   Ne jamais renvoyer de mot de passe, même haché, dans les DTO de
    réponse.
-   Ne jamais comparer directement un mot de passe en clair à un hash ;
    utiliser le vérificateur prévu (`PasswordEncoder.matches`).

### Expiration et désactivation des fichiers

Règles fonctionnelles définies pour DataShare :

-   À expiration, un fichier devient inaccessible et doit être supprimé
    automatiquement selon la politique du projet.
-   Un fichier expiré ne peut pas être réactivé.
-   Le téléchargement d'un fichier inexistant, désactivé, expiré ou
    supprimé doit répondre `404 Not Found`, conformément au contrat API.
-   Un mot de passe de fichier incorrect peut répondre
    `401 Unauthorized`, selon le contrat retenu.
-   La vérification de l'expiration doit être faite au moment de la
    requête de téléchargement. Un traitement planifié (`@Scheduled`)
    peut compléter cette vérification pour effectuer le nettoyage, mais
    ne doit pas être l'unique protection.

### Stockage des fichiers

-   Limiter la taille des fichiers et les types autorisés.
-   Ne pas utiliser directement un nom de fichier fourni par le client
    comme chemin de stockage.
-   Vérifier que le chemin final reste dans le répertoire autorisé.
-   Éviter d'exposer le chemin physique dans les réponses API.
-   Définir une stratégie en cas d'échec partiel entre suppression du
    fichier physique et suppression de l'enregistrement en base.

## 8. Conventions HTTP

  -----------------------------------------------------------------------
  Code                                Signification habituelle
  ----------------------------------- -----------------------------------
  `200 OK`                            Requête réussie avec contenu

  `201 Created`                       Ressource créée

  `204 No Content`                    Opération réussie sans corps de
                                      réponse

  `400 Bad Request`                   Requête invalide ou validation
                                      échouée

  `401 Unauthorized`                  Authentification absente ou
                                      invalide

  `403 Forbidden`                     Utilisateur authentifié mais non
                                      autorisé

  `404 Not Found`                     Ressource introuvable ou
                                      volontairement masquée

  `409 Conflict`                      Conflit avec l'état actuel, par
                                      exemple identifiant déjà utilisé

  `413 Content Too Large`             Fichier trop volumineux

  `415 Unsupported Media Type`        Type de contenu non accepté

  `500 Internal Server Error`         Erreur inattendue côté serveur
  -----------------------------------------------------------------------

Il est préférable de centraliser la traduction des exceptions en
réponses HTTP avec `@RestControllerAdvice`, plutôt que de laisser chaque
Controller gérer les exceptions de manière différente.

## 9. Points à corriger ou vérifier dans le Controller fourni

1.  **Préfixe de route :** `@RequestMapping` ne définit aucun préfixe.
    Les routes sont donc exactement celles indiquées dans le tableau.
    Ajouter un préfixe commun uniquement si le contrat API le prévoit.
2.  **Slash initial :** utiliser de manière cohérente
    `@PutMapping("/file/{id}")` et `@DeleteMapping("/file/{id}")`.
    Spring accepte souvent les variantes, mais une convention uniforme
    améliore la lisibilité.
3.  **Réponse de création :** le `POST /file` renvoie actuellement `201`
    sans corps. C'est valide si c'est le contrat voulu ; sinon, renvoyer
    un DTO de création et éventuellement un header `Location`.
4.  **Entités renvoyées :** `List<File>` et `File` exposent directement
    les entités. Préférer des DTO de réponse.
5.  **Autorisation :** aucune vérification de propriétaire n'est visible
    dans le Controller. Elle doit être assurée dans le service ou par
    une couche de sécurité.
6.  **Téléchargement protégé :** le Controller fourni ne reçoit pas
    encore `X-File-Password`. Ajouter ce header si le contrat API le
    prévoit.
7.  **Fichier expiré ou inactif :** le service de téléchargement doit
    contrôler ces états avant de lire le fichier.
8.  **Nom du fichier :** le header actuel utilise `file_<id>`. Prévoir
    le nom de téléchargement original si celui-ci est conservé et
    validé.
9.  **Chargement en mémoire :** `byte[]` convient aux fichiers de taille
    limitée ; préférer le streaming pour des fichiers volumineux.

## 10. Exemple de flux d'une requête

Pour une modification de fichier :

``` text
Client HTTP
    |
    | PUT /file/{id} + JSON
    v
FileController
    |
    | @Valid vérifie le DTO
    v
FileService
    |
    | vérifie existence, propriétaire et expiration
    | applique les modifications
    v
FileRepository
    |
    | sauvegarde en base
    v
FileController
    |
    | HTTP 204 No Content
    v
Client HTTP
```

Cette séparation s'applique de la même façon aux classes, records,
interfaces, DTO et entités : chaque type conserve une responsabilité
claire.

## 11. Compilation et tests

Commandes Maven usuelles :

``` bash
# Compiler et exécuter les tests
mvn clean test

# Construire le projet
mvn clean package

# Démarrer l'application avec Maven
mvn spring-boot:run
```

Après modification d'un DTO, d'un mapper ou d'une dépendance : -
recharger le projet Maven dans l'IDE ; - vérifier les imports
`jakarta.*` / `org.springframework.*` ; - relancer une compilation
propre si les classes générées par Lombok ou MapStruct ne sont pas à
jour.

### Tests à prévoir

-   validation des DTO (champs manquants, vides ou invalides) ;
-   création et consultation d'un fichier ;
-   modification par le propriétaire ;
-   tentative de modification par un autre utilisateur ;
-   suppression et cohérence du stockage physique ;
-   téléchargement d'un fichier présent ;
-   téléchargement d'un fichier absent, désactivé ou expiré ;
-   mot de passe de fichier correct et incorrect ;
-   fichier trop volumineux ou type non autorisé ;
-   nettoyage automatique des fichiers expirés.

## 12. Glossaire

  -----------------------------------------------------------------------
  Terme                               Définition
  ----------------------------------- -----------------------------------
  API REST                            Interface HTTP organisée autour de
                                      ressources

  DTO                                 Objet de transfert de données entre
                                      client et API

  Entity                              Objet représentant une donnée
                                      persistée

  Repository                          Couche d'accès aux données

  Service                             Couche contenant les règles métier

  Mapper                              Composant de conversion entre types

  Record                              Type Java concis, immuable, adapté
                                      aux données

  Bean Validation                     Validation déclarative avec des
                                      annotations

  JWT                                 Jeton signé utilisé pour
                                      transporter des informations
                                      d'authentification

  Multipart                           Format HTTP permettant d'envoyer
                                      plusieurs parties, notamment un
                                      fichier
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 13. Informations à compléter

Cette documentation est basée sur le `FileController` communiqué et sur
les choix techniques décrits jusqu'ici. Pour la rendre exhaustive,
compléter les éléments suivants à partir du code réel :

-   version exacte de Spring Boot et dépendances de `pom.xml` ;
-   configuration PostgreSQL et migrations ;
-   modèle exact des entités `User` et `File` ;
-   DTO et mappers réellement disponibles ;
-   signature et règles complètes de `FileService` et `UserService` ;
-   configuration JWT et règles d'accès par endpoint ;
-   dossier de stockage et limites de téléversement ;
-   stratégie de suppression automatique des fichiers expirés ;
-   format exact des réponses d'erreur.

**Principe de maintenance :** à chaque ajout ou modification d'une
route, mettre à jour le tableau des endpoints, les DTO concernés, les
règles de sécurité et les tests associés.
