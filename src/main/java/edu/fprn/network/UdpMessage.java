package edu.fprn.network;

/**
 * UDP text payload: {@code <seq>|<ascii body>}. Terminator: {@code -1|EOT} (see {@link LabConfig}).
 */
public record UdpMessage(int sequence, String payload, boolean valid, boolean endMarker) {

  public static UdpMessage parse(String line) {
    if (line == null || line.isEmpty()) {
      return invalid();
    }
    try {
      int bar = line.indexOf('|');
      if (bar <= 0) {
        return invalid();
      }
      int seq = Integer.parseInt(line.substring(0, bar));
      String rest = line.substring(bar + 1);
      boolean end = seq == LabConfig.UDP_END_SEQ && LabConfig.UDP_END_MARK.equals(rest);
      return new UdpMessage(seq, rest, true, end);
    } catch (NumberFormatException e) {
      return invalid();
    }
  }

  private static UdpMessage invalid() {
    return new UdpMessage(Integer.MIN_VALUE, "", false, false);
  }
}
