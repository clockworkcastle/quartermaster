package io.github.clockworkcastle.quartermaster.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.clockworkcastle.quartermaster.api.ApiAnswer;
import io.github.clockworkcastle.quartermaster.api.Items;
import io.github.clockworkcastle.quartermaster.model.OfferAnswer;
import io.github.clockworkcastle.quartermaster.service.Breakdowns;
import io.github.clockworkcastle.quartermaster.service.Offers;
import io.github.clockworkcastle.steward.Breakdown;
import io.github.clockworkcastle.steward.Level;
import io.github.clockworkcastle.steward.Steward;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/** Each outside API's allowance now (Steward, D22): for the Settings page's usage bars. */
@Tag(name = "Allowances", description = "What each outside API's allowance gives, what's spent and left, and when it starts again.")
@RestController
public class AllowancesController {

    private final Steward steward;
    private final Offers offers;
    private final Breakdowns breakdowns;

    public AllowancesController(Steward steward, Offers offers, Breakdowns breakdowns) {
        this.steward = steward;
        this.offers = offers;
        this.breakdowns = breakdowns;
    }

    @Operation(summary = "Each API's allowance now", description = "Limit, spent, left, kept spare and when it resets. No calls.")
    @GetMapping("/api/allowances")
    public ApiAnswer<Items<Steward.Balance>> allowances() {
        return ApiAnswer.of(Items.of(steward.balances()));
    }

    @Operation(summary = "What one declared action would cost", description = "Steward's offer before it runs: whether to "
            + "ask, why, and the choices with their cost. No calls; an action not declared is a 400.")
    @GetMapping("/api/allowances/offer")
    public ApiAnswer<OfferAnswer> offer(@RequestParam String action, @RequestParam long units,
                                        @RequestParam(required = false) String settings) {
        return ApiAnswer.of(offers.offer(action, units, settings));
    }

    @Operation(summary = "What several declared actions would cost together", description = "Steward's offer for them "
            + "as one plan on one API: whether to ask, why, and the choices (all, what fits, only the important parts, "
            + "not now). No calls.")
    @PostMapping("/api/allowances/offer")
    public ApiAnswer<OfferAnswer> plan(@RequestBody List<OfferAnswer.Part> parts) {
        return ApiAnswer.of(offers.plan(parts));
    }

    @Operation(summary = "The calls one declared action would make", description = "Steward's answer for the app's list "
            + "(each call, what it's for, whether it's due now and why not), with the action's priority and What Fits' order. No calls; an action not "
            + "declared is a 400, one with no breakdown a 404.")
    @GetMapping("/api/allowances/breakdown")
    public ApiAnswer<Breakdown.Answer> breakdown(@RequestParam String action) {
        return ApiAnswer.of(breakdowns.breakdown(action));
    }

    @Operation(summary = "How heavy a run is on an allowance", description = "Steward's usage level: LOW, MEDIUM or HIGH, how "
            + "many runs costing `each` a period covers against the bands (runs per period: `low` or more is low, `medium` "
            + "or more medium), and its line. No calls; an unknown allowance or bad bands is a 400.")
    @GetMapping("/api/allowances/level")
    public ApiAnswer<Level> level(@RequestParam String resource, @RequestParam long each, @RequestParam long low,
                                  @RequestParam long medium) {
        return ApiAnswer.of(steward.level(resource, each, Level.Bands.of(low, medium)));
    }
}
