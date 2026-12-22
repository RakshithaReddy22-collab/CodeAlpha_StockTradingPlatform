import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class User implements java.io.Serializable {
    private String name;
    private double cash;
    private double startingCash;
    private Map<String, Integer> holdings = new LinkedHashMap<>();
    private Map<String, Double> averagePrices = new HashMap<>();
    private List<Transaction> history = new ArrayList<>();
    private List<Double> valueHistory = new ArrayList<>();

    public User(String name, double cash) {
        this.name = name;
        this.cash = cash;
        this.startingCash = cash;
        valueHistory.add(cash);
    }

    public String getName() { return name; }
    public double getCash() { return cash; }
    public double getStartingCash() { return startingCash; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public List<Transaction> getHistory() { return history; }
    public List<Double> getValueHistory() { return valueHistory; }

    public int getQuantity(String symbol) {
        return holdings.getOrDefault(symbol, 0);
    }

    public double getAveragePrice(String symbol) {
        return averagePrices.getOrDefault(symbol, 0.0);
    }

    public void recordValue(double value) {
        valueHistory.add(value);
    }

    public boolean buy(Stock stock, int qty) {
        double cost = stock.getPrice() * qty;
        if (qty <= 0 || cost > cash) return false;
        String symbol = stock.getSymbol();
        int owned = getQuantity(symbol);
        double average = (getAveragePrice(symbol) * owned + cost) / (owned + qty);
        cash -= cost;
        holdings.put(symbol, owned + qty);
        averagePrices.put(symbol, average);
        history.add(new Transaction("BUY", symbol, qty, stock.getPrice()));
        return true;
    }

    public boolean sell(Stock stock, int qty) {
        String symbol = stock.getSymbol();
        int owned = getQuantity(symbol);
        if (qty <= 0 || qty > owned) return false;
        cash += stock.getPrice() * qty;
        if (qty == owned) {
            holdings.remove(symbol);
            averagePrices.remove(symbol);
        } else {
            holdings.put(symbol, owned - qty);
        }
        history.add(new Transaction("SELL", symbol, qty, stock.getPrice()));
        return true;
    }
}