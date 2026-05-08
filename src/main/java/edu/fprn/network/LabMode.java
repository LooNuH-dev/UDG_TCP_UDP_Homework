package edu.fprn.network;

/**
 * Demo uses a short exchange; experiment sends fixed bulk traffic for counters and statistics.
 */
public enum LabMode {
  DEMO,
  EXPERIMENT;

  static LabMode fromArgs(String[] args) {
    for (String a : args) {
      if ("--experiment".equalsIgnoreCase(a) || "--exp".equalsIgnoreCase(a)) {
        return EXPERIMENT;
      }
      if ("--demo".equalsIgnoreCase(a)) {
        return DEMO;
      }
    }
    return DEMO;
  }

  boolean isExperiment() {
    return this == EXPERIMENT;
  }
}
