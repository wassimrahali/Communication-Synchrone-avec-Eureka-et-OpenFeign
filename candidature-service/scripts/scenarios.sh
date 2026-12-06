#!/usr/bin/env bash
# Scenarios de test du sujet. Prerequis : Eureka, candidat-service, job-service, candidature-service demarres.
# Usage : ./scripts/scenarios.sh [candidateId] [jobId]
BASE=http://localhost:8086/mic3/candidature
CAND=${1:-1}
JOB=${2:-1}
BODY="{\"candidateId\":$CAND,\"jobId\":$JOB,\"motivation\":\"Je suis tres motive par ce poste\"}"

echo "== Demo : GET candidat $CAND via Feign =="
curl -s -w "\nHTTP %{http_code}\n" $BASE/candidat/$CAND

echo; echo "== 1. Postuler (attendu 201) =="
curl -s -w "\nHTTP %{http_code}\n" -H 'Content-Type: application/json' -d "$BODY" $BASE/applications

echo; echo "== 2. Postuler a nouveau (attendu 409) =="
curl -s -w "\nHTTP %{http_code}\n" -H 'Content-Type: application/json' -d "$BODY" $BASE/applications

echo; echo "== 4. Candidat inexistant (attendu 404) =="
curl -s -w "\nHTTP %{http_code}\n" -H 'Content-Type: application/json' \
  -d "{\"candidateId\":99999,\"jobId\":$JOB,\"motivation\":\"test\"}" $BASE/applications

echo; echo "== 5 (regle 5). Date future (attendu 400) =="
curl -s -w "\nHTTP %{http_code}\n" -H 'Content-Type: application/json' \
  -d "{\"candidateId\":$CAND,\"jobId\":$JOB,\"motivation\":\"test\",\"applicationDate\":\"2999-01-01\"}" $BASE/applications

echo; echo "== Liste =="
curl -s -w "\nHTTP %{http_code}\n" "$BASE/applications?candidateId=$CAND"

cat <<MSG

== Scenarios manuels ==
3. Fermer le job puis postuler (attendu 409) :
   curl -X PATCH "http://localhost:8081/jobs/$JOB/availability?available=false"
   (puis relancer un POST avec un autre candidat)
5. Arreter candidat, attendre son retrait d'Eureka (~30-90 s), puis POST -> 503
6. Observer dans la console de candidature : ---> GET http://CANDIDAT/...
MSG
