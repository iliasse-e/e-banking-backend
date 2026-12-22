# E-Banking Backend (Spring Boot)

API backend de la plateforme **E-Banking**, configurée en **OAuth2 Resource Server JWT** (Keycloak 26) avec **PostgreSQL 16**.

## Stack & points clés

- **Java / Spring Boot** (Spring Security OAuth2 Resource Server JWT, Spring Data JPA)
- **Base de données** : PostgreSQL 16 (les anciens restes H2/MySQL ont été nettoyés de `application.properties`)
- **Sécurité** : validation JWT via `issuer-uri` (`http://localhost:8080/realms/ebanking-realm`) et récupération des clés publiques via `jwk-set-uri` (`http://keycloak:8080/.../certs` en Docker)
- **Rôles** : `USER` et `ADMIN` (mapping depuis `realm_access.roles` via le convertisseur Spring)

## Fichiers importants

- `src/main/resources/application.properties` : configuration par défaut (PostgreSQL, JPA `update`, `show-sql=false`)
- `keycloak/realm-export.json` : export du realm Keycloak monté en lecture seule par l'orchestration Docker
- `Dockerfile` : build de l'image backend utilisée par `e-banking-platform`

## Lancement via Docker Compose (recommandé)

Ce service est conçu pour être lancé depuis le dépôt d'orchestration **`e-banking-platform`** (sur la branche `docker-compose`), qui injecte les variables `SPRING_DATASOURCE_*` et `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_*`.

## Lancement local hors Docker (optionnel)

Si tu lances l'API en dehors de Docker, assure-toi qu'un PostgreSQL écoute sur `localhost:5432` (base `ebanking`, utilisateur `ebanking`) et que Keycloak est accessible sur `http://localhost:8080`.