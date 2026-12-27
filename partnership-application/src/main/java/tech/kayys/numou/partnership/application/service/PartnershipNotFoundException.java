package tech.kayys.numou.partnership.application.service;

public final class PartnershipNotFoundException extends RuntimeException {
    public PartnershipNotFoundException() { super("partnership was not found"); }
}
