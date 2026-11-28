package org.delcom.ifs25034springbootcashflow.domain.exception;

/** Checked exception dasar untuk semua kegagalan domain. */
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
