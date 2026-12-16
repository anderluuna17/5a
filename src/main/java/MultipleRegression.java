public class MultipleRegression {
    private static final double TOLERANCE = 1e-12;
    private static final double PREDICTION_P = 0.35;

    private final double[] w;
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final int n;
    private final double[] beta;
    private final double sigma;
    private final double tValue;

    public MultipleRegression(double[] w, double[] x, double[] y, double[] z) {
        if (w.length != x.length || w.length != y.length || w.length != z.length) {
            throw new IllegalArgumentException("w, x, y, z deben tener la misma cantidad de datos.");
        }
        if (w.length < 5) throw new IllegalArgumentException("Se requieren al menos 5 programas.");
        requireFinite(w);
        requireFinite(x);
        requireFinite(y);
        requireFinite(z);

        this.w = w;
        this.x = x;
        this.y = y;
        this.z = z;
        this.n = w.length;
        this.beta = new Gauss().solve(equations());
        this.sigma = standardDeviation();

        SimpsonIntegration integration = new SimpsonIntegration(new GammaFunction(), TOLERANCE);
        this.tValue = new Logic(integration, new Output()).findX(PREDICTION_P, n - 4, TOLERANCE);
    }

    public double beta0() { return beta[0]; }
    public double beta1() { return beta[1]; }
    public double beta2() { return beta[2]; }
    public double beta3() { return beta[3]; }

    public double predict(double wk, double xk, double yk) {
        requireFinite(new double[] {wk, xk, yk});
        return beta[0] + wk * beta[1] + xk * beta[2] + yk * beta[3];
    }

    public double range(double wk, double xk, double yk) {
        requireFinite(new double[] {wk, xk, yk});
        double root = 1 + 1.0 / n + term(wk, w) + term(xk, x) + term(yk, y);
        return tValue * sigma * Math.sqrt(root);
    }

    public double upi(double wk, double xk, double yk) { return predict(wk, xk, yk) + range(wk, xk, yk); }
    public double lpi(double wk, double xk, double yk) { return predict(wk, xk, yk) - range(wk, xk, yk); }

    // Las 4 ecuaciones de la pagina 7 del PDF
    private double[][] equations() {
        return new double[][] {
            {n,      sum(w),    sum(x),    sum(y),    sum(z)},
            {sum(w), sum(w, w), sum(w, x), sum(w, y), sum(w, z)},
            {sum(x), sum(w, x), sum(x, x), sum(x, y), sum(x, z)},
            {sum(y), sum(w, y), sum(x, y), sum(y, y), sum(y, z)}
        };
    }

    private double standardDeviation() {
        double total = 0;
        for (int i = 0; i < n; i++) {
            double error = z[i] - beta[0] - beta[1] * w[i] - beta[2] * x[i] - beta[3] * y[i];
            total += error * error;
        }
        return Math.sqrt(total / (n - 4));
    }

    // (valor - promedio)^2 entre la suma de (cada dato - promedio)^2
    private double term(double value, double[] data) {
        double average = sum(data) / n;
        double total = 0;
        for (int i = 0; i < n; i++) total += (data[i] - average) * (data[i] - average);
        return (value - average) * (value - average) / total;
    }

    private static double sum(double[] a) {
        double total = 0;
        for (int i = 0; i < a.length; i++) total += a[i];
        return total;
    }

    private static double sum(double[] a, double[] b) {
        double total = 0;
        for (int i = 0; i < a.length; i++) total += a[i] * b[i];
        return total;
    }

    private static void requireFinite(double[] values) {
        for (double value : values) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Todos los datos deben ser números finitos.");
        }
    }
}
