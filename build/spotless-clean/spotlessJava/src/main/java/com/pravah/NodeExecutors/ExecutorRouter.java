package com.pravah.NodeExecutors;

import com.pravah.Representations.NodeType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ExecutorRouter {

  private final Map<NodeType, NodeExecutor> executors;

  public ExecutorRouter(List<NodeExecutor> nodeExecutors) {
    this.executors = new HashMap<>();

    for (NodeExecutor executor : nodeExecutors) {
      executors.put(executor.getNodeType(), executor);
    }
  }

  public NodeExecutor getExecutor(NodeType type) {
    return executors.get(type);
  }
}
