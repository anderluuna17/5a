public class Gauss {
    private static final double PIVOT_LIMIT = 1e-6;

    // Cada fila trae los coeficientes y en la ultima columna el resultado
    public double[] solve(double[][] a) {
        int n = a.length;
        for (int i = 0; i < n; i++) {
            int k = findPivot(a, i);
            if (Math.abs(a[k][i]) < PIVOT_LIMIT) {
                throw new IllegalArgumentException("El sistema no tiene solución única con esos datos.");
            }
            double[] temp = a[i];
            a[i] = a[k];
            a[k] = temp;

            double pivot = a[i][i];
            for (int j = i; j <= n; j++) {
                a[i][j] = a[i][j] / pivot;
            }
            for (int row = i + 1; row < n; row++) {
                double factor = a[row][i];
                for (int j = i; j <= n; j++) {
                    a[row][j] = a[row][j] - factor * a[i][j];
                }
            }
        }
        return backSubstitution(a);
    }

    private int findPivot(double[][] a, int column) {
        int k = column;
        for (int row = column + 1; row < a.length; row++) {
            if (Math.abs(a[row][column]) > Math.abs(a[k][column])) k = row;
        }
        return k;
    }

    private double[] backSubstitution(double[][] a) {
        int n = a.length;
        double[] result = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            result[i] = a[i][n];
            for (int j = i + 1; j < n; j++) {
                result[i] = result[i] - a[i][j] * result[j];
            }
        }
        return result;
    }
}
