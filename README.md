# microservices-demo

`microservices-demo` is an example application that demonstrates how to configure and run a small **distributed system** using **Java 17** and **Spring Boot**.

It shows:

- How to structure a microservices-based system.
- How to use Spring Boot services in a distributed setup.
- How to load domain data from CSV and expose it via REST APIs.
- How services collaborate, with one service acting as an orchestrator aggregating data from others.

---

## Architecture Overview

The project is split into multiple Spring Boot applications (microservices). Each service is designed to be runnable independently (e.g. on separate servers, containers, or ports):

- **ConfigServer**  
  Central configuration server. Other services (Catalog, Inventory, Product, Gateway, etc.) can fetch their configuration from here.

- **ServiceRegistry**  
  Service discovery component (Eureka). Each service registers itself here so they can discover each other by logical name rather than hard-coded host/port.

- **CatalogApplication**
    - Loads **product data from a CSV file** on startup.
    - Exposes product information (e.g. by SKU, by unique ID).
    - Acts as the *catalog* source of truth.

- **InventoryApplication**
    - Also loads data from the same CSV (or a compatible structure).
    - Maintains a simple **in-memory inventory map** (product ID → available / not available).
    - Exposes an API to query stock availability for given product IDs.

- **ProductApplication**
    - Acts as an **aggregator/orchestrator**.
    - Talks to **CatalogApplication** to get product details.
    - Talks to **InventoryApplication** to check stock availability.
    - Combines both to return only products that are actually available.

- **GatewayApplication**
    - API Gateway entry point.
    - Routes external HTTP requests to internal microservices.
    - Helps keep client calls simple and centralized.

The overall flow is:

1. **CatalogApplication** and **InventoryApplication** each import data from CSV into memory.
2. **ProductApplication** calls these services (via HTTP/Feign) to:
    - Get product details from Catalog.
    - Get availability from Inventory.
3. Optionally, **GatewayApplication** sits in front and forwards external client requests to Product / Catalog / Inventory services.
4. **ServiceRegistry** and **ConfigServer** support the above services with discovery and configuration.

---

## Data Import from CSV

Both CatalogApplication and InventoryApplication use the same CSV file (e.g. jcpenney_com-ecommerce_sample.csv) stored under their respective src/main/resources directories.

- On startup, each service:
    - Reads the CSV from the **classpath**.
    - Parses each row into domain objects:
        - CatalogApplication: creates `Product` domain objects with fields like `uniq_id`, `sku`, `name_title`, etc.
        - InventoryApplication: creates a map of product IDs → availability (boolean).
- The data is held **in memory** (no external database), so it’s great for demo and local experiments.

---

## How the System Works Together

1. The **CatalogApplication** holds all metadata about products from the CSV.
2. The **InventoryApplication** simulates stock levels for each product ID.
3. The **ProductApplication** exposes endpoints such as:
    - “Get available product by ID”
    - “Get available products by SKU”
4. When the client (or Gateway) calls ProductApplication:
    - It requests product details from CatalogApplication.
    - It requests availability information from InventoryApplication.
    - It filters/combines the data and returns only those products that are in stock.
5. **GatewayApplication** exposes a simplified, unified public API and forwards requests to ProductApplication (and/or other services) according to routing rules.

This setup models a simple but realistic distributed system, where:

- Data is distributed and owned by separate services.
- One service aggregates data from others.
- Service discovery and configuration can be centralized.

---

## Prerequisites

- **Java 17** (JDK 17)
- **Maven** (if you’re not using the provided `mvnw` wrapper)
- (Optional) A tool like Postman / curl to call the HTTP endpoints.

---

## Build

From the project root (`microservices-demo`):

```bash
mvn clean install
```

This will build all modules:
- CatalogApplication
- ConfigServer
- GatewayApplication
- InventoryApplication
- ProductApplication
- ServiceRegistry

---

## How to Run the System

The typical startup order (to keep dependencies happy) is:

1. **ConfigServer**
2. **ServiceRegistry**
3. **CatalogApplication**
4. **InventoryApplication**
5. **ProductApplication**
6. **GatewayApplication** (optional but recommended as a single entry point)

Below are example commands assuming you run from each module directory.

### 1. Start ConfigServer

```bash 
cd ConfigServer && mvn spring-boot:run
```

This should start the configuration server (typically on port such as `8888` – check your configuration).

### 2. Start ServiceRegistry

In a separate terminal:

```bash 
cd ServiceRegistry && mvn spring-boot:run
```

The registry (Eureka) will come up (often on port `8761`), and you should be able to open the Eureka dashboard in your browser.

### 3. Start CatalogApplication

```bash 
cd CatalogApplication && mvn spring-boot:run
```

On startup it will:

- Load product data from the CSV in `src/main/resources`.
- Register itself with the ServiceRegistry.
- Optionally, load config from ConfigServer if configured to do so.

### 4. Start InventoryApplication

```bash 
cd InventoryApplication && mvn spring-boot:run
```

On startup it will:

- Load inventory data from the same CSV (or compatible format).
- Initialize its in-memory availability map.
- Register itself with the ServiceRegistry.
- Optionally, fetch config from ConfigServer.

### 5. Start ProductApplication

```bash 
cd ProductApplication && mvn spring-boot:run
```

On startup it will:

- Register with the ServiceRegistry.
- Use HTTP/Feign clients to communicate with Catalog and Inventory.
- Provide endpoints that aggregate data (e.g. available product by ID or SKU).

### 6. Start GatewayApplication (optional entry point)

```bash 
cd GatewayApplication && mvn spring-boot:run
```

Once Gateway is up, you can:

- Call the gateway endpoints instead of calling the Product/Catalog/Inventory services directly.
- Let Gateway handle routing, service discovery, and potentially cross-cutting concerns (auth, logging, rate limiting, etc.).

---

## Testing the System

After all services are running, you can:

- Call **ProductApplication** directly (e.g. `/api/v1/product/byId?id=...` or `/api/v1/product/bySku?sku=...`).
- Or call the **GatewayApplication** endpoint that routes to ProductApplication.

### Using the Postman collection

For convenience, a Postman collection is included in the project root:

- `microservices-demo.postman_collection.json`

You can:

1. Open Postman.
2. Use **File → Import** (or the *Import* button) and select `microservices-demo.postman_collection.json`.
3. Adjust host/port variables if needed (depending on how/where you run the services).
4. Use the predefined requests to call the different microservice endpoints (directly or via the gateway) without having to craft URLs manually.

If the product exists in the catalog and is marked as available in the inventory, you will get the product details back. Otherwise, you may get `null` or an empty list depending on the endpoint.

---

## Notes

- This project is for **learning and demonstration**:
    - It uses in-memory data structures (no databases).
    - It loads data at startup from CSV files.
    - It focuses on wiring services together rather than persistence concerns.
- In a production setup you would typically:
    - Replace in-memory data with a database per service.
    - Externalize configuration fully via Git-backed ConfigServer.
    - Harden communication with security, retries, circuit breakers, etc.

---

## License

This project is an example for educational purposes.  
Feel free to experiment, extend, or adapt it to your needs.
