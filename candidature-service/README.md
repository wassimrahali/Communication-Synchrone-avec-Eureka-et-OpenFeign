# candidature-service — Atelier 3 : Communication synchrone (Eureka + OpenFeign)

Microservice **consommateur** : un candidat postule à une offre. Il appelle `candidat` et `job`
**par leur nom Eureka** avec OpenFeign (`@FeignClient(name = "candidat")`, `@FeignClient(name = "job")`) —
aucune URL ni port en dur.

| Composant | Port | Nom Eureka | Rôle |
|---|---|---|---|
| eureka-server | 8761 | — | Annuaire |
| job-service | 8081 | job | Fournisseur (`GET /jobs/{id}`, `PATCH /jobs/{id}/availability`) |
| candidat-service | 8082 | candidat | Fournisseur (`GET /candidat/{id}`) |
| **candidature-service** | **8086** | **candidature** | Consommateur (Feign → candidat, job) |
| gateway | 8085 | gateway | Point d'entrée (`/mic3/**` → candidature) |

Le port 8086 évite la collision avec la Gateway (8085) et les 2es instances (8083/8084) de l'Atelier 6.

## Lancer
```bash
# ordre : Eureka -> job -> candidat -> candidature (-> gateway)
cd candidature-service && mvn spring-boot:run                 # H2 en mémoire
export DB_PASSWORD=<mot_de_passe_neon>
mvn spring-boot:run -Dspring-boot.run.profiles=postgres       # Neon PostgreSQL
mvn test                                                      # tests (sans Eureka)
```
Ou tout d'un coup : `docker compose up --build` à la racine.
Attendre que `CANDIDAT`, `JOB` et `CANDIDATURE` apparaissent dans http://localhost:8761 (jusqu'à 30 s).

## API (`/mic3/candidature`) — directe :8086 ou via la Gateway :8085
| Méthode | URL | Description |
|---|---|---|
| GET | `/candidat/{id}` | Démo : candidat récupéré via Feign |
| GET | `/applications?candidateId=&jobId=` | Liste (filtres optionnels) |
| GET | `/applications/{id}` | Candidature enrichie (candidat + job, 2 appels Feign) |
| POST | `/applications` | Postuler (règles 1 à 5) → 201 |
| PUT | `/applications/{id}` | Modifier motivation / date |
| DELETE | `/applications/{id}` | Retirer → 204 |

```json
{ "candidateId": 1, "jobId": 1, "motivation": "Je suis motivé", "applicationDate": "2026-12-01" }
```
Données de test : candidats `1..3`, jobs `1..3` (tous ouverts au départ).

### Règles et erreurs
| # | Règle | Sinon |
|---|---|---|
| 1 | Le candidat existe | 404 |
| 2 | Le job existe | 404 |
| 3 | Le job est disponible | 409 |
| 4 | Une seule candidature par (candidat, job) | 409 |
| 5 | `applicationDate` pas dans le futur | 400 |

| Erreur distante | Exception | Réponse |
|---|---|---|
| Introuvable | `FeignException.NotFound` | 404 |
| Service arrêté / absent d'Eureka | `RetryableException` / `FeignException` | 503 |
| JSON illisible | `DecodeException` | 502 |

## Scénarios
`./scripts/scenarios.sh [candidateId] [jobId]` (ou la collection Postman à la racine).
1. POST valide → 201 · 2. même POST → 409 · 3. `PATCH /jobs/2/availability?available=false` puis POST sur le job 2 → 409
4. candidat 99 → 404 · 5. arrêter candidat-service, attendre son retrait d'Eureka, POST → 503
6. Console : `---> GET http://candidat/candidat/1`

## Modification apportée à job-service
Le sujet suppose un champ `available` et un `PATCH` de disponibilité : ils ont été ajoutés à `job-service`
(`JobDto.available`, `PATCH /jobs/{id}/availability?available=`), sans changer les routes existantes.

## Bonus
- **Round robin** : 2 instances de candidat (`--server.port=8083`), appels répétés à `/mic3/candidature/candidat/1`.
- **Resilience4j** : `spring.cloud.openfeign.circuitbreaker.enabled=true` (fallback `JobClientFallbackFactory`).
- **ErrorDecoder** : `app.feign.custom-error-decoder=true` (`FeignConfig`).
