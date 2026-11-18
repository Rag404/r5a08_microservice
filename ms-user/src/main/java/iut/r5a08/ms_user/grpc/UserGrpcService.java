package iut.r5a08.ms_user.grpc;

import io.grpc.stub.StreamObserver;
import iut.r5a08.grpc.UserReply;            // généré par protobuf
import iut.r5a08.grpc.UserRequest;          // généré par protobuf
import iut.r5a08.grpc.UserServiceGrpc;      // généré par protobuf
import iut.r5a08.ms_user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final UserRepository userRepository;

    public UserGrpcService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void getUser(UserRequest request, StreamObserver<UserReply> responseObserver) {
        UserReply reply;
        try {
            reply = userRepository.findById(request.getId())
                    .map(u -> {
                        var builder = UserReply.newBuilder()
                                .setId(u.getId())
                                .setExists(true);

                        if (u.getLastName() != null) {
                            builder.setNom(u.getLastName());
                        }
                        if (u.getFirstName() != null) {
                            builder.setPrenom(u.getFirstName());
                        }

                        return builder.build();
                    })
                    .orElseGet(() -> UserReply.newBuilder().setExists(false).build());
        } catch (NumberFormatException e) {
            reply = UserReply.newBuilder().setExists(false).build();
        }
        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }
}