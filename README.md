# DAI-PW2 Network Polling Application

A client-server application to create polls, vote and view the results from
the command line, over TCP and UDP (HEIG-VD DAI, practical work 2).

## Authors

- Léo Zwahlen
- Thomas Bosshart

## Protocol

The application protocol is described in [PROTOCOL.md](PROTOCOL.md).

- TCP (port 12345): `CREATE`, `LIST`, `SHOW`, `VOTE`, `RESULTS`, `QUIT`.
- UDP (port 12346): only `RESULTS`.
- Both use the same polls.

## Build

You need Java 25.

```sh
git clone https://github.com/LeoZwahlen/DAI-PW2-Bosshart-Zwahlen.git
cd DAI-PW2-Bosshart-Zwahlen
./mvnw clean package
```

This runs the tests and creates `target/dai-pw2-polling-1.0-SNAPSHOT.jar`.

## Usage

```sh
java -jar target/dai-pw2-polling-1.0-SNAPSHOT.jar --help
```

```
Usage: polling [-hV] [COMMAND]
A network polling application (TCP and UDP)
  -h, --help      Show this help message and exit.
  -V, --version   Print version information and exit.
Commands:
  server  Start the polling server (TCP and UDP)
  client  Start an interactive client
```

`server --help` and `client --help` show the options (ports, host, transport).

### Server

```sh
java -jar target/dai-pw2-polling-1.0-SNAPSHOT.jar server
```

```
UDP server started on port 12346
TCP server started on port 12345
```

### TCP client

```sh
java -jar target/dai-pw2-polling-1.0-SNAPSHOT.jar client
```

Example session (lines after `> ` are typed by the user):

```
> CREATE "Favorite language?" "Java" "C++" "Python"
OK 1
> LIST
1 | Favorite language?
> SHOW 1
1 | Java
2 | C++
3 | Python
> VOTE 1 2
OK
> RESULTS 1
Java: 0
C++: 1
Python: 0
> VOTE 99 1
Error: Poll not found (ERROR 3) - use LIST to see existing polls
> QUIT
OK
Bye.
```

### UDP client

```sh
java -jar target/dai-pw2-polling-1.0-SNAPSHOT.jar client --transport udp
```

```
> RESULTS 1
Java: 0
C++: 1
Python: 0
> VOTE 1 1
Error: Unsupported transport (ERROR 5)
> QUIT
Bye.
```

If the server is not running, the clients say so:

```
Cannot connect to localhost:12345. Is the server running? Check --host and --port.
No answer from localhost:12346 within 2 seconds. UDP does not guarantee delivery: check that the server is running and try again.
```

## Docker

### Build and publish

Build the JAR, then the image:

```sh
./mvnw clean package
docker build -t dai-pw2-polling .
```

To publish it on the GitHub Container Registry, Docker needs a GitHub token
with the `write:packages` scope. We used the token of the GitHub CLI (`gh`):

```sh
gh auth refresh -h github.com -s write:packages
gh auth token | docker login ghcr.io -u ilikesalat --password-stdin
docker tag dai-pw2-polling ghcr.io/ilikesalat/dai-pw2-polling:1.0
docker push ghcr.io/ilikesalat/dai-pw2-polling:1.0
docker logout ghcr.io
```

A classic personal access token with only `write:packages` also works as the
password of `docker login`. The package was then made public in its
**Package settings**.

### Run

The containers share a network, so the client finds the server by its name
(`polling-server`):

```sh
docker network create dai-polling
```

Server:

```sh
docker run --rm -it --name polling-server --network dai-polling \
  -p 12345:12345 -p 12346:12346/udp \
  ghcr.io/ilikesalat/dai-pw2-polling:1.0 server
```

TCP client:

```sh
docker run --rm -it --network dai-polling \
  ghcr.io/ilikesalat/dai-pw2-polling:1.0 client --host polling-server
```

UDP client:

```sh
docker run --rm -it --network dai-polling \
  ghcr.io/ilikesalat/dai-pw2-polling:1.0 client --host polling-server --transport udp
```

The `-p` options also let a client outside Docker connect to `localhost`.

## Tests

```sh
./mvnw test
```

## Dependencies

- [picocli](https://picocli.info/) for the `server` and `client` commands.
- [JUnit](https://junit.org/) for the tests.
- maven-shade-plugin to build one JAR that contains everything.

The network code only uses the standard `java.net` and `java.io` classes.

## Sources and AI usage

- DAI course and practical work instructions: https://heigvd-dai-26.github.io/
- ChatGPT was used to help structure and write the protocol specification.
- Claude (Anthropic) was used to help write the code and the README.
