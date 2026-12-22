import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Main {
    static final String FILE_NAME = "portfolio.dat";
    static ArrayList<Stock> market = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);
    static Random random = new Random();

    public static void main(String[] args) {
        User user = loadData();

        if (user == null) {
            market.clear();
            market.add(new Stock("TCS", "Tata Consultancy", 3500.00));
            market.add(new Stock("INFY", "Infosys", 1500.00));
            market.add(new Stock("WIPRO", "Wipro", 250.00));
            market.add(new Stock("HCL", "HCL Technologies", 1400.00));
            market.add(new Stock("ITC", "ITC Limited", 420.00));
            user = new User("Rakshitha", 1000000);
        } else {
            System.out.println("Welcome back, " + user.getName() + "! Data loaded.");
        }

        while (true) {
            System.out.println("\n1.Market  2.Buy  3.Sell  4.Portfolio  5.History  6.Next Day  7.Coach  8.Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) showMarket();
            else if (choice.equals("2")) trade(user, true);
            else if (choice.equals("3")) trade(user, false);
            else if (choice.equals("4")) showPortfolio(user);
            else if (choice.equals("5")) showHistory(user);
            else if (choice.equals("6")) nextDay(user);
            else if (choice.equals("7")) Coach.review(user, market);
            else if (choice.equals("8")) break;
            else System.out.println("Invalid choice.");

            saveData(user);
        }
    }

    static void saveData(User user) {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            out.writeObject(market);
            out.writeObject(user);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    static User loadData() {
        if (!new File(FILE_NAME).exists()) return null;

        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            market = (ArrayList<Stock>) in.readObject();
            return (User) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load saved data. Starting fresh.");
            return null;
        }
    }

    static void showMarket() {
        System.out.printf("%-8s %-20s %10s%n", "SYMBOL", "COMPANY", "PRICE");
        for (Stock s : market) {
            System.out.printf("%-8s %-20s %10.2f%n",
                    s.getSymbol(), s.getName(), s.getPrice());
        }
    }

    static Stock findStock(String symbol) {
        for (Stock s : market) {
            if (s.getSymbol().equalsIgnoreCase(symbol)) return s;
        }
        return null;
    }

    static void trade(User user, boolean buying) {
        System.out.print("Symbol: ");
        Stock stock = findStock(sc.nextLine().trim());
        if (stock == null) {
            System.out.println("Stock not found.");
            return;
        }

        System.out.print("Quantity: ");
        int qty;
        try {
            qty = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Enter a whole number.");
            return;
        }

        boolean done = buying ? user.buy(stock, qty) : user.sell(stock, qty);
        if (done) System.out.println("Success!");
        else System.out.println("Failed: check quantity, cash or shares.");
    }

    static double totalValue(User user) {
        double total = user.getCash();
        for (Map.Entry<String, Integer> e : user.getHoldings().entrySet()) {
            total += findStock(e.getKey()).getPrice() * e.getValue();
        }
        return total;
    }

    static void showPortfolio(User user) {
        System.out.printf("%-8s %5s %10s %10s %12s%n",
                "SYMBOL", "QTY", "AVG BUY", "NOW", "PROFIT/LOSS");
        for (Map.Entry<String, Integer> e : user.getHoldings().entrySet()) {
            double average = user.getAveragePrice(e.getKey());
            double now = findStock(e.getKey()).getPrice();
            System.out.printf("%-8s %5d %10.2f %10.2f %12.2f%n",
                    e.getKey(), e.getValue(), average, now,
                    (now - average) * e.getValue());
        }

        double total = totalValue(user);
        System.out.printf("Cash: %.2f%n", user.getCash());
        System.out.printf("Total value: %.2f%n", total);
        System.out.printf("Overall profit/loss: %.2f%n", total - user.getStartingCash());

        System.out.println("\nPerformance over time:");
        List<Double> values = user.getValueHistory();
        for (int day = 0; day < values.size(); day++) {
            System.out.printf("Day %d : %.2f%n", day, values.get(day));
        }
    }

    static void showHistory(User user) {
        if (user.getHistory().isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : user.getHistory()) {
            System.out.println(t);
        }
    }

    static void nextDay(User user) {
        for (Stock s : market) {
            s.updatePrice(random);
        }
        MarketNews.publish(market.get(random.nextInt(market.size())), random);
        user.recordValue(totalValue(user));
        showMarket();
    }
}