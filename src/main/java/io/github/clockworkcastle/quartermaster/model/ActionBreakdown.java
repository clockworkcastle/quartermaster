package io.github.clockworkcastle.quartermaster.model;

import java.util.List;

/**
 * An app's list of the calls one of its declared Steward actions would make (action-breakdowns), declared as a bean:
 * the template answers it at {@code GET /api/allowances/breakdown?action=} with the action's priority and What Fits'
 * order, and shows it in the kit's breakdown pop-up. Worked out from the app's own data: no calls.
 */
public interface ActionBreakdown {

    /** The declared action's name, e.g. "squads". */
    String action();

    /** Its calls in the order the work makes them (the order What Fits cuts), due or not. */
    List<Call> calls();

    /**
     * One call, in the app's own words: what it is ("Oxford United · squad"), what it's for, a group to show it under
     * (a competition, a day; null: none) and whether it's due now (not due: what's saved is still current).
     */
    record Call(String label, String why, String group, boolean due) {
    }
}
