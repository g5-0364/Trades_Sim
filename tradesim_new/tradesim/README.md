# TradeSim - Stock Order-Matching Engine (Eval 1 prototype)

A console stock exchange. Traders place BUY/SELL limit orders, a matching engine pairs them
by price-time priority, and traders, holdings, orders and trades are stored in MySQL via JDBC.

## Setup
1. Put `mysql-connector-j-x.x.x.jar` in `lib/`
2. Run `sql/schema.sql` in MySQL Workbench (creates the `tradesim` database)
3. Copy `db.properties.example` to `db.properties` and set your MySQL password
4. Open `src/com/tradesim/Main.java` in VS Code and click **Run** above `main`

`sql/reset.sql` clears all data before a demo. Restart the program after running it.

## Packages
| Package | Contents |
|---|---|
| `model` | Trader, Order, Trade, Holding, enums Side / OrderStatus |
| `engine` | OrderBook (two PriorityQueues), MatchingEngine (matching logic, no SQL) |
| `dao` | TraderDao, HoldingDao, OrderDao, TradeDao (PreparedStatement + try-with-resources) |
| `service` | TradingService: validation, runs the engine, saves results |
| `exception` | TradingException and 6 specific subclasses |
| `db` | DBConnection (DriverManager + db.properties) |

## Matching rules
- BUY matches while buy price >= lowest ask; SELL matches while sell price <= highest bid
- Best price first; at the same price, the earlier order (lower ID) first
- The trade happens at the resting (waiting) order's price
- Leftover quantity waits in the book (partial fill)
- Cash for open BUY orders and shares for open SELL orders are reserved, so a trader can't overspend

## Demo script (after reset.sql)
1. Add trader Rahul, 100000 -> ID 1
2. Add trader Priya, 50000 -> ID 2
3. Deposit 20 INFY to trader 2
4. Place order: trader 2, SELL, INFY, 10 @ 1500 -> waits in the book
5. View order book INFY
6. Place order: trader 1, BUY, INFY, 4 @ 1510 -> trade 4 @ 1500; 6 left on Priya's order
7. View portfolio of 1 and 2, then trade history
8. Place order: trader 1, BUY, INFY, 1000 @ 1500 -> Insufficient funds error
9. Place order: trader 2, SELL, INFY, 50 @ 1500 -> Insufficient holdings error
10. In Workbench: SELECT * FROM trades; SELECT * FROM orders;

## Planned for Eval 2
Bot traders as threads, producer-consumer order queue, race-condition demo and fix,
JDBC transactions (commit/rollback), generic Repository<T, ID>, Stream reports, CSV import/export, market orders.
