package io.github.clockworkcastle.quartermaster.model;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/** The calls one declared action would make (action-breakdowns), with its priority and What Fits' order. */
@Schema(description = "The calls one declared action would make")
public record BreakdownAnswer(
        @Schema(description = "The action", example = "squads") String action,
        @Schema(description = "Its API", example = "goal-api") String api,
        @Schema(description = "ESSENTIAL, NORMAL or OPTIONAL", example = "NORMAL") String priority,
        @Schema(description = "How many are due now", example = "2") int due,
        @Schema(description = "How many in all", example = "3") int total,
        @Schema(description = "The calls in order") List<Item> calls) {

    /** One call; {@code order} numbers the due ones from 1 in What Fits' order (null: not due). */
    public record Item(
            @Schema(description = "Place in What Fits' order, or null when not due", example = "1") Integer order,
            @Schema(description = "What it is", example = "Oxford United · squad") String label,
            @Schema(description = "What it's for", example = "players and their season stats") String why,
            @Schema(description = "Shown under", example = "Sat 12 Dec") String group,
            @Schema(description = "Due now", example = "true") boolean due) {
    }
}
