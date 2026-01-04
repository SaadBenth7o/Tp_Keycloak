# TP Keycloak - Spring Boot OAuth2 Security

Application Spring Boot sécurisée avec Keycloak OAuth2/OpenID Connect.

## Architecture

```
┌─────────────────┐     1. Login      ┌──────────────────┐
│   Client        │ ──────────────►   │   Keycloak       │
│   (Postman)     │ ◄──────────────   │   (Port 8081)    │
│                 │     2. Token      │                  │
└────────┬────────┘                   └──────────────────┘
         │                                     │
         │ 3. Request + Token                  │
         ▼                                     │
┌─────────────────┐     4. Validate JWT        │
│  Spring Boot    │ ◄──────────────────────────┘
│  (Port 8080)    │
│                 │
│  /app/msg  [USER]
│  /app/info [ADMIN]
│  /app/me   [AUTH]
│  /app/public [ALL]
└─────────────────┘
```

## Prérequis

- Java 21
- Maven
- Docker (pour Keycloak) OU Keycloak téléchargé localement

## 1. Démarrer Keycloak

### Option A: Docker
```bash
docker-compose up -d
```

### Option B: Local
```bash
# Télécharger depuis https://www.keycloak.org/downloads
cd keycloak-23.0/bin
kc.bat start-dev --http-port=8081
```

Accéder à: http://localhost:8081

## 2. Configurer Keycloak

### Créer un compte admin
- Username: `admin`
- Password: `admin`

### Créer un Realm
1. Menu → Create Realm
2. Realm name: `realm_demo`

### Créer un Client
1. Clients → Create client
2. Client ID: `spring-app`
3. Client authentication: OFF
4. Standard flow: ON
5. Valid redirect URIs: `*`

### Créer des Rôles
1. Realm roles → Create role
2. Créer: `USER` et `ADMIN`

### Créer des Utilisateurs

| Username | Password | Roles |
|----------|----------|-------|
| user1 | password123 | USER |
| admin1 | password123 | USER, ADMIN |

1. Users → Add user
2. Credentials → Set password (Temporary: OFF)
3. Role mapping → Assign role

## 3. Démarrer l'application

```bash
cd TpKeycloak
mvn spring-boot:run
```

## 4. Tester avec Postman/cURL

### Obtenir un Token

```bash
curl -X POST "http://localhost:8081/realms/realm_demo/protocol/openid-connect/token" ^
  -H "Content-Type: application/x-www-form-urlencoded" ^
  -d "grant_type=password" ^
  -d "client_id=spring-app" ^
  -d "username=user1" ^
  -d "password=password123"
```

### Tester les Endpoints

```bash
# Public (sans token)
curl http://localhost:8080/app/public

# Avec token USER
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/app/msg

# Avec token ADMIN
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/app/info

# Informations utilisateur
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8080/app/me
```

## 5. Résultats Attendus

| Endpoint | user1 (USER) | admin1 (ADMIN) | Sans token |
|----------|--------------|----------------|------------|
| /app/public | ✅ 200 | ✅ 200 | ✅ 200 |
| /app/msg | ✅ 200 | ✅ 200 | ❌ 401 |
| /app/info | ❌ 403 | ✅ 200 | ❌ 401 |
| /app/me | ✅ 200 | ✅ 200 | ❌ 401 |

## Structure du Projet

```
TpKeycloak/
├── src/main/java/com/example/tpkeycloak/
│   ├── TpKeycloakApplication.java
│   ├── controller/
│   │   └── TestController.java
│   └── security/
│       ├── SecurityConfig.java
│       └── JwtConverter.java
├── src/main/resources/
│   └── application.properties
├── docker-compose.yml
└── pom.xml
```

## Technologies

- Spring Boot 3.2.1
- Spring Security OAuth2 Resource Server
- Keycloak 23.0
- JWT (JSON Web Tokens)
- H2 Database
