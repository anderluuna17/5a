import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class App8 {
    public static void main(String[] args) { run(System.in, System.out); }

    public static void run(InputStream input, PrintStream console) {
        try (Scanner scanner = new Scanner(input)) {
            console.print("Agragar LOC (wk): ");
            double wk = Double.parseDouble(scanner.nextLine().trim());
            console.print("Reducción LOC (xk): ");
            double xk = Double.parseDouble(scanner.nextLine().trim());
            console.print("Modificacicón LOC (yk): ");
            double yk = Double.parseDouble(scanner.nextLine().trim());

            console.println("Datos históricos w x y z (línea vacía para terminar):");
            List<double[]> rows = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) break;
                String[] parts = line.split("\\s+");
                if (parts.length != 4) throw new IllegalArgumentException("Cada línea debe tener exactamente w x y z.");
                double[] row = new double[4];
                for (int i = 0; i < 4; i++) row[i] = Double.parseDouble(parts[i]);
                rows.add(row);
            }

            MultipleRegression regression = new MultipleRegression(
                    column(rows, 0), column(rows, 1), column(rows, 2), column(rows, 3));
            String report = report(regression, wk, xk, yk);
            console.print(report);
            new Output().writeData("output/output8.txt", report);
        } catch (RuntimeException | IOException exception) {
            console.println("Datos inválidos: " + exception.getMessage());
        }
    }

    private static String report(MultipleRegression regression, double wk, double xk, double yk) {
        return String.format(Locale.US,
                "beta0 = %.6f%nbeta1 = %.6f%nbeta2 = %.6f%nbeta3 = %.6f%nProjected Hours = %.3f%nRange = %.3f%nUPI(70%%) = %.3f%nLPI(70%%) = %.3f%n",
                regression.beta0(), regression.beta1(), regression.beta2(), regression.beta3(),
                regression.predict(wk, xk, yk), regression.range(wk, xk, yk),
                regression.upi(wk, xk, yk), regression.lpi(wk, xk, yk));
    }

    private static double[] column(List<double[]> rows, int index) {
        double[] values = new double[rows.size()];
        for (int i = 0; i < values.length; i++) values[i] = rows.get(i)[index];
        return values;
    }
}
