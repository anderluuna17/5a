import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class App7 {
    public static void main(String[] args) { run(System.in, System.out); }

    public static void run(InputStream input, PrintStream console) {
        try (Scanner scanner = new Scanner(input)) {
            console.print("xk: ");
            double xk = Double.parseDouble(scanner.nextLine().trim());
            console.println("Pares x y (línea vacía para terminar):");
            List<Double> xs = new ArrayList<>();
            List<Double> ys = new ArrayList<>();
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) break;
                String[] parts = line.split("\\s+");
                if (parts.length != 2) throw new IllegalArgumentException("Cada línea debe tener exactamente x y.");
                xs.add(Double.parseDouble(parts[0]));
                ys.add(Double.parseDouble(parts[1]));
            }
            Regression regression = new Regression(toArray(xs), toArray(ys));
            String report = report(regression, xk);
            console.print(report);
            new Output().writeData("output/output7.txt", report);
        } catch (RuntimeException | IOException exception) {
            console.println("Datos inválidos: " + exception.getMessage());
        }
    }

    private static String report(Regression regression, double xk) {
        return String.format(Locale.US,
                "r(x,y) = %.9f%nr2 = %.9f%ntail area = %.5E%nbeta0 = %.9f%nbeta1 = %.9f%nyk = %.9f%nRange = %.9f%nUPI(70%%) = %.9f%nLPI(70%%) = %.9f%n",
                regression.correlation(), regression.rSquared(), regression.tailArea(),
                regression.beta0(), regression.beta1(), regression.predict(xk),
                regression.range(xk), regression.upi(xk), regression.lpi(xk));
    }

    private static double[] toArray(List<Double> values) {
        double[] array = new double[values.size()];
        for (int i = 0; i < array.length; i++) array[i] = values.get(i);
        return array;
    }
}
