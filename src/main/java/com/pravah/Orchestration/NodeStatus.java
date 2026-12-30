package com.pravah.Orchestration;

public enum NodeStatus {
  PENDING,
  RUNNING,
  COMPLETED,
  FAILED,
  WAITING,
  CANCELED,
  SKIPPED;

  public boolean isTerminal() {
    return this == COMPLETED || this == FAILED || this == SKIPPED || this == CANCELED;
  }
}
