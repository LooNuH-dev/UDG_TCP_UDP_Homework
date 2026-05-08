package edu.fprn.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * UDP receiver: parses {@code seq|payload}, tracks duplicates and out-of-order arrivals, handles
 * terminator {@code -1|EOT}.
 */
public final class UdpReceiver {

  private static final int BUFFER_CAP = 16_384;

  public static void main(String[] args) throws IOException {
    int port = Args.bindPort(args, LabConfig.DEFAULT_UDP_PORT);
    LabMode mode = LabMode.fromArgs(args);
    if (mode.isExperiment()) {
      runExperiment(port);
      return;
    }
    runDemoLoop(port);
  }

  /** One experiment session until END is received; prints a single tab-separated summary line. */
  public static void runExperiment(int port) throws IOException {
    try (DatagramSocket socket = bind(port)) {
      UdpOrderTracker tracker = new UdpOrderTracker();
      byte[] buf = new byte[BUFFER_CAP];
      Long spanStartNs = null;
      long lastNs = System.nanoTime();
      while (true) {
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        socket.receive(pkt);
        long nowNs = System.nanoTime();
        lastNs = nowNs;
        String text = extractUtf8(pkt);
        UdpMessage msg = UdpMessage.parse(text);
        if (msg.endMarker()) {
          break;
        }
        if (!msg.valid()) {
          System.err.println("UDP receiver (experiment): malformed datagram len=" + pkt.getLength());
          continue;
        }
        if (spanStartNs == null) {
          spanStartNs = nowNs;
        }
        tracker.onMessage(msg);
      }
      long wallMs =
          spanStartNs == null ? 0 : (long) Math.max(0L, (lastNs - spanStartNs) / 1_000_000L);
      UdpOrderTracker.UdpBatchSummary snap = tracker.snapshot();
      System.out.println(snap.summaryLine(Locale.ENGLISH, LabConfig.EXPERIMENT_MESSAGE_COUNT, wallMs));
    }
  }

  /** Accepts repeated demo batches terminated by END datagram. */
  private static void runDemoLoop(int port) throws IOException {
    try (DatagramSocket socket = bind(port)) {
      UdpOrderTracker tracker = new UdpOrderTracker();
      byte[] buf = new byte[BUFFER_CAP];
      System.out.println("UDP receiver (demo): listening on port " + port);
      while (!Thread.currentThread().isInterrupted()) {
        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
        socket.receive(pkt);
        String text = extractUtf8(pkt);
        UdpMessage msg = UdpMessage.parse(text);
        if (msg.endMarker()) {
          System.out.println(tracker.snapshot().demoSummary(Locale.ENGLISH));
          tracker.reset();
          continue;
        }
        if (!msg.valid()) {
          System.err.println("UDP receiver (demo): malformed datagram len=" + pkt.getLength());
          continue;
        }
        tracker.onMessage(msg);
        System.out.println("UDP receiver (demo): seq=" + msg.sequence() + " body=" + msg.payload());
      }
    }
  }

  private static DatagramSocket bind(int port) throws IOException {
    DatagramSocket socket = new DatagramSocket(port);
    socket.setReuseAddress(true);
    return socket;
  }

  private static String extractUtf8(DatagramPacket pkt) {
    return new String(pkt.getData(), 0, pkt.getLength(), StandardCharsets.UTF_8).trim();
  }

  public static Runnable runnableExperiment(int port) {
    return () -> {
      try {
        runExperiment(port);
      } catch (IOException e) {
        System.err.println("UDP receiver failed: " + e.getMessage());
      }
    };
  }
}
