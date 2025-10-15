package com.example.workflow.core;

import java.util.Map;

/**
 * A basic workflow abstraction where a workflow instance holds a current state
 * and transitions occur via events, optionally guarded by conditions and
 * producing side-effects via actions.
 */
public interface Workflow<C> {

    /**
     * @return the unique identifier of this workflow definition
     */
    String getId();

    /**
     * @return the starting state key for new instances
     */
    String getInitialState();

    /**
     * Given a current state and an event name, returns the transition if present.
     */
    Transition<C> getTransition(String fromState, String eventName);

    /**
     * @return optional human-readable metadata
     */
    Map<String, Object> getMetadata();
}
