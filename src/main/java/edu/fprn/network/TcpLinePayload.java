package edu.fprn.network;

/**
 * Numbered line format for TCP bulk experiment: {@code <seq>|<ascii payload>}.
 */
public record TcpLinePayload(int sequence, String payload, boolean valid) {

  public static TcpLinePayload parse(String line) {
    if (line == null || line.isEmpty()) {
      return new TcpLinePayload(-1, "", false);
    }
    try {
      int bar = line.indexOf('|');
      if (bar <= 0) {
        return new TcpLinePayload(-1, "", false);
      }
      int seq = Integer.parseInt(line.substring(0, bar));
      String rest = line.substring(bar + 1);
      return new TcpLinePayload(seq, rest, true);
    } catch (NumberFormatException e) {
      return new TcpLinePayload(-1, "", false);
    }
  }
}
