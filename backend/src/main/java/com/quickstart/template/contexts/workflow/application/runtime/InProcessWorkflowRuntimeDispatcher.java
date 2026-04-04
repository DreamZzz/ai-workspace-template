package com.quickstart.template.contexts.workflow.application.runtime;

import com.quickstart.template.contexts.workflow.application.WorkflowRunProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class InProcessWorkflowRuntimeDispatcher implements WorkflowRuntimeDispatcher {
    private static final Logger log = LoggerFactory.getLogger(InProcessWorkflowRuntimeDispatcher.class);

    private final TransactionTemplate transactionTemplate;
    private final TaskExecutor workflowTaskExecutor;
    private final WorkflowRunProcessor workflowRunProcessor;

    public InProcessWorkflowRuntimeDispatcher(
            TransactionTemplate transactionTemplate,
            @Qualifier("workflowTaskExecutor") TaskExecutor workflowTaskExecutor,
            WorkflowRunProcessor workflowRunProcessor
    ) {
        this.transactionTemplate = transactionTemplate;
        this.workflowTaskExecutor = workflowTaskExecutor;
        this.workflowRunProcessor = workflowRunProcessor;
    }

    @Override
    public void dispatchAfterCommit(Long runId) {
        Runnable task = () -> workflowTaskExecutor.execute(() -> {
            try {
                transactionTemplate.executeWithoutResult(status -> workflowRunProcessor.executeRun(runId));
            } catch (Exception exception) {
                log.error("Workflow dispatch failed for run {}", runId, exception);
            }
        });

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    task.run();
                }
            });
            return;
        }

        task.run();
    }
}
