package com.example.product.server;

import com.example.product.repository.ProductRepository;
import io.grpc.Server;
import io.grpc.ServerBuilder;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ProductServer {

    private static final int PORT = 9090;

    public static void main(String[] args) throws IOException, InterruptedException {
        ProductRepository repository = new ProductRepository();
        ProductServiceImpl productService = new ProductServiceImpl(repository);

        Server server = ServerBuilder.forPort(PORT)
                .addService(productService)
                .build()
                .start();

        System.out.println("ProductServer started on localhost:" + PORT);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.err.println("Shutting down gRPC server...");
            try {
                server.shutdown().awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                e.printStackTrace(System.err);
            }
            System.err.println("Server shut down.");
        }));

        server.awaitTermination();
    }
}