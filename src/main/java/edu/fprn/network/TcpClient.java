package edu.fprn.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * TCP client: connects to {@link TcpServer}, runs demo chatter or numbered experiment payloads.
 */
public final class TcpClient {

  public static void main(String[] args) throws IOException {
    Args.ClientTarget t = Args.clientTarget(args, LabConfig.DEFAULT_HOST, LabConfig.DEFAULT_TCP_PORT);
    LabMode mode = LabMode.fromArgs(args);
    run(t.host(), t.port(), mode);
  }

  private static final int CONNECT_TIMEOUT_MS = 10_000;

  /** Connects once, runs demo or experiment, then closes socket. */
  public static void run(String host, int port, LabMode mode) throws IOException {
    try (Socket socket = openSocket(host, port)) {
      BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
      PrintWriter out = new PrintWriter(socket.getOutputStream(), false);
      if (mode.isExperiment()) {
        runExperiment(in, out);
      } else {
        runDemo(in, out);
      }
    }
  }

  private static Socket openSocket(String host, int port) throws IOException {
    Socket socket = new Socket();
    try {
      socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
      socket.setTcpNoDelay(true);
      return socket;
    } catch (IOException e) {
      socket.close();
      throw e;
    }
  }

  private static void runDemo(BufferedReader in, PrintWriter out) throws IOException {
    int n = LabConfig.DEMO_MESSAGE_COUNT;
    System.out.println("TCP client (demo): sending " + n + " lines then END token.");
    for (int i = 1; i <= n; i++) {
      String msg = "Hello-" + i;
      out.println(msg);
      out.flush();
      String echo = in.readLine();
      System.out.println("TCP client (demo): sent=" + msg + " received=" + echo);
    }
    out.println(LabConfig.TCP_END_TOKEN);
    out.flush();
    String endAck = in.readLine();
    System.out.println("TCP client (demo): END ack=" + endAck);
    System.out.println("TCP client (demo): session finished.");
  }

  private static void runExperiment(BufferedReader in, PrintWriter out) throws IOException {
    int n = LabConfig.EXPERIMENT_MESSAGE_COUNT;
    TimeStats stats = new TimeStats();
    int sent = 0;
    int received = 0;
    boolean orderOk = true;
    int expectedNext = 1;
    long sendStartAll = System.nanoTime();
    for (int seq = 1; seq <= n; seq++) {
      String line = seq + "|tcp-payload";
      long t0 = System.nanoTime();
      out.println(line);
      out.flush();
      sent++;
      String echo = in.readLine();
      long t1 = System.nanoTime();
      if (echo == null) {
        break;
      }
      TcpLinePayload p = TcpLinePayload.parse(echo);
      if (!p.valid()) {
        orderOk = false;
        continue;
      }
      received++;
      stats.add(t1 - t0);
      if (p.sequence() != expectedNext) {
        orderOk = false;
      }
      expectedNext++;
    }
    long sendDurationMs = (System.nanoTime() - sendStartAll) / 1_000_000L;
    printExperimentRow("TCP_EXPERIMENT", sent, received, orderOk, stats.summaryLine(), sendDurationMs);
  }

  static void printExperimentRow(
      String label, int sent, int received, boolean orderOk, String rttSummary, long wallMs) {
    System.out.println(
        String.format(
            Locale.ENGLISH,
            "%s\tsent=%d\treceived_echoes=%d\torder_ok=%s\twall_ms=%d\t%s",
            label, sent, received, orderOk, wallMs, rttSummary));
  }
}
