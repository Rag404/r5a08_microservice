package iut.r5a08.ms_location.exception;

public class LocationNotFoundException extends RuntimeException {

    public LocationNotFoundException(Long id) {
        super("Location with id " + id + " not found");
    }
}