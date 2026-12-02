#!/usr/bin/env bash

set -euo pipefail

SALIDA=$(java -cp target/classes App7 <<'EOF'
386
130 186
650 699
99 132
150 272
128 291
302 331
95 199
945 1890
368 788
961 1601

EOF
)

printf '%s\n' "$SALIDA"

for esperado in \
    'r(x,y) = 0.954496574' \
    'r2 = 0.911063710' \
    'tail area = 1.77517E-05' \
    'beta0 = -22.552532752' \
    'beta1 = 1.727932426' \
    'yk = 644.429383764' \
    'Range = 230.001719702' \
    'UPI(70%) = 874.431103466' \
    'LPI(70%) = 414.427664062'
do
    if ! grep -Fq -- "$esperado" <<<"$SALIDA"; then
        printf 'Validación de 7a fallida: no se encontró "%s".\n' "$esperado" >&2
        exit 1
    fi
done

printf 'Validación de la actividad 7a completada.\n'
