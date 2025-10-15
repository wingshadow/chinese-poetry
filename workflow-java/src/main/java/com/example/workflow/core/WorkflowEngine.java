package com.example.workflow.core;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A minimal in-memory workflow engine that manages instances' states.
 */
public final class WorkflowEngine<C> {

    private final Workflow<C> workflow;
    private final Map<String, String> instanceIdToState = new ConcurrentHashMap<>();

    public WorkflowEngine(Workflow<C> workflow) {
        this.workflow = Objects.requireNonNull(workflow, "workflow");
    }

    public String start(C context) {
        String id = UUID.randomUUID().toString();
        instanceIdToState.put(id, workflow.getInitialState());
        return id;
    }

    public String getState(String instanceId) {
        return instanceIdToState.get(instanceId);
    }

    public boolean canFire(String instanceId, String event, C context) {
        String current = getState(instanceId);
        if (current == null) return false;
        Transition<C> t = workflow.getTransition(current, event);
        return t != null && t.isAllowed(context);
    }

    public String fire(String instanceId, String event, C context) {
        String current = instanceIdToState.get(instanceId);
        if (current == null) throw new IllegalArgumentException("Unknown instanceId: " + instanceId);
        Transition<C> t = workflow.getTransition(current, event);
        if (t == null) throw new IllegalStateException("No transition from state '" + current + "' on '" + event + "'");
        if (!t.isAllowed(context)) throw new IllegalStateException("Guard prevented transition for event '" + event + "'");

        String next = t.to();
        instanceIdToState.put(instanceId, next);
        t.getAction().ifPresent(action -> action.accept(context, new Transition.TransitionContext(instanceId, current, next, event)));
        return next;
    }
}
