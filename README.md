# Client-Server Bid Network

A Java socket-programming project that implements a simple multi-threaded auction server and command-line client. Clients can add auction items, submit bids, view current highest bids, and request server shutdown.

## Overview

The project demonstrates a basic client-server protocol over TCP sockets. The server listens for client requests, processes commands concurrently using a fixed-size thread pool, stores auction items in a linked-list structure, and logs requests to a local log file.

## Features

- TCP client-server communication using Java sockets
- Multi-threaded server using `ExecutorService`
- Command-line client for auction operations
- Linked-list based item storage
- Bid validation: only higher bids are accepted
- Request logging with timestamp and client IP address

## Project Structure

```text
.
├── Makefile
├── README.md
├── docs/
│   └── protocol.md
├── examples/
│   └── example-session.txt
└── src/
    └── main/java/auction/
        ├── Client.java
        ├── Item.java
        └── Server.java
```

## Requirements

- Java JDK 11 or newer
- `make` recommended for the provided build commands

Check Java is installed:

```bash
java -version
javac -version
```

## Build

```bash
make
```

This compiles the Java source files into:

```text
build/classes/
```

If you are using Windows CMD without `make`, compile manually with:

```cmd
mkdir build\classes
javac -d build\classes src\main\java\auction\*.java
```

## Run the Server

In one terminal:

```bash
make run-server
```

Or manually:

```bash
java -cp build/classes auction.Server
```

By default, the server listens on port `6001`.

To use a different port:

```bash
make run-server PORT=6100
```

Or manually:

```bash
java -cp build/classes auction.Server 6100
```

## Run Client Commands

Open another terminal after the server is running.

Add an item:

```bash
java -cp build/classes auction.Client item laptop
```

Place a bid:

```bash
java -cp build/classes auction.Client bid laptop 120.50
```

Show auction state:

```bash
java -cp build/classes auction.Client show
```

Stop the server:

```bash
java -cp build/classes auction.Client quit
```

For a custom port:

```bash
java -cp build/classes auction.Client --port 6100 show
```

## Protocol

The client sends a single UTF request string to the server. The server returns a single UTF response string.

Supported commands:

```text
show
item <item-name>
bid <item-name> <amount>
quit
```

See [`docs/protocol.md`](docs/protocol.md) for details.

## Example Session

```text
$ java -cp build/classes auction.Client item laptop
Success.

$ java -cp build/classes auction.Client bid laptop 120.50
Accepted.

$ java -cp build/classes auction.Client show
laptop               : 120.5 : 127.0.0.1
```

## Notes

This is an educational networking project. It focuses on socket communication, command parsing, simple concurrency, and server-side state management rather than production-grade auction security.

## Author

Murat Kurmaz

## License

Add a license if you want to make the project reusable by others.
