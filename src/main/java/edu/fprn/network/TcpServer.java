package edu.fprn.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * TCP server: demo exchanges five text lines; experiment echoes numbered payloads.
 * Accepts sequential clients (one per connection); closes when the client closes.
 */
public final class TcpServer {

  public static void main(String[] args) throws IOException {
    int port = Args.bindPort(args, LabConfig.DEFAULT_TCP_PORT);
    LabMode mode = LabMode.fromArgs(args);
    runForever(port, mode);
  }

  /**
   * Binds {@code ServerSocket} and handles one client at a time until interrupt or error.
   */
  public static void runForever(int port, LabMode mode) throws IOException {
    try (ServerSocket serverSocket = new ServerSocket(port)) {
      serverSocket.setReuseAddress(true);
      System.out.println("TCP server listening on port " + port + " (" + mode + ")");
      while (!Thread.currentThread().isInterrupted()) {
        Socket socket = serverSocket.accept();
        handleClient(socket, mode);
      }
    }
  }

  /** Single-pass server (used by {@link ExperimentRunner}): one listen + one client. */
  public static void runOnce(int port, LabMode mode) throws IOException {
    try (ServerSocket serverSocket = new ServerSocket(port)) {
      serverSocket.setReuseAddress(true);
      System.out.println("TCP server listening on port " + port + " (" + mode + ")");
      Socket socket = serverSocket.accept();
      handleClient(socket, mode);
    }
  }

  private static void handleClient(Socket socket, LabMode mode) throws IOException {
    socket.setTcpNoDelay(true);
    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    PrintWriter out = new PrintWriter(socket.getOutputStream(), false);
    try (socket; in; out) {
      if (mode.isExperiment()) {
        handleExperiment(in, out);
      } else {
        handleDemo(in, out);
      }
    }
  }

  private static void handleDemo(BufferedReader in, PrintWriter out) throws IOException {
    int n = LabConfig.DEMO_MESSAGE_COUNT;
    System.out.println("TCP server (demo): expecting exactly " + n + " payloads then END token.");
    for (int i = 1; i <= n; i++) {
      String line = in.readLine();
      if (line == null) {
        System.out.println("TCP server (demo): client closed stream early.");
        return;
      }
      System.out.println("TCP server (demo): recv " + i + ": " + line);
      out.println("ACK:" + line);
      out.flush();
    }
    String end = in.readLine();
    if (LabConfig.TCP_END_TOKEN.equals(end)) {
      System.out.println("TCP server (demo): received END.");
      out.println(LabConfig.TCP_END_TOKEN);
      out.flush();
    } else if (end != null) {
      System.out.println("TCP server (demo): expected END, got: " + end);
    }
    System.out.println("TCP server (demo): session finished.");
  }

  private static void handleExperiment(BufferedReader in, PrintWriter out) throws IOException {
    int expectedMax = LabConfig.EXPERIMENT_MESSAGE_COUNT;
    int received = 0;
    boolean orderOk = true;
    int lastSeq = -1;
    System.out.println("TCP server (experiment): waiting for up to " + expectedMax + " numbered lines...");
    String line;
    while (received < expectedMax && (line = in.readLine()) != null) {
      if (line.isEmpty()) {
        continue;
      }
      TcpLinePayload p = TcpLinePayload.parse(line);
      if (!p.valid()) {
        System.out.println("TCP server (experiment): malformed line skipped: " + line);
        continue;
      }
      received++;
      if (p.sequence() <= lastSeq) {
        orderOk = false;
      }
      lastSeq = p.sequence();
      out.println(line);
      out.flush();
    }
    System.out.println(
        "TCP server (experiment): received="
            + received
            + " order_ok_server_view="
            + orderOk);
  }

  /** Lab helper for embedding without blocking forever on extra accepts. */
  public static Runnable runnable(LabMode mode, int port) {
    return () -> {
      try {
        runOnce(port, mode);
      } catch (IOException e) {
        System.err.println("TCP server failed: " + e.getMessage());
      }
    };
  }
}
