package bg.sofia.uni.fmi.mjt.vibe.exceptions;

public class NoEligibleModelException extends RuntimeException {
    public NoEligibleModelException(String message) {
        super(message);
    }

    public NoEligibleModelException(String message, Throwable cause) {
        super(message, cause);
    }
}
