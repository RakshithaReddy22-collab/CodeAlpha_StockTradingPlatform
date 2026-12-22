import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements java.io.Serializable {
    private String type;
    private String symbol;
    private int quantity;
    private double price;
    private String time;

    public Transaction(String type, String symbol, int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    public String toString() {
        return String.format("%s  %-4s %-6s Qty: %d  Price: %.2f",
                time, type, symbol, quantity, price);
    }
}