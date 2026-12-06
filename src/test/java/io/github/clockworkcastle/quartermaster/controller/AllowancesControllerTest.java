package io.github.clockworkcastle.quartermaster.controller;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import io.github.clockworkcastle.quartermaster.service.Breakdowns;
import io.github.clockworkcastle.quartermaster.service.Offers;
import io.github.clockworkcastle.steward.MemoryAllowanceStore;
import io.github.clockworkcastle.steward.Steward;

/** Every app has Steward (D22), so GET /api/allowances is always there. */
class AllowancesControllerTest {

    @Test
    void anAppWithStewardGetsItsAllowances() {
        new ApplicationContextRunner()
                .withBean(Steward.class, () -> new Steward(List.of(), new MemoryAllowanceStore()))
                .withUserConfiguration(Offers.class, Breakdowns.class, AllowancesController.class)
                .run(context -> assertThat(context).hasSingleBean(AllowancesController.class));
    }

    @Test
    void theUsageLevelIsStewardsAndBadBandsAreA400() {
        io.github.clockworkcastle.steward.Allowance scores = new io.github.clockworkcastle.steward.Allowance() {
            @Override public String resource() { return "scores-api"; }
            @Override public long limit() { return 1000; }
            @Override public Period period() { return Period.DAY; }
        };
        Steward steward = new Steward(List.of(scores), new MemoryAllowanceStore());
        Offers offers = new Offers(steward, List.of());
        AllowancesController c = new AllowancesController(steward, offers, new Breakdowns(steward, offers, List.of()));
        var level = c.level("scores-api", 23, 60, 25).data();   // 1,000 a day: 43 runs
        org.assertj.core.api.Assertions.assertThat(level.kind()).isEqualTo(io.github.clockworkcastle.steward.Level.Kind.MEDIUM);
        org.assertj.core.api.Assertions.assertThat(level.text()).isEqualTo("about 43 a day at 23 calls each");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> c.level("scores-api", 23, 5, 25))
                .isInstanceOf(IllegalArgumentException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> c.level("nothing", 23, 60, 25))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
