package com.quickstart.template.contexts.workflow.application.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class InProcessWorkflowTaskDispatcher implements WorkflowTaskDispatcher {
    private static final Logger log = LoggerFactory.getLogger(InProcessWorkflowTaskDispatcher.class);

    private final TaskExecutor workflowTaskExecutor;
    private final TransactionTemplate transactionTemplate;
    private final WorkflowTaskProcessor workflowTaskProcessor;

    public InProcessWorkflowTaskDispatcher(
            @Qualifier("workflowTaskExecutor") TaskExecutor workflowTaskExecutor,
            TransactionTemplate transactionTemplate,
            WorkflowTaskProcessor workflowTaskProcessor
    ) {
        this.workflowTaskExecutor = workflowTaskExecutor;
        this.transactionTemplate = transactionTemplate;
        this.workflowTaskProcessor = workflowTaskProcessor;
    }

    @Override
    public void dispatchAfterCommit(Long taskId) {
        Runnable task = () -> workflowTaskExecutor.execute(() -> {
            try {
                boolean terminal = false;
                int cycles = 0;
                while (!terminal && cycles < 8) {
                    Boolean completed = transactionTemplate.execute(status -> workflowTaskProcessor.process(taskId));
                    terminal = Boolean.TRUE.equals(completed);
                    cycles += 1;
                    if (!terminal) {
                        Thread.sleep(250L);
                    }
                }
            } catch (Exception exception) {
                log.error("Workflow task dispatch failed for task {}", taskId, exception);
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
