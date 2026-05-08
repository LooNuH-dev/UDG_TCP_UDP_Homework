# Wireshark / capture checklist (manual)

Bullets for what to screenshot or export in Wireshark alongside this lab — no automated capture is shipped.

- **TCP handshake:** filter `tcp.port == <your_tcp_port>` — one shot showing **SYN**, **SYN-ACK**, **ACK** for the connection you use in the demo.
- **TCP data:** same filter — a few segments carrying the application payload (e.g. lines `Hello-1`, `ACK:Hello-1`, or numbered experiment lines). Expand **TCP** and **Data** to show bytes.
- **TCP teardown:** optional — **FIN** / **ACK** / **FIN** when the client closes after the session (may appear quickly on loopback).
- **UDP:** filter `udp.port == <your_udp_port>` — show source/destination ports and that the payload is **UDP** (not TCP).
- **UDP payload:** in the packet detail, open **Data** and note the hex (or UTF-8 text) matching `seq|...` numbering from the assignment.
- **Out-of-order (if reproducible):** on a noisy link, capture where datagram arrival order differs from sequence numbers; align with receiver log line `out_of_order_arrivals`.

Use the same ports as your run (`28473` TCP / `28474` UDP by default, or overrides from args).
