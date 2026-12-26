package tn.fsb.nutri.dao;

/**
 * Unchecked data-access exception wrapping JDBC errors.
 */
public class DaoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }

    public DaoException(String message) {
        super(message);
    }
}
