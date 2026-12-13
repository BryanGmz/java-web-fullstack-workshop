#!/usr/bin/env bash
# Dos bibliotecarios prestan la misma copia al mismo tiempo. Solo uno debe lograrlo.
# Uso (Git Bash en Windows): bash concurrencia.sh BQ-0003
API=${API:-http://localhost:8080/biblioq-api/api}
COPIA=${1:-BQ-0003}

token() {
  curl -s -H 'Content-Type: application/json' \
       -d "{\"username\":\"$1\",\"password\":\"Prueba123!\"}" "$API/auth/login" \
    | sed -E 's/.*"accessToken":"([^"]+)".*/\1/'
}

prestar() {
  curl -s -o "/tmp/prestamo_$2.json" -w "$2 -> HTTP %{http_code}\n" \
       -H 'Content-Type: application/json' -H "Authorization: Bearer $1" \
       -d "{\"idSocio\":$2,\"codigos\":[\"$COPIA\"]}" "$API/prestamos"
}

T1=$(token cmendez)
T2=$(token lbarrios)

prestar "$T1" 4 &
prestar "$T2" 7 &
wait

cat /tmp/prestamo_4.json; echo
cat /tmp/prestamo_7.json; echo
