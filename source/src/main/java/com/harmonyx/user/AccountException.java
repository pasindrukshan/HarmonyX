package com.harmonyx.user;

/**
 * Single exception type for every account-flow error (A1/A2/A3 alternative
 * flows and the E1/E2 exception flows in UC-01). The controller reads
 * {@link #getMessage()} straight back onto the form.
 */
public class AccountException extends RuntimeException {
    public AccountException(String message) {
        super(message);
    }
}
