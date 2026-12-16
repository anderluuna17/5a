#!/usr/bin/env bash

set -x
mvn jar:jar install:install help:evaluate -Dexpression=project.name
set +x

NAME=`mvn -q -DforceStdout help:evaluate -Dexpression=project.name`
VERSION=`mvn -q -DforceStdout help:evaluate -Dexpression=project.version`
JAR="${JAR:-target/${NAME}-${VERSION}.jar}"
RUN="${RUN:-java -jar $JAR}"

FALLOS=0

# Uso: valor <nombre>  -> extrae "nombre = valor" de $SALIDA
valor() {
    grep -F "$1 = " <<< "$SALIDA" | sed 's/.* = //'
}

# Uso: compara <parametro> <esperado> <tolerancia>
compara() {
    actual=$(valor "$1")
    if [ -n "$actual" ] && awk -v e="$2" -v a="$actual" -v t="$3" 'BEGIN { d = e - a; if (d < 0) d = -d; exit !(d <= t) }'; then
        echo "  PASS  $1  esperado=$2  actual=$actual"
    else
        echo "  FAIL  $1  esperado=$2  actual=$actual"
        FALLOS=$((FALLOS + 1))
    fi
}

# Test 1 del PDF: datos de la Tabla 1, valores esperados de la Tabla 2
# Primero wk, xk, yk y despues el historial (w x y z)
echo "=== Test 1: Tabla 1 (added=185, reused=150, modified=45) ==="
SALIDA=$($RUN <<FIN
185
150
45
345 65 23 31.4
168 18 18 14.6
94 0 0 6.4
187 185 98 28.3
621 87 10 42.1
255 0 0 15.3

FIN
)
echo "$SALIDA"
echo

compara "beta0"           0.56645   0.00001
compara "beta1"           0.06533   0.00001
compara "beta2"           0.008719  0.000001
compara "beta3"           0.15105   0.00001
compara "Projected Hours" 20.76     0.005
compara "UPI(70%)"        26.89     0.005
compara "LPI(70%)"        14.63     0.005

echo
if [ "$FALLOS" -eq 0 ]; then
    echo "RESULTADO: el Test 1 PASO"
else
    echo "RESULTADO: $FALLOS comparaciones FALLARON"
    exit 1
fi
