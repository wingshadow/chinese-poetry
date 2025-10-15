package com.example.workflow.core;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * In-memory workflow definition built via a fluent API.
 */
public final class WorkflowDefinition<C> implements Workflow<C> {

    private final String id;
    private final String initialState;
    private final Map<String, Map<String, Transition<C>>> transitionsByState = new HashMap<>();
    private final Map<String, Object> metadata = new HashMap<>();

    private WorkflowDefinition(String id, String initialState) {
        this.id = Objects.requireNonNull(id, "id");
        this.initialState = Objects.requireNonNull(initialState, "initialState");
    }

    public static <C> Builder<C> builder(String id, String initialState) {
        return new Builder<>(id, initialState);
    }

    public static final class Builder<C> {
        private final WorkflowDefinition<C> def;
        private Builder(String id, String initialState) { this.def = new WorkflowDefinition<>(id, initialState); }

        public Builder<C> transition(String from, String event, String to) {
            return transition(from, event, to, null, null);
        }

        public Builder<C> transition(String from,
                                     String event,
                                     String to,
                                     java.util.function.Predicate<C> guard,
                                     java.util.function.BiConsumer<C, Transition.TransitionContext> action) {
            def.transitionsByState
                .computeIfAbsent(from, k -> new HashMap<>())
                .put(event, new Transition<>(from, to, event, guard, action));
            return this;
        }

        public Builder<C> metadata(String key, Object value) {
            def.metadata.put(key, value);
            return this;
        }

        public WorkflowDefinition<C> build() { return def; }
    }

    @Override
    public String getId() { return id; }

    @Override
    public String getInitialState() { return initialState; }

    @Override
    public Transition<C> getTransition(String fromState, String eventName) {
        Map<String, Transition<C>> byEvent = transitionsByState.get(fromState);
        return byEvent != null ? byEvent.get(eventName) : null;
    }

    @Override
    public Map<String, Object> getMetadata() { return metadata; }
}
