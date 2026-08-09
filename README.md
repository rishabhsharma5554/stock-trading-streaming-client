# Stock Trading Streaming Client

A Spring Boot gRPC client application that demonstrates both unary and streaming communication patterns with a stock trading service. This client can fetch individual stock prices and subscribe to real-time stock price updates via gRPC streaming.

## Features

- **Unary RPC**: Fetch current stock price for a given symbol
- **Server Streaming RPC**: Subscribe to real-time stock price updates
- **Spring Boot Integration**: Built with Spring Boot 4.1.0 and Spring gRPC
- **Auto-configuration**: Automatic gRPC client stub creation and dependency injection
- **Modern Java**: Built with Java 25

## Prerequisites

- **Java**: JDK 25 or higher
- **Gradle**: 8.x (or use included Gradle wrapper)
- **gRPC Server**: A running stock trading gRPC server on `localhost:9090`

## Project Structure

```
stock-trading-streaming-client/
├── src/
│   ├── main/
│   │   ├── java/com/rishabhtech/
│   │   │   ├── StockTradingStreamingClientApplication.java  # Main application class
│   │   │   └── service/
│   │   │       └── StockServiceClient.java                  # gRPC service client
│   │   └── resources/
│   │       └── application.yaml                             # Application configuration
│   └── test/
│       └── java/com/rishabhtech/
│           └── StockTradingUnaryClientApplicationTests.java  # Test class
├── build.gradle                                              # Gradle build configuration
├── settings.gradle                                          # Gradle settings
└── README.md                                                # This file
```

## Installation

### Clone the Repository

```bash
git clone <repository-url>
cd stock-trading-streaming-client
```

### Build the Project

Using Gradle wrapper:

```bash
./gradlew build
```

Or on Windows:

```bash
gradlew.bat build
```

## Configuration

The gRPC client configuration is defined in `src/main/resources/application.yaml`:

```yaml
spring:
  application:
    name: stock-trading-streaming-client
  grpc:
    client:
      channel:
        stock-trader-server:
          target: "static://localhost:9090"
```

### Configuration Parameters

- `spring.application.name`: Application identifier
- `spring.grpc.client.channel.stock-trader-server.target`: gRPC server address (default: `localhost:9090`)

To connect to a different server, modify the `target` value in `application.yaml`.

## Usage

### Running the Application

```bash
./gradlew bootRun
```

Or on Windows:

```bash
gradlew.bat bootRun
```

### What Happens on Startup

The application automatically executes two operations on startup:

1. **Unary Call**: Fetches the current stock price for AAPL
   - Output: Stock symbol, price, and timestamp

2. **Streaming Call**: Subscribes to real-time stock price updates for AAPL
   - Output: Continuous stream of price updates with timestamps

### Example Output

```
Stock Symbol: AAPL
Price: 150.25
Timestamp: 2026-08-09T13:54:55.347Z
Stock price update: AAPL Price: 150.30 Time: 2026-08-09T13:55:00.123Z
Stock price update: AAPL Price: 150.35 Time: 2026-08-09T13:55:05.456Z
...
```

## API Details

### StockServiceClient

The main service client that handles gRPC communication with the stock trading server.

#### Methods

##### `getStockPrice(String stockSymbol)`

Performs a unary RPC call to fetch the current stock price.

**Parameters:**
- `stockSymbol`: Stock symbol (e.g., "AAPL", "GOOGL")

**Returns:** `StockResponse` containing stock symbol, price, and timestamp

**Example:**
```java
StockResponse response = stockServiceClient.getStockPrice("AAPL");
System.out.println("Price: " + response.getPrice());
```

##### `subscribeStockPrice(String symbolName)`

Performs a server streaming RPC call to subscribe to real-time stock price updates.

**Parameters:**
- `symbolName`: Stock symbol to subscribe to

**Behavior:** 
- Establishes a streaming connection
- Receives continuous price updates via `StreamObserver`
- Prints updates to console in real-time
- Handles errors and completion events

**Example:**
```java
stockServiceClient.subscribeStockPrice("AAPL");
```

### gRPC Service Definition

The client expects the following gRPC service definition (proto):

```protobuf
service StockTradingService {
    rpc GetStockPrice(StockRequest) returns (StockResponse);
    rpc SubscribeStockPrice(StockRequest) returns (stream StockResponse);
}

message StockRequest {
    string stockSymbol = 1;
}

message StockResponse {
    string stockSymbol = 1;
    double price = 2;
    string timestamp = 3;
}
```

## Dependencies

Key dependencies managed by Spring Boot:

- **Spring Boot Starter gRPC Client**: `4.1.0`
- **Spring Boot Starter**: `4.1.0`
- **gRPC Netty**: `1.80.0`
- **gRPC Stub**: `1.80.0`
- **gRPC Protobuf**: `1.80.0`
- **Netty**: `4.2.15.Final`
- **Protobuf**: `4.34.2`

## Development

### Adding New Stock Symbols

Modify the `CommandLineRunner` beans in `StockTradingStreamingClientApplication.java`:

```java
@Bean
CommandLineRunner runner(StockServiceClient stockServiceClient) {
    return args -> {
        var response = stockServiceClient.getStockPrice("GOOGL");  // Change symbol
        // ...
    };
}
```

### Customizing gRPC Channel Configuration

Add additional configuration in `application.yaml`:

```yaml
spring:
  grpc:
    client:
      channel:
        stock-trader-server:
          target: "static://your-server:port"
          negotiation-type: plaintext  # or tls
```

## Troubleshooting

### Connection Refused Error

**Problem:** `io.grpc.netty.NettyChannelException: Connection refused`

**Solution:** Ensure the gRPC server is running on the configured host and port (default: `localhost:9090`)

### Bean Creation Error

**Problem:** `UnsatisfiedDependencyException` for gRPC stub

**Solution:** Verify that `@ImportGrpcClients` annotation includes all required stub types:
```java
@ImportGrpcClients(target = "stock-trader-server", 
    types = {StockTradingServiceGrpc.StockTradingServiceBlockingStub.class, 
             StockTradingServiceGrpc.StockTradingServiceStub.class})
```

### Streaming Not Receiving Updates

**Problem:** No streaming updates received

**Solution:** 
- Check server logs for streaming endpoint implementation
- Verify network connectivity
- Ensure the server is actively pushing updates

## Testing

Run the test suite:

```bash
./gradlew test
```

## License

This project is a proof of concept (POC) for demonstration purposes.

## Contributing

This is a POC project. For production use, consider adding:
- Error handling and retry logic
- Connection pooling configuration
- TLS/SSL security
- Metrics and monitoring
- Configuration externalization
- Comprehensive test coverage
