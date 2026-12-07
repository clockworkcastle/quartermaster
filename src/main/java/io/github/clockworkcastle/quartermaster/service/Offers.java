package io.github.clockworkcastle.quartermaster.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.github.clockworkcastle.quartermaster.model.OfferAnswer;
import io.github.clockworkcastle.steward.Action;
import io.github.clockworkcastle.steward.Job;
import io.github.clockworkcastle.steward.Plan;
import io.github.clockworkcastle.steward.Steward;

/**
 * The app's declared actions (Steward {@code Action} beans), by name, and Steward's offer for them before they run.
 * Asking spends nothing: the chosen work is checked again by Steward when it runs.
 */
@Service
public class Offers {

    private final Steward steward;
    private final Map<String, Action> actions = new LinkedHashMap<>();

    /** The app's Action beans (none: every offer is refused as not declared). */
    @Autowired
    public Offers(Steward steward, ObjectProvider<Action> declared) {
        this(steward, declared.orderedStream().toList());
    }

    public Offers(Steward steward, List<Action> declared) {
        this.steward = steward;
        for (Action a : declared) {
            if (actions.putIfAbsent(a.name(), a) != null) {
                throw new IllegalStateException("Two actions are named \"" + a.name() + "\": each needs its own name");
            }
        }
    }

    /** Steward's offer for one action and this many units (settings: what its learnt cost depends on, or null). */
    public OfferAnswer offer(String name, long units, String settings) {
        Action action = action(name);
        return OfferAnswer.of(steward.plan().add(new Job(action, checked(units), settings)).confirmation(),
                steward.balance(action.resource()));
    }

    /** Steward's offer for several actions on one API, as one plan. */
    public OfferAnswer plan(List<OfferAnswer.Part> parts) {
        if (parts == null || parts.isEmpty()) {
            throw new IllegalArgumentException("A plan needs at least one part");
        }
        String resource = action(parts.get(0).action()).resource();
        Plan plan = steward.plan();
        for (OfferAnswer.Part p : parts) {
            Action action = action(p.action());
            if (!action.resource().equals(resource)) {
                throw new IllegalArgumentException("One plan is for one API: " + p.action() + " is " + action.resource()
                        + ", not " + resource);
            }
            plan.add(action.times(checked(p.units())));
        }
        return OfferAnswer.of(plan.confirmation(), steward.balance(resource));
    }

    /** A declared action by name: an IllegalArgumentException (400) if it isn't declared. */
    public Action action(String name) {
        Action a = name == null ? null : actions.get(name);
        if (a == null) {
            throw new IllegalArgumentException("No action named \"" + name + "\" is declared");
        }
        return a;
    }

    private static long checked(long units) {
        if (units < 0) {
            throw new IllegalArgumentException("units can't be negative: " + units);
        }
        return units;
    }
}
