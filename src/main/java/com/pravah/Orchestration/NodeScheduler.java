package com.pravah.Orchestration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pravah.NodeExecutors.ExecutorRouter;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;

public final class NodeScheduler {

  private final Workflow workflow;
  private final Map<Node, Set<Edge>> nodes;
  private final Set<Edge> edges;
  private final Map<Node, Integer> indegrees;

  private final ExecutorRouter router;
  private final Map<Node, NodeOutput> outputs;

  private final int maxWorkers;

  private final ObjectMapper mapper = new ObjectMapper();

  public NodeScheduler(Workflow workflow, ExecutorRouter router, int maxWorkers) {
    Objects.requireNonNull(workflow, "workflow cannot be null");
    Objects.requireNonNull(router, "router cannot be null");

    if (maxWorkers <= 0) {
      throw new IllegalArgumentException("Number of workers have to be positive");
    }

    this.workflow = workflow;
    this.nodes = workflow.nodes();
    this.edges = workflow.edges();
    this.indegrees = new HashMap<>();
    this.router = router;
    this.outputs = new HashMap<>();
    this.maxWorkers = maxWorkers;
  }

  public WorkflowOutput startScheduler() {

    Instant startedAt = Instant.now();

    WorkflowStatus workflowStatus = WorkflowStatus.COMPLETED;

    // Initialize indegrees and output maps
    for (Node node : nodes.keySet()) {
      indegrees.put(node, 0);
      outputs.put(node, new NodeOutput(node, NodeStatus.PENDING, NullNode.instance));
    }

    for (Edge edge : edges) {
      indegrees.merge(edge.targetNode(), 1, Integer::sum);
    }

    // Deque for tasks available for execution
    Queue<Node> readyQueue = new ArrayDeque<>();

    for (Map.Entry<Node, Integer> entry : indegrees.entrySet()) {
      if (entry.getValue() == 0) {
        Node node = entry.getKey();
        readyQueue.add(node);
      }
    }

    // Create worker pool and completion service
    ExecutorService workerPool = Executors.newFixedThreadPool(maxWorkers);
    CompletionService<NodeOutput> completionService = new ExecutorCompletionService<>(workerPool);

    int activeTasks = 0;
    int completedTasks = 0;

    try {
      while (completedTasks < nodes.size()) {

        while (activeTasks < maxWorkers && !readyQueue.isEmpty()) {

          Node node = readyQueue.poll();

          outputs.put(node, new NodeOutput(node, NodeStatus.RUNNING, NullNode.instance));

          NodeExecutor executor = router.getExecutor(node.nodeType());

          JsonNode input = buildInput(node);

          completionService.submit(
              () -> {
                try {
                  JsonNode output = executor.execute(node, input);

                  if (output == null) {
                    output = NullNode.instance;
                  }

                  return new NodeOutput(node, NodeStatus.COMPLETED, output);

                } catch (Exception e) {
                  return new NodeOutput(node, NodeStatus.FAILED, NullNode.instance);
                }
              });

          activeTasks++;
        }

        if (activeTasks == 0 && readyQueue.isEmpty() && completedTasks < nodes.size()) {
          throw new IllegalStateException(
              "Workflow cannot make progress. Check for cycles or unreachable nodes.");
        }

        // Wait until any worker finishes a node
        Future<NodeOutput> completedFuture = completionService.take();
        activeTasks--;

        NodeOutput nodeOutput;

        try {
          nodeOutput = completedFuture.get();
        } catch (ExecutionException e) {
          throw new RuntimeException("Unexpected worker execution failure", e.getCause());
        }

        Node completedNode = nodeOutput.node();
        outputs.put(completedNode, nodeOutput);

        completedTasks++;

        // Any node failure means the workflow fails
        if (nodeOutput.status() == NodeStatus.FAILED) {
          workflowStatus = WorkflowStatus.FAILED;
          break;
        }

        // Release downstream nodes
        Set<Edge> outgoingEdges = nodes.getOrDefault(completedNode, Set.of());

        for (Edge edge : outgoingEdges) {
          Node target = edge.targetNode();

          int remainingDependencies = indegrees.merge(target, -1, Integer::sum);

          if (remainingDependencies == 0) {
            readyQueue.add(target);
          }
        }
      }

    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Workflow scheduling was interrupted", e);

    } finally {
      workerPool.shutdownNow();
    }

    return new WorkflowOutput(
        workflow.id(),
        workflowStatus,
        startedAt,
        Instant.now(),
        NullNode.instance,
        NullNode.instance,
        outputs);
  }

  private JsonNode buildInput(Node node) {

    ObjectNode input = mapper.createObjectNode();

    for (Edge edge : edges) {
      if (edge.targetNode().equals(node)) {

        Node source = edge.sourceNode();

        JsonNode sourceOutput = outputs.get(source).output();

        input.set(source.name(), sourceOutput);
      }
    }

    return input;
  }
}
