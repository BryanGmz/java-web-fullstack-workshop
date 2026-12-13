#!/usr/bin/env bash
# Cinco contraseñas incorrectas seguidas y luego la correcta: la cuenta queda bloqueada.
API=${API:-http://localhost:8080/biblioq-api/api}
USUARIO=${1:-mtzul}

for i in 1 2 3 4 5; do
  curl -s -w "  intento $i: HTTP %{http_code}\n" -H 'Content-Type: application/json' \
       -d "{\"username\":\"$USUARIO\",\"password\":\"incorrecta\"}" "$API/auth/login"
done
curl -s -w "  con la correcta: HTTP %{http_code}\n" -H 'Content-Type: application/json' \
     -d "{\"username\":\"$USUARIO\",\"password\":\"Prueba123!\"}" "$API/auth/login"
