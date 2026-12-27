package tech.kayys.numou.partnership.application.service;

public final class OptimisticConcurrencyException extends RuntimeException {
    private final long expectedRevision;
    private final long actualRevision;
    public OptimisticConcurrencyException(long expectedRevision, long actualRevision) {
        super("aggregate revision conflict: expected " + expectedRevision + " but was " + actualRevision);
        this.expectedRevision = expectedRevision;
        this.actualRevision = actualRevision;
    }
    public long expectedRevision() { return expectedRevision; }
    public long actualRevision() { return actualRevision; }
}
