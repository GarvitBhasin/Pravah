package com.pravah.NodeExecutors.Executors;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pravah.NodeExecutors.NodeExecutor;
import com.pravah.Representations.Node;
import com.pravah.Representations.NodeType;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

@Component
public class PythonExecutor implements NodeExecutor {

  private final ObjectMapper mapper = new ObjectMapper();

  private static final int DEFAULT_TIMEOUT_SECONDS = 10;

  @Override
  public NodeType getNodeType() {
    return NodeType.PYTHON_CODE;
  }

  @Override
  public JsonNode execute(Node node, JsonNode input) {

    // 1. Extract configuration
    JsonNode config = node.config();

    String code = config.path("code").asText(null);

    if (code == null || code.isBlank()) {
      throw new IllegalArgumentException("Python code cannot be empty");
    }

    int timeoutSeconds = config.path("timeoutSeconds").asInt(DEFAULT_TIMEOUT_SECONDS);

    if (timeoutSeconds <= 0) {
      throw new IllegalArgumentException("Timeout must be positive");
    }

    // 2. Prepare Python process
    ProcessBuilder builder = new ProcessBuilder("python", "-c", code);

    Process process;

    try {
      process = builder.start();
    } catch (IOException e) {
      throw new RuntimeException(
          "Failed to start Python process. Check that Python is installed and accessible.", e);
    }

    // 3. Read stdout and stderr concurrently
    CompletableFuture<byte[]> stdoutFuture =
        CompletableFuture.supplyAsync(() -> readStream(process.getInputStream()));

    CompletableFuture<byte[]> stderrFuture =
        CompletableFuture.supplyAsync(() -> readStream(process.getErrorStream()));

    try {

      // 4. Send input JSON to Python through stdin
      try (OutputStream stdin = process.getOutputStream()) {

        byte[] inputBytes = mapper.writeValueAsBytes(input);
        stdin.write(inputBytes);
      }

      // 5. Wait for Python to finish, enforcing timeout
      boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);

      if (!finished) {

        process.descendants().forEach(ProcessHandle::destroyForcibly);

        process.destroyForcibly();

        throw new RuntimeException(
            "Python execution timed out after " + timeoutSeconds + " seconds");
      }

      // 6. Collect process output
      String stdout = new String(stdoutFuture.get(), StandardCharsets.UTF_8).trim();

      String stderr = new String(stderrFuture.get(), StandardCharsets.UTF_8).trim();

      // 7. Check execution status
      if (process.exitValue() != 0) {
        throw new RuntimeException("Python execution failed: " + stderr);
      }

      // 8. Parse Python's JSON output
      if (stdout.isEmpty()) {
        throw new RuntimeException("Python execution produced no output");
      }

      return mapper.readTree(stdout);

    } catch (InterruptedException e) {

      process.destroyForcibly();
      Thread.currentThread().interrupt();

      throw new RuntimeException("Python execution was interrupted", e);

    } catch (ExecutionException e) {

      process.destroyForcibly();

      throw new RuntimeException("Failed to read Python process output", e.getCause());

    } catch (IOException e) {

      process.destroyForcibly();

      throw new RuntimeException("Failed to communicate with Python process", e);

    } finally {

      if (process.isAlive()) {
        process.destroyForcibly();
      }
    }
  }

  private byte[] readStream(InputStream stream) {

    try {
      return stream.readAllBytes();
    } catch (IOException e) {
      throw new RuntimeException("Failed to read process stream", e);
    }
  }
}
