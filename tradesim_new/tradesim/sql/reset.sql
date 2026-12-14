-- Clears all data (keeps the tables). Run before a demo, then RESTART the Java program.
USE tradesim;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE trades;
TRUNCATE TABLE orders;
TRUNCATE TABLE holdings;
TRUNCATE TABLE traders;
SET FOREIGN_KEY_CHECKS = 1;
