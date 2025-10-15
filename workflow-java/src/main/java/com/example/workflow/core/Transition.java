package com.example.workflow.core;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * Describes a transition from one state to another triggered by an event name.
 */
public final class Transition<C> {

    private final String from;
    private final String to;
    private final String onEvent;
    private final Predicate<C> guard;
    private final BiConsumer<C, TransitionContext> action;

    public Transition(String from,
                      String to,
                      String onEvent,
                      Predicate<C> guard,
                      BiConsumer<C, TransitionContext> action) {
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
        this.onEvent = Objects.requireNonNull(onEvent, "onEvent");
        this.guard = guard != null ? guard : c -> true;
        this.action = action;
    }

    public String from() { return from; }
    public String to() { return to; }
    public String onEvent() { return onEvent; }

    public boolean isAllowed(C context) { return guard.test(context); }

    public Optional<BiConsumer<C, TransitionContext>> getAction() {
        return Optional.ofNullable(action);
    }

    public record TransitionContext(String instanceId, String previousState, String nextState, String event) {}
}
