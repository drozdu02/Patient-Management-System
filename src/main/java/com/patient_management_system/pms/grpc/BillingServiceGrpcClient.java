package com.patient_management_system.pms.grpc;

import com.patient_management_system.pms.security.JwtUtil;
import com.pms.billingservice.grpc.BillingRequest;
import com.pms.billingservice.grpc.BillingResponse;
import com.pms.billingservice.grpc.BillingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.stub.MetadataUtils;
import net.devh.boot.grpc.server.security.authentication.GrpcAuthenticationReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Optional;

@Service
public class BillingServiceGrpcClient {

    private static final Logger log = LoggerFactory.getLogger(BillingServiceGrpcClient.class);
    private final BillingServiceGrpc.BillingServiceBlockingStub blockingStub;
    public static final String BEARER_ = "Bearer ";

    public BillingServiceGrpcClient(
            @Value("${billing.service.address:localhost}") String serverAddress,
            @Value("${billing.service.grpc.port:9001}") int serverPort
    ){
        log.info("Connecting to Billing Service at {}:{}", serverAddress, serverPort);
        ManagedChannel channel = ManagedChannelBuilder.forAddress(serverAddress, serverPort).usePlaintext().build();
        blockingStub = BillingServiceGrpc.newBlockingStub(channel);

    }

    public BillingResponse createBillingAccount(String patientId, String name, String email, String token){
        BillingRequest request = BillingRequest.newBuilder()
                .setName(name)
                .setPatientId(patientId)
                .setEmail(email)
                .build();

        Metadata headers = new Metadata();
        Metadata.Key<String> authKey = Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER);
        headers.put(authKey, BEARER_ + token);

        BillingServiceGrpc.BillingServiceBlockingStub serviceBlockingStub = blockingStub.withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));

        BillingResponse response = serviceBlockingStub.createBillingAccount(request);
        log.info("Received response from Billing Service via GRPC: {}", response);
        return response;
    }

    @Bean
    public GrpcAuthenticationReader grpcAuthenticationReader(JwtUtil jwtUtil){
        return (call, headers) -> {
            String authHeader = headers.get(Metadata.Key.of("Authorization", Metadata.ASCII_STRING_MARSHALLER));
            if (authHeader != null && authHeader.startsWith(BEARER_)) {
                String token = authHeader.substring(BEARER_.length());
                try {
                    String email = jwtUtil.getUserFromToken(token);
                    if (email != null && jwtUtil.validateToken(token)) {
                        return new UsernamePasswordAuthenticationToken(email, token, Collections.emptyList());
                    }
                }catch (Exception e){
                    log.warn("Invalid JWT token: {}", e.getMessage());
                }
            }
            return null;
        };
    }



}
