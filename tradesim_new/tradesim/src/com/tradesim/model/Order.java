package com.tradesim.model;

public class Order {
    private int id;             // given by MySQL, smaller id = placed earlier
    private int traderId;
    private String symbol;      // e.g. INFY
    private String side;        // "BUY" or "SELL"
    private double price;
    private int quantity;
    private int remainingQty;   // how much is still not traded
    private String status;      // OPEN, PARTIAL, FILLED, CANCELLED

    // new order typed by the user
    public Order(int traderId, String symbol, String side, double price, int quantity) {
        this.traderId = traderId;
        this.symbol = symbol;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.remainingQty = quantity;
        this.status = "OPEN";
    }

    // order loaded back from the database
    public Order(int id, int traderId, String symbol, String side, double price,
                 int quantity, int remainingQty, String status) {
        this(traderId, symbol, side, price, quantity);
        this.id = id;
        this.remainingQty = remainingQty;
        this.status = status;
    }

    // called when some quantity of this order gets traded
    public void fill(int qty) {
        remainingQty = remainingQty - qty;
        if (remainingQty == 0) {
            status = "FILLED";
        } else {
            status = "PARTIAL";
        }
    }

    public boolean isOpen() {
        return status.equals("OPEN") || status.equals("PARTIAL");
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTraderId() { return traderId; }
    public String getSymbol() { return symbol; }
    public String getSide() { return side; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getRemainingQty() { return remainingQty; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String toString() {
        return "Order " + id + ": " + side + " " + remainingQty + "/" + quantity + " " + symbol
                + " @ Rs." + price + " [" + status + "]";
    }
}
