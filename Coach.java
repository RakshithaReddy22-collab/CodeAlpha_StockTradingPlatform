import java.util.List;
import java.util.Map;

public class Coach {
    public static void review(User user, List<Stock> market) {
        double invested = 0;
        double biggest = 0;
        String biggestSymbol = "";

        for (Map.Entry<String, Integer> e : user.getHoldings().entrySet()) {
            for (Stock s : market) {
                if (s.getSymbol().equals(e.getKey())) {
                    double value = s.getPrice() * e.getValue();
                    invested += value;
                    if (value > biggest) {
                        biggest = value;
                        biggestSymbol = s.getSymbol();
                    }
                }
            }
        }

        if (invested == 0) {
            System.out.println("Buy a stock first to get your score.");
            return;
        }

        int score = 100;
        double share = biggest / invested * 100;

        System.out.println("--- RISK COACH ---");
        if (share > 50) {
            score -= 40;
            System.out.printf("Warning: %.0f%% of invested money is in %s.%n",
                    share, biggestSymbol);
        }
        if (user.getHoldings().size() < 3) {
            score -= 30;
            System.out.println("Tip: spread money across at least 3 stocks.");
        }
        if (user.getCash() < user.getStartingCash() * 0.10) {
            score -= 20;
            System.out.println("Tip: keep some cash for new chances.");
        }
        System.out.println("Portfolio health score: " + score + "/100");
    }
}