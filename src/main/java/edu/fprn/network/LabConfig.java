package edu.fprn.network;

/**
 * Defaults: high ephemeral-style ports unlikely to collide with OS services (e.g. macOS AirPlay on 5000).
 */
public final class LabConfig {
  private LabConfig() {}

  public static final int DEFAULT_TCP_PORT = 28_473;
  public static final int DEFAULT_UDP_PORT = 28_474;
  public static final String DEFAULT_HOST = "localhost";

  public static final int DEMO_MESSAGE_COUNT = 5;
  public static final int EXPERIMENT_MESSAGE_COUNT = 100;

  public static final String TCP_END_TOKEN = "END";
  public static final int UDP_END_SEQ = -1;
  public static final String UDP_END_MARK = "EOT";

  public static int messageCount(LabMode mode) {
    return mode.isExperiment() ? EXPERIMENT_MESSAGE_COUNT : DEMO_MESSAGE_COUNT;
  }
}
