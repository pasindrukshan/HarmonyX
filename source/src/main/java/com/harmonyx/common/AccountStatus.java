package com.harmonyx.common;

/**
 * Matches the status values walked through in UC-01's activity diagram:
 * PENDING_VERIFICATION -> ACTIVE, with SUSPENDED added for UC-06/PBI-12.
 */
public enum AccountStatus {
    PENDING_VERIFICATION,
    ACTIVE,
    SUSPENDED
}
