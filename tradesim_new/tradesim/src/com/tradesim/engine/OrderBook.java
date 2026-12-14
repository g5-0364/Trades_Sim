package com.tradesim.engine;

import com.tradesim.model.Order;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

// All waiting orders for ONE stock
public class OrderBook {

    // Buy orders: highest price first. Same price -> earlier order (smaller id) first.
    static class BuyComparator implements Comparator<Order> {
        public int compare(Order a, Order b) {
            if (a.getPrice() != b.getPrice()) {
                return Double.compare(b.getPrice(), a.getPrice());
            }
            return Integer.compare(a.getId(), b.getId());
        }
    }

    // Sell orders: lowest price first. Same price -> earlier order first.
    static class SellComparator implements Comparator<Order> {
        public int compare(Order a, Order b) {
            if (a.getPrice() != b.getPrice()) {
                return Double.compare(a.getPrice(), b.getPrice());
            }
            return Integer.compare(a.getId(), b.getId());
        }
    }

    private PriorityQueue<Order> buyOrders = new PriorityQueue<>(new BuyComparator());
    private PriorityQueue<Order> sellOrders = new PriorityQueue<>(new SellComparator());

    public void addOrder(Order order) {
        if (order.getSide().equals("BUY")) {
            buyOrders.add(order);
        } else {
            sellOrders.add(order);
        }
    }

    public void removeOrder(Order order) {
        if (order.getSide().equals("BUY")) {
            buyOrders.remove(order);
        } else {
            sellOrders.remove(order);
        }
    }

    public PriorityQueue<Order> getBuyOrders() {
        return buyOrders;
    }

    public PriorityQueue<Order> getSellOrders() {
        return sellOrders;
    }

    // A PriorityQueue is not stored in sorted order, so we copy and sort it for printing
    public List<Order> getSortedBuyOrders() {
        List<Order> list = new ArrayList<>(buyOrders);
        list.sort(new BuyComparator());
        return list;
    }

    public List<Order> getSortedSellOrders() {
        List<Order> list = new ArrayList<>(sellOrders);
        list.sort(new SellComparator());
        return list;
    }
}
