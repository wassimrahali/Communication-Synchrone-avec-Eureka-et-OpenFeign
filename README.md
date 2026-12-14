# Atelier n°6 — API Gateway (Module AWD)

Projet complet : Eureka Server + Gateway + 2 microservices (Candidat, Job) + collection Postman.

| Module            | Port | Rôle                                   |
|-------------------|------|----------------------------------------|
| eureka-server     | 8761 | Serveur de découverte                  |
| job-service       | 8081 | Microservice Job (`/jobs/**`)          |
| candidat-service  | 8082 | Microservice Candidat (`/candidat/**`) |
| candidature-service | 8086 | Microservice Candidature (`/mic3/**`, Atelier 3, Feign) |
| gateway           | 8085 | API Gateway (point d'entrée unique)    |

Prérequis : JDK 17+, Maven 3.9+ (chaque module est un projet Maven autonome, importable dans l'IDE).

## Ordre de démarrage
```bash
cd eureka-server    && mvn spring-boot:run     # 1. http://localhost:8761
cd job-service      && mvn spring-boot:run     # 2.
cd candidat-service && mvn spring-boot:run     # 3.
cd candidature-service && mvn spring-boot:run  # 4. (Atelier 3, voir candidature-service/README.md)
cd gateway          && mvn spring-boot:run     # 5.
```
Vérifier dans Eureka que CANDIDAT, JOB et GATEWAY sont enregistrés.
Les réponses contiennent le champ `port` : il indique quelle instance a répondu.

## Docker Compose
Depuis la racine du projet, démarrez les quatre services avec :
```bash
docker compose up --build
```
Compose démarre Eureka, les deux microservices et la Gateway. Les services Docker
utilisent `eureka-server` comme adresse Eureka ; depuis votre machine, les mêmes
ports restent accessibles : Eureka `8761`, Job `8081`, Candidat `8082` et Gateway
`8085`. Arrêtez la stack avec `docker compose down`.

## Partie 2 — Routes statiques (sans Eureka)
- Méthode 1 (classe Java) : `mvn spring-boot:run -Dspring-boot.run.profiles=static-java`
- Méthode 2 (properties)  : `mvn spring-boot:run -Dspring-boot.run.profiles=static`
Test : http://localhost:8085/candidat/1 et http://localhost:8085/jobs/1

## Partie 3 — Routes dynamiques (Eureka, `lb://`)
- Méthode 2 (properties, **profil par défaut**) : `mvn spring-boot:run`
- Méthode 1 (classe Java) : `-Dspring-boot.run.profiles=dynamic-java`

### Q2.b — identifier l'algorithme par défaut
1. Dans `GatewayApplication.java`, **commentez** `@LoadBalancerClient(...)` pour revenir au comportement par défaut.
2. Lancez 2 instances de Candidat :
   ```bash
   cd candidat-service
   mvn spring-boot:run                                          # 8082
   mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8083   # autre terminal
   ```
3. Envoyez 8 requêtes `GET http://localhost:8085/candidat/1` et observez la console
   (logs `loadbalancer` + champ `port` de la réponse). Notez ce que vous constatez + capture d'écran.

### Q3 — stratégie Random uniquement pour Candidat
- Déjà codée : `gateway/src/main/java/tn/awd/lbconfig/CandidatLoadBalancerConfig.java`
  + `@LoadBalancerClient(name = "candidat", ...)` dans `GatewayApplication`.
- La config est **hors du package scanné** et sans `@Configuration`, sinon elle s'appliquerait à tous les services.
- Test : 15 requêtes sur `/candidat/1` avec 2 instances → ordre irrégulier. Capture des logs.
- Contre-test : 2 instances de Job (8081 et 8084) → Job reste en alternance (stratégie par défaut).

## Partie 4 — Swagger / Postman
- Docs par microservice : http://localhost:8082/swagger-ui.html , http://localhost:8081/swagger-ui.html
- **Portail unifié via la Gateway** : http://localhost:8085/swagger-ui.html (menu déroulant Candidat / Job) → capture d'écran
- API specs : http://localhost:8082/v3/api-docs et http://localhost:8081/v3/api-docs
- Postman : importer `Atelier_API_Gateway.postman_collection.json`, lancer les requêtes, puis ré-exporter si besoin.

## Atelier RabbitMQ — Communication asynchrone Job → Candidat
Quand une offre est créée (`POST /jobs`), **job-service** publie le message
`Nouvelle offre disponible : <titre>` dans la queue `jobQueue` ; **candidat-service**
(`JobConsumer`, `@RabbitListener`) le consomme et l'affiche dans sa console.

- `candidat-service` : `config/RabbitMQConfig` (déclare la queue durable) et `consumer/JobConsumer`.
- `job-service` : `producer/JobProducer` (`RabbitTemplate`) appelé par `JobController.create()`.
- Dépendance `spring-boot-starter-amqp` dans les deux `pom.xml`, connexion dans `application.properties`
  (`RABBITMQ_HOST`, `localhost` par défaut ; `rabbitmq` sous Docker Compose).

Ordre de démarrage : RabbitMQ (`localhost:5672`, interface `http://localhost:15672`, `guest`/`guest`),
Eureka, **Candidat** (déclare `jobQueue`), puis Job. Avec Docker : `docker compose up --build`.

Test :
```bash
curl -X POST http://localhost:8081/jobs -H "Content-Type: application/json" \
     -d '{"titre":"Développeur Java","entreprise":"Carthys Tech"}'
```
Console Job : `Notification envoyée à RabbitMQ : ...` ; console Candidat : `NOUVELLE NOTIFICATION`.
Test de la file : arrêter Candidat, créer une offre (1 message *Ready* dans `jobQueue`), redémarrer Candidat.

Note technique : la Gateway est réactive (WebFlux) → `springdoc-openapi-starter-webflux-ui`.
Le filtre `RewritePath=/candidat/v3/api-docs,/v3/api-docs` est nécessaire pour que le portail trouve les docs OpenAPI des microservices.
# Architecture-distribue-RENDU-2
# Architecture-distribue-RENDU-2
# Architecture-distribue-RENDU-2
"# Communication-Synchrone-avec-Eureka-et-OpenFeign" 
