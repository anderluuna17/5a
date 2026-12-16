#!/usr/bin/env bash

set -euo pipefail

# Test 1 del PDF (Tabla 1): added, reused, modified y luego w x y z
SALIDA=$(java -cp target/classes App8 <<'EOF'
185
150
45
345 65 23 31.4
168 18 18 14.6
94 0 0 6.4
187 185 98 28.3
621 87 10 42.1
255 0 0 15.3

EOF
)

printf '%s\n' "$SALIDA"

for esperado in \
    'beta0 = 0.566457' \
    'beta1 = 0.065329' \
    'beta2 = 0.008719' \
    'beta3 = 0.151049' \
    'Projected Hours = 20.757' \
    'UPI(70%) = 26.889' \
    'LPI(70%) = 14.626'
do
    if ! grep -Fq -- "$esperado" <<<"$SALIDA"; then
        printf 'Validación del programa 8 fallida: no se encontró "%s".\n' "$esperado" >&2
        exit 1
    fi
done

printf 'Validación del programa 8 completada.\n'