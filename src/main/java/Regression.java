public class Regression {
    private static final double TOLERANCE = 1e-12;
    private static final double DEGENERATE_LIMIT = 1e-9;
    private static final double PREDICTION_P = 0.35;

    private final int n;
    private final double xAvg;
    private final double sxx;
    private final double r;
    private final double beta0;
    private final double beta1;
    private final double sigma;
    private final double tValue;
    private final SimpsonIntegration integration;

    public Regression(double[] x, double[] y) {
        if (x == null || y == null || x.length != y.length) {
            throw new IllegalArgumentException("x e y deben tener la misma cantidad de datos.");
        }
        if (x.length < 3) throw new IllegalArgumentException("Se requieren al menos 3 pares de datos.");
        requireFinite(x);
        requireFinite(y);

        this.n = x.length;
        this.xAvg = average(x);
        double yAvg = average(y);
        double sxxSum = 0;
        double syySum = 0;
        double sxySum = 0;
        for (int i = 0; i < n; i++) {
            sxxSum += (x[i] - xAvg) * (x[i] - xAvg);
            syySum += (y[i] - yAvg) * (y[i] - yAvg);
            sxySum += (x[i] - xAvg) * (y[i] - yAvg);
        }
        if (sxxSum == 0) throw new IllegalArgumentException("Los valores de x no pueden ser todos iguales.");
        if (syySum == 0) throw new IllegalArgumentException("Los valores de y no pueden ser todos iguales.");

        this.sxx = sxxSum;
        this.r = Math.max(-1, Math.min(1, sxySum / Math.sqrt(sxxSum * syySum)));
        this.beta1 = sxySum / sxxSum;
        this.beta0 = yAvg - beta1 * xAvg;

        double residuals = 0;
        for (int i = 0; i < n; i++) {
            double error = y[i] - beta0 - beta1 * x[i];
            residuals += error * error;
        }
        this.sigma = Math.sqrt(residuals / (n - 2));

        this.integration = new SimpsonIntegration(new GammaFunction(), TOLERANCE);
        this.tValue = new Logic(integration, new Output()).findX(PREDICTION_P, n - 2, TOLERANCE);
    }

    public int size() { return n; }
    public double correlation() { return r; }
    public double rSquared() { return r * r; }
    public double beta0() { return beta0; }
    public double beta1() { return beta1; }

    public double tailArea() {
        double remaining = 1 - r * r;
        if (remaining < DEGENERATE_LIMIT) return 0;
        double x = Math.abs(r) * Math.sqrt(n - 2) / Math.sqrt(remaining);
        double p = integration.integrate(0, x, n - 2);
        return Math.max(0, 1 - 2 * p);
    }

    public double predict(double xk) {
        requireFinite(new double[] {xk});
        return beta0 + beta1 * xk;
    }

    public double range(double xk) {
        requireFinite(new double[] {xk});
        double distance = xk - xAvg;
        return tValue * sigma * Math.sqrt(1 + 1.0 / n + distance * distance / sxx);
    }

    public double upi(double xk) { return predict(xk) + range(xk); }
    public double lpi(double xk) { return predict(xk) - range(xk); }

    private static double average(double[] values) {
        double sum = 0;
        for (double value : values) sum += value;
        return sum / values.length;
    }

    private static void requireFinite(double[] values) {
        for (double value : values) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Todos los datos deben ser números finitos.");
        }
    }
}
