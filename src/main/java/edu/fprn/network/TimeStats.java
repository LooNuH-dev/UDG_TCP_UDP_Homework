package edu.fprn.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Simple RTT stats for experiment output. */
final class TimeStats {
  private final List<Long> samplesNs = new ArrayList<>();

  void add(long rttNs) {
    samplesNs.add(rttNs);
  }

  String summaryLine() {
    if (samplesNs.isEmpty()) {
      return "rtt_ms min=- avg=- max=- count=0";
    }
    long min = Collections.min(samplesNs);
    long max = Collections.max(samplesNs);
    double avg = samplesNs.stream().mapToLong(Long::longValue).average().orElse(0);
    double minMs = min / 1_000_000.0;
    double maxMs = max / 1_000_000.0;
    double avgMs = avg / 1_000_000.0;
    return String.format(
        Locale.ENGLISH,
        "rtt_ms min=%.3f avg=%.3f max=%.3f count=%d",
        minMs,
        avgMs,
        maxMs,
        samplesNs.size());
  }
}
