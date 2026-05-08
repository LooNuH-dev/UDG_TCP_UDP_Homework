package edu.fprn.network;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Tracks arrival order vs sequence numbers for UDP lab summary. */
final class UdpOrderTracker {
  private final Set<Integer> seenSeq = new HashSet<>();
  private Integer lastArrivalSeq;
  private int duplicates;
  private int outOfOrderArrivals;
  /** All non-END datagrams (including duplicate sequence retransmissions if any). */
  private int totalReceived;

  void onMessage(UdpMessage msg) {
    if (!msg.valid() || msg.endMarker()) {
      return;
    }
    totalReceived++;
    int seq = msg.sequence();
    if (seenSeq.contains(seq)) {
      duplicates++;
      return;
    }
    seenSeq.add(seq);
    if (lastArrivalSeq != null && seq < lastArrivalSeq) {
      outOfOrderArrivals++;
    }
    lastArrivalSeq = seq;
  }

  UdpBatchSummary snapshot() {
    return new UdpBatchSummary(totalReceived, seenSeq.size(), duplicates, outOfOrderArrivals);
  }

  void reset() {
    seenSeq.clear();
    lastArrivalSeq = null;
    duplicates = 0;
    outOfOrderArrivals = 0;
    totalReceived = 0;
  }

  record UdpBatchSummary(int arrivalCount, int uniqueSeqCount, int duplicates, int outOfOrderArrivals) {
    String summaryLine(Locale locale, int senderClaim, long wallRecvMs) {
      return String.format(
          locale,
          "UDP_EXPERIMENT\tsender_claim_sent=%d\treceived_datagrams=%d\tunique_sequences=%d\tduplicates=%d\t"
              + "out_of_order_arrivals=%d\tbatch_span_ms=%d",
          senderClaim,
          arrivalCount,
          uniqueSeqCount,
          duplicates,
          outOfOrderArrivals,
          wallRecvMs);
    }

    /** Demo batch line (fewer columns). */
    String demoSummary(Locale locale) {
      return String.format(
          locale,
          "UDP_demo_batch received=%d unique=%d duplicates=%d out_of_order=%d",
          arrivalCount,
          uniqueSeqCount,
          duplicates,
          outOfOrderArrivals);
    }
  }
}
