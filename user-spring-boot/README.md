# API de gestion des utilisateurs et des groupes

Microservice REST développé avec Spring Boot pour consulter et gérer des utilisateurs et leurs groupes. Les données sont stockées dans un fichier JSON, partagé entre les deux ressources.

## Fonctionnalités

- Lister, ajouter et supprimer des utilisateurs.
- Lister, ajouter et supprimer des groupes.
- Vérifier les identifiants, les noms et la cohérence du groupe associé lors des créations.
- Consulter un endpoint de diagnostic et une documentation OpenAPI.

## Technologies

- Java
- Spring Boot 4
- Maven
- Springdoc OpenAPI / Swagger UI
- JSON pour le stockage des données
- Bibliothèque `user-model` du projet

## Démarrer le projet

Le module `user-spring-boot` dépend de l’artefact Maven `R401:user-model:1.0.0`. Depuis le dossier qui contient les deux modules, installez d’abord cette dépendance locale :

```bash
cd user-model
mvn install
```

Puis, depuis le dossier `user-spring-boot`, démarrez l’application en choisissant un fichier de données accessible en écriture :

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--data.file=./data.json
```

L’API est alors disponible à l’adresse `http://localhost:8080`. Le chemin du fichier peut aussi être modifié dans `src/main/resources/application.properties`.

## API

| Méthode | Route | Description |
| --- | --- | --- |
| `GET` | `/users/` | Récupérer les utilisateurs |
| `POST` | `/users/` | Ajouter un utilisateur |
| `DELETE` | `/users/{uid}` | Supprimer un utilisateur par identifiant |
| `DELETE` | `/users/` | Supprimer tous les utilisateurs |
| `GET` | `/groups/` | Récupérer les groupes |
| `POST` | `/groups/` | Ajouter un groupe |
| `DELETE` | `/groups/{gid}` | Supprimer un groupe par identifiant |
| `DELETE` | `/groups/` | Supprimer tous les groupes |
| `GET` | `/debug/info` | Consulter les informations de diagnostic |

### Exemple : créer un groupe

```bash
curl -X POST http://localhost:8080/groups/ \
  -H "Content-Type: application/json" \
  -d '{"gid":1,"name":"admin"}'
```

### Exemple : créer un utilisateur

Le groupe associé doit déjà exister. La date d’expiration doit être au format `AAAA-MM-JJ`.

```bash
curl -X POST http://localhost:8080/users/ \
  -H "Content-Type: application/json" \
  -d '{"uid":10,"gid":1,"login":"jdoe","description":"Utilisateur de test","password":"change-me","expiration_date":"2027-12-31"}'
```

La documentation interactive est disponible sur [`/openapi/index.html`](http://localhost:8080/openapi/index.html).

## Tests

Depuis le dossier `user-spring-boot` :

```bash
mvn test
```

## Sécurité et limites

Ce projet est destiné à un contexte pédagogique et ne doit pas être exposé tel quel en production. Les mots de passe sont stockés dans le fichier JSON, le filtre d’authentification actuel ne constitue pas une authentification sécurisée et l’endpoint `/debug/info` peut révéler des informations sur le fichier de données. Utilisez uniquement des données fictives.
