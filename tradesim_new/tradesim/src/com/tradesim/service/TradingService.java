package com.tradesim.service;

import com.tradesim.dao.HoldingDao;
import com.tradesim.dao.OrderDao;
import com.tradesim.dao.TradeDao;
import com.tradesim.dao.TraderDao;
import com.tradesim.engine.MatchingEngine;
import com.tradesim.engine.OrderBook;
import com.tradesim.exception.InsufficientFundsException;
import com.tradesim.exception.InsufficientSharesException;
import com.tradesim.exception.InvalidInputException;
import com.tradesim.model.Order;
import com.tradesim.model.Trade;
import com.tradesim.model.Trader;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;

// Checks the input, runs the matching engine and saves everything to the database
public class TradingService {

    private TraderDao traderDao = new TraderDao();
    private HoldingDao holdingDao = new HoldingDao();
    private OrderDao orderDao = new OrderDao();
    private TradeDao tradeDao = new TradeDao();
    private MatchingEngine engine = new MatchingEngine();

    // when the program starts, put the open orders from the database back into the books
    public TradingService() throws SQLException {
        List<Order> openOrders = orderDao.getOpenOrders();
        for (Order order : openOrders) {
            engine.addExistingOrder(order);
        }
    }

    // ---------- traders ----------

    public int addTrader(String name, double cash) throws InvalidInputException, SQLException {
        if (name.isEmpty()) {
            throw new InvalidInputException("Name cannot be empty");
        }
        if (cash < 0) {
            throw new InvalidInputException("Cash cannot be negative");
        }
        return traderDao.addTrader(name, cash);
    }

    public List<Trader> getAllTraders() throws SQLException {
        return traderDao.getAllTraders();
    }

    public Trader getTrader(int id) throws InvalidInputException, SQLException {
        Trader trader = traderDao.getTrader(id);
        if (trader == null) {
            throw new InvalidInputException("No trader with ID " + id);
        }
        return trader;
    }

    // gives a trader some shares to start with, so they have something to sell
    public void addShares(int traderId, String symbol, int qty) throws InvalidInputException, SQLException {
        if (symbol.isEmpty()) {
            throw new InvalidInputException("Symbol cannot be empty");
        }
        if (qty <= 0) {
            throw new InvalidInputException("Quantity must be more than 0");
        }
        getTrader(traderId);  // throws if the trader doesn't exist
        holdingDao.changeShares(traderId, symbol, qty);
    }

    public LinkedHashMap<String, Integer> getAllShares(int traderId) throws SQLException {
        return holdingDao.getAllShares(traderId);
    }

    // ---------- orders ----------

    public List<Trade> placeOrder(int traderId, String symbol, String side, double price, int qty)
            throws InvalidInputException, InsufficientFundsException, InsufficientSharesException, SQLException {

        if (symbol.isEmpty()) {
            throw new InvalidInputException("Symbol cannot be empty");
        }
        if (qty <= 0) {
            throw new InvalidInputException("Quantity must be more than 0");
        }
        if (price <= 0) {
            throw new InvalidInputException("Price must be more than 0");
        }
        Trader trader = getTrader(traderId);

        // check the trader can afford it / owns the shares
        if (side.equals("BUY")) {
            double cost = price * qty;
            double available = getAvailableCash(trader);
            if (cost > available) {
                throw new InsufficientFundsException("Order costs Rs." + cost + " but only Rs." + available + " is available");
            }
        } else {
            int available = getAvailableShares(traderId, symbol);
            if (qty > available) {
                throw new InsufficientSharesException("You want to sell " + qty + " " + symbol + " but only have " + available);
            }
        }

        // save the order first so it gets an id, then match it
        Order order = new Order(traderId, symbol, side, price, qty);
        orderDao.saveOrder(order);
        List<Trade> trades = engine.placeOrder(order);

        // save every trade and move cash + shares
        for (Trade trade : trades) {
            tradeDao.saveTrade(trade);

            traderDao.changeCash(trade.getBuyerId(), -trade.getTotal());
            traderDao.changeCash(trade.getSellerId(), trade.getTotal());

            holdingDao.changeShares(trade.getBuyerId(), symbol, trade.getQuantity());
            holdingDao.changeShares(trade.getSellerId(), symbol, -trade.getQuantity());

            // update the order that was waiting in the book
            if (side.equals("BUY")) {
                orderDao.updateOrder(engine.getOrder(trade.getSellOrderId()));
            } else {
                orderDao.updateOrder(engine.getOrder(trade.getBuyOrderId()));
            }
        }
        orderDao.updateOrder(order);
        return trades;
    }

    public Order cancelOrder(int orderId) throws InvalidInputException, SQLException {
        Order order = engine.cancelOrder(orderId);
        orderDao.updateOrder(order);
        return order;
    }

    public List<Order> getOpenOrders(int traderId) {
        return engine.getOpenOrders(traderId);
    }

    public OrderBook getOrderBook(String symbol) {
        return engine.getBook(symbol);
    }

    public List<Trade> getAllTrades() throws SQLException {
        return tradeDao.getAllTrades();
    }

    // ---------- available cash / shares ----------

    // cash minus the money already promised to open BUY orders
    public double getAvailableCash(Trader trader) {
        double reserved = 0;
        for (Order order : engine.getOpenOrders(trader.getId())) {
            if (order.getSide().equals("BUY")) {
                reserved = reserved + order.getPrice() * order.getRemainingQty();
            }
        }
        return trader.getCash() - reserved;
    }

    // shares owned minus the shares already promised to open SELL orders
    public int getAvailableShares(int traderId, String symbol) throws SQLException {
        int reserved = 0;
        for (Order order : engine.getOpenOrders(traderId)) {
            if (order.getSide().equals("SELL") && order.getSymbol().equals(symbol)) {
                reserved = reserved + order.getRemainingQty();
            }
        }
        return holdingDao.getShares(traderId, symbol) - reserved;
    }
}
