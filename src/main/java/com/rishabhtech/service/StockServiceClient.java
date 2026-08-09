package com.rishabhtech.service;

import com.rishabhtech.grpc.stock_trading.StockRequest;
import com.rishabhtech.grpc.stock_trading.StockResponse;
import com.rishabhtech.grpc.stock_trading.StockTradingServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.grpc.client.ImportGrpcClients;
import org.springframework.grpc.server.advice.GrpcAdvice;
import org.springframework.stereotype.Service;


@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Service
@GrpcAdvice
@ImportGrpcClients(target = "stock-trader-server", types = {StockTradingServiceGrpc.StockTradingServiceBlockingStub.class, StockTradingServiceGrpc.StockTradingServiceStub.class})
public class StockServiceClient {

    @Autowired
    private StockTradingServiceGrpc.StockTradingServiceBlockingStub stockTradingServiceBlockingStub;

    @Autowired
    private StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub;

    public StockResponse getStockPrice(String stockSymbol) {
        StockRequest request = StockRequest.newBuilder()
                .setStockSymbol(stockSymbol)
                .build();

        return stockTradingServiceBlockingStub.getStockPrice(request);
    }

    public void subscribeStockPrice(String symbolName)
    {
        StockRequest request = StockRequest.newBuilder()
                .setStockSymbol(symbolName)
                .build();
        stockTradingServiceStub.subscribeStockPrice(request, new  StreamObserver<StockResponse>() {
            @Override
            public void onNext(StockResponse response) {
                System.out.println("Stock price update: "+response.getStockSymbol()+
                        " Price: "+response.getPrice()+
                        " Time: "+response.getTimestamp());
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Error: "+t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Stock price streaming completed.");
            }
        });
    }
}