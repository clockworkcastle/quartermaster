package io.github.clockworkcastle.quartermaster.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.clockworkcastle.quartermaster.model.OfferAnswer;
import io.github.clockworkcastle.steward.Action;
import io.github.clockworkcastle.steward.Allowance;
import io.github.clockworkcastle.steward.Cost;
import io.github.clockworkcastle.steward.MemoryAllowanceStore;
import io.github.clockworkcastle.steward.Priority;
import io.github.clockworkcastle.steward.Steward;

/**
 * Steward's offers for an app's declared actions (steward-offers). A scores API: 1,000 calls a day, 50 kept spare.
 */
class OffersTest {

    static final Allowance SCORES = new Allowance() {
        @Override public String resource() { return "scores-api"; }
        @Override public long limit() { return 1000; }
        @Override public Period period() { return Period.DAY; }
        @Override public long reserve() { return 50; }
    };
    static final Action FIXTURES = Action.of("scores-api", "fixtures", Cost.each(1));
    static final Action RESULTS = Action.of("scores-api", "results", Cost.each(1));
    static final Action SQUADS = Action.of("scores-api", "squads", Cost.each(1)).ranged();   // up to: as many as fit
    static final Action HISTORY = Action.of("scores-api", "history", Cost.each(1)).at(Priority.OPTIONAL);

    Steward steward;
    Offers offers;

    @BeforeEach
    void start() {
        steward = new Steward(List.of(SCORES), new MemoryAllowanceStore());
        offers = new Offers(steward, List.of(FIXTURES, RESULTS, SQUADS, HISTORY));
    }

    @Test
    void oneActionThatFitsJustRuns() {
        steward.said("scores-api", 900L, 1000L, null);
        OfferAnswer a = offers.offer("squads", 12, null);
        assertThat(a.ask()).isFalse();
        assertThat(a.choices()).singleElement().satisfies(c -> {
            assertThat(c.kind()).isEqualTo("ALL");
            assertThat(c.cost()).isEqualTo(12);
            assertThat(c.fits()).isTrue();
            assertThat(c.text()).isEqualTo("up to 12 calls · 850 remaining");   // squads are "up to"; 50 kept spare
        });
        assertThat(a.usage().remaining()).isEqualTo(900);
    }

    @Test
    void aPlanThatDoesntFitOffersWhatFitsButNotAll() {
        steward.said("scores-api", 110L, 1000L, null);   // 60 above the 50 spare
        OfferAnswer a = offers.plan(List.of(new OfferAnswer.Part("fixtures", 6), new OfferAnswer.Part("results", 6),
                new OfferAnswer.Part("squads", 75)));
        assertThat(a.ask()).isTrue();
        assertThat(a.choices()).extracting(OfferAnswer.Choice::kind).doesNotContain("ALL").contains("WHAT_FITS", "NOT_NOW");
        OfferAnswer.Choice fits = a.choices().stream().filter(c -> c.kind().equals("WHAT_FITS")).findFirst().orElseThrow();
        assertThat(fits.cost()).isEqualTo(60);
        assertThat(fits.text()).startsWith("60 calls");
    }

    @Test
    void anActionNotDeclaredIsRefusedByName() {
        assertThatThrownBy(() -> offers.offer("nothing", 1, null)).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nothing");
        assertThatThrownBy(() -> offers.plan(List.of(new OfferAnswer.Part("nothing", 1))))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("nothing");
    }

    @Test
    void askingSpendsNothing() {
        steward.said("scores-api", 900L, 1000L, null);
        offers.offer("squads", 75, null);
        offers.plan(List.of(new OfferAnswer.Part("fixtures", 6)));
        assertThat(steward.balance("scores-api").remaining()).isEqualTo(900);
    }

    @Test
    void twoActionsWithOneNameFailAtStartUp() {
        Action again = Action.of("scores-api", "squads", Cost.each(2));
        assertThatThrownBy(() -> new Offers(steward, List.of(SQUADS, again))).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("squads");
    }

    @Test
    void negativeUnitsAreRefused() {
        assertThatThrownBy(() -> offers.offer("squads", -1, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
