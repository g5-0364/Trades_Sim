package com.tradesim.model;

public class Trader {
    private int id;
    private String name;
    private double cash;

    public Trader(int id, String name, double cash) {
        this.id = id;
        this.name = name;
        this.cash = cash;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getCash() {
        return cash;
    }

    public String toString() {
        return id + "  " + name + "  Rs." + cash;
    }
}
