# Retail Distribution and Stock Optimisation System.

# Developed for CPS5001 Data Structures and Algorithms.

The system is a java 21 application that is created witht he intent to manage a supermarkets distrubution networking needs, which 
may incluce productions, distribution centres, stores and stock levels. It registers andprioritises store replenishment requests 
and allocates limited stock between competing stores.



## Features

- Inventory management ----> add/remove products, stores and distribution centres; record deliveries and sales
- Inventory searches ----> by product code, name, category, low stock threshold, and distribution centres holding a product
- Replenishment requests prioritised by urgency, then deadline, then creation time ( the structure of the priority queue)
- Greedy priority based stock allocation with partial fulfilment and requeuing
- Rankings using a custom merge sort tool, stores by replenishment need, products by demand

## Requirements

- Java 21 or better, was developed with Temurin 25
- No external libraries JUnit 5 is used for tests only

## Running the application

### Option 1: Download the release

1. Download `retail-distribution-system.jar` from the [Releases](https://github.com/frostedgranola/retail-distribution-system/releases) page.
2. Run ---> java -jar retail-distribution-system.jar

### Option 2: Build from source with Maven

git clone <https://github.com/frostedgranola/retail-distribution-system>
cd retail-distribution-system
mvn package
java -jar target/retail-distribution-system-1.0-SNAPSHOT.jar


## Running the tests

- With Maven: `mvn test`
- In an IDE: run all tests under `src/test/java`

