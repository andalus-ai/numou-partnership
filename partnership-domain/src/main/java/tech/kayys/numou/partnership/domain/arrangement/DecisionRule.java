package tech.kayys.numou.partnership.domain.arrangement;

import java.util.Objects;

/** Explicit approval threshold over distinct active partnership parties. */
public record DecisionRule(DecisionMethod method, int fixedQuorum) {
    public DecisionRule {
        Objects.requireNonNull(method, "method cannot be null");
        if (method == DecisionMethod.FIXED_QUORUM && fixedQuorum < 1)
            throw new IllegalArgumentException("fixed quorum must be positive");
        if (method != DecisionMethod.FIXED_QUORUM && fixedQuorum != 0)
            throw new IllegalArgumentException("fixed quorum is only valid for FIXED_QUORUM");
    }
    public static DecisionRule unanimous() { return new DecisionRule(DecisionMethod.UNANIMOUS, 0); }
    public static DecisionRule simpleMajority() { return new DecisionRule(DecisionMethod.SIMPLE_MAJORITY, 0); }
    public static DecisionRule fixedQuorum(int count) { return new DecisionRule(DecisionMethod.FIXED_QUORUM, count); }
    public int requiredApprovals(int activePartyCount) {
        if (activePartyCount < 1) throw new IllegalArgumentException("active party count must be positive");
        return switch (method) {
            case UNANIMOUS -> activePartyCount;
            case SIMPLE_MAJORITY -> activePartyCount / 2 + 1;
            case FIXED_QUORUM -> {
                if (fixedQuorum > activePartyCount)
                    throw new IllegalStateException("fixed quorum exceeds active party count");
                yield fixedQuorum;
            }
        };
    }
}
