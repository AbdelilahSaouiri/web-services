//package net.ensah.webservices.config;
//
//import io.grpc.ManagedChannel;
//import io.grpc.ManagedChannelBuilder;
//import net.ensah.webservices.stub.CustomerServiceGrpc;
//import org.springframework.stereotype.Service;
//
//@Service
//public class GrpcServerConfig {
//
//
//    private  CustomerServiceGrpc.CustomerServiceBlockingStub blockingStub;
//
//    public GrpcServerConfig() {
//        ManagedChannel channel= ManagedChannelBuilder.forAddress("localhost",9090)
//                .usePlaintext()
//                .build();
//    }
//}
