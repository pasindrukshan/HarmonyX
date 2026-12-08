package com.harmonyx.common;

/**
 * The six HarmonyX personas from the product backlog, minus Guest Visitor
 * (a guest is simply an unauthenticated request, so it has no Role value),
 * plus REVIEW_MANAGER: a role introduced alongside PBI-04's song review
 * system (Premathilaka's part) to approve/reject listener reviews and
 * monitor review analytics, distinct from MODERATOR's content-upload queue.
 */
public enum Role {
    LISTENER,
    ARTIST,
    ADMIN,
    MODERATOR,
    ADVERTISER,
    REVIEW_MANAGER
}
