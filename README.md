# FPRN Computer Networks Lab — TCP & UDP (Java)

Maven project with plain `javac`/`java` support. All entry points live in package `edu.fprn.network`.

## Defaults

| Service      | Default port | Notes |
|-------------|--------------|------|
| TCP server  | `28473`      | First bare integer in args overrides (e.g. `java ... TcpServer 39417`). |
| UDP receiver| `28474`      | Same rule for `UdpReceiver`. |

If bind fails (`Address already in use`), override with any free port on **both** sides of the conversation.

## Build

**Maven (if installed):**

```bash
cd /path/to/udg_stuff
mvn -q compile
```

**Plain JDK:**

```bash
cd /path/to/udg_stuff
mkdir -p target/classes
javac --release 17 -d target/classes $(find src/main/java -name '*.java')
```

Classpath for runs: `target/classes`.

## Submission PDF (from `screenshots/`)

```bash
cd /path/to/udg_stuff
python3 -m venv .venv      # once
.venv/bin/pip install pillow reportlab
```

Edit **name / ID** in `scripts/build_homework_pdf.py` (`STUDENT_NAME`, `STUDENT_ID`), place PNGs in `screenshots/`, then:

```bash
.venv/bin/python scripts/build_homework_pdf.py
```

Produces `FPRN_Homework2_Report.pdf` in the repo root (typically under the 5 MB course limit). Extend the AI diary section in the script or add text in the PDF editor before sending.

## Run — interactive (two terminals)

### TCP demo (≥ 5 messages + `END`)

1. Terminal A: `java -cp target/classes edu.fprn.network.TcpServer`
2. Terminal B: `java -cp target/classes edu.fprn.network.TcpClient`

Optional flags: `--demo` (default) or `--experiment` on both sides. Custom port: `java ... TcpServer 39417` and `java ... TcpClient localhost 39417`.

### UDP demo (≥ 5 datagrams)

1. Terminal A: `java -cp target/classes edu.fprn.network.UdpReceiver`
2. Terminal B: `java -cp target/classes edu.fprn.network.UdpSender`

Payload format: `seq|payload`. Terminator: `-1|EOT`. After each demo batch the receiver prints a short batch summary when it sees the terminator.

### TCP experiment (100 messages, order + RTT)

1. `java -cp target/classes edu.fprn.network.TcpServer --experiment [port]`
2. `java -cp target/classes edu.fprn.network.TcpClient --experiment [host [port]]`

Client prints one tab-separated summary line: `TCP_EXPERIMENT` with `sent`, `received_echoes`, `order_ok`, `wall_ms`, and RTT stats.

### UDP experiment (100 datagrams, order tracking)

1. `java -cp target/classes edu.fprn.network.UdpReceiver --experiment [port]`
2. `java -cp target/classes edu.fprn.network.UdpSender --experiment [host [port]]`

Sender prints sender-side timing; receiver prints `UDP_EXPERIMENT` with `received_datagrams`, `unique_sequences`, `duplicates`, `out_of_order_arrivals`, and `batch_span_ms` (first datagram → last datagram before `END`).

## Run — embedded (optional)

Single JVM starts the server/receiver in a background thread, then runs the client/sender:

```bash
java -cp target/classes edu.fprn.network.ExperimentRunner --tcp --demo
java -cp target/classes edu.fprn.network.ExperimentRunner --udp --experiment
java -cp target/classes edu.fprn.network.ExperimentRunner --all --experiment 39417 --udp-port=39418
```

Flags: `--tcp`, `--udp`, `--all`, `--demo` / `--experiment`, `--host=localhost`, `--udp-port=28474`. TCP bind port is the first bare numeric argument (defaults to `28473`).

## Maven `exec` examples

```bash
mvn -q exec:java -Dexec.mainClass=edu.fprn.network.TcpServer -Dexec.args="28473 --demo"
mvn -q exec:java -Dexec.mainClass=edu.fprn.network.TcpClient -Dexec.args="localhost 28473 --demo"
```

## What to paste into the report

Copy the `TCP_EXPERIMENT` and `UDP_EXPERIMENT` lines for the results table. Compare TCP `order_ok=true` vs UDP `out_of_order_arrivals` on a loaded or Wi‑Fi path. PDF and Wireshark captures are produced manually by the student; see `NETWORK.md` for capture ideas.
