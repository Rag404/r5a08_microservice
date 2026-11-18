package iut.r5a08.ms_location.exception;

public class UserServiceUnavailableException extends RuntimeException {

    public UserServiceUnavailableException(Throwable cause) {
        super("ms-user is unavailable", cause);
    }
}