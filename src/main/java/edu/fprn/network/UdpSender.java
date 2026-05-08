package edu.fprn.network;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Sends numbered UDP datagrams ({@code seq|payload}) and a final {@code -1|EOT} terminator.
 */
public final class UdpSender {

  public static void main(String[] args) throws IOException {
    Args.ClientTarget t = Args.clientTarget(args, LabConfig.DEFAULT_HOST, LabConfig.DEFAULT_UDP_PORT);
    LabMode mode = LabMode.fromArgs(args);
    run(t.host(), t.port(), mode);
  }

  public static void run(String host, int port, LabMode mode) throws IOException {
    InetAddress addr = InetAddress.getByName(host);
    try (DatagramSocket socket = new DatagramSocket()) {
      int n = LabConfig.messageCount(mode);
      long t0 = System.nanoTime();
      for (int seq = 1; seq <= n; seq++) {
        String line = seq + "|udp-payload";
        sendLine(socket, addr, port, line);
      }
      sendLine(socket, addr, port, LabConfig.UDP_END_SEQ + "|" + LabConfig.UDP_END_MARK);
      long wallMs = (System.nanoTime() - t0) / 1_000_000L;
      if (mode.isExperiment()) {
        System.out.printf(
            Locale.ENGLISH,
            "UDP_EXPERIMENT\tsender_sent_datagrams=%d\tterminators=1\twall_ms=%d%n",
            n,
            wallMs);
      } else {
        System.out.printf(
            Locale.ENGLISH,
            "UDP sender (demo): sent=%d payloads + END, wall_ms=%d%n", n, wallMs);
      }
    }
  }

  private static void sendLine(DatagramSocket socket, InetAddress addr, int port, String line)
      throws IOException {
    byte[] data = line.getBytes(StandardCharsets.UTF_8);
    DatagramPacket pkt = new DatagramPacket(data, data.length, addr, port);
    socket.send(pkt);
  }
}
