package com.pravah.NodeExecutors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.pravah.Representations.NodeType;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExecutorRouterTest {
  @Test
  void mapsEveryNodeTypeToItsRegisteredExecutor() {
    List<NodeExecutor> executors =
        Arrays.stream(NodeType.values())
            .map(
                type -> {
                  NodeExecutor executor = mock(NodeExecutor.class);
                  org.mockito.Mockito.when(executor.getNodeType()).thenReturn(type);
                  return executor;
                })
            .toList();
    ExecutorRouter router = new ExecutorRouter(executors);
    for (NodeExecutor executor : executors)
      assertThat(router.getExecutor(executor.getNodeType())).isSameAs(executor);
  }
}
