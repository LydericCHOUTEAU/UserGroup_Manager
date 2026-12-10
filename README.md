# Gestion des utilisateurs et des groupes

Projet Java composé d’un modèle partagé, d’une interface web et d’une API REST pour gérer des utilisateurs et leurs groupes. Les données sont représentées dans un fichier JSON.

## Composants

| Module | Rôle | Technologies |
| --- | --- | --- |
| [`user-model/`](./user-model/) | Modèle `User` / `Group` et lecture-écriture du fichier JSON | Java, Maven, `org.json` |
| [`user-webapp/`](./user-webapp/) | Interface web ZK pour consulter et rechercher les utilisateurs et les groupes | Java, ZK, Maven, Jetty |
| [`user-spring-boot/`](./user-spring-boot/) | API REST pour lister, créer et supprimer des utilisateurs et des groupes | Java, Spring Boot, Springdoc OpenAPI |

`user-model` fournit les classes de données et les outils JSON utilisés par les applications. Les modules web et API sont des applications distinctes ; le projet Maven racine regroupe `user-model` et `user-webapp`, tandis que `user-spring-boot` se construit séparément.

## Prérequis

- JDK compatible avec les dépendances des modules
- Maven

## Compilation

Depuis la racine du dépôt, compilez les modules déclarés dans le projet Maven parent :

```bash
mvn clean install
```

Cette étape installe également `user-model` dans le dépôt Maven local, ce qui permet à `user-spring-boot` de résoudre sa dépendance.

## Lancer les applications

### Interface web ZK

Depuis la racine :

```bash
cd user-webapp
mvn jetty:run
```

L’application utilise le contexte `/webapp` ; la page d’accueil est normalement disponible à `http://localhost:8080/webapp/`.

### API REST Spring Boot

Depuis la racine :

```bash
cd user-spring-boot
mvn spring-boot:run -Dspring-boot.run.arguments=--data.file=./data.json
```

L’API est disponible à `http://localhost:8080`. La documentation interactive OpenAPI est accessible sur [`/openapi/index.html`](http://localhost:8080/openapi/index.html). Pour les routes et les exemples de requêtes, consulter le [README de l’API](./user-spring-boot/README.md).

## Données

Les utilisateurs et les groupes sont conservés dans le même fichier JSON, avec les clés `users` et `groups`. Exemple de structure :

```json
{
  "groups": [
    { "gid": 1, "name": "admin" }
  ],
  "users": [
    {
      "uid": 10,
      "gid": 1,
      "login": "jdoe",
      "description": "Utilisateur de test",
      "password": "mot-de-passe-factice",
      "expiration_date": "2027-12-31"
    }
  ]
}
```

Avant de lancer les applications, vérifiez que leurs chemins de données pointent vers le fichier JSON voulu. Les configurations actuelles contiennent des chemins absolus propres à l’environnement de développement : `data.file` dans `user-spring-boot/src/main/resources/application.properties`, et `DATA_RESOURCE` dans les services de `user-webapp`.

## Sécurité

Ce projet est pédagogique et n’est pas prêt à être exposé en production. Les mots de passe sont stockés en clair dans le JSON, le filtre d’authentification de l’API ne constitue pas une protection réelle et l’endpoint de diagnostic peut révéler des informations sur les données. N’utilisez que des données fictives.
