package com.tradesim.engine;

import com.tradesim.exception.InvalidInputException;
import com.tradesim.model.Order;
import com.tradesim.model.Trade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;

// Matches buy and sell orders. No database code here.
public class MatchingEngine {

    private HashMap<String, OrderBook> books = new HashMap<>();    // symbol -> its order book
    private HashMap<Integer, Order> allOrders = new HashMap<>();   // order id -> order

    public OrderBook getBook(String symbol) {
        OrderBook book = books.get(symbol);
        if (book == null) {
            book = new OrderBook();
            books.put(symbol, book);
        }
        return book;
    }

    // Used at startup to put open orders from the database back into the books
    public void addExistingOrder(Order order) {
        allOrders.put(order.getId(), order);
        getBook(order.getSymbol()).addOrder(order);
    }

    // Matches a new order. Returns the list of trades that happened.
    public List<Trade> placeOrder(Order newOrder) {
        allOrders.put(newOrder.getId(), newOrder);
        OrderBook book = getBook(newOrder.getSymbol());
        List<Trade> trades = new ArrayList<>();

        if (newOrder.getSide().equals("BUY")) {
            PriorityQueue<Order> sells = book.getSellOrders();

            // keep buying from the cheapest seller while the price is acceptable
            while (newOrder.getRemainingQty() > 0 && !sells.isEmpty()) {
                Order bestSell = sells.peek();
                if (newOrder.getPrice() < bestSell.getPrice()) {
                    break;  // cheapest seller is still too expensive
                }

                int qty = Math.min(newOrder.getRemainingQty(), bestSell.getRemainingQty());
                newOrder.fill(qty);
                bestSell.fill(qty);

                // trade happens at the price of the order that was already waiting
                trades.add(new Trade(newOrder.getId(), bestSell.getId(),
                        newOrder.getTraderId(), bestSell.getTraderId(),
                        newOrder.getSymbol(), bestSell.getPrice(), qty));

                if (bestSell.getRemainingQty() == 0) {
                    sells.poll();  // seller fully done, remove from book
                }
            }
        } else {
            PriorityQueue<Order> buys = book.getBuyOrders();

            // keep selling to the highest buyer while the price is acceptable
            while (newOrder.getRemainingQty() > 0 && !buys.isEmpty()) {
                Order bestBuy = buys.peek();
                if (newOrder.getPrice() > bestBuy.getPrice()) {
                    break;  // highest buyer is still too low
                }

                int qty = Math.min(newOrder.getRemainingQty(), bestBuy.getRemainingQty());
                newOrder.fill(qty);
                bestBuy.fill(qty);

                trades.add(new Trade(bestBuy.getId(), newOrder.getId(),
                        bestBuy.getTraderId(), newOrder.getTraderId(),
                        newOrder.getSymbol(), bestBuy.getPrice(), qty));

                if (bestBuy.getRemainingQty() == 0) {
                    buys.poll();
                }
            }
        }

        // whatever is left waits in the book
        if (newOrder.getRemainingQty() > 0) {
            book.addOrder(newOrder);
        }
        return trades;
    }

    public Order cancelOrder(int orderId) throws InvalidInputException {
        Order order = allOrders.get(orderId);
        if (order == null || !order.isOpen()) {
            throw new InvalidInputException("No open order with ID " + orderId);
        }
        getBook(order.getSymbol()).removeOrder(order);
        order.setStatus("CANCELLED");
        return order;
    }

    public Order getOrder(int orderId) {
        return allOrders.get(orderId);
    }

    // all orders of one trader that are still waiting in a book
    public List<Order> getOpenOrders(int traderId) {
        List<Order> result = new ArrayList<>();
        for (Order order : allOrders.values()) {
            if (order.getTraderId() == traderId && order.isOpen()) {
                result.add(order);
            }
        }
        return result;
    }
}
