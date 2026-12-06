package io.github.clockworkcastle.quartermaster.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

import io.github.clockworkcastle.steward.Breakdown;
import io.github.clockworkcastle.steward.MemoryAllowanceStore;
import io.github.clockworkcastle.steward.Priority;
import io.github.clockworkcastle.steward.Steward;

/** The app's Steward breakdowns by action, answered for /api/allowances/breakdown (action-breakdowns). */
class BreakdownsTest {

    final Steward steward = new Steward(List.of(OffersTest.SCORES), new MemoryAllowanceStore());
    final Offers offers = new Offers(steward, List.of(OffersTest.FIXTURES, OffersTest.SQUADS, OffersTest.HISTORY));

    static Breakdown squads(Breakdown.Call... calls) {
        return Breakdown.of(OffersTest.SQUADS, () -> List.of(calls));
    }

    @Test
    void stewardsAnswerForTheActionsBreakdown() {
        var b = new Breakdowns(steward, offers, List.of(squads(
                new Breakdown.Call("Brentford · squad", "players and their season stats", "Tue 8 Dec", false, "saved after their last game"),
                new Breakdown.Call("Peterborough United · squad", "players and their season stats", "Tue 8 Dec", true),
                new Breakdown.Call("Oxford United · squad", "players and their season stats", "Wed 9 Dec", true))));
        Breakdown.Answer a = b.breakdown("squads");
        assertThat(a.api()).isEqualTo("scores-api");
        assertThat(a.priority()).isEqualTo(Priority.NORMAL);
        assertThat(a.due()).isEqualTo(2);
        assertThat(a.total()).isEqualTo(3);
        assertThat(a.cost()).isEqualTo("up to 2 calls");
        assertThat(a.calls()).extracting(i -> i.order() + " " + i.label())
                .containsExactly("null Brentford · squad", "1 Peterborough United · squad", "2 Oxford United · squad");
        assertThat(a.calls().get(0).notDueBecause()).isEqualTo("saved after their last game");
    }

    @Test
    void anUndeclaredActionIsA400AndOneWithNoBreakdownA404() {
        var b = new Breakdowns(steward, offers, List.of(squads()));
        assertThatThrownBy(() -> b.breakdown("nothing")).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nothing");
        assertThatThrownBy(() -> b.breakdown("fixtures")).isInstanceOfSatisfying(ErrorResponseException.class,
                e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }

    @Test
    void twoBreakdownsForOneActionFailAtStart() {
        assertThatThrownBy(() -> new Breakdowns(steward, offers, List.of(squads(), squads())))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("squads");
    }

    @Test
    void anOptionalActionSaysSo() {
        var history = Breakdown.of(OffersTest.HISTORY, List::of);
        assertThat(new Breakdowns(steward, offers, List.of(history)).breakdown("history").priority()).isEqualTo(Priority.OPTIONAL);
    }
}
