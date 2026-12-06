package io.github.clockworkcastle.quartermaster.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.ErrorResponseException;

import io.github.clockworkcastle.quartermaster.model.ActionBreakdown;
import io.github.clockworkcastle.quartermaster.model.BreakdownAnswer;
import io.github.clockworkcastle.steward.Action;

/** The app's ActionBreakdown beans by action, answered with the action's priority and What Fits' order. No calls. */
@Service
public class Breakdowns {

    private final Offers offers;
    private final Map<String, ActionBreakdown> breakdowns = new LinkedHashMap<>();

    @Autowired
    public Breakdowns(Offers offers, ObjectProvider<ActionBreakdown> declared) {
        this(offers, declared.orderedStream().toList());
    }

    public Breakdowns(Offers offers, List<ActionBreakdown> declared) {
        this.offers = offers;
        for (ActionBreakdown b : declared) {
            if (breakdowns.putIfAbsent(b.action(), b) != null) {
                throw new IllegalStateException("Two breakdowns for \"" + b.action() + "\": one each");
            }
        }
    }

    /** The calls this declared action would make: 400 if it isn't declared, 404 if it has no breakdown. */
    public BreakdownAnswer breakdown(String name) {
        Action action = offers.action(name);
        ActionBreakdown b = breakdowns.get(name);
        if (b == null) {
            throw new ErrorResponseException(HttpStatus.NOT_FOUND,
                    ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "\"" + name + "\" has no breakdown"), null);
        }
        List<BreakdownAnswer.Item> items = new ArrayList<>();
        int due = 0;
        for (ActionBreakdown.Call c : b.calls()) {
            items.add(new BreakdownAnswer.Item(c.due() ? ++due : null, c.label(), c.why(), c.group(), c.due()));
        }
        return new BreakdownAnswer(name, action.resource(), action.priority().name(), due, items.size(), List.copyOf(items));
    }
}
