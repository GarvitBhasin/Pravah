package com.pravah.Orchestration;

import com.pravah.NodeExecutors.ExecutorRouter;
import com.pravah.Representations.Workflow;
import com.pravah.Representations.WorkflowOutput;
import java.util.Objects;

public final class WorkflowExecutor {

  private final ExecutorRouter router;
  private final int maxWorkers;

  public WorkflowExecutor(ExecutorRouter router, int maxWorkers) {
    Objects.requireNonNull(router, "router cannot be null");

    if (maxWorkers <= 0) {
      throw new IllegalArgumentException("Number of workers have to be positive");
    }

    this.router = router;
    this.maxWorkers = maxWorkers;
  }

  public WorkflowOutput execute(Workflow workflow) {
    Objects.requireNonNull(workflow, "workflow cannot be null");

    NodeScheduler scheduler = new NodeScheduler(workflow, router, maxWorkers);

    return scheduler.startScheduler();
  }
}
