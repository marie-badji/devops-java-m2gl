# Achat-en-ligne-ms — Microservice Spring Boot + MySQL + Redis + Docker

> Microservice REST de gestion des achats, ventes et produits — déployé via Docker Compose avec Spring Boot, MySQL, Redis et JWT..

---

## Sommaire

- [Présentation du projet](#présentation-du-projet)
- [Technologies utilisées](#technologies-utilisées)
- [Structure du projet](#structure-du-projet)
- [Étapes de mise en place](#étapes-de-mise-en-place)
- [Configuration](#configuration)
- [Sécurité — JWT](#sécurité--jwt)
- [Endpoints disponibles](#endpoints-disponibles)
- [Cache Redis](#cache-redis)
- [Logs applicatifs](#logs-applicatifs)
- [Dépannage](#dépannage)
- [Lancer le projet](#lancer-le-projet)
- [Auteur](#auteur)

---

## Présentation du projet

**achat-en-ligne-ms** est un microservice REST développé avec **Spring Boot 3.2.3** pour la gestion complète d'une plateforme e-commerce : produits, achats, ventes et utilisateurs.

Le service expose une API sécurisée par **JWT (JSON Web Token)**, avec un cache **Redis** pour les performances, une base de données **MySQL 8**, et une documentation interactive **Swagger UI**. L'ensemble est conteneurisé avec **Docker Compose**.

---

## Technologies utilisées

| Technologie | Version | Rôle |
|-------------|---------|------|
| **Spring Boot** | 3.2.3 | Framework principal |
| **Java** | 17 | Langage de programmation |
| **MySQL** | 8.0 | Base de données relationnelle |
| **Hibernate** | 6.4.4 | ORM / JPA |
| **Redis** | 7.0 | Cache en mémoire |
| **JWT** | — | Authentification stateless |
| **Spring Security** | — | Filtre de sécurité + BCrypt |
| **Swagger / OpenAPI** | 3.0 | Documentation interactive |
| **Docker** | — | Conteneurisation multi-services |
| **Maven** | — | Gestionnaire de dépendances |

---

## Structure du projet

```
achat-en-ligne-ms/
├── src/main/java/com/groupeisi/company/achatenlignems/
│   ├── config/                      # SecurityConfig, LoggingAspect, RedisConfig
│   ├── controller/                  # REST Controllers
│   ├── dto/                         # Data Transfer Objects
│   ├── entities/                    # Entités JPA
│   ├── exception/                   # Gestion des exceptions
│   ├── mapper/                      # Mappers entité ↔ DTO
│   ├── repository/                  # Spring Data JPA Repositories
│   ├── security/                    # JwtAuthFilter + UserDetailsService
│   └── service/                     # Logique métier
├── src/main/resources/
│   ├── application.properties       # Configuration de base
│   ├── application.yml              # Configuration principale (datasource, Redis, JWT)
│   ├── log4j2.xml                   # Configuration des logs
│   └── messages.properties          # Messages d'internationalisation
├── Dockerfile                       # Build image Spring Boot
└── compose.yml                      # Orchestration 3 services (MySQL, Redis, App)
```

---

## Étapes de mise en place

### Étape 1 — Cloner le projet et construire les containers

```bash
docker-compose up --build
```

Les 3 containers démarrent dans l'ordre grâce aux healthchecks :
1. **MySQL** — attend d'être `healthy`
2. **Redis** — attend d'être `healthy`
3. **App Spring Boot** — démarre uniquement quand les deux sont prêts

![Application démarrée](captures/L_appli_a_bien_démarré.png)

---

### Étape 2 — Vérifier que tout tourne

```bash
docker ps
```

Les 3 containers doivent afficher le statut **healthy**.

| Container | Image | Port |
|-----------|-------|------|
| `achat-en-ligne-app` | achat-en-ligne-ms-app | 8080 |
| `achat-en-ligne-mysql` | mysql:8.0 | 3306 |
| `achat-en-ligne-redis` | redis:7.0 | 6379 |

---

### Étape 3 — Accéder à la documentation Swagger

L'interface Swagger est accessible sur `http://localhost:8080/swagger-ui/index.html`.

![Swagger UI — Vue d'ensemble](captures/swagger1.png)

![Section Produits — Endpoints CRUD](captures/swagger2.png)

![Section Ventes et Authentification](captures/swagger3.png)

La spécification OpenAPI 3.0 brute est disponible sur `http://localhost:8080/api-docs`.

![OpenAPI 3.0 — api-docs](captures/api_docs.png)

---

## Configuration

### application.yml

```yaml
spring:
  application:
    name: achat-en-ligne-ms

  datasource:
    url: jdbc:mysql://mysql:3306/achat_en_ligne_db?createDatabaseIfNotExist=true
         &useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
    hibernate:
      ddl-auto: update
    show-sql: true

  data:
    redis:
      host: redis
      port: 6379

server:
  port: 8080

app:
  jwt:
    secret: achat-en-ligne-groupeisi-secret-key-tres-longue-et-securisee-2024
    expiration: 86400000
```

### compose.yml

```yaml
version: '3.8'

services:

  mysql:
    image: mysql:8.0
    container_name: achat-en-ligne-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: achat_en_ligne_db
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
    networks:
      - achat-en-ligne-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-u", "root", "-proot"]
      interval: 10s
      timeout: 5s
      retries: 5
      start_period: 30s

  redis:
    image: redis:7.0
    container_name: achat-en-ligne-redis
    restart: always
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - achat-en-ligne-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  app:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: achat-en-ligne-app
    restart: always
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/achat_en_ligne_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
      SPRING_DATASOURCE_USERNAME: root
      SPRING_DATASOURCE_PASSWORD: root
      SPRING_DATA_REDIS_HOST: redis
      SPRING_DATA_REDIS_PORT: 6379
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
    networks:
      - achat-en-ligne-network

volumes:
  mysql_data:
  redis_data:

networks:
  achat-en-ligne-network:
    driver: bridge
```

### Points clés

- `allowPublicKeyRetrieval=true` — requis pour MySQL 8 avec le driver JDBC (`caching_sha2_password`)
- `createDatabaseIfNotExist=true` — crée automatiquement la base au démarrage
- `ddl-auto: update` — Hibernate met à jour le schéma automatiquement
- `redis.repositories.enabled: false` — Redis utilisé comme cache uniquement

---

## Sécurité — JWT

Toutes les routes (sauf `/api/auth/**` et Swagger) nécessitent un token JWT valide dans le header `Authorization: Bearer <token>`.

### 1. Créer un compte

**POST** `http://localhost:8080/api/auth/register`

```json
{
  "email": "votre@email.com",
  "password": "motdepasse123",
  "role": "ADMIN"
}
```

![Register — Requête](captures/auth1.png)

![Register — Réponse 201 Created](captures/auth2.png)

---

### 2. Se connecter et obtenir le token JWT

**POST** `http://localhost:8080/api/auth/login`

```json
{
  "email": "votre@email.com",
  "password": "motdepasse123"
}
```

![Login — Requête](captures/login1.png)

![Login — Réponse 200 OK avec token JWT](captures/login2.png)

---

### 3. Autoriser Swagger avec le token

Cliquez sur le bouton **Authorize 🔒** en haut à droite de Swagger UI et collez votre token JWT.

![Swagger — Fenêtre d'autorisation Bearer](captures/token.png)

---

## Endpoints disponibles

| Méthode | Endpoint | Accès | Description |
|---------|----------|-------|-------------|
| `POST` | `/api/auth/register` | Public | Créer un nouveau compte |
| `POST` | `/api/auth/login` | Public | Connexion — retourne un token JWT |
| `GET` | `/api/produits` | Authentifié | Récupérer tous les produits (cache Redis) |
| `POST` | `/api/produits` | Authentifié | Créer un nouveau produit |
| `GET` | `/api/produits/{id}` | Authentifié | Récupérer un produit par son ID |
| `PUT` | `/api/produits/{id}` | Authentifié | Mettre à jour un produit |
| `DELETE` | `/api/produits/{id}` | Authentifié | Supprimer un produit |
| `GET` | `/api/produits/user/{userId}` | Authentifié | Produits d'un utilisateur |
| `GET` | `/api/produits/search` | Authentifié | Rechercher des produits par nom |
| `GET` | `/api/achats` | Authentifié | Récupérer tous les achats |
| `POST` | `/api/achats` | Authentifié | Créer un nouvel achat |
| `GET` | `/api/achats/{id}` | Authentifié | Récupérer un achat par ID |
| `PUT` | `/api/achats/{id}` | Authentifié | Mettre à jour un achat |
| `DELETE` | `/api/achats/{id}` | Authentifié | Supprimer un achat |
| `GET` | `/api/ventes` | Authentifié | Récupérer toutes les ventes |
| `POST` | `/api/ventes` | Authentifié | Créer une nouvelle vente |
| `GET` | `/api/ventes/periode` | Authentifié | Ventes entre deux dates |
| `GET` | `/api/users/**` | ADMIN | Gestion des utilisateurs |

### Exemple — Créer un produit

**POST** `http://localhost:8080/api/produits` *(token JWT requis)*

![Ajout produit — Requête](captures/ajout_p1.png)

![Ajout produit — Réponse 201 Created](captures/ajoutp2.png)

### Exemple — Récupérer tous les produits

**GET** `http://localhost:8080/api/produits` *(token JWT requis)*

![Tous les produits — Requête avec token](captures/tous_les_p1.png)

![Tous les produits — Réponse 200 OK](captures/tous_les_p2.png)

---

## Cache Redis

Redis est utilisé comme cache pour les listes de produits grâce à l'annotation `@Cacheable`. Lors du 1er appel `GET /api/produits`, MySQL est interrogé et le résultat est stocké dans Redis. Les appels suivants retournent directement le cache **sans toucher la base de données**.

### Vérifier Redis

```bash
docker exec -it achat-en-ligne-redis redis-cli ping
# → PONG

docker exec -it achat-en-ligne-redis redis-cli
127.0.0.1:6379> KEYS *
# → "produits::SimpleKey []"
```

![Redis CLI — PONG et clé en cache](captures/redis1.png)

### Preuve du cache dans les logs

- **1er appel** `GET /api/produits` → Hibernate génère une requête SQL `SELECT`
- **2ème appel** `GET /api/produits` → **aucune requête SQL** — Redis répond directement

---

## Logs applicatifs

L'application utilise un **LoggingAspect (AOP)** qui intercepte chaque appel de méthode dans les controllers et log les entrées/sorties avec les arguments et résultats.

![Logs — Flux register et login](captures/logs1.png)

![Logs — Requêtes SQL Hibernate](captures/logs2.png)

### Consulter les logs

```bash
# En temps réel
docker logs achat-en-ligne-app -f

# Filtrer (Windows)
docker logs achat-en-ligne-app | findstr /i "produits"

# Filtrer (Linux/Mac)
docker logs achat-en-ligne-app | grep -i "produits"
```

---

## Dépannage

### `UnknownHostException: mysql`

**Cause** — L'application tourne en local (hors Docker) avec `mysql` comme hostname dans l'URL.

**Solution** — Remplacer `mysql` par `localhost` dans l'URL datasource, ou lancer via Docker Compose.

---

### `Public Key Retrieval is not allowed`

**Cause** — MySQL 8 utilise `caching_sha2_password` par défaut.

**Solution** — Ajouter `&allowPublicKeyRetrieval=true&useSSL=false` à la fin de l'URL JDBC dans `compose.yml` :

```yaml
SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/achat_en_ligne_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
```

---

### `403 Forbidden` sur les endpoints

**Cause** — Le token JWT est manquant ou invalide.

**Solution** — Se connecter via `POST /api/auth/login`, copier le token retourné, puis cliquer sur **Authorize** dans Swagger.

---

## Lancer le projet

```bash
# Lancer tous les services
docker-compose up --build

# Vérifier les containers
docker ps

# Accéder à MySQL
docker exec -it achat-en-ligne-mysql mysql -u root -proot achat_en_ligne_db

# Accéder à Redis
docker exec -it achat-en-ligne-redis redis-cli
```

### URLs utiles

| Service | URL |
|---------|-----|
| API (base URL)| `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI Docs | `http://localhost:8080/api-docs` |

---

## Auteur

**Marie BADJI — M2GL ISI**  
Dépôt GitHub : [github.com/marie-badji/devops-java-m2gl](https://github.com/marie-badji/devops-java-m2gl)