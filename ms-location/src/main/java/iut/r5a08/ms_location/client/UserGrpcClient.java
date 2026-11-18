package iut.r5a08.ms_location.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import iut.r5a08.grpc.UserRequest;
import iut.r5a08.grpc.UserServiceGrpc;
import iut.r5a08.ms_location.exception.UserServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.TimeUnit;

@Service
public class UserGrpcClient {

    private final ManagedChannel channel;
    private final UserServiceGrpc.UserServiceBlockingStub userService;

    public UserGrpcClient(
            @Value("${MS_USER_HOST:localhost}") String host,
            @Value("${MS_USER_GRPC_PORT:9090}") int port) {
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.userService = UserServiceGrpc.newBlockingStub(channel);
    }

    public boolean userExists(Long userId) {
        try {
            return userService.withDeadlineAfter(3, TimeUnit.SECONDS)
                    .getUser(UserRequest.newBuilder().setId(userId).build())
                    .getExists();
        } catch (StatusRuntimeException exception) {
            throw new UserServiceUnavailableException(exception);
        }
    }

    @PreDestroy
    public void shutdown() throws InterruptedException {
        channel.shutdown();
        if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
            channel.shutdownNow();
        }
    }
}
