import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.List;

public class TradingApp {
    private User user;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Symbol", "Company", "Price", "Owned"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField qtyField = new JTextField("1", 6);
    private final JLabel summary = new JLabel();
    private final JTextArea messages = new JTextArea(6, 60);
    private final JTextArea historyArea = new JTextArea();
    private final GraphPanel graph = new GraphPanel();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TradingApp().start());
    }

    private void start() {
        user = Main.loadData();
        if (user == null) {
            Main.market.clear();
            Main.market.add(new Stock("TCS", "Tata Consultancy", 3500.00));
            Main.market.add(new Stock("INFY", "Infosys", 1500.00));
            Main.market.add(new Stock("WIPRO", "Wipro", 250.00));
            Main.market.add(new Stock("HCL", "HCL Technologies", 1400.00));
            Main.market.add(new Stock("ITC", "ITC Limited", 420.00));
            user = new User("Rakshitha", 1000000);
        }

        JButton buy = new JButton("Buy");
        JButton sell = new JButton("Sell");
        JButton next = new JButton("Next Day");
        JButton coach = new JButton("Risk Coach");

        buy.addActionListener(e -> trade(true));
        sell.addActionListener(e -> trade(false));
        next.addActionListener(e -> nextDay());
        coach.addActionListener(e ->
                messages.setText(capture(() -> Coach.review(user, Main.market))));

        JPanel controls = new JPanel();
        controls.add(new JLabel("Quantity:"));
        controls.add(qtyField);
        controls.add(buy);
        controls.add(sell);
        controls.add(next);
        controls.add(coach);

        messages.setEditable(false);
        messages.setText("Click a stock, enter a quantity, then press Buy or Sell.");
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Market", new JScrollPane(table));
        tabs.add("Performance Graph", graph);
        tabs.add("History", new JScrollPane(historyArea));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(controls, BorderLayout.NORTH);
        bottom.add(new JScrollPane(messages), BorderLayout.CENTER);

        summary.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        summary.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JFrame frame = new JFrame("Stock Trading Platform - Developed by P. Rakshitha Reddy");        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(summary, BorderLayout.NORTH);
        frame.add(tabs, BorderLayout.CENTER);
        frame.add(bottom, BorderLayout.SOUTH);
        frame.setSize(800, 550);
        frame.setLocationRelativeTo(null);

        refresh();
        frame.setVisible(true);
    }

    private void trade(boolean buying) {
        int row = table.getSelectedRow();
        if (row < 0) {
            messages.setText("Click a stock in the table first.");
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException e) {
            messages.setText("Enter a whole number.");
            return;
        }

        Stock stock = Main.market.get(row);
        boolean done = buying ? user.buy(stock, qty) : user.sell(stock, qty);
        if (done) {
            Main.saveData(user);
            refresh();
            messages.setText((buying ? "Bought " : "Sold ") + qty + " " + stock.getSymbol());
        } else {
            messages.setText("Failed: check quantity, cash or shares.");
        }
    }

    private void nextDay() {
        for (Stock s : Main.market) {
            s.updatePrice(Main.random);
        }
        Stock chosen = Main.market.get(Main.random.nextInt(Main.market.size()));
        String news = capture(() -> MarketNews.publish(chosen, Main.random));
        user.recordValue(Main.totalValue(user));
        Main.saveData(user);
        refresh();
        messages.setText(news);
    }

    private void refresh() {
        int selected = table.getSelectedRow();
        model.setRowCount(0);
        for (Stock s : Main.market) {
            model.addRow(new Object[]{s.getSymbol(), s.getName(),
                    String.format("%.2f", s.getPrice()), user.getQuantity(s.getSymbol())});
        }
        if (selected >= 0) table.setRowSelectionInterval(selected, selected);

        double total = Main.totalValue(user);
        summary.setText(String.format("Cash: %.2f     Total value: %.2f     Profit/Loss: %.2f",
                user.getCash(), total, total - user.getStartingCash()));

        StringBuilder text = new StringBuilder();
        for (Transaction t : user.getHistory()) {
            text.append(t).append("\n");
        }
        historyArea.setText(text.toString());
        graph.repaint();
    }

    // shows console messages inside the window
    private String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString().trim();
    }

    private class GraphPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            List<Double> values = user.getValueHistory();
            if (values.size() < 2) {
                g.drawString("Press Next Day to see the graph.", 30, 30);
                return;
            }

            double min = Collections.min(values);
            double max = Collections.max(values);
            if (max == min) max = min + 1;

            int pad = 40;
            int width = getWidth() - 2 * pad;
            int height = getHeight() - 2 * pad;

            g.drawString(String.format("Highest: %.2f", max), pad, 20);
            g.drawString(String.format("Lowest: %.2f", min), pad, getHeight() - 10);
            g.setColor(Color.BLUE);

            int lastX = 0;
            int lastY = 0;
            for (int i = 0; i < values.size(); i++) {
                int x = pad + i * width / (values.size() - 1);
                int y = pad + height - (int) ((values.get(i) - min) / (max - min) * height);
                g.fillOval(x - 3, y - 3, 6, 6);
                if (i > 0) g.drawLine(lastX, lastY, x, y);
                lastX = x;
                lastY = y;
            }
        }
    }
}