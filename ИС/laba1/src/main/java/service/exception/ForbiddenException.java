package service.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
