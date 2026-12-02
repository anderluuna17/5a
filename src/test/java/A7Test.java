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

class A7Test {
    private static final double[] PROXY = {130, 650, 99, 150, 128, 302, 95, 945, 368, 961};
    private static final double[] ACTUAL_SIZE = {186, 699, 132, 272, 291, 331, 199, 1890, 788, 1601};
    private static final double[] HOURS = {15.0, 69.9, 6.5, 22.4, 28.4, 65.9, 19.4, 198.7, 38.8, 138.2};
    private static final double[] PROXY_3_6 = {99, 150, 128, 302};
    private static final double[] SIZE_3_6 = {132, 272, 291, 331};
    private static final double[] HOURS_3_6 = {6.5, 22.4, 28.4, 65.9};

    private final Path outputPath = Path.of("output", "output7.txt");

    @AfterEach
    void cleanOutput() throws IOException {
        Files.deleteIfExists(outputPath);
    }

    @Test
    void test1ProxyVsActualSize() {
        Regression regression = new Regression(PROXY, ACTUAL_SIZE);
        assertEquals(0.954496574, regression.correlation(), 1e-8);
        assertEquals(0.91106371, regression.rSquared(), 1e-8);
        assertEquals(1.77517E-05, regression.tailArea(), 1e-10);
        assertEquals(-22.55253275, regression.beta0(), 1e-6);
        assertEquals(1.727932426, regression.beta1(), 1e-8);
        assertEquals(644.4293838, regression.predict(386), 1e-6);
        assertEquals(230.0017197, regression.range(386), 1e-6);
        assertEquals(874.4311035, regression.upi(386), 1e-6);
        assertEquals(414.427664, regression.lpi(386), 1e-6);
        assertEquals(10, regression.size());
    }

    @Test
    void test2ProxyVsActualHours() {
        Regression regression = new Regression(PROXY, HOURS);
        assertEquals(0.933306898, regression.correlation(), 1e-8);
        assertEquals(0.871061766, regression.rSquared(), 1e-8);
        assertEquals(7.98203E-05, regression.tailArea(), 1e-10);
        assertEquals(-4.038881575, regression.beta0(), 1e-8);
        assertEquals(0.16812665, regression.beta1(), 1e-8);
        assertEquals(60.85800528, regression.predict(386), 1e-6);
        assertEquals(27.55764748, regression.range(386), 1e-6);
        assertEquals(88.41565276, regression.upi(386), 1e-6);
        assertEquals(33.3003578, regression.lpi(386), 1e-6);
    }

    @Test
    void test3ProgramsThreeToSixSize() {
        Regression regression = new Regression(PROXY_3_6, SIZE_3_6);
        assertEquals(0.718836575, regression.correlation(), 1e-8);
        assertEquals(0.516726022, regression.rSquared(), 1e-8);
        assertEquals(0.281163, regression.tailArea(), 1e-6);
        assertEquals(139.919321931, regression.beta0(), 1e-6);
        assertEquals(0.686778663, regression.beta1(), 1e-8);
        assertEquals(205.1632949, regression.predict(95), 1e-6);
        assertEquals(124.1620377, regression.range(95), 1e-6);
        assertEquals(329.325333, regression.upi(95), 1e-5);
        assertEquals(81.001257, regression.lpi(95), 1e-5);
    }

    @Test
    void test4ProgramsThreeToSixHours() {
        Regression regression = new Regression(PROXY_3_6, HOURS_3_6);
        assertEquals(0.969111052, regression.correlation(), 1e-8);
        assertEquals(0.939176231, regression.rSquared(), 1e-8);
        assertEquals(0.0308889, regression.tailArea(), 1e-6);
        assertEquals(-14.877680556, regression.beta0(), 1e-6);
        assertEquals(0.269087956, regression.beta1(), 1e-8);
        assertEquals(10.6856753, regression.predict(95), 1e-6);
        assertEquals(12.8015594, regression.range(95), 1e-6);
        assertEquals(23.487235, regression.upi(95), 1e-5);
        assertEquals(-2.115884, regression.lpi(95), 1e-5);
    }

    @Test
    void perfectCorrelationHasZeroTailAreaAndZeroRange() {
        Regression regression = new Regression(new double[] {1, 2, 3, 4}, new double[] {2, 4, 6, 8});
        assertEquals(1.0, regression.correlation(), 1e-12);
        assertEquals(0.0, regression.tailArea(), 0.0);
        assertEquals(2.0, regression.beta1(), 1e-12);
        assertEquals(0.0, regression.beta0(), 1e-9);
        assertEquals(0.0, regression.range(10), 1e-6);
    }

    @Test
    void negativeCorrelationIsReported() {
        Regression regression = new Regression(new double[] {1, 2, 3, 4}, new double[] {8, 6, 4, 1});
        assertTrue(regression.correlation() < -0.9);
        assertTrue(regression.beta1() < 0);
        assertTrue(regression.tailArea() < 0.05);
    }

    @Test
    void invalidDataIsRejected() {
        double[] three = {1, 2, 3};
        assertThrows(IllegalArgumentException.class, () -> new Regression(null, three));
        assertThrows(IllegalArgumentException.class, () -> new Regression(three, null));
        assertThrows(IllegalArgumentException.class, () -> new Regression(three, new double[] {1, 2}));
        assertThrows(IllegalArgumentException.class, () -> new Regression(new double[] {1, 2}, new double[] {1, 2}));
        assertThrows(IllegalArgumentException.class, () -> new Regression(new double[] {1, Double.NaN, 3}, three));
        assertThrows(IllegalArgumentException.class, () -> new Regression(three, new double[] {1, Double.POSITIVE_INFINITY, 3}));
        assertThrows(IllegalArgumentException.class, () -> new Regression(new double[] {5, 5, 5}, three));
        assertThrows(IllegalArgumentException.class, () -> new Regression(three, new double[] {5, 5, 5}));
        Regression regression = new Regression(three, new double[] {2, 4, 7});
        assertThrows(IllegalArgumentException.class, () -> regression.predict(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> regression.range(Double.NaN));
    }

    @Test
    void toleranceMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new SimpsonIntegration(new GammaFunction(), 0));
        assertThrows(IllegalArgumentException.class, () -> new SimpsonIntegration(new GammaFunction(), Double.NaN));
    }

    @Test
    void findXWithTightToleranceMatchesReference() {
        assertEquals(1.1081, new Logic().findX(0.35, 8, 1e-9), 0.0001);
    }

    @Test
    void appPrintsAllParametersAndWritesFile() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        App7.run(new ByteArrayInputStream(input(386, PROXY, ACTUAL_SIZE).getBytes()), new PrintStream(bytes));
        String console = bytes.toString();
        assertTrue(console.contains("r(x,y) = 0.954496574"));
        assertTrue(console.contains("r2 = 0.911063710"));
        assertTrue(console.contains("tail area = 1.77517E-05"));
        assertTrue(console.contains("beta0 = -22.552532752"));
        assertTrue(console.contains("beta1 = 1.727932426"));
        assertTrue(console.contains("yk = 644.429383764"));
        assertTrue(console.contains("UPI(70%) = 874.431103466"));
        assertTrue(console.contains("LPI(70%) = 414.427664062"));
        assertTrue(Files.readString(outputPath).contains("Range = 230.001719702"));
    }

    @Test
    void appStopsReadingAtBlankLine() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String data = input(95, PROXY_3_6, SIZE_3_6) + "\nbasura que se ignora\n";
        App7.run(new ByteArrayInputStream(data.getBytes()), new PrintStream(bytes));
        assertTrue(bytes.toString().contains("r(x,y) = 0.718836575"));
    }

    @Test
    void appMainUsesStandardInputAndOutput() {
        new App7();
        var originalIn = System.in;
        var originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input(95, PROXY_3_6, HOURS_3_6).getBytes()));
            System.setOut(new PrintStream(bytes));
            App7.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        assertTrue(bytes.toString().contains("LPI(70%) = -2.115884080"));
    }

    @Test
    void appReportsInvalidInput() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        App7.run(new ByteArrayInputStream("abc\n".getBytes()), new PrintStream(bytes));
        assertTrue(bytes.toString().contains("Datos inválidos:"));
        bytes.reset();
        App7.run(new ByteArrayInputStream(new byte[0]), new PrintStream(bytes));
        assertTrue(bytes.toString().contains("Datos inválidos:"));
        bytes.reset();
        App7.run(new ByteArrayInputStream("10\n1 2 3\n".getBytes()), new PrintStream(bytes));
        assertTrue(bytes.toString().contains("Datos inválidos: Cada línea"));
        bytes.reset();
        App7.run(new ByteArrayInputStream("10\n1 2\n2 4\n".getBytes()), new PrintStream(bytes));
        assertTrue(bytes.toString().contains("Datos inválidos: Se requieren"));
    }

    private static String input(double xk, double[] x, double[] y) {
        StringBuilder text = new StringBuilder(xk + "\n");
        for (int i = 0; i < x.length; i++) text.append(x[i]).append(' ').append(y[i]).append('\n');
        return text.toString();
    }
}
