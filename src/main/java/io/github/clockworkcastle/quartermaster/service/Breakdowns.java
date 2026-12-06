package io.github.clockworkcastle.quartermaster.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponseException;

import io.github.clockworkcastle.steward.Breakdown;
import io.github.clockworkcastle.steward.Steward;

/**
 * The app's Steward {@code Breakdown} beans by action name (action-breakdowns): Steward's answer for one, for
 * {@code /api/allowances/breakdown} and the kit's breakdown pop-up. No calls.
 */
@Service
public class Breakdowns {

    private final Steward steward;
    private final Offers offers;
    private final Map<String, Breakdown> breakdowns = new LinkedHashMap<>();

    @Autowired
    public Breakdowns(Steward steward, Offers offers, ObjectProvider<Breakdown> declared) {
        this(steward, offers, declared.orderedStream().toList());
    }

    public Breakdowns(Steward steward, Offers offers, List<Breakdown> declared) {
        this.steward = steward;
        this.offers = offers;
        for (Breakdown b : declared) {
            if (breakdowns.putIfAbsent(b.action().name(), b) != null) {
                throw new IllegalStateException("Two breakdowns for \"" + b.action().name() + "\": one each");
            }
        }
    }

    /** Steward's answer for this declared action's breakdown: 400 if it isn't declared, 404 if it has none. */
    public Breakdown.Answer breakdown(String name) {
        offers.action(name);
        Breakdown b = breakdowns.get(name);
        if (b == null) {
            throw new ErrorResponseException(HttpStatus.NOT_FOUND,
                    ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "\"" + name + "\" has no breakdown"), null);
        }
        return b.answer(steward);
    }
}
