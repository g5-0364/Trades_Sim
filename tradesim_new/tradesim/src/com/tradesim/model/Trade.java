package com.tradesim.model;

// One match between a buy order and a sell order
public class Trade {
    private int buyOrderId;
    private int sellOrderId;
    private int buyerId;
    private int sellerId;
    private String symbol;
    private double price;
    private int quantity;

    public Trade(int buyOrderId, int sellOrderId, int buyerId, int sellerId,
                 String symbol, double price, int quantity) {
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.symbol = symbol;
        this.price = price;
        this.quantity = quantity;
    }

    public int getBuyOrderId() { return buyOrderId; }
    public int getSellOrderId() { return sellOrderId; }
    public int getBuyerId() { return buyerId; }
    public int getSellerId() { return sellerId; }
    public String getSymbol() { return symbol; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public double getTotal() {
        return price * quantity;
    }

    public String toString() {
        return quantity + " " + symbol + " @ Rs." + price
                + "  (buyer " + buyerId + ", seller " + sellerId + ")";
    }
}
