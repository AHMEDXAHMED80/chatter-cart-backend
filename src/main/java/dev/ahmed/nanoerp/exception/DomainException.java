package dev.ahmed.nanoerp.exception;

public class DomainException extends RuntimeException {
    private final ErrorType type;

    public DomainException(ErrorType type, String message) {
        super(message);
        this.type = type;
    }

    public ErrorType getType() { return type; }

    public static DomainException unauthorized(String m) { return new DomainException(ErrorType.UNAUTHORIZED, m); }
    public static DomainException notFound(String m) { return new DomainException(ErrorType.NOT_FOUND, m); }
    public static DomainException business(String m) { return new DomainException(ErrorType.BUSINESS, m); }
    public static DomainException conflict(String m) { return new DomainException(ErrorType.CONFLICT, m); }
    public static DomainException forbidden(String m) { return new DomainException(ErrorType.FORBIDDEN, m); }
    public static DomainException validation(String m) { return new DomainException(ErrorType.VALIDATION, m); }
}
