package tn.fsb.nutri.service;

/**
 * Business-rule or validation exception carrying a user-facing message.
 */
public class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }
}
