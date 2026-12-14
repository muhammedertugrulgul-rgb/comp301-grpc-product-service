package com.example.product.server;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductListResponse;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import com.example.product.repository.ProductRepository;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.List;
import java.util.Optional;

public class ProductServiceImpl extends ProductServiceGrpc.ProductServiceImplBase {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void getProduct(ProductRequest request, StreamObserver<Product> responseObserver) {
        int id = request.getProductId();

        // Task 4.3: ID 9999 istendiğinde 2 saniyelik deadline aşımını test etmek için 2.5s gecikme uygular
        if (id == 9999) {
            try {
                Thread.sleep(2500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                responseObserver.onError(Status.CANCELLED
                        .withDescription("Request interrupted during simulated delay")
                        .asRuntimeException());
                return;
            }
        }

        Optional<Product> productOpt = repository.findById(id);
        if (productOpt.isPresent()) {
            responseObserver.onNext(productOpt.get());
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription("Product not found with ID: " + id)
                    .asRuntimeException());
        }
    }

    @Override
    public void getAvailableProducts(ProductListRequest request, StreamObserver<ProductListResponse> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            ProductListResponse response = ProductListResponse.newBuilder()
                    .addAllProducts(availableProducts)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Failed to retrieve available products: " + e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void streamProducts(ProductListRequest request, StreamObserver<Product> responseObserver) {
        try {
            List<Product> availableProducts = repository.findAvailable();
            for (Product product : availableProducts) {
                responseObserver.onNext(product);
                Thread.sleep(250);
            }
            responseObserver.onCompleted();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED
                    .withDescription("Product streaming interrupted")
                    .asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Error while streaming products: " + e.getMessage())
                    .asRuntimeException());
        }
    }
}