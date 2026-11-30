# Network Polling Protocol

## 1. Overview

The Network Polling Application allows multiple users to create
polls, vote and view results from a command-line interface.

The application uses a client-server architecture. All polls
and votes are stored in memory on the server.

Users do not need an account and can vote multiple times.

The application supports two transport protocols:

- TCP to create polls, list polls, view options and vote.
- UDP to retrieve poll results without opening a TCP connection.

Both protocols use the same poll data.

## 2. Transport protocol

### TCP

TCP is used for poll management because it provides reliable
and ordered communication. This is important when creating
polls and sending votes.

The server listens on port 12345 by default.

The client starts the connection and sends commands to the
server. Multiple clients can be connected at the same time.

The server does not send a message when a client connects.

The client waits for a response before sending another command.

The connection stays open until the client sends QUIT,
disconnects or a network error occurs.

### UDP

UDP is only used for the RESULTS command. Reading results does
not change anything, so if a datagram is lost, the user can simply
ask again. CREATE and VOTE stay on TCP: a lost or repeated vote
would give wrong results.

Unlike TCP, UDP does not guarantee that a message is received.

The server listens on port 12346 by default.

### Message format

Messages use UTF-8 encoding and contain plain text.

Each TCP message line ends with a newline character (\n).
The receiver also accepts Windows line endings (\r\n).

Some server responses contain multiple lines.
These responses end with a line containing END.

Error responses always contain a single line.

Command names are case-sensitive and written in uppercase.

Both default ports can be changed when starting the application.

## 3. Messages

### General rules

- Poll IDs are positive integers starting at 1.
- Option IDs are positive integers starting at 1 for each poll.
- A poll must contain between 2 and 10 options.
- Questions cannot be empty.
- Options cannot be empty or duplicated.
- Each option is limited to 64 bytes in UTF-8.
- Questions and options cannot contain double quotes
  or line breaks.
- Options cannot contain the characters :, ; or = because
  they are used as separators in responses.
- Each new option starts with zero votes.

Arguments are separated by spaces. Questions and options
must be placed between double quotes.

### CREATE

Creates a new poll with a question and multiple options.

Request:

`CREATE "<question>" "<option1>" "<option2>" [...]`

Response:

`OK <poll-id>`

Example:

```
CREATE "Favorite language?" "Java" "C++" "Python"
OK 1
```

Possible errors:

- Invalid arguments.

### LIST

Returns the list of available polls, ordered by poll ID.

Request:

`LIST`

Response:

```
<poll-id> | <question>
...
END
```

Example:

```
1 | Favorite language?
2 | Favorite sport?
END
```

If no polls exist, the server only returns END.

Possible errors:

- Invalid arguments.

### SHOW

Returns the options of a specific poll, ordered by option ID.

Request:

`SHOW <poll-id>`

Response:

```
<option-id> | <option>
...
END
```

Example:

```
1 | Java
2 | C++
3 | Python
END
```

Possible errors:

- Invalid arguments.
- Poll not found.

### VOTE

Adds one vote to an option of a specific poll.

Request:

`VOTE <poll-id> <option-id>`

Response:

`OK`

Example:

```
VOTE 1 2
OK
```

Possible errors:

- Invalid arguments.
- Poll not found.
- Option not found.

### RESULTS

Returns the number of votes for each option of a poll,
ordered by option ID.

Request:

`RESULTS <poll-id>`

Response:

```
<option>: <votes>
...
END
```

Example:

```
Java: 0
C++: 1
Python: 0
END
```

Possible errors:

- Invalid arguments.
- Poll not found.

### QUIT

Closes the TCP connection between the client and the server.

Request:

`QUIT`

Response:

`OK`

After sending the response, the server closes the connection.

Possible errors:

- Invalid arguments.

### Error messages

The server returns one of the following error messages
when a request cannot be processed.

| Response | Description |
| --- | --- |
| ERROR 1 Unknown command | The command does not exist. |
| ERROR 2 Invalid arguments | The syntax or arguments are invalid. |
| ERROR 3 Poll not found | The requested poll does not exist. |
| ERROR 4 Option not found | The requested option does not exist. |
| ERROR 5 Unsupported transport | The command is not supported by the transport protocol. |

Invalid requests do not close the TCP connection.

The client identifies an error by matching one of the
error responses listed above.

All TCP commands are available as soon as the client connects.
No login or other command is required before using them.

After a successful QUIT, no more messages can be exchanged
on the closed connection.

### UDP messages

Only `RESULTS` is available over UDP.

- One request is one datagram and one response is one datagram:
  the end of the datagram is the end of the message. A trailing
  `\n` is ignored.
- A datagram is at most 1024 bytes. This is enough because a poll
  has at most 10 options of at most 64 bytes.
- The client waits 2 seconds for the answer. If nothing arrives,
  it tells the user, who can send the request again.

#### RESULTS

Request: `RESULTS <poll-id>`

Response, on one line: `<option>=<votes>;<option>=<votes>;...`

```
RESULTS 1
Java=0;C++=1;Python=0
```

Possible errors: invalid arguments, poll not found.

#### Errors

The error codes are the same as in TCP. A command that only
exists in TCP is answered with `ERROR 5 Unsupported transport`.

| Request | Response |
| --- | --- |
| `HELLO` | `ERROR 1 Unknown command` |
| `RESULTS abc` | `ERROR 2 Invalid arguments` |
| `RESULTS 99` | `ERROR 3 Poll not found` |
| `CREATE`, `LIST`, `SHOW`, `VOTE` or `QUIT` | `ERROR 5 Unsupported transport` |

## 4. Examples

### Successful communication

TCP: the client creates a poll, votes, reads the results and leaves.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: connect (TCP, port 12345)
    C->>S: CREATE "Favorite language?" "Java" "C++" "Python"
    S-->>C: OK 1
    C->>S: VOTE 1 2
    S-->>C: OK
    C->>S: RESULTS 1
    S-->>C: Java: 0
    S-->>C: C++: 1
    S-->>C: Python: 0
    S-->>C: END
    C->>S: QUIT
    S-->>C: OK
    S-xC: close connection
```

UDP: one datagram for the request, one for the response.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: RESULTS 1 (UDP datagram, port 12346)
    S-->>C: Java=0#59;C++=1#59;Python=0 (UDP datagram)
```

### Unsuccessful communication

TCP: the connection stays open after an error.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: VOTE 99 1
    S-->>C: ERROR 3 Poll not found
    C->>S: HELLO
    S-->>C: ERROR 1 Unknown command
    C->>S: VOTE abc
    S-->>C: ERROR 2 Invalid arguments
```

UDP: a TCP-only command, then a lost datagram.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: VOTE 1 2 (UDP datagram)
    S-->>C: ERROR 5 Unsupported transport
    C-xS: RESULTS 1 (datagram lost)
    Note over C: no answer after 2 seconds, the user can try again
```

---

## Sources

- DAI course: https://heigvd-dai-26.github.io/
- DAI PW2: https://heigvd-dai-26.github.io/practical-work/pw2.html
- DAI application protocol course:
  https://github.com/heig-vd-dai-course/heig-vd-dai-course/tree/main/06.01-define-an-application-protocol

ChatGPT was used to help define, structure and write
the application protocol specification.

Claude (Anthropic) helped write the UDP section and the
sequence diagrams.
