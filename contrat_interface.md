
# Contrat d'interface – Site de téléchargement

**Version :** 1.0  
**Type :** API REST  
**Format des échanges :** JSON  
**Protocole :** HTTPS

---

## 1. Présentation du projet

Cette API permet de gérer les utilisateurs et les fichiers d'une plateforme de téléchargement.

Elle permet notamment :
- La création et la gestion des comptes utilisateurs.
- L'authentification des utilisateurs.
- L'ajout et la gestion des fichiers.
- La consultation des fichiers disponibles.
- Le téléchargement des fichiers.

## 2. Informations générales

| Paramètre | Valeur |
|---|---|
| Architecture | REST |
| Format des données | JSON |
| Encodage | UTF-8 |
| Protocole | HTTPS |
| Authentification | Bearer Token |
| Version de l'API | v1 |

**URL de base :**

`http://localhost:3000/api/v1`

## 3. Authentification

Les utilisateurs doivent être authentifiés pour accéder aux fonctionnalités protégées.

Le token d'authentification doit être transmis dans le header :

`Authorization: Bearer <token>`

Les mots de passe doivent être stockés sous forme de hash sécurisé.

## 4. Liste des endpoints

### 4.1 Gestion des utilisateurs

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| POST | `/user/register` | Inscription d'un utilisateur | Non |
| POST | `/user/login` | Connexion d'un utilisateur | Non |
| PUT | `/user/{id}` | Modification des informations utilisateur | Oui |
| GET | `/user/me` | Informations de l'utilisateur connecté | Oui |
| DELETE | `/user/{id}` | Suppression d'un utilisateur | Oui |

### 4.2 Gestion des fichiers

| Méthode | Endpoint | Description | Authentification |
|---|---|---|---|
| POST | `/file` | Création d'un fichier | Oui |
| GET | `/file/list` | Liste de tous les fichiers avec leur propriétaire et leur statut | Oui |
| GET | `/file/{id}` | Informations d'un fichier | Oui |
| GET | `/file/list/{id}` | Liste des fichiers d'un propriétaire | Oui |
| GET | `/file/download/{id}` | Téléchargement d'un fichier avec mot de passe dans le header ou sans mot de passe | Non |
| DELETE | `/file/{id}` | Suppression d'un fichier | Oui |
| PUT | `/file/{id}` | Modification des informations d'un fichier, y compris son mot de passe | Oui |

---

## 5. Description détaillée des endpoints

### 5.1 Inscription d'un utilisateur

| Propriété | Valeur |
|---|---|
| Méthode | POST |
| Endpoint | `/user/register` |
| Authentification | Non |
| Content-Type | application/json |

**Paramètres d'entrée :**

```json
{
    "firstname": "Jean",
    "lastname": "Dupont",
    "username": "JeanDupont",
    "password": "MotDePasse123"
}
```

**Réponse attendue – 201 Created :**

```json
{
    "id": 1,
    "firstname": "Jean",
    "lastname": "Dupont",
    "username": "JeanDupont"
}
```

### 5.2 Connexion d'un utilisateur

| Propriété | Valeur |
|---|---|
| Méthode | POST |
| Endpoint | `/user/login` |
| Authentification | Non |
| Content-Type | application/json |

**Paramètres d'entrée :**

```json
{
  "username": "JeanDupont",
  "password": "MotDePasse123"
}
```

**Réponse attendue – 200 OK :**

```json
{
  "token": "exemple_token",
  "tokenType": "Bearer"
}
```

### 5.3 Modification des informations utilisateur

| Propriété | Valeur |
|---|---|
| Méthode | PUT |
| Endpoint | `/user/{id}` |
| Authentification | Oui |
| Content-Type | application/json |

**Paramètres d'entrée :**

| Paramètre | Type | Description |
|---|---|---|
| id | Integer | Identifiant de l'utilisateur |
| firstname | String | Nouveau prénom de l'utilisateur |
| lastname | String | Nouveau nom de l'utilisateur |
| username | String | Nouveau pseudonyme d'utilisateur |
| password | String | Nouveau mot de passe (si modification souhaitée) |

**Exemple de requête :**

```json
{
    "firstname": "Nouveau_Jean",
    "lastname": "Nouveau_Dupont",
    "username": "Nouveau_JeanDupont"
}
```

**Réponse attendue – 200 OK :**

```json
{
  "id": 1,
    "firstname": "Nouveau_Jean",
    "lastname": "Nouveau_Dupont",
    "username": "Nouveau_JeanDupont"
}
```

### 5.4 Consultation de l'utilisateur connecté

| Propriété | Valeur |
|---|---|
| Méthode | GET |
| Endpoint | `/user/me` |
| Authentification | Oui |

**Réponse attendue – 200 OK :**

```json
{
    "id": 1,
    "firstname": "Jean",
    "lastname": "Dupont",
    "username": "JeanDupont"
}
```

### 5.5 Création d'un fichier

| Propriété | Valeur |
|---|---|
| Méthode | POST |
| Endpoint | `/file` |
| Authentification | Oui |
| Content-Type | multipart/form-data |

**Paramètres d'entrée :**

| Paramètre | Type | Obligatoire | Description |
|---|---|---|---|
| file | File | Oui | Fichier à envoyer |
| description | Text | Non | Phrase explicative du fichier |
| password | String | Non | Mot de passe de protection |
| expirationDate | DateTime | Oui | Date d'expiration |

**Réponse attendue – 201 Created :**

```json
{
  "id": 42,
  "name": "document.pdf",
  "size": 204800,
  "isActive": true
}
```

### 5.6 Consultation de la liste des fichiers

| Propriété | Valeur |
|---|---|
| Méthode | GET |
| Endpoint | `/file/list` |
| Authentification | Oui |

**Réponse attendue – 200 OK :**

```json
{
  "files": [
    {
      "id": 42,
      "name": "document.pdf",
      "owner": {
        "id": 1,
        "username": "JeanDupont"
      },
      "isActive": true
    },
    {
      "id": 43,
      "name": "image.png",
      "owner": {
        "id": 2,
        "username": "Marie"
      },
      "isActive": true
    }
  ]
}
```

### 5.7 Consultation des informations d'un fichier

| Propriété | Valeur |
|---|---|
| Méthode | GET |
| Endpoint | `/file/{id}` |
| Authentification | Oui |

**Paramètres d'entrée :**

| Paramètre | Type | Description |
|---|---|---|
| id | Integer | Identifiant du fichier |

**Réponse attendue – 200 OK :**

```json
{
  "id": 42,
  "name": "document.pdf",
  "size": 204800,
  "owner": "JeanDupont",
  "isActive": true,
  "expirationDate": "2027-01-01T00:00:00Z"
}
```

Le mot de passe du fichier ne doit jamais être retourné dans cette réponse.

### 5.8 Consultation des fichiers d'un propriétaire

| Propriété | Valeur |
|---|---|
| Méthode | GET |
| Endpoint | `/file/list/{id}` |
| Authentification | Oui |

**Paramètres d'entrée :**

| Paramètre | Type | Description |
|---|---|---|
| id | Integer | Identifiant du propriétaire |

**Réponse attendue – 200 OK :**

```json
{
  "files": [
    {
      "id": 42,
      "name": "document.pdf",
      "isActive": true
    },
    {
      "id": 43,
      "name": "image.png",
      "isActive": true
    }
  ]
}
```

### 5.9 Téléchargement d'un fichier

| Propriété | Valeur |
|---|---|
| Méthode | GET |
| Endpoint | `/file/download/{id}` |
| Authentification | Selon configuration |
| Réponse | Contenu binaire du fichier |

**Paramètres d'entrée :**

| Paramètre | Type | Emplacement | Description |
|---|---|---|---|
| id | Integer | URL | Identifiant du fichier |
| X-File-Password | String | Header | Mot de passe du fichier si protégé |

**Exemple de requête :**

```http
GET /file/download/42
X-File-Password: MonMotDePasse
```

**Réponse attendue – 200 OK :**

Le serveur retourne directement le contenu binaire du fichier.

Headers de réponse :
- `Content-Type` : type MIME du fichier.
- `Content-Disposition` : attachment avec le nom du fichier.

### 5.10 Modification des informations d'un fichier

| Propriété | Valeur |
|---|---|
| Méthode | PUT |
| Endpoint | `/file/{id}` |
| Authentification | Oui |
| Content-Type | application/json |

**Paramètres d'entrée :**

| Paramètre | Type | Obligatoire | Description |
|---|---|---|---|
| id | Integer | Oui | Identifiant du fichier |
| name | String | Non | Nouveau nom du fichier |
| password | String | Non | Nouveau mot de passe du fichier |
| isActive | Boolean | Non | Statut du fichier |
| expirationDate | DateTime | Non | Nouvelle date d'expiration |

**Exemple de requête :**

```json
{
  "name": "nouveau-nom.pdf",
  "password": "NouveauMotDePasse",
  "isActive": true,
  "expirationDate": "2027-06-01T00:00:00Z"
}
```

**Réponse attendue – 200 OK :**

```json
{
  "id": 42,
  "name": "nouveau-nom.pdf",
  "isActive": true,
  "expirationDate": "2027-06-01T00:00:00Z"
}
```

Le mot de passe ne doit pas être retourné dans la réponse.

### 5.11 Suppression d'un utilisateur

| Propriété | Valeur |
|---|---|
| Méthode | DELETE |
| Endpoint | `/user/{id}` |
| Authentification | Oui |

**Paramètres d'entrée :**

| Paramètre | Type | Description |
|---|---|---|
| id | Integer | Identifiant de l'utilisateur |

**Réponse attendue – 204 No Content :**

Le compte utilisateur est supprimé.

La suppression doit également définir le comportement des fichiers appartenant à cet utilisateur (suppression ou conservation).

### 5.12 Suppression d'un fichier

| Propriété | Valeur |
|---|---|
| Méthode | DELETE |
| Endpoint | `/file/{id}` |
| Authentification | Oui |

**Paramètres d'entrée :**

| Paramètre | Type | Description |
|---|---|---|
| id | Integer | Identifiant du fichier |

**Réponse attendue – 204 No Content :**

Le fichier est supprimé et aucune donnée n'est retournée.

---

## 6. Règles de gestion et de sécurité

- Un utilisateur ne peut modifier ou supprimer que son propre compte.
- Un utilisateur ne peut modifier ou supprimer que ses propres fichiers.
- Un fichier inactif ne peut pas être téléchargé.
- Un fichier protégé par mot de passe nécessite une vérification avant téléchargement.
- Les mots de passe utilisateurs et fichiers doivent être stockés sous forme de hash sécurisé.
- Les fichiers doivent respecter une taille maximale définie.
- Les extensions et types MIME autorisés doivent être vérifiés.
- Les échanges doivent être réalisés en HTTPS.
- Les fichiers ne doivent pas être accessibles directement en contournant les contrôles d'autorisation.
- Les mots de passe et tokens ne doivent jamais être retournés dans les réponses API.
