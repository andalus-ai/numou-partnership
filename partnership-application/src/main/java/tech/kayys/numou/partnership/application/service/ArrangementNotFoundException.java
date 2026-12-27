package tech.kayys.numou.partnership.application.service;

public final class ArrangementNotFoundException extends RuntimeException {
    public ArrangementNotFoundException() { super("collaboration arrangement was not found"); }
}
