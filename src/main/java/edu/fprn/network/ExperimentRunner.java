package edu.fprn.network;

import java.io.IOException;
import java.util.Arrays;

/**
 * Optional single-JVM coordinator: starts the server/receiver in a background thread, then runs the
 * matching client/sender. Separate terminals are still supported via the individual mains.
 */
public final class ExperimentRunner {

  private static final int THREAD_JOIN_MS = 60_000;

  public static void main(String[] args) {
    LabMode mode = LabMode.fromArgs(args);
    Target target = Target.parse(args);
    String host = Arrays.stream(args)
        .filter(a -> a.startsWith("--host="))
        .findFirst()
        .map(a -> a.substring("--host=".length()))
        .orElse(LabConfig.DEFAULT_HOST);
    int tcpPort = Args.bindPort(args, LabConfig.DEFAULT_TCP_PORT);
    int udpPort =
        Arrays.stream(args).anyMatch(a -> a.startsWith("--udp-port="))
            ? parseTrailingIntRequired(args, "--udp-port=")
            : LabConfig.DEFAULT_UDP_PORT;

    if (mode.isExperiment()) {
      if (!target.hasAny()) {
        System.err.println(
            "experiment mode requires --tcp, --udp and/or --all while using ExperimentRunner.");
        printUsage();
        return;
      }
    } else if (!target.hasAny()) {
      printUsage();
      return;
    }

    try {
      if (target.tcp) {
        runEmbeddedTcp(host, tcpPort, mode);
      }
      if (target.udp) {
        runEmbeddedUdp(host, udpPort, mode);
      }
    } catch (IOException e) {
      System.err.println("ExperimentRunner I/O error: " + e.getMessage());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      System.err.println("ExperimentRunner interrupted.");
    }
  }

  private static void runEmbeddedTcp(String host, int port, LabMode mode)
      throws IOException, InterruptedException {
    System.out.println("# ExperimentRunner: embedded TCP " + mode + " host=" + host + " port=" + port);
    Thread server = new Thread(TcpServer.runnable(mode, port), "lab-tcp-server-" + port);
    server.start();
    sleepBind();
    TcpClient.run(host, port, mode);
    server.join(THREAD_JOIN_MS);
    if (mode.isExperiment()) {
      System.out.println(
          "ExperimentRunner: TCP leg completed (see TcpClient line for throughput/RTT metrics).");
    }
  }

  private static void runEmbeddedUdp(String host, int port, LabMode mode)
      throws IOException, InterruptedException {
    System.out.println("# ExperimentRunner: embedded UDP " + mode + " host=" + host + " port=" + port);
    Thread receiver = new Thread(UdpReceiver.runnableExperiment(port), "lab-udp-recv-" + port);
    receiver.start();
    sleepBind();
    UdpSender.run(host, port, mode);
    receiver.join(THREAD_JOIN_MS);
    if (receiver.isAlive()) {
      System.err.println("ExperimentRunner: UDP receiver thread still alive — check connectivity.");
    }
  }

  private static void sleepBind() throws InterruptedException {
    Thread.sleep(500L);
  }

  private static void printUsage() {
    System.out.println(
        """
        ExperimentRunner — optional embedded lab driver
        ------------------------------------------------------------
        Flags:
          --demo | --experiment (-exp)   workload size (default demo)
          --tcp                          run embedded TcpServer + TcpClient
          --udp                          run embedded UdpReceiver + UdpSender
          --all                          run TCP then UDP legs
          --host=localhost               client/sender target host
          --udp-port=28474               override UDP port (receiver + sender)
          (TCP port is the first numeric non-flag token, default 28473)
        Examples:
          java -cp target/classes edu.fprn.network.ExperimentRunner --all --experiment
          java -cp target/classes edu.fprn.network.ExperimentRunner --tcp --demo
        Standalone (two terminals) is still the primary workflow — see README.md.
        """);
  }

  private static int parseTrailingIntRequired(String[] args, String prefix) {
    return Arrays.stream(args)
        .filter(a -> a.startsWith(prefix))
        .map(a -> Integer.parseInt(a.substring(prefix.length())))
        .findFirst()
        .orElseThrow();
  }

  private static boolean flag(String[] args, String needle) {
    for (String a : args) {
      if (needle.equalsIgnoreCase(a)) {
        return true;
      }
    }
    return false;
  }

  private static final class Target {
    private final boolean tcp;
    private final boolean udp;

    private Target(boolean tcp, boolean udp) {
      this.tcp = tcp;
      this.udp = udp;
    }

    boolean hasAny() {
      return tcp || udp;
    }

    static Target parse(String[] args) {
      boolean all = flag(args, "--all");
      if (all) {
        return new Target(true, true);
      }
      return new Target(flag(args, "--tcp"), flag(args, "--udp"));
    }
  }
}
