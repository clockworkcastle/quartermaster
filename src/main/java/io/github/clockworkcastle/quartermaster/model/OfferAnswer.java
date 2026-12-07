package io.github.clockworkcastle.quartermaster.model;

import java.util.List;

import io.github.clockworkcastle.steward.Offer;
import io.github.clockworkcastle.steward.Steward;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Before work that costs: Steward's offer for an app's declared action(s) (steward-offers). Whether to ask the person,
 * why, the choices with their cost, and the API's usage now. Nothing is spent by asking.
 */
@Schema(description = "Steward's offer before work that costs")
public record OfferAnswer(
        @Schema(description = "Whether the person should be asked first", example = "true") boolean ask,
        @Schema(description = "Why it asks, or null", example = "75 calls is 15% of the 492 remaining") String why,
        @Schema(description = "The choices: all, what fits, only the important parts, not now") List<Choice> choices,
        @Schema(description = "The API's usage now") Steward.Balance usage) {

    /** One choice: its kind, how many units (an action's) or which parts (a plan's), what it costs and its line. */
    public record Choice(
            @Schema(description = "ALL, WHAT_FITS, IMPORTANT_ONLY or NOT_NOW", example = "WHAT_FITS") String kind,
            @Schema(description = "Units, for one action", example = "48") long units,
            @Schema(description = "What it costs", example = "60") long cost,
            @Schema(description = "Whether it fits now", example = "true") boolean fits,
            @Schema(description = "Its line, number first", example = "60 calls · 0 remaining") String text,
            @Schema(description = "A plan's parts in this choice", example = "[{\"action\":\"squads\",\"units\":48}]") List<Part> parts) {
    }

    /** A plan's part: a declared action and how many units. */
    public record Part(@Schema(description = "A declared action's name", example = "squads") String action,
                       @Schema(description = "How many units", example = "75") long units) {
    }

    /** Steward's offer as an answer. */
    public static OfferAnswer of(Offer offer, Steward.Balance usage) {
        List<Choice> choices = offer.choices().stream().map(c -> new Choice(c.kind().name(), c.units(), c.cost(),
                c.fits(), c.text(), c.items().stream().map(i -> new Part(i.action().name(), i.units())).toList())).toList();
        return new OfferAnswer(offer.ask(), offer.why(), choices, usage);
    }
}
