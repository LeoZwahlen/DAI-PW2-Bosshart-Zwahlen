# Server Architecture

## Overview

The application allows multiple clients to create polls,
vote and retrieve results.

All polls are stored in memory on the server and shared
between clients.

## Classes

| Class | Description |
| --- | --- |
| Poll | Represents a poll and its options. |
| PollOption | Represents an option and its votes. |
| PollService | Manages polls and votes. |
| CommandParser | Extracts arguments from commands. |
| CommandHandler | Processes commands and returns responses. |
| TcpServer | Accepts client connections. |
| ClientHandler | Handles communication with a client. |

## TCP Architecture

```mermaid
flowchart TD
    A[Client A] --> S[TcpServer]
    B[Client B] --> S
    S --> H1[ClientHandler A]
    S --> H2[ClientHandler B]
    H1 --> C1[CommandHandler]
    H2 --> C2[CommandHandler]
    C1 --> P[PollService]
    C2 --> P
```

## Concurrency

The TCP server uses a thread pool to handle multiple
clients at the same time.

All clients share the same PollService instance.

The methods in PollService are synchronized to prevent
multiple threads from modifying the data at the same time.

Polls and options are immutable. When a client votes,
the poll is replaced with an updated version.

This prevents lost votes and allows clients to read
consistent results.

## Network Resources

The server uses try-with-resources to close sockets,
readers and writers when a client disconnects or when
a network error occurs.

## TCP and UDP

The TCP and UDP servers must share the same PollService
instance.

This allows clients to retrieve votes sent through TCP
using UDP.

## Tests

JUnit tests verify the poll management and TCP commands
without starting a server.

The concurrency test uses four threads that each vote
100 times to check that no votes are lost.

Run the tests with:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## Sources

- DAI course: https://heigvd-dai-26.github.io/

ChatGPT was used to assist with the design, implementation,
documentation and testing of the TCP server.