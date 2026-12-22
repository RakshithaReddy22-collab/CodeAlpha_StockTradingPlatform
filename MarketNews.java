import java.util.Random;

public class MarketNews {
    private static final String[] HEADLINES = {
        "wins a big new contract", "reports strong results",
        "announces a new product", "faces a project delay",
        "reports weak results", "loses a major client"
    };
    private static final double[] EFFECTS = {6, 5, 4, -4, -6, -5};

    public static void publish(Stock stock, Random random) {
        int i = random.nextInt(HEADLINES.length);
        stock.applyChange(EFFECTS[i]);
        System.out.printf("%nSIMULATED NEWS: %s %s (%+.0f%%)%n%n",
                stock.getName(), HEADLINES[i], EFFECTS[i]);
    }
}