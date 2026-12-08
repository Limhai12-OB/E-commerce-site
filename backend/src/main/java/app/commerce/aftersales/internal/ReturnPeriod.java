package app.commerce.aftersales.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.OptionalInt;

import app.commerce.configuration.BusinessSettings;
import app.commerce.shared.ProblemException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * The return period (UBD-20, owner decision of 2026-12-08): the business setting {@code returns.period_days}, with no
 * default. Until it is set, every return request is refused, so returns are never unlimited by omission. A request is
 * in time while the current instant is at or before the order's completion time plus the period (closed upper bound:
 * a request made exactly at the end is accepted). Measured on stored UTC instants, so no time zone applies.
 */
@Component
class ReturnPeriod {

    static final String SETTING = "returns.period_days";

    private final BusinessSettings settings;
    private final Clock clock;

    ReturnPeriod(BusinessSettings settings, Clock clock) {
        this.settings = settings;
        this.clock = clock;
    }

    /** What a customer or staff member may be told about the period of a completed order. */
    record Eligibility(boolean configured, Integer periodDays, Instant endsAt, boolean open) {
    }

    OptionalInt days() {
        return settings.value(SETTING).filter(v -> v.isIntegralNumber() && v.asInt() > 0)
            .map(v -> OptionalInt.of(v.asInt())).orElse(OptionalInt.empty());
    }

    Eligibility eligibility(Instant completedAt) {
        return evaluate(days(), completedAt, clock.instant());
    }

    static Eligibility evaluate(OptionalInt days, Instant completedAt, Instant now) {
        if (days.isEmpty()) {
            return new Eligibility(false, null, null, false);
        }
        if (completedAt == null) {
            return new Eligibility(true, days.getAsInt(), null, false);
        }
        Instant end = completedAt.plus(Duration.ofDays(days.getAsInt()));
        return new Eligibility(true, days.getAsInt(), end, !now.isAfter(end));
    }

    /** Refuses a request outside the period: 409 RETURN_PERIOD_NOT_CONFIGURED or RETURN_PERIOD_ENDED. */
    void require(Instant completedAt) {
        Eligibility e = eligibility(completedAt);
        if (!e.configured()) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.RETURN_PERIOD_NOT_CONFIGURED,
                    "Returns cannot be requested until the business sets its return period.");
        }
        if (!e.open()) {
            throw new ProblemException(HttpStatus.CONFLICT, AftersalesCodes.RETURN_PERIOD_ENDED,
                    "The return period for this order has ended.",
                    Map.of("periodDays", e.periodDays(), "endedAt", String.valueOf(e.endsAt())));
        }
    }
}
