package com.tradesim;

import com.tradesim.engine.OrderBook;
import com.tradesim.model.Order;
import com.tradesim.model.Trade;
import com.tradesim.model.Trader;
import com.tradesim.service.TradingService;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static TradingService service;

    public static void main(String[] args) {
        try {
            service = new TradingService();
        } catch (SQLException e) {
            System.out.println("Could not connect to database: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n========== TradeSim ==========");
            System.out.println("1. Add trader");
            System.out.println("2. View all traders");
            System.out.println("3. Add shares to a trader");
            System.out.println("4. Place order");
            System.out.println("5. View order book");
            System.out.println("6. View portfolio");
            System.out.println("7. View trade history");
            System.out.println("8. Cancel order");
            System.out.println("0. Exit");
            int choice = readInt("Choose: ");

            try {
                switch (choice) {
                    case 1:
                        addTrader();
                        break;
                    case 2:
                        viewTraders();
                        break;
                    case 3:
                        addShares();
                        break;
                    case 4:
                        placeOrder();
                        break;
                    case 5:
                        viewOrderBook();
                        break;
                    case 6:
                        viewPortfolio();
                        break;
                    case 7:
                        viewTrades();
                        break;
                    case 8:
                        cancelOrder();
                        break;
                    case 0:
                        System.out.println("Bye!");
                        return;
                    default:
                        System.out.println("Invalid choice");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (Exception e) {
                // our own exceptions: InvalidInput, InsufficientFunds, InsufficientShares
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void addTrader() throws Exception {
        String name = readText("Name: ");
        double cash = readDouble("Starting cash: ");
        int id = service.addTrader(name, cash);
        System.out.println("Trader added with ID " + id);
    }

    static void viewTraders() throws SQLException {
        List<Trader> traders = service.getAllTraders();
        if (traders.isEmpty()) {
            System.out.println("No traders yet");
        }
        for (Trader t : traders) {
            System.out.println(t);
        }
    }

    static void addShares() throws Exception {
        int traderId = readInt("Trader ID: ");
        String symbol = readText("Symbol (e.g. INFY): ").toUpperCase();
        int qty = readInt("Quantity: ");
        service.addShares(traderId, symbol, qty);
        System.out.println("Added " + qty + " " + symbol + " to trader " + traderId);
    }

    static void placeOrder() throws Exception {
        int traderId = readInt("Trader ID: ");
        String side = readText("BUY or SELL: ").toUpperCase();
        if (!side.equals("BUY") && !side.equals("SELL")) {
            System.out.println("Please type BUY or SELL");
            return;
        }
        String symbol = readText("Symbol (e.g. INFY): ").toUpperCase();
        int qty = readInt("Quantity: ");
        double price = readDouble("Price: ");

        List<Trade> trades = service.placeOrder(traderId, symbol, side, price, qty);

        if (trades.isEmpty()) {
            System.out.println("Order placed. No match yet, it is waiting in the order book.");
        } else {
            System.out.println("Order matched! Trades:");
            for (Trade t : trades) {
                System.out.println("  " + t);
            }
        }
    }

    static void viewOrderBook() {
        String symbol = readText("Symbol: ").toUpperCase();
        OrderBook book = service.getOrderBook(symbol);

        System.out.println("\n--- Order book for " + symbol + " ---");
        System.out.println("SELL orders (cheapest first):");
        for (Order o : book.getSortedSellOrders()) {
            System.out.println("  " + o);
        }
        System.out.println("BUY orders (highest first):");
        for (Order o : book.getSortedBuyOrders()) {
            System.out.println("  " + o);
        }
    }

    static void viewPortfolio() throws Exception {
        int traderId = readInt("Trader ID: ");
        Trader t = service.getTrader(traderId);

        System.out.println("\n--- Portfolio of " + t.getName() + " ---");
        System.out.println("Cash: Rs." + t.getCash());
        System.out.println("Available cash (not locked in buy orders): Rs." + service.getAvailableCash(t));

        System.out.println("Shares:");
        LinkedHashMap<String, Integer> shares = service.getAllShares(traderId);
        for (String symbol : shares.keySet()) {
            System.out.println("  " + symbol + ": " + shares.get(symbol));
        }

        System.out.println("Open orders:");
        for (Order o : service.getOpenOrders(traderId)) {
            System.out.println("  " + o);
        }
    }

    static void viewTrades() throws SQLException {
        List<Trade> trades = service.getAllTrades();
        if (trades.isEmpty()) {
            System.out.println("No trades yet");
        }
        for (Trade t : trades) {
            System.out.println(t);
        }
    }

    static void cancelOrder() throws Exception {
        int orderId = readInt("Order ID to cancel: ");
        Order o = service.cancelOrder(orderId);
        System.out.println("Cancelled: " + o);
    }

    // ---------- input helpers ----------

    static String readText(String message) {
        System.out.print(message);
        return sc.nextLine().trim();
    }

    static int readInt(String message) {
        while (true) {
            try {
                return Integer.parseInt(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number");
            }
        }
    }

    static double readDouble(String message) {
        while (true) {
            try {
                return Double.parseDouble(readText(message));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }
    }
}
