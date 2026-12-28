package exceptions;

public class InvalidDimensionException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidDimensionException(String message) {
        super(message);
    }
}
