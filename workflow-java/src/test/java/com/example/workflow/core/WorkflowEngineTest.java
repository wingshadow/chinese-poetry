package com.example.workflow.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

import java.util.concurrent.atomic.AtomicInteger;

public class WorkflowEngineTest {

    static final class ApprovalContext {
        boolean submitted;
        boolean managerApproved;
        boolean rejected;
    }

    private WorkflowDefinition<ApprovalContext> buildApprovalWorkflow() {
        return WorkflowDefinition.<ApprovalContext>builder("approval", "DRAFT")
            .transition("DRAFT", "SUBMIT", "PENDING_REVIEW", ctx -> ctx.submitted, (ctx, tx) -> {})
            .transition("PENDING_REVIEW", "APPROVE", "APPROVED", ctx -> ctx.managerApproved, (ctx, tx) -> {})
            .transition("PENDING_REVIEW", "REJECT", "REJECTED", ctx -> ctx.rejected, (ctx, tx) -> {})
            .build();
    }

    @Test
    void start_sets_initial_state() {
        WorkflowDefinition<ApprovalContext> def = buildApprovalWorkflow();
        WorkflowEngine<ApprovalContext> engine = new WorkflowEngine<>(def);
        String id = engine.start(new ApprovalContext());
        Assertions.assertEquals("DRAFT", engine.getState(id));
    }

    @Test
    void fire_happy_path() {
        WorkflowEngine<ApprovalContext> engine = new WorkflowEngine<>(buildApprovalWorkflow());
        ApprovalContext ctx = new ApprovalContext();
        String id = engine.start(ctx);

        ctx.submitted = true;
        String s1 = engine.fire(id, "SUBMIT", ctx);
        Assertions.assertEquals("PENDING_REVIEW", s1);
        Assertions.assertEquals("PENDING_REVIEW", engine.getState(id));

        ctx.managerApproved = true;
        String s2 = engine.fire(id, "APPROVE", ctx);
        Assertions.assertEquals("APPROVED", s2);
        Assertions.assertEquals("APPROVED", engine.getState(id));
    }

    @Test
    void canFire_and_guards() {
        WorkflowEngine<ApprovalContext> engine = new WorkflowEngine<>(buildApprovalWorkflow());
        ApprovalContext ctx = new ApprovalContext();
        String id = engine.start(ctx);

        Assertions.assertFalse(engine.canFire(id, "SUBMIT", ctx));
        ctx.submitted = true;
        Assertions.assertTrue(engine.canFire(id, "SUBMIT", ctx));
        engine.fire(id, "SUBMIT", ctx);

        Assertions.assertFalse(engine.canFire(id, "APPROVE", ctx));
        ctx.managerApproved = true;
        Assertions.assertTrue(engine.canFire(id, "APPROVE", ctx));
    }

    @Test
    void actions_are_invoked() {
        WorkflowDefinition<ApprovalContext> def = WorkflowDefinition.<ApprovalContext>builder("approval", "DRAFT")
            .transition("DRAFT", "SUBMIT", "PENDING", null, (ctx, tx) -> ctx.submitted = true)
            .transition("PENDING", "APPROVE", "DONE", null, (ctx, tx) -> ctx.managerApproved = true)
            .build();
        WorkflowEngine<ApprovalContext> engine = new WorkflowEngine<>(def);
        ApprovalContext ctx = new ApprovalContext();
        String id = engine.start(ctx);

        engine.fire(id, "SUBMIT", ctx);
        engine.fire(id, "APPROVE", ctx);

        Assertions.assertTrue(ctx.submitted);
        Assertions.assertTrue(ctx.managerApproved);
        Assertions.assertEquals("DONE", engine.getState(id));
    }

    @Test
    void invalid_transitions_throw() {
        WorkflowEngine<ApprovalContext> engine = new WorkflowEngine<>(buildApprovalWorkflow());
        ApprovalContext ctx = new ApprovalContext();
        String id = engine.start(ctx);

        Assertions.assertThrows(IllegalStateException.class, () -> engine.fire(id, "APPROVE", ctx));
        ctx.submitted = true;
        engine.fire(id, "SUBMIT", ctx);
        Assertions.assertThrows(IllegalStateException.class, () -> engine.fire(id, "APPROVE", new ApprovalContext()));
    }
}
