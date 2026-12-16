import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class A8Test {
    private static final String TABLE_1 = "345 65 23 31.4\n168 18 18 14.6\n94 0 0 6.4\n187 185 98 28.3\n621 87 10 42.1\n255 0 0 15.3\n";

    private final Path outputPath = Path.of("output", "output8.txt");

    @AfterEach
    void cleanOutput() throws IOException {
        Files.deleteIfExists(outputPath);
    }

    @Test
    void test1Table1() {
        double[] w = {345, 168, 94, 187, 621, 255};
        double[] x = {65, 18, 0, 185, 87, 0};
        double[] y = {23, 18, 0, 98, 10, 0};
        double[] z = {31.4, 14.6, 6.4, 28.3, 42.1, 15.3};
        MultipleRegression regression = new MultipleRegression(w, x, y, z);
        assertEquals(0.56645, regression.beta0(), 0.00001);
        assertEquals(0.06533, regression.beta1(), 0.00001);
        assertEquals(0.008719, regression.beta2(), 0.000001);
        assertEquals(0.15105, regression.beta3(), 0.00001);
        assertEquals(20.76, regression.predict(185, 150, 45), 0.005);
        assertEquals(26.89, regression.upi(185, 150, 45), 0.005);
        assertEquals(14.63, regression.lpi(185, 150, 45), 0.005);
    }

    @Test
    void test2Table3() {
        double[] w = {1142, 863, 1065, 554, 983, 256};
        double[] x = {1060, 995, 3205, 120, 2896, 485};
        double[] y = {325, 98, 23, 0, 120, 88};
        double[] z = {201, 98, 162, 54, 138, 61};
        MultipleRegression regression = new MultipleRegression(w, x, y, z);
        assertEquals(6.7013, regression.beta0(), 0.0001);
        assertEquals(0.0784, regression.beta1(), 0.0001);
        assertEquals(0.0150, regression.beta2(), 0.0001);
        assertEquals(0.2461, regression.beta3(), 0.0001);
        assertEquals(140.9, regression.predict(650, 3000, 155), 0.1);
        assertEquals(38.846, regression.range(650, 3000, 155), 0.01);
        assertEquals(179.7, regression.upi(650, 3000, 155), 0.1);
        assertEquals(102.1, regression.lpi(650, 3000, 155), 0.1);
    }

    @Test
    void gaussSolvesPdfExample() {
        double[][] system = {{2, 3, 8}, {3, 6, 15}};
        double[] result = new Gauss().solve(system);
        assertEquals(1, result[0], 1e-9);
        assertEquals(2, result[1], 1e-9);
    }

    @Test
    void gaussRejectsSystemWithoutUniqueSolution() {
        double[][] system = {{1, 2, 3}, {2, 4, 6}};
        assertThrows(IllegalArgumentException.class, () -> new Gauss().solve(system));
    }

    @Test
    void invalidDataIsRejected() {
        double[] four = {1, 2, 3, 4};
        double[] five = {1, 2, 3, 4, 5};
        double[] withNaN = {1, 2, Double.NaN, 4, 5};
        assertThrows(IllegalArgumentException.class, () -> new MultipleRegression(five, four, five, five));
        assertThrows(IllegalArgumentException.class, () -> new MultipleRegression(five, five, four, five));
        assertThrows(IllegalArgumentException.class, () -> new MultipleRegression(five, five, five, four));
        assertThrows(IllegalArgumentException.class, () -> new MultipleRegression(four, four, four, four));
        assertThrows(IllegalArgumentException.class, () -> new MultipleRegression(withNaN, five, five, five));
    }

    @Test
    void appReadsDataPrintsResultAndWritesFile() throws IOException {
        String console = runApp("185\n150\n45\n" + TABLE_1 + "\n");
        assertTrue(console.contains("beta0 = 0.566457"));
        assertTrue(console.contains("beta1 = 0.065329"));
        assertTrue(console.contains("beta2 = 0.008719"));
        assertTrue(console.contains("beta3 = 0.151049"));
        assertTrue(console.contains("Projected Hours = 20.757"));
        assertTrue(console.contains("UPI(70%) = 26.889"));
        assertTrue(console.contains("LPI(70%) = 14.626"));
        assertTrue(Files.readString(outputPath).contains("Range = 6.131"));
    }

    @Test
    void appReportsInvalidInput() {
        assertTrue(runApp("abc\n").contains("Datos inválidos:"));
        assertTrue(runApp("").contains("Datos inválidos:"));
        assertTrue(runApp("185\n150\n45\n1 2 3\n").contains("Datos inválidos: Cada línea"));
        assertTrue(runApp("185\n150\n45\n1 2 3 4\n").contains("Datos inválidos: Se requieren"));
        // Si nunca se reuso codigo, la columna x es puro cero y no hay solucion
        assertTrue(runApp("185\n150\n45\n10 0 1 5\n20 0 3 9\n30 0 2 11\n40 0 7 20\n50 0 4 19\n").contains("no tiene solución única"));
    }

    @Test
    void appMainUsesStandardInputAndOutput() {
        new App8();
        var originalIn = System.in;
        var originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(("185\n150\n45\n" + TABLE_1).getBytes()));
            System.setOut(new PrintStream(bytes));
            App8.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertTrue(bytes.toString().contains("Projected Hours = 20.757"));
    }

    private static String runApp(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        App8.run(new ByteArrayInputStream(input.getBytes()), new PrintStream(bytes));
        return bytes.toString();
    }
}