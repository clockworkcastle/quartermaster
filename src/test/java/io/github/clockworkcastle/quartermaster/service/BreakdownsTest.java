package io.github.clockworkcastle.quartermaster.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

import io.github.clockworkcastle.quartermaster.model.ActionBreakdown;
import io.github.clockworkcastle.quartermaster.model.BreakdownAnswer;
import io.github.clockworkcastle.steward.MemoryAllowanceStore;
import io.github.clockworkcastle.steward.Steward;

/** An app's list of an action's calls, answered with its priority and What Fits' order (action-breakdowns). */
class BreakdownsTest {

    static ActionBreakdown squads(ActionBreakdown.Call... calls) {
        return new ActionBreakdown() {
            @Override public String action() { return "squads"; }
            @Override public List<ActionBreakdown.Call> calls() { return List.of(calls); }
        };
    }

    final Offers offers = new Offers(new Steward(List.of(OffersTest.SCORES), new MemoryAllowanceStore()),
            List.of(OffersTest.FIXTURES, OffersTest.SQUADS, OffersTest.HISTORY));

    @Test
    void theDueCallsAreNumberedInOrderWithTheActionsPriority() {
        var b = new Breakdowns(offers, List.of(squads(
                new ActionBreakdown.Call("Peterborough United · squad", "players and their season stats", "Tue 8 Dec", true),
                new ActionBreakdown.Call("Brentford · squad", "players and their season stats", "Tue 8 Dec", false),
                new ActionBreakdown.Call("Oxford United · squad", "players and their season stats", "Wed 9 Dec", true))));
        BreakdownAnswer a = b.breakdown("squads");
        assertThat(a.api()).isEqualTo("scores-api");
        assertThat(a.priority()).isEqualTo("NORMAL");
        assertThat(a.due()).isEqualTo(2);
        assertThat(a.total()).isEqualTo(3);
        assertThat(a.calls()).extracting(i -> i.order() + " " + i.label())
                .containsExactly("1 Peterborough United · squad", "null Brentford · squad", "2 Oxford United · squad");
    }

    @Test
    void anUndeclaredActionIsA400AndOneWithNoBreakdownA404() {
        var b = new Breakdowns(offers, List.of(squads()));
        assertThatThrownBy(() -> b.breakdown("nothing")).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nothing");
        assertThatThrownBy(() -> b.breakdown("fixtures")).isInstanceOfSatisfying(ErrorResponseException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void twoBreakdownsForOneActionFailAtStart() {
        assertThatThrownBy(() -> new Breakdowns(offers, List.of(squads(), squads())))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("squads");
    }

    @Test
    void anOptionalActionSaysSo() {
        var history = new ActionBreakdown() {
            @Override public String action() { return "history"; }
            @Override public List<ActionBreakdown.Call> calls() { return List.of(); }
        };
        assertThat(new Breakdowns(offers, List.of(history)).breakdown("history").priority()).isEqualTo("OPTIONAL");
    }
}
