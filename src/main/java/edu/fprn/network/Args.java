package edu.fprn.network;

import java.util.ArrayList;
import java.util.List;

/** Minimal CLI parsing for lab entry points. */
final class Args {
  private Args() {}

  static List<String> positional(String[] args) {
    List<String> p = new ArrayList<>();
    for (String a : args) {
      if (!a.startsWith("--")) {
        p.add(a);
      }
    }
    return p;
  }

  static int bindPort(String[] args, int defaultPort) {
    for (String a : args) {
      if (a.startsWith("--")) {
        continue;
      }
      try {
        return Integer.parseInt(a);
      } catch (NumberFormatException ignored) {
        // client host etc.
      }
    }
    return defaultPort;
  }

  /**
   * TcpClient / UdpSender: {@code [host] [port]} — if one token is numeric, it is port; if one token
   * non-numeric, it is host (port default); two tokens are host then port.
   */
  static ClientTarget clientTarget(String[] args, String defaultHost, int defaultPort) {
    List<String> p = positional(args);
    if (p.isEmpty()) {
      return new ClientTarget(defaultHost, defaultPort);
    }
    if (p.size() == 1) {
      try {
        int portOnly = Integer.parseInt(p.get(0));
        return new ClientTarget(defaultHost, portOnly);
      } catch (NumberFormatException e) {
        return new ClientTarget(p.get(0), defaultPort);
      }
    }
    return new ClientTarget(p.get(0), Integer.parseInt(p.get(1)));
  }

  record ClientTarget(String host, int port) {}
}
