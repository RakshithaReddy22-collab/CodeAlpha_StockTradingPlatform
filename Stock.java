import java.util.Random;

public class Stock implements java.io.Serializable {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public String getName()   { return name; }
    public double getPrice()  { return price; }

    public void applyChange(double percent) {
        price = Math.round(price * (1 + percent / 100) * 100) / 100.0;
    }

    public void updatePrice(Random random) {
        applyChange(random.nextDouble() * 6 - 3);
    }
}