package tech.kayys.numou.partnership.domain.model;

/** Lifecycle of the collaboration relationship, not the status of its parties or contracts. */
public enum PartnershipStatus {
    DRAFT,
    ACTIVE,
    SUSPENDED,
    WITHDRAWN,
    EXPIRED,
    TERMINATED
}
